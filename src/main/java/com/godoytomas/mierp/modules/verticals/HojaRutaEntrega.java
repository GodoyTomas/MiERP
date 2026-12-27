package com.godoytomas.mierp.modules.verticals;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hojas_ruta_entregas")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class HojaRutaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 40)
    private String codigoRuta;

    @Column(nullable = false, length = 120)
    private String destinatario;

    @Column(nullable = false, length = 180)
    private String direccionZona;

    @Column(length = 80)
    private String vehiculoChofer;

    @Column(precision = 10, scale = 2)
    private BigDecimal kilometrosEstimados;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoEntrega estado;

    @Column(length = 120)
    private String receptorDniNombre;

    @Column(length = 200)
    private String firmaPodEd25519;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaEntrega;

    public enum EstadoEntrega { EN_PREPARACION, EN_CAMINO, ENTREGADA_POD_ED25519 }
}
