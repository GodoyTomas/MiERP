package com.godoytomas.mierp.modules.ai;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ConsultaAsistenteDTO {

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    public static class PreguntaRequest {
        private String pregunta;
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class RespuestaIA {
        private String preguntaOriginal;
        private String analisisEjecutivo;
        private List<String> accionesRecomendadas;
        private List<String> herramientasEjecutadas;
        private String accionEjecutableSugerida;
        private String modoMotor; // GEMINI_LLM o MOTOR_AGENTICO_LOCAL
        private LocalDateTime fechaHora;
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    public static class SimulacionCashFlowRequest {
        private BigDecimal variacionDolarPct;
        private BigDecimal tasaMorosidadPct;
        private Integer horizonteDias; // 30, 60 o 90
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    public static class OcrFacturaRequest {
        private String textoFactura;
        private String nombreArchivo;
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class OcrFacturaResultado {
        private String razonSocialEmisor;
        private String cuitEmisor;
        private String tipoComprobante;
        private String numeroComprobante;
        private String fechaEmision;
        private String caeArca;
        private BigDecimal subtotalNeto;
        private BigDecimal importeIva;
        private BigDecimal totalFinal;
        private boolean caeValidoFormato;
        private boolean cuadreMatematicoOk;
        private int confianzaPorcentaje;
        private List<String> observaciones;
    }
}
