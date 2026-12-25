package com.godoytomas.mierp.modules.automation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "webhooks_subscripciones")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class WebhookSubscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 100)
    private String nombreIntegracion; // MercadoLibre, Tiendanube, Shopify, ERP Externo

    @Column(nullable = false, length = 300)
    private String urlDestino;

    @Column(nullable = false, length = 60)
    private String eventoSuscripto; // VENTA_CONFIRMADA, STOCK_ACTUALIZADO, COMPRA_RECIBIDA, TODOS

    @JsonIgnore
    @Column(nullable = false, length = 120)
    private String secretoHmac;

    @Builder.Default
    private boolean activo = true;

    @Builder.Default
    private LocalDateTime fechaAlta = LocalDateTime.now();
}
