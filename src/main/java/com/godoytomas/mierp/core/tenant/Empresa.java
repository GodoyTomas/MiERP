package com.godoytomas.mierp.core.tenant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "empresas")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String razonSocial;

    @Column(length = 150)
    private String nombreFantasia;

    @Column(nullable = false, unique = true, length = 13)
    private String cuit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CondicionIva condicionIva; // RESPONSABLE_INSCRIPTO, MONOTRIBUTO, EXENTO

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TamanoEmpresa tamano; // MICRO, PYME, MEDIANA, GRAN_EMPRESA

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 35)
    private VerticalEmpresa vertical = VerticalEmpresa.COMERCIO_RETAIL;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 25)
    private PlanComercial planComercial = PlanComercial.PRO;

    // Características operativas que definen qué módulos se activan automáticamente
    private boolean manejaStock;
    private boolean tienePuntoDeVenta;
    private boolean realizaManufactura;
    private boolean tieneEmpleados;
    private boolean tieneFlotaPropia;
    private boolean requiereContabilidadFormal;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "empresa_modulos_activos", joinColumns = @JoinColumn(name = "empresa_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "modulo_codigo", length = 50)
    private Set<CodigoModulo> modulosActivos = new HashSet<>();

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaAlta = LocalDateTime.now();

    public enum CondicionIva { RESPONSABLE_INSCRIPTO, MONOTRIBUTO, EXENTO }
    public enum TamanoEmpresa { MICRO, PYME, MEDIANA, GRAN_EMPRESA }
    public enum VerticalEmpresa {
        COMERCIO_RETAIL,
        INDUSTRIA_MANUFACTURA,
        SERVICIOS_AGENCIA,
        DISTRIBUCION_LOGISTICA,
        AGRO_BIOINDUSTRIA,
        CONSTRUCCION_OBRAS,
        SALUD_FARMACIA,
        HOLDING_MULTIEMPRESA
    }
    public enum PlanComercial { STARTER, PRO, ENTERPRISE_AI }
}
