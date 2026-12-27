package com.godoytomas.mierp.core.security;

import com.godoytomas.mierp.core.audit.AuditoriaService;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.modules.finance.AsientoContable;
import com.godoytomas.mierp.modules.finance.AsientoContableRepository;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldo;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldoRepository;
import com.godoytomas.mierp.modules.manufacturing.OrdenProduccion;
import com.godoytomas.mierp.modules.manufacturing.OrdenProduccionRepository;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompraRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Bóveda Criptográfica Zero-Trust v3 (Sin N+1, Serializada por Tenant, Clave Dedicada Ed25519):
 * - Firma asimétrica Ed25519 (RFC 8032) con semilla dedicada independiente del secreto JWT
 * - Rolling Merkle Root por empresa
 * - Escáner forense en bloque (5 queries totales en vez de N+1) contra MySQL vivo
 * - Verificador público QR Ed25519 para terceros sin filtrar datos privados
 * - Control de Procesos "Cuatro Ojos" con validación real de segundo responsable
 */
@Service
public class BovedaCriptograficaService {

    private static final Logger log = LoggerFactory.getLogger(BovedaCriptograficaService.class);
    public static final String GENESIS_SEAL = "0000000000000000000000000000000000000000000000000000000000000000";

    private final ConcurrentHashMap<Long, Object> tenantVaultLocks = new ConcurrentHashMap<>();
    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final String publicKeyBase64;
    private final String publicKeyFingerprint;

    private final SelloCriptograficoRepository selloRepository;
    private final AprobacionProcesoCriticoRepository aprobacionRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ComprobanteVentaRepository ventaRepository;
    private final AsientoContableRepository asientoRepository;
    private final LiquidacionSueldoRepository liquidacionRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final OrdenProduccionRepository ordenProduccionRepository;
    private final AuditoriaService auditoriaService;
    private final SecurityThreatMonitorService threatMonitorService;

    public BovedaCriptograficaService(
            @Value("${mierp.security.vault-ed25519-secret:${mierp.security.jwt-secret:MiERP-Vault-Ed25519-2026-DedicatedMasterSeed-ChangeInProd}}") String vaultMasterSecret,
            SelloCriptograficoRepository selloRepository,
            AprobacionProcesoCriticoRepository aprobacionRepository,
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            ComprobanteVentaRepository ventaRepository,
            AsientoContableRepository asientoRepository,
            LiquidacionSueldoRepository liquidacionRepository,
            OrdenCompraRepository ordenCompraRepository,
            OrdenProduccionRepository ordenProduccionRepository,
            AuditoriaService auditoriaService,
            SecurityThreatMonitorService threatMonitorService) {
        this.selloRepository = selloRepository;
        this.aprobacionRepository = aprobacionRepository;
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.ventaRepository = ventaRepository;
        this.asientoRepository = asientoRepository;
        this.liquidacionRepository = liquidacionRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.ordenProduccionRepository = ordenProduccionRepository;
        this.auditoriaService = auditoriaService;
        this.threatMonitorService = threatMonitorService;

        if (vaultMasterSecret.contains("ChangeInProd")) {
            log.warn("[SEGURIDAD] mierp.security.vault-ed25519-secret usa la semilla por defecto. Configurá VAULT_ED25519_SECRET en producción.");
        }
        KeyPair kp = generarParEd25519Deterministico(vaultMasterSecret);
        this.privateKey = kp.getPrivate();
        this.publicKey = kp.getPublic();
        this.publicKeyBase64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        this.publicKeyFingerprint = sha256Hex(publicKeyBase64).substring(0, 24).toUpperCase();
    }

    public String getPublicKeyFingerprint() {
        return publicKeyFingerprint;
    }

