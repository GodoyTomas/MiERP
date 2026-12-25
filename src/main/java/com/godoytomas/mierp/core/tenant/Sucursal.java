package com.godoytomas.mierp.core.tenant;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sucursales", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"empresa_id", "codigo"})
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Sucursal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 20)
    private String codigo; // Ej: "SUC-01", "DEPOSITO-CENTRAL"

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 255)
    private String direccion;

    @Column(length = 80)
    private String localidad;

    @Column(length = 80)
    private String provincia;

    // Punto de venta fiscal asociado en ARCA (Ej: 1 -> 00001)
    private Integer puntoVentaArca;

    @Builder.Default
    private boolean esCasaMatriz = false;
    @Builder.Default
    private boolean activa = true;
}