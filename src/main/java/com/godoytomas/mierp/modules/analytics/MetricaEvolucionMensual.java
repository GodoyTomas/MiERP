package com.godoytomas.mierp.modules.analytics;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Snapshot mensual de evolución empresarial para análisis histórico,
 * regresión lineal (predicción), ajuste por inflación y cálculo de CAGR / Break-Even.
 */
@Entity
@Table(name = "metricas_evolucion_mensual", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"empresa_id", "periodoAnioMes"})
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MetricaEvolucionMensual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    // Formato YYYY-MM (Ej: "2026-12")
    @Column(nullable = false, length = 10)
    private String periodoAnioMes;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal ventasTotales = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal costosDirectos = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal gastosOperativosFijos = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal utilidadNeta = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal margenNetoPct = BigDecimal.ZERO;

    @Builder.Default
    private Integer clientesActivos = 0;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal ticketPromedio = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal inflacionMensualPct = new BigDecimal("2.80");

    @Builder.Default
    private LocalDateTime fechaRegistro = LocalDateTime.now();
}