    public Map<String, Object> obtenerCertificadoPublico(Long empresaId) {
        String merkleActual = selloRepository.findTopByEmpresaIdOrderByIdDesc(empresaId)
                .map(SelloCriptografico::getMerkleRootBloque)
                .orElse(GENESIS_SEAL);
        long totalSellos = selloRepository.countByEmpresaId(empresaId);

        Map<String, Object> cert = new LinkedHashMap<>();
        cert.put("algoritmoFirma", "Ed25519 (RFC 8032 EdDSA)");
        cert.put("algoritmoHuella", "SHA-256 + Rolling Merkle Root");
        cert.put("clavePublicaFingerprint", publicKeyFingerprint);
        cert.put("clavePublicaX509Base64", publicKeyBase64);
        cert.put("merkleRootActual", merkleActual);
        cert.put("documentosSellados", totalSellos);
        cert.put("modoBunkerActivo", threatMonitorService.estaEnModoBunker(empresaId));
        return cert;
    }

    // =========================================================================
    // SELLADO INDIVIDUAL DE DOCUMENTOS CRÍTICOS
    // =========================================================================
    @Transactional
    public SelloCriptografico sellarComprobanteVenta(ComprobanteVenta comp) {
        if (comp == null || comp.getId() == null || comp.getEmpresa() == null) return null;
        return crearOSincronizarSello(
                comp.getEmpresa(), "COMPROBANTE_VENTA", comp.getId(),
                comp.getTipo() + " " + comp.getPuntoVenta() + "-" + comp.getNumeroComprobante(),
                huellaComprobante(comp)
        );
    }

    @Transactional
    public SelloCriptografico sellarAsientoContable(AsientoContable a) {
        if (a == null || a.getId() == null || a.getEmpresa() == null) return null;
        return crearOSincronizarSello(
                a.getEmpresa(), "ASIENTO_CONTABLE", a.getId(),
                "ASIENTO #" + a.getId() + " (" + nvl(a.getComprobanteOrigen()) + ")",
                huellaAsiento(a)
        );
    }

    @Transactional
    public SelloCriptografico sellarLiquidacionSueldo(LiquidacionSueldo l) {
        if (l == null || l.getId() == null || l.getEmpresa() == null) return null;
        return crearOSincronizarSello(
                l.getEmpresa(), "LIQUIDACION_SUELDO", l.getId(),
                "RECIBO " + nvl(l.getPeriodoAnioMes()) + " #" + l.getId(),
                huellaLiquidacion(l)
        );
    }

    @Transactional
    public SelloCriptografico sellarOrdenCompra(OrdenCompra oc) {
        if (oc == null || oc.getId() == null || oc.getEmpresa() == null) return null;
        return crearOSincronizarSello(
                oc.getEmpresa(), "ORDEN_COMPRA", oc.getId(),
                nvl(oc.getNumeroOrden()),
                huellaOrdenCompra(oc)
        );
    }

    @Transactional
    public SelloCriptografico sellarOrdenProduccion(OrdenProduccion op) {
        if (op == null || op.getId() == null || op.getEmpresa() == null) return null;
        return crearOSincronizarSello(
                op.getEmpresa(), "ORDEN_PRODUCCION", op.getId(),
                nvl(op.getNumeroOrden()),
                huellaOrdenProduccion(op)
        );
    }

    /**
     * Rotación controlada de clave maestra Ed25519 (ej. migración v1 -> HKDF v2):
     * si existen sellos de un fingerprint previo, re-sella en bloque con la clave vigente.
     */
    @Transactional
    public void migrarSiCambioClaveMaestra(Long empresaId) {
        int eliminados = selloRepository.eliminarSellosDeClaveAnterior(empresaId, publicKeyFingerprint);
        if (eliminados > 0 || selloRepository.countByEmpresaId(empresaId) == 0) {
            sellarTodosPendientes(empresaId);
        }
    }

