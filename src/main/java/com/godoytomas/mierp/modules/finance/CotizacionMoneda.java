package com.godoytomas.mierp.modules.finance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cotizaciones_moneda")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CotizacionMoneda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 10)
    private String monedaOrigen; // USD, EUR

    @Builder.Default
    @Column(nullable = false, length = 10)
    private String monedaDestino = "ARS";

    @Column(nullable = false, length = 30)
    private String tipoCambio; // BNA_OFICIAL, MEP, CCL, BLUE

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal valorCompra;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal valorVenta;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaVigencia = LocalDateTime.now();
}
