package com.godoytomas.mierp.modules.verticals;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "proyectos_servicios")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ProyectoServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 160)
    private String nombreProyecto;

    @Column(nullable = false, length = 120)
    private String clienteNombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ModalidadFacturacion modalidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal presupuestoAcordado;

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal horasImputadas = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costoHoraInterno = new BigDecimal("18000.00");

    @Builder.Default
    @Column(nullable = false)
    private Integer avancePorcentaje = 0;

    @Column(length = 20)
    private String indiceAjuste; // IPC, USD_MEP, FIJO

    @Builder.Default
    @Column(nullable = false)
    private LocalDate fechaInicio = LocalDate.now();

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    public enum ModalidadFacturacion {
        PROYECTO_CERRADO,
        ABONO_RECURRENTE,
        HORAS_CONSUMIDAS,
        CERTIFICACION_OBRA
    }
}
