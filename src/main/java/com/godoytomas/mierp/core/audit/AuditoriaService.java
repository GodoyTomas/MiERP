package com.godoytomas.mierp.core.audit;

import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuditoriaService {

    public static final String GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

    private final ConcurrentHashMap<Long, Object> tenantChainLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, String> ultimoHashCache = new ConcurrentHashMap<>();
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final EmpresaRepository empresaRepository;

    public AuditoriaService(RegistroAuditoriaRepository auditoriaRepository,
                            EmpresaRepository empresaRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional
    public RegistroAuditoria registrarEvento(Long empresaId, String usuario, String modulo, String accion,
                                             String entidadAfectada, String entidadId, String detalle, String ipOrigen) {
        if (empresaId == null) {
            return null;
        }
        // Serializar escrituras encadenadas SHA-256 por tenant (con caché de último hash y proxy getReferenceById sin SELECT extra)
        Object lock = tenantChainLocks.computeIfAbsent(empresaId, k -> new Object());
        synchronized (lock) {
            String hashAnterior = ultimoHashCache.get(empresaId);
            if (hashAnterior == null) {
                hashAnterior = auditoriaRepository.findTopByEmpresaIdOrderByIdDesc(empresaId)
                        .map(RegistroAuditoria::getHashActual)
                        .orElse(GENESIS_HASH);
            }

            Empresa empresaRef = empresaRepository.getReferenceById(empresaId);
            LocalDateTime fecha = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            String usuarioNorm = (usuario != null && !usuario.isBlank()) ? usuario : "SISTEMA";
            String detalleNorm = detalle != null ? (detalle.length() > 490 ? detalle.substring(0, 490) : detalle) : "";

            String hashActual = calcularSha256(empresaId, usuarioNorm, modulo, accion, entidadAfectada, entidadId, detalleNorm, fecha, hashAnterior);

            RegistroAuditoria registro = RegistroAuditoria.builder()
                    .empresa(empresaRef)
                    .usuario(usuarioNorm)
                    .modulo(modulo)
                    .accion(accion)
                    .entidadAfectada(entidadAfectada)
                    .entidadId(entidadId)
                    .detalle(detalleNorm)
                    .ipOrigen(ipOrigen)
                    .hashAnterior(hashAnterior)
                    .hashActual(hashActual)
                    .fechaHora(fecha)
                    .build();

            RegistroAuditoria guardado = auditoriaRepository.save(registro);
            ultimoHashCache.put(empresaId, hashActual);
            return guardado;
        }
    }

    @Transactional(readOnly = true)
    public Map<String, Object> verificarIntegridadCadena(Long empresaId) {
        List<RegistroAuditoria> cadena = auditoriaRepository.findByEmpresaIdOrderByIdAsc(empresaId);
        String esperadoAnterior = GENESIS_HASH;
        boolean integra = true;
        Long primerRegistroCorruptoId = null;

        for (RegistroAuditoria reg : cadena) {
            String recalc = calcularSha256(
                    empresaId, reg.getUsuario(), reg.getModulo(), reg.getAccion(),
                    reg.getEntidadAfectada(), reg.getEntidadId(), reg.getDetalle(),
                    reg.getFechaHora().truncatedTo(ChronoUnit.SECONDS),
                    esperadoAnterior
            );
            if (!esperadoAnterior.equals(reg.getHashAnterior()) || !recalc.equals(reg.getHashActual())) {
                integra = false;
                primerRegistroCorruptoId = reg.getId();
                break;
            }
            esperadoAnterior = reg.getHashActual();
        }

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("empresaId", empresaId);
        resultado.put("integra", integra);
        resultado.put("totalRegistros", cadena.size());
        resultado.put("ultimoHash", esperadoAnterior);
        resultado.put("primerRegistroCorruptoId", primerRegistroCorruptoId);
        resultado.put("mensaje", integra
                ? "Cadena de auditoría criptográficamente íntegra (SHA-256 verificada sin alteraciones)."
                : "ALERTA DE SEGURIDAD: Se detectó inconsistencia en el registro #" + primerRegistroCorruptoId);
        return resultado;
    }

    private String calcularSha256(Long empresaId, String usuario, String modulo, String accion,
                                  String entidad, String entidadId, String detalle, LocalDateTime fecha, String hashAnterior) {
        try {
            String payload = String.join("|",
                    String.valueOf(empresaId),
                    usuario != null ? usuario : "",
                    modulo != null ? modulo : "",
                    accion != null ? accion : "",
                    entidad != null ? entidad : "",
                    entidadId != null ? entidadId : "",
                    detalle != null ? detalle : "",
                    fecha != null ? fecha.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "",
                    hashAnterior != null ? hashAnterior : GENESIS_HASH
            );
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Error calculando hash SHA-256 de auditoría.", ex);
        }
    }
}
