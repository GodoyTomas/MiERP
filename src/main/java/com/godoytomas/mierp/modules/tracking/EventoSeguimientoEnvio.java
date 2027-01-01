package com.godoytomas.mierp.modules.tracking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Hito GPS / Escaneo postal cronológico de un envío en tránsito.
 */
@Entity
@Table(name = "eventos_seguimiento_envio", indexes = {
        @Index(name = "idx_ev_seg_id", columnList = "seguimiento_id, fechaHora")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventoSeguimientoEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seguimiento_id", nullable = false)
    private SeguimientoEnvio seguimiento;

    @Column(nullable = false, length = 140)
    private String ubicacion;

    @Column(nullable = false)
    private Double latitud;

    @Column(nullable = false)
    private Double longitud;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 35)
    private SeguimientoEnvio.EstadoEnvio estado;

    @Column(nullable = false, length = 320)
    private String descripcion;

    @Column(length = 80)
    private String usuarioRegistro;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();
}
