package com.godoytomas.mierp.modules.automation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Patrón Transactional Outbox: persiste eventos de dominio dentro de la misma transacción de negocio
 * garantizando entrega confiable (at-least-once) hacia Webhooks, E-Commerce y microservicios externos.
 */
@Entity
@Table(name = "eventos_outbox", indexes = {
        @Index(name = "idx_outbox_empresa_estado", columnList = "empresa_id, estado")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventoOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 60)
    private String tipoEvento;

    @Column(nullable = false, length = 120)
    private String agregadoId;

    @Column(nullable = false, length = 2000)
    private String payloadJson;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOutbox estado = EstadoOutbox.PENDIENTE;

    @Builder.Default
    private Integer reintentos = 0;

    @Column(length = 300)
    private String ultimoResultado;

    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaProcesamiento;

    public enum EstadoOutbox {
        PENDIENTE, ENTREGADO, ERROR
    }
}
