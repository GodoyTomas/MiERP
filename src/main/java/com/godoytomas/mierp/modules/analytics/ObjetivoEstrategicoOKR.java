package com.godoytomas.mierp.modules.analytics;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Objetivos Estratégicos OKR (Objectives & Key Results) medibles por área y trimestre.
 */
@Entity
@Table(name = "objetivos_estrategicos_okr")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ObjetivoEstrategicoOKR {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AreaEstrategica area;

    @Column(nullable = false, length = 20)
    private String trimestre; // Ej: "2026-Q4"

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorMeta;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorActual = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, length = 20)
    private String unidad = "ARS"; // ARS, %, UN, DIAS

    @Column(length = 100)
    private String responsable;

    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public enum AreaEstrategica {
        VENTAS, FINANZAS, OPERACIONES, RRHH, PRODUCCION, CLIENTES
    }
}
