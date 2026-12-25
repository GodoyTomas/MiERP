package com.godoytomas.mierp.modules.automation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reglas_workflow")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ReglaWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoDisparador disparador;

    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montoUmbral = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TipoAccion accion;

    @Column(length = 150)
    private String destinoNotificacion; // Email, canal o URL

    @Builder.Default
    private boolean activa = true;

    @Builder.Default
    private Integer vecesEjecutada = 0;

    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public enum TipoDisparador {
        VENTA_CONFIRMADA,
        VENTA_ALTO_MONTO,
        STOCK_BAJO,
        MERCADERIA_RECIBIDA
    }

    public enum TipoAccion {
        NOTIFICAR_GERENCIA,
        CREAR_OC_BORRADOR,
        DISPARAR_WEBHOOK,
        SOLICITAR_APROBACION
    }
}
