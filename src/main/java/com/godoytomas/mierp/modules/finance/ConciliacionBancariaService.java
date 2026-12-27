package com.godoytomas.mierp.modules.finance;

import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulo 28 y 65: Motor de Conciliación Bancaria Estricto (Mismo Signo + Monto Exacto).
 * Nunca cruza un débito bancario contra un ingreso ni concilia montos distintos por coincidencia de referencia.
 */
@Service
public class ConciliacionBancariaService {

    private static final BigDecimal TOLERANCIA_CENTAVOS = new BigDecimal("0.01");

    private final MovimientoTesoreriaRepository tesoreriaRepository;

    public ConciliacionBancariaService(MovimientoTesoreriaRepository tesoreriaRepository) {
        this.tesoreriaRepository = tesoreriaRepository;
    }

    @Transactional
    public Map<String, Object> conciliarExtracto(Long empresaId, List<LineaExtractoDTO> lineasBanco) {
        if (lineasBanco == null || lineasBanco.isEmpty()) {
            throw new IllegalArgumentException("Debe enviar al menos un renglón del extracto bancario para conciliar.");
        }

        List<MovimientoTesoreria> pendientes = new ArrayList<>(
                tesoreriaRepository.findByEmpresaIdOrderByFechaMovimientoDesc(empresaId).stream()
                        .filter(m -> !m.isConciliadoBanco())
                        .toList()
        );

        List<Map<String, Object>> conciliados = new ArrayList<>();
        List<LineaExtractoDTO> sinMatchEnErp = new ArrayList<>();

        for (LineaExtractoDTO linea : lineasBanco) {
            if (linea.getMonto() == null || linea.getMonto().compareTo(BigDecimal.ZERO) == 0) continue;
            boolean lineaEsIngreso = linea.getMonto().compareTo(BigDecimal.ZERO) > 0;
            BigDecimal montoAbs = linea.getMonto().abs();

            // 1ra pasada: match estricto por (mismo signo + mismo monto + misma referencia)
            MovimientoTesoreria match = buscarMatch(pendientes, lineaEsIngreso, montoAbs, linea.getReferencia(), true);
            // 2da pasada: match por (mismo signo + mismo monto exacto) si la referencia vino vacía o distinta
            if (match == null) {
                match = buscarMatch(pendientes, lineaEsIngreso, montoAbs, linea.getReferencia(), false);
            }

            if (match != null) {
                match.setConciliadoBanco(true);
                tesoreriaRepository.save(match);
                pendientes.remove(match);

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("movimientoErpId", match.getId());
                item.put("tipoFlujo", match.getTipoFlujo());
                item.put("conceptoErp", match.getConcepto());
                item.put("referenciaBanco", linea.getReferencia());
                item.put("monto", match.getMonto());
                item.put("estado", "CONCILIADO_ESTRICTO");
                conciliados.add(item);
            } else {
                sinMatchEnErp.add(linea);
            }
        }

        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("totalLineasExtracto", lineasBanco.size());
        reporte.put("totalConciliados", conciliados.size());
        reporte.put("pendientesEnBancoSinErp", sinMatchEnErp.size());
        reporte.put("pendientesEnErpSinBanco", pendientes.size());
        reporte.put("detalleConciliados", conciliados);
        reporte.put("noIdentificadosEnErp", sinMatchEnErp);
        return reporte;
    }

    private MovimientoTesoreria buscarMatch(List<MovimientoTesoreria> pendientes, boolean lineaEsIngreso,
                                            BigDecimal montoAbs, String refLinea, boolean exigirReferencia) {
        for (MovimientoTesoreria mov : pendientes) {
            if (mov.getMonto() == null) continue;
            boolean movEsIngreso = mov.getTipoFlujo() == MovimientoTesoreria.TipoFlujo.INGRESO_COBRANZA;
            if (lineaEsIngreso != movEsIngreso) {
                continue; // Jamás conciliar un débito con un ingreso o viceversa
            }
            boolean mismoMonto = mov.getMonto().abs().subtract(montoAbs).abs().compareTo(TOLERANCIA_CENTAVOS) <= 0;
            if (!mismoMonto) {
                continue; // Siempre exigir coincidencia de importe
            }
            if (!exigirReferencia) {
                return mov;
            }
            if (refLinea != null && !refLinea.isBlank()
                    && mov.getReferenciaExterna() != null
                    && mov.getReferenciaExterna().equalsIgnoreCase(refLinea.trim())) {
                return mov;
            }
        }
        return null;
    }

    @Data
    public static class LineaExtractoDTO {
        private String fecha;
        private String referencia;
        private String descripcion;
        private BigDecimal monto;
    }
}