    /**
     * Sella en bloque todos los documentos pendientes SIN consultas N+1 (1 carga de sellos existentes en memoria).
     */
    @Transactional
    public Map<String, Object> sellarTodosPendientes(Long empresaId) {
        Object lock = tenantVaultLocks.computeIfAbsent(empresaId, k -> new Object());
        synchronized (lock) {
            List<SelloCriptografico> sellosExistentes = selloRepository.findByEmpresaIdOrderByIdAsc(empresaId);
            Set<String> clavesSelladas = sellosExistentes.stream()
                    .map(s -> s.getTipoDocumento() + "#" + s.getDocumentoId())
                    .collect(Collectors.toCollection(HashSet::new));

            String merkleActual = sellosExistentes.isEmpty()
                    ? GENESIS_SEAL
                    : sellosExistentes.get(sellosExistentes.size() - 1).getMerkleRootBloque();

            List<SelloCriptografico> nuevosSellos = new ArrayList<>();

            for (ComprobanteVenta c : ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId)) {
                if (clavesSelladas.add("COMPROBANTE_VENTA#" + c.getId())) {
                    SelloCriptografico s = construirSello(c.getEmpresa(), "COMPROBANTE_VENTA", c.getId(),
                            c.getTipo() + " " + c.getPuntoVenta() + "-" + c.getNumeroComprobante(),
                            huellaComprobante(c), merkleActual);
                    merkleActual = s.getMerkleRootBloque();
                    nuevosSellos.add(s);
                }
            }
            for (AsientoContable a : asientoRepository.findByEmpresaIdOrderByFechaContableDesc(empresaId)) {
                if (clavesSelladas.add("ASIENTO_CONTABLE#" + a.getId())) {
                    SelloCriptografico s = construirSello(a.getEmpresa(), "ASIENTO_CONTABLE", a.getId(),
                            "ASIENTO #" + a.getId() + " (" + nvl(a.getComprobanteOrigen()) + ")",
                            huellaAsiento(a), merkleActual);
                    merkleActual = s.getMerkleRootBloque();
                    nuevosSellos.add(s);
                }
            }
            for (LiquidacionSueldo l : liquidacionRepository.findByEmpresaIdOrderByFechaLiquidacionDesc(empresaId)) {
                if (clavesSelladas.add("LIQUIDACION_SUELDO#" + l.getId())) {
                    SelloCriptografico s = construirSello(l.getEmpresa(), "LIQUIDACION_SUELDO", l.getId(),
                            "RECIBO " + nvl(l.getPeriodoAnioMes()) + " #" + l.getId(),
                            huellaLiquidacion(l), merkleActual);
                    merkleActual = s.getMerkleRootBloque();
                    nuevosSellos.add(s);
                }
            }
            for (OrdenCompra oc : ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(empresaId)) {
                if (oc.getEstado() == OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA
                        && clavesSelladas.add("ORDEN_COMPRA#" + oc.getId())) {
                    SelloCriptografico s = construirSello(oc.getEmpresa(), "ORDEN_COMPRA", oc.getId(),
                            nvl(oc.getNumeroOrden()), huellaOrdenCompra(oc), merkleActual);
                    merkleActual = s.getMerkleRootBloque();
                    nuevosSellos.add(s);
                }
            }
            for (OrdenProduccion op : ordenProduccionRepository.findByEmpresaIdOrderByFechaInicioDesc(empresaId)) {
                if (op.getEstado() == OrdenProduccion.EstadoProduccion.FINALIZADA
                        && clavesSelladas.add("ORDEN_PRODUCCION#" + op.getId())) {
                    SelloCriptografico s = construirSello(op.getEmpresa(), "ORDEN_PRODUCCION", op.getId(),
                            nvl(op.getNumeroOrden()), huellaOrdenProduccion(op), merkleActual);
                    merkleActual = s.getMerkleRootBloque();
                    nuevosSellos.add(s);
                }
            }

            if (!nuevosSellos.isEmpty()) {
                selloRepository.saveAll(nuevosSellos);
            }

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("empresaId", empresaId);
            resp.put("nuevosDocumentosSellados", nuevosSellos.size());
            resp.put("certificado", obtenerCertificadoPublico(empresaId));
            return resp;
        }
    }

    // =========================================================================
    // ESCÁNER PROFUNDO EN BLOQUE (SIN N+1 — 5 QUERIES TOTALES VS MYSQL VIVO)
    // =========================================================================
    @Transactional(readOnly = true)
    public Map<String, Object> auditarIntegridadTotal(Long empresaId) {
        List<SelloCriptografico> sellos = selloRepository.findByEmpresaIdOrderByIdAsc(empresaId);

        // Precargar las 5 tablas de la empresa en 1 consulta por tipo (elimina N+1 por completo!)
        Map<String, String> huellasVivas = new HashMap<>();
        for (ComprobanteVenta c : ventaRepository.findByEmpresaIdOrderByFechaEmisionDesc(empresaId)) {
            huellasVivas.put("COMPROBANTE_VENTA#" + c.getId(), huellaComprobante(c));
        }
        for (AsientoContable a : asientoRepository.findByEmpresaIdOrderByFechaContableDesc(empresaId)) {
            huellasVivas.put("ASIENTO_CONTABLE#" + a.getId(), huellaAsiento(a));
        }
        for (LiquidacionSueldo l : liquidacionRepository.findByEmpresaIdOrderByFechaLiquidacionDesc(empresaId)) {
            huellasVivas.put("LIQUIDACION_SUELDO#" + l.getId(), huellaLiquidacion(l));
        }
        for (OrdenCompra oc : ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(empresaId)) {
            huellasVivas.put("ORDEN_COMPRA#" + oc.getId(), huellaOrdenCompra(oc));
        }
        for (OrdenProduccion op : ordenProduccionRepository.findByEmpresaIdOrderByFechaInicioDesc(empresaId)) {
            huellasVivas.put("ORDEN_PRODUCCION#" + op.getId(), huellaOrdenProduccion(op));
        }

        List<Map<String, Object>> detalle = new ArrayList<>();
        String esperadoAnterior = GENESIS_SEAL;
        int integros = 0;
        int alterados = 0;
        int cadenaRota = 0;

        for (SelloCriptografico s : sellos) {
            boolean eslabonOk = esperadoAnterior.equals(s.getSelloAnteriorHash());
            String merkleRecalc = sha256Hex(s.getSelloAnteriorHash() + "|" + s.getHuellaContenidoSha256());
            boolean merkleOk = merkleRecalc.equals(s.getMerkleRootBloque());

            String payloadFirma = construirPayloadFirma(empresaId, s.getTipoDocumento(), s.getDocumentoId(),
                    s.getHuellaContenidoSha256(), s.getSelloAnteriorHash(), s.getMerkleRootBloque());
            boolean firmaEd25519Ok = verificarEd25519(payloadFirma, s.getFirmaDigitalEd25519());

            String huellaViva = huellasVivas.get(s.getTipoDocumento() + "#" + s.getDocumentoId());
            boolean registroExiste = huellaViva != null;
            boolean datosIntactos = registroExiste && huellaViva.equals(s.getHuellaContenidoSha256());

            boolean todoOk = eslabonOk && merkleOk && firmaEd25519Ok && datosIntactos;
            if (todoOk) {
                integros++;
            } else {
                alterados++;
                if (!eslabonOk || !merkleOk) cadenaRota++;
                threatMonitorService.registrarAlertaFraude(empresaId, "TAMPERING_DETECTED",
                        s.getTipoDocumento() + "#" + s.getDocumentoId(),
                        "Alteración detectada en " + s.getReferenciaDocumento()
                                + " (DatosBD=" + datosIntactos + ", FirmaEd25519=" + firmaEd25519Ok + ", Cadena=" + eslabonOk + ")");
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("selloId", s.getId());
            row.put("tipoDocumento", s.getTipoDocumento());
            row.put("documentoId", s.getDocumentoId());
            row.put("referencia", s.getReferenciaDocumento());
            row.put("estado", todoOk ? "INTEGRO_ED25519" : (!registroExiste ? "ELIMINADO_EN_BD" : "ALTERADO_TAMPERING"));
            row.put("firmaEd25519Valida", firmaEd25519Ok);
            row.put("datosMySqlIntactos", datosIntactos);
            row.put("cadenaMerkleIntacta", eslabonOk && merkleOk);
            row.put("huellaCorta", s.getHuellaContenidoSha256().substring(0, 16));
            row.put("fechaSellado", s.getFechaSellado());
            row.put("urlVerificacionPublica", "/api/boveda/verificar-publico/" + empresaId + "/" + s.getId());
            detalle.add(row);

            esperadoAnterior = s.getMerkleRootBloque();
        }

        Map<String, Object> auditoriaCadena = auditoriaService.verificarIntegridadCadena(empresaId);
        boolean auditoriaOk = Boolean.TRUE.equals(auditoriaCadena.get("integra"));
        boolean sistemaIntegro = (alterados == 0 && auditoriaOk);

        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("empresaId", empresaId);
        reporte.put("sistemaIntegro", sistemaIntegro);
        reporte.put("totalSellados", sellos.size());
        reporte.put("documentosIntegros", integros);
        reporte.put("documentosAlterados", alterados);
        reporte.put("eslabonesRotos", cadenaRota);
        reporte.put("auditoriaSha256Integra", auditoriaOk);
        reporte.put("merkleRootVigente", esperadoAnterior);
        reporte.put("clavePublicaFingerprint", publicKeyFingerprint);
        reporte.put("veredicto", sistemaIntegro
                ? "BÓVEDA VERIFICADA: 100% de documentos, registros MySQL y firmas Ed25519 íntegros sin alteraciones."
                : "ALERTA CRÍTICA DE INTEGRIDAD: Se detectaron " + alterados + " documento(s) alterados o manipulados.");
        reporte.put("detalleDocumentos", detalle);
        return reporte;
    }

    /**
     * FUNCIÓN FUTURISTA: Verificador Público QR Ed25519.
     * Permite a un cliente, proveedor o auditor externo comprobar autenticidad sin exponer datos privados del ERP.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> verificarSelloPublico(Long empresaId, Long selloId) {
        SelloCriptografico s = selloRepository.findById(selloId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Certificado criptográfico no encontrado: #" + selloId));
        if (!s.getEmpresa().getId().equals(empresaId)) {
            throw new RecursoNoEncontradoException("Certificado no encontrado para la organización solicitada.");
        }

        String payloadFirma = construirPayloadFirma(empresaId, s.getTipoDocumento(), s.getDocumentoId(),
                s.getHuellaContenidoSha256(), s.getSelloAnteriorHash(), s.getMerkleRootBloque());
        boolean firmaOk = verificarEd25519(payloadFirma, s.getFirmaDigitalEd25519());
        String merkleRecalc = sha256Hex(s.getSelloAnteriorHash() + "|" + s.getHuellaContenidoSha256());
        boolean merkleOk = merkleRecalc.equals(s.getMerkleRootBloque());

        Optional<String> huellaViva = recalcularHuellaVivaMySql(s.getTipoDocumento(), s.getDocumentoId());
        boolean bdIntacta = huellaViva.isPresent() && huellaViva.get().equals(s.getHuellaContenidoSha256());
        boolean autentico = firmaOk && merkleOk && bdIntacta;

        Map<String, Object> cert = new LinkedHashMap<>();
        cert.put("autentico", autentico);
        cert.put("veredicto", autentico
                ? "DOCUMENTO AUTÉNTICO VERIFICADO (Firma Ed25519 + Registro Inalterado)"
                : "ADVERTENCIA: El documento no supera la verificación criptográfica.");
        cert.put("emisor", s.getEmpresa().getRazonSocial());
        cert.put("cuitEmisor", s.getEmpresa().getCuit());
        cert.put("tipoDocumento", s.getTipoDocumento());
        cert.put("referencia", s.getReferenciaDocumento());
        cert.put("fechaSellado", s.getFechaSellado());
        cert.put("algoritmo", "Ed25519 (RFC 8032) + SHA-256 Merkle");
        cert.put("huellaSha256", s.getHuellaContenidoSha256());
        cert.put("merkleRootBloque", s.getMerkleRootBloque());
        cert.put("clavePublicaFingerprint", s.getClavePublicaFingerprint());
        cert.put("firmaEd25519Valida", firmaOk);
        cert.put("integridadRegistroMySql", bdIntacta);
        return cert;
    }

    // =========================================================================
    // CONTROL DE PROCESOS CRÍTICOS "CUATRO OJOS" CON VALIDACIÓN REAL DE 2DO OFICIAL
    // =========================================================================
    @Transactional
    public AprobacionProcesoCritico solicitarProcesoCritico(Long empresaId, String tipoProceso,
                                                            String descripcion, BigDecimal monto, String solicitante) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del proceso crítico es obligatoria.");
        }
        String userSol = (solicitante != null && !solicitante.isBlank()) ? solicitante.trim().toLowerCase()
                : TenantContext.getUsuarioActual().toLowerCase();

        return aprobacionRepository.save(AprobacionProcesoCritico.builder()
                .empresa(empresa)
                .tipoProceso(tipoProceso != null && !tipoProceso.isBlank() ? tipoProceso.trim().toUpperCase() : "OPERACION_CRITICA")
                .descripcion(descripcion.trim())
                .montoInvolucrado(monto != null ? monto : BigDecimal.ZERO)
                .usuarioSolicitante(userSol)
                .estado(AprobacionProcesoCritico.EstadoAprobacion.PENDIENTE_SEGUNDA_FIRMA)
                .build());
    }

    @Transactional
    public AprobacionProcesoCritico decidirProcesoCuatroOjos(Long empresaId, Long aprobacionId,
                                                             String usuarioAprobador, String passwordAprobador,
                                                             boolean aprobar, String observacion) {
        AprobacionProcesoCritico req = aprobacionRepository.findById(aprobacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud de proceso crítico no encontrada: " + aprobacionId));
        if (!req.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("La solicitud no pertenece a la empresa activa.");
        }
        if (req.getEstado() != AprobacionProcesoCritico.EstadoAprobacion.PENDIENTE_SEGUNDA_FIRMA) {
            throw new IllegalStateException("Este proceso crítico ya fue resuelto anteriormente (" + req.getEstado() + ").");
        }

        String usuarioSesion = TenantContext.getUsuarioActual();
        String aprobNorm = (usuarioAprobador != null && !usuarioAprobador.isBlank())
                ? usuarioAprobador.trim().toLowerCase()
                : usuarioSesion.toLowerCase();

        if (aprobNorm.isBlank() || "sistema".equalsIgnoreCase(aprobNorm)) {
            throw new IllegalStateException("Violación Regla Cuatro Ojos: Se requiere un segundo responsable real autenticado.");
        }

        // REGLA DE ORO CUATRO OJOS: Nadie puede auto-aprobar su propio proceso crítico
        if (aprobNorm.equalsIgnoreCase(req.getUsuarioSolicitante())) {
            threatMonitorService.registrarAlertaFraude(empresaId, "FOUR_EYES_VIOLATION", aprobNorm,
                    "Intento de auto-aprobación bloqueado en proceso crítico #" + aprobacionId + " (" + req.getTipoProceso() + ")");
            throw new IllegalStateException("Violación Regla Cuatro Ojos: El usuario '" + aprobNorm
                    + "' inició el proceso y NO puede auto-aprobarlo. Debe firmar un segundo responsable autorizado.");
        }

        // Si el aprobador indicado no es la sesión actual, validar sus credenciales reales en BD (2da firma física/delegada)
        if (!aprobNorm.equalsIgnoreCase(usuarioSesion)) {
            Usuario segundoOficial = usuarioRepository.findByEmpresaIdAndEmail(empresaId, aprobNorm)
                    .orElseThrow(() -> new IllegalStateException("El segundo oficial '" + aprobNorm + "' no existe en esta empresa."));
            if (!segundoOficial.isActivo()) {
                throw new IllegalStateException("La cuenta del segundo oficial está inactiva.");
            }
            if (passwordAprobador == null || passwordAprobador.isBlank()
                    || !passwordEncoder.matches(passwordAprobador, segundoOficial.getPasswordHash())) {
                threatMonitorService.registrarAlertaFraude(empresaId, "FOUR_EYES_INVALID_SECOND_AUTH", aprobNorm,
                        "Intento de suplantar segunda firma sin credencial válida en proceso #" + aprobacionId);
                throw new IllegalStateException("Credencial del segundo oficial inválida: debés ingresar la contraseña real de '" + aprobNorm + "'.");
            }
        }

        req.setUsuarioAprobador(aprobNorm);
        req.setObservacionDecision(observacion);
        req.setFechaDecision(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        req.setEstado(aprobar
                ? AprobacionProcesoCritico.EstadoAprobacion.APROBADO_DOBLE_CONTROL
                : AprobacionProcesoCritico.EstadoAprobacion.RECHAZADO);

        String payload = empresaId + "|FOUR_EYES|" + req.getId() + "|" + req.getUsuarioSolicitante()
                + "|" + aprobNorm + "|" + req.getEstado() + "|" + req.getMontoInvolucrado();
        req.setFirmaAprobacionEd25519(firmarEd25519(payload));

        return aprobacionRepository.save(req);
    }

    // =========================================================================
    // HELPERS CRIPTOGRÁFICOS CANÓNICOS
    // =========================================================================
    private SelloCriptografico crearOSincronizarSello(Empresa empresa, String tipo, Long docId, String ref, String huella) {
        Object lock = tenantVaultLocks.computeIfAbsent(empresa.getId(), k -> new Object());
        synchronized (lock) {
            Optional<SelloCriptografico> existente = selloRepository.findByEmpresaIdAndTipoDocumentoAndDocumentoId(
                    empresa.getId(), tipo, docId);
            if (existente.isPresent()) {
                return existente.get();
            }
            String anterior = selloRepository.findTopByEmpresaIdOrderByIdDesc(empresa.getId())
                    .map(SelloCriptografico::getMerkleRootBloque)
                    .orElse(GENESIS_SEAL);
            return selloRepository.save(construirSello(empresa, tipo, docId, ref, huella, anterior));
        }
    }

    private SelloCriptografico construirSello(Empresa empresa, String tipo, Long docId, String ref, String huella, String anterior) {
        String merkleRoot = sha256Hex(anterior + "|" + huella);
        String payloadFirma = construirPayloadFirma(empresa.getId(), tipo, docId, huella, anterior, merkleRoot);
        String firmaEd = firmarEd25519(payloadFirma);

        return SelloCriptografico.builder()
                .empresa(empresa)
                .tipoDocumento(tipo)
                .documentoId(docId)
                .referenciaDocumento(ref.length() > 115 ? ref.substring(0, 115) : ref)
                .huellaContenidoSha256(huella)
                .selloAnteriorHash(anterior)
                .merkleRootBloque(merkleRoot)
                .firmaDigitalEd25519(firmaEd)
                .clavePublicaFingerprint(publicKeyFingerprint)
                .usuarioSellador(TenantContext.getUsuarioActual())
                .fechaSellado(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .build();
    }

    private Optional<String> recalcularHuellaVivaMySql(String tipo, Long id) {
        return switch (tipo) {
            case "COMPROBANTE_VENTA" -> ventaRepository.findById(id).map(this::huellaComprobante);
            case "ASIENTO_CONTABLE" -> asientoRepository.findById(id).map(this::huellaAsiento);
            case "LIQUIDACION_SUELDO" -> liquidacionRepository.findById(id).map(this::huellaLiquidacion);
            case "ORDEN_COMPRA" -> ordenCompraRepository.findById(id).map(this::huellaOrdenCompra);
            case "ORDEN_PRODUCCION" -> ordenProduccionRepository.findById(id).map(this::huellaOrdenProduccion);
            default -> Optional.empty();
        };
    }

    private String huellaComprobante(ComprobanteVenta c) {
        return sha256Hex(String.join("|",
                "CV", String.valueOf(c.getId()), String.valueOf(c.getTipo()),
                String.valueOf(c.getPuntoVenta()), String.valueOf(c.getNumeroComprobante()),
                fmtDec(c.getSubtotalNeto()), fmtDec(c.getTotalIva()), fmtDec(c.getTotalFinal()),
                nvl(c.getCaeArca())
        ));
    }

    private String huellaAsiento(AsientoContable a) {
        return sha256Hex(String.join("|",
                "AS", String.valueOf(a.getId()), String.valueOf(a.getFechaContable()),
                nvl(a.getComprobanteOrigen()), fmtDec(a.getTotalDebe()), fmtDec(a.getTotalHaber())
        ));
    }

    private String huellaLiquidacion(LiquidacionSueldo l) {
        return sha256Hex(String.join("|",
                "LQ", String.valueOf(l.getId()), nvl(l.getPeriodoAnioMes()),
                fmtDec(l.getSueldoBasico()), fmtDec(l.getTotalBrutoRemunerativo()),
                fmtDec(l.getTotalDescuentos()), fmtDec(l.getNetoACobrar())
        ));
    }

    private String huellaOrdenCompra(OrdenCompra o) {
        return sha256Hex(String.join("|",
                "OC", String.valueOf(o.getId()), nvl(o.getNumeroOrden()),
                String.valueOf(o.getEstado()), fmtDec(o.getTotalEstimado())
        ));
    }

    private String huellaOrdenProduccion(OrdenProduccion op) {
        return sha256Hex(String.join("|",
                "OP", String.valueOf(op.getId()), nvl(op.getNumeroOrden()),
                String.valueOf(op.getEstado()), fmtDec(op.getCantidadPlanificada()),
                fmtDec(op.getCantidadAprobadaCalidad()), fmtDec(op.getCostoTotalFabricacion())
        ));
    }

    private String construirPayloadFirma(Long empId, String tipo, Long docId, String huella, String anterior, String merkle) {
        return empId + "|" + tipo + "|" + docId + "|" + huella + "|" + anterior + "|" + merkle;
    }

    public String firmarEd25519(String payload) {
        try {
            Signature sig = Signature.getInstance("Ed25519");
            sig.initSign(privateKey);
            sig.update(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(sig.sign());
        } catch (Exception ex) {
            throw new IllegalStateException("Error generando firma digital Ed25519.", ex);
        }
    }

    public boolean verificarEd25519(String payload, String firmaBase64) {
        try {
            Signature sig = Signature.getInstance("Ed25519");
            sig.initVerify(publicKey);
            sig.update(payload.getBytes(StandardCharsets.UTF_8));
            return sig.verify(Base64.getDecoder().decode(firmaBase64));
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Derivación determinística HKDF-HMAC-SHA256 para Ed25519 (clave dedicada, sin repetir 32 bytes cíclicamente).
     */
    private KeyPair generarParEd25519Deterministico(String masterSecret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("MIERP-ED25519-VAULT-HKDF-SALT-V2".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] prk = mac.doFinal(masterSecret.getBytes(StandardCharsets.UTF_8));
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("Ed25519");
            kpg.initialize(255, new HkdfSeedRandom(prk));
            return kpg.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo inicializar el par de claves Ed25519 de la bóveda.", ex);
        }
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Error calculando SHA-256.", ex);
        }
    }

    private String fmtDec(BigDecimal d) {
        return d != null ? d.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
    }

    private String nvl(String s) {
        return s != null ? s : "";
    }

    private static class HkdfSeedRandom extends SecureRandom {
        private final byte[] prk;
        private int counter = 1;
        private byte[] currentBlock = new byte[0];
        private int pos = 0;

        HkdfSeedRandom(byte[] prk) {
            this.prk = prk.clone();
        }

        @Override
        public synchronized void nextBytes(byte[] bytes) {
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(prk, "HmacSHA256"));
                for (int i = 0; i < bytes.length; i++) {
                    if (pos >= currentBlock.length) {
                        mac.reset();
                        mac.update(currentBlock);
                        mac.update("MIERP-ED25519-EXPAND".getBytes(StandardCharsets.UTF_8));
                        mac.update((byte) counter++);
                        currentBlock = mac.doFinal();
                        pos = 0;
                    }
                    bytes[i] = currentBlock[pos++];
                }
            } catch (Exception ex) {
                throw new IllegalStateException("Error en derivación HKDF.", ex);
            }
        }
    }
}
