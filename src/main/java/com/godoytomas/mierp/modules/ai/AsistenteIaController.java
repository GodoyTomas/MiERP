package com.godoytomas.mierp.modules.ai;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ia")
@RequiereModulo(CodigoModulo.M52_ASISTENTE_IA)
public class AsistenteIaController {

    private final AsistenteInteligenteService iaService;
    private final OcrFacturaService ocrFacturaService;

    public AsistenteIaController(AsistenteInteligenteService iaService,
                                 OcrFacturaService ocrFacturaService) {
        this.iaService = iaService;
        this.ocrFacturaService = ocrFacturaService;
    }

    @PostMapping("/consultar")
    public ResponseEntity<ConsultaAsistenteDTO.RespuestaIA> consultarCopiloto(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody ConsultaAsistenteDTO.PreguntaRequest request) {
        return ResponseEntity.ok(iaService.procesarConsulta(empresaId, request.getPregunta()));
    }

    @PostMapping("/ejecutar-reposicion")
    @RequiereModulo(CodigoModulo.M13_COMPRAS)
    @Auditable(modulo = "M52_ASISTENTE_IA", accion = "REPOSICION_AUTOMATICA_IA")
    public ResponseEntity<OrdenCompra> ejecutarReposicionAutomatica(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(iaService.ejecutarReposicionAutomatica(empresaId));
    }

    @GetMapping("/anomalias")
    @RequiereModulo(CodigoModulo.M54_ALERTAS_INTELIGENTES)
    public ResponseEntity<List<Map<String, Object>>> obtenerAnomalias(@RequestHeader("X-Empresa-Id") Long empresaId) {
        return ResponseEntity.ok(iaService.detectarAnomalias(empresaId));
    }

    @PostMapping("/simular-cashflow")
    @RequiereModulo(CodigoModulo.M50_PRONOSTICOS)
    public ResponseEntity<Map<String, Object>> simularCashFlow(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody ConsultaAsistenteDTO.SimulacionCashFlowRequest req) {
        BigDecimal varDolar = req.getVariacionDolarPct() != null ? req.getVariacionDolarPct() : BigDecimal.ZERO;
        BigDecimal morosidad = req.getTasaMorosidadPct() != null ? req.getTasaMorosidadPct() : new BigDecimal("5");
        int dias = req.getHorizonteDias() != null ? req.getHorizonteDias() : 30;
        return ResponseEntity.ok(iaService.simularCashFlow(empresaId, varDolar, morosidad, dias));
    }

    @PostMapping("/ocr-factura")
    @RequiereModulo(CodigoModulo.M56_RECONOCIMIENTO_DOCUMENTAL_OCR)
    public ResponseEntity<ConsultaAsistenteDTO.OcrFacturaResultado> procesarFacturaOcr(
            @RequestHeader("X-Empresa-Id") Long empresaId,
            @RequestBody ConsultaAsistenteDTO.OcrFacturaRequest req) {
        return ResponseEntity.ok(ocrFacturaService.extraerDatosFactura(req.getTextoFactura()));
    }
}
