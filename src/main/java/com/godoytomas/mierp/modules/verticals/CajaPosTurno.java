package com.godoytomas.mierp.modules.verticals;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cajas_pos_turnos")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CajaPosTurno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 80)
    private String cajero;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal saldoApertura;

    @Builder.Default
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVentasEfectivo = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalVentasDigitales = BigDecimal.ZERO; // QR + Tarjeta

    @Column(precision = 14, scale = 2)
    private BigDecimal arqueoDeclarado;

    @Column(precision = 14, scale = 2)
    private BigDecimal diferenciaArqueo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCaja estado;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaApertura = LocalDateTime.now();

    private LocalDateTime fechaCierre;

    public enum EstadoCaja { ABIERTA, CERRADA }
}
