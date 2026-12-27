package com.godoytomas.mierp.core.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Control de Procesos "Cuatro Ojos" (Dual-Approval / Segregación de Funciones):
 * Impide que un mismo usuario inicie y autorice procesos críticos o de alto impacto financiero.
 */
@Entity
@Table(name = "aprobaciones_procesos_criticos")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AprobacionProcesoCritico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 50)
    private String tipoProceso; // TRANSFERENCIA_ALTO_MONTO, MODIFICACION_LIMITE_CREDITO, CIERRE_CONTABLE, ANULACION_LOTE

    @Column(nullable = false, length = 220)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montoInvolucrado = BigDecimal.ZERO;

    @Column(nullable = false, length = 100)
    private String usuarioSolicitante;

    @Column(length = 100)
    private String usuarioAprobador;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoAprobacion estado = EstadoAprobacion.PENDIENTE_SEGUNDA_FIRMA;

    @Column(length = 200)
    private String firmaAprobacionEd25519;

    @Column(length = 250)
    private String observacionDecision;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    private LocalDateTime fechaDecision;

    public enum EstadoAprobacion {
        PENDIENTE_SEGUNDA_FIRMA,
        APROBADO_DOBLE_CONTROL,
        RECHAZADO
    }
}
