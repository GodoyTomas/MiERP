package com.godoytomas.mierp.modules.decision;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Diario Corporativo de Decisiones con Sello Ed25519 y Evaluación Post-Mortem:
 * guarda la hipótesis, impacto esperado y snapshot de KPIs al momento de decidir para medir ROI real.
 */
@Entity
@Table(name = "decisiones_estrategicas", indexes = {
        @Index(name = "idx_dec_empresa_fecha", columnList = "empresa_id, fechaDecision")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DecisionEstrategica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 160)
    private String titulo;

    @Column(nullable = false, length = 40)
    private String categoria; // PRECIOS, CREDITO, COMPRAS, FINANZAS, OPERACIONES, EQUIPO

    @Column(nullable = false, length = 600)
    private String hipotesisContexto;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal impactoEsperadoArs;

    @Column(length = 120)
    private String responsable;

    @Column(nullable = false, length = 80)
    private String autorUsuario;

    // Snapshot de KPIs reales en el instante exacto de tomar la decisión (Baseline inmutable)
    @Column(precision = 15, scale = 2)
    private BigDecimal baselineVentas;

    @Column(precision = 15, scale = 2)
    private BigDecimal baselinePorCobrar;

    @Column(precision = 15, scale = 2)
    private BigDecimal baselineDeudaProveedores;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoDecision estado;

    @Column(length = 500)
    private String resultadoPostMortem;

    @Column(precision = 15, scale = 2)
    private BigDecimal impactoRealMedidoArs;

    @Column(length = 220)
    private String firmaEd25519;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaDecision = LocalDateTime.now();

    private LocalDateTime fechaEvaluacion;

    public enum EstadoDecision {
        EN_CURSO,
        EXITO_VALIDADO,
        PARCIAL_AJUSTAR,
        DESVIO_CORREGIR
    }
}
