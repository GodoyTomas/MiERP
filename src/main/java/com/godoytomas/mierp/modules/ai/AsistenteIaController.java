package com.godoytomas.mierp.modules.ai;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import lombok.Data;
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
            @RequestBody ConsultaAsistenteDTO.PreguntaRequest request) {
        return ResponseEntity.ok(iaService.procesarConsulta(TenantContext.getEmpresaId(), request.getPregunta()));
    }

    @PostMapping("/ejecutar-reposicion")
    @RequiereModulo(CodigoModulo.M13_COMPRAS)
    @Auditable(modulo = "M52_ASISTENTE_IA", accion = "REPOSICION_AUTOMATICA_IA")
    public ResponseEntity<OrdenCompra> ejecutarReposicionAutomatica() {
        return ResponseEntity.ok(iaService.ejecutarReposicionAutomatica(TenantContext.getEmpresaId()));
    }

    @GetMapping("/anomalias")
    @RequiereModulo(CodigoModulo.M54_ALERTAS_INTELIGENTES)
    public ResponseEntity<List<Map<String, Object>>> obtenerAnomalias() {
        return ResponseEntity.ok(iaService.detectarAnomalias(TenantContext.getEmpresaId()));
    }

    @PostMapping("/simular-cashflow")
    @RequiereModulo(CodigoModulo.M50_PRONOSTICOS)
    public ResponseEntity<Map<String, Object>> simularCashFlow(
            @RequestBody ConsultaAsistenteDTO.SimulacionCashFlowRequest req) {
        BigDecimal varDolar = req.getVariacionDolarPct() != null ? req.getVariacionDolarPct() : BigDecimal.ZERO;
        BigDecimal morosidad = req.getTasaMorosidadPct() != null ? req.getTasaMorosidadPct() : new BigDecimal("5");
        int dias = req.getHorizonteDias() != null ? req.getHorizonteDias() : 30;
        return ResponseEntity.ok(iaService.simularCashFlow(TenantContext.getEmpresaId(), varDolar, morosidad, dias));
    }

    @PostMapping("/ocr-factura")
    @RequiereModulo(CodigoModulo.M56_RECONOCIMIENTO_DOCUMENTAL_OCR)
    public ResponseEntity<ConsultaAsistenteDTO.OcrFacturaResultado> procesarFacturaOcr(
            @RequestBody ConsultaAsistenteDTO.OcrFacturaRequest req) {
        return ResponseEntity.ok(ocrFacturaService.extraerDatosFactura(req.getTextoFactura()));
    }

    /**
     * FUNCIÓN FUTURISTA: OCR Multimodal Real con Gemini Vision (Foto/Imagen PNG/JPEG/WebP de Facturas y Remitos).
     */
    @PostMapping("/ocr-imagen")
    @RequiereModulo(CodigoModulo.M56_RECONOCIMIENTO_DOCUMENTAL_OCR)
    public ResponseEntity<ConsultaAsistenteDTO.OcrFacturaResultado> procesarImagenFacturaOcr(
            @RequestBody OcrImagenRequest req) {
        return ResponseEntity.ok(iaService.procesarFacturaImagenGeminiVision(req.getImagenBase64(), req.getMimeType()));
    }

    @Data
    public static class OcrImagenRequest {
        private String imagenBase64;
        private String mimeType;
    }
}
