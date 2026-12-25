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
 * Módulo 28 y 65: Motor de Conciliación Bancaria Inteligente.
 * Cruza renglones del extracto bancario (o Mercado Pago / Open Banking) contra movimientos de tesorería pendientes.
 */
@Service
public class ConciliacionBancariaService {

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
            if (linea.getMonto() == null) continue;
            BigDecimal montoAbs = linea.getMonto().abs();

            MovimientoTesoreria match = null;
            for (MovimientoTesoreria mov : pendientes) {
                boolean mismoMonto = mov.getMonto() != null && mov.getMonto().abs().compareTo(montoAbs) == 0;
                boolean mismaRef = linea.getReferencia() != null && !linea.getReferencia().isBlank()
                        && mov.getReferenciaExterna() != null
                        && mov.getReferenciaExterna().equalsIgnoreCase(linea.getReferencia().trim());

                if (mismaRef || mismoMonto) {
                    match = mov;
                    break;
                }
            }

            if (match != null) {
                match.setConciliadoBanco(true);
                tesoreriaRepository.save(match);
                pendientes.remove(match);

                Map<String, Object> item = new LinkedHashMap<>();
                item.put("movimientoErpId", match.getId());
                item.put("conceptoErp", match.getConcepto());
                item.put("referenciaBanco", linea.getReferencia());
                item.put("monto", match.getMonto());
                item.put("estado", "CONCILIADO_AUTOMATICO");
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

    @Data
    public static class LineaExtractoDTO {
        private String fecha;
        private String referencia;
        private String descripcion;
        private BigDecimal monto;
    }
}
