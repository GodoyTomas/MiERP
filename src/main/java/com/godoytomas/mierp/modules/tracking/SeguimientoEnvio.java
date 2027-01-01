package com.godoytomas.mierp.modules.tracking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Seguimiento Geográfico de Compras y Ventas (MiERP GeoTrack):
 * vincula un código interno único de MiERP (ej. MTRK-VTA-2027-0001) con el código de seguimiento
 * del correo/operador logístico externo (Correo Argentino, Andreani, OCA, Vía Cargo, DHL, Flota Propia)
 * y mantiene su posición GPS actual + ruta de hitos históricos en el mapa.
 */
@Entity
@Table(name = "seguimientos_envios", indexes = {
        @Index(name = "idx_seg_emp_fecha", columnList = "empresa_id, fechaCreacion"),
        @Index(name = "idx_seg_emp_correo", columnList = "empresa_id, codigoCorreo")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_seg_codigo_interno", columnNames = {"codigoInterno"})
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SeguimientoEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 40, unique = true)
    private String codigoInterno; // Ej: MTRK-VTA-2027-0001 / MTRK-CMP-2027-0001

    @Column(nullable = false, length = 80)
    private String codigoCorreo; // Ej: CA-AR-984512301, AND-3600-88412, OCA-77412901

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoOperacion tipoOperacion; // VENTA o COMPRA

    private Long operacionId; // ID opcional del ComprobanteVenta o OrdenCompra vinculado

    @Column(length = 80)
    private String referenciaOperacion; // Ej: FACTURA_A 1-142 o OC-2026-0089

    @Column(nullable = false, length = 140)
    private String contraparteNombre; // Cliente o Proveedor

    @Column(nullable = false, length = 40)
    private String correoOperador; // Ej: FLOTA_PROPIA, TRANSPORTE_SUR, CORREO_ARGENTINO, ANDREANI, AEROLINEAS_CARGO, MSC_NAVIERA

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 25)
    private ModoTransporte modoTransporte = ModoTransporte.CORREO;

    @Column(length = 80)
    private String identificadorVehiculo; // Patente camión, Nro. Vuelo/AWB, Contenedor/Buque B/L o Sucursal

    @Column(length = 120)
    private String choferOOperador; // Chofer, Fletero, Aerolínea o Naviera

    @Column(length = 180)
    private String descripcionCarga; // Productos / mercadería transportada

    private Double pesoKg;

    private Double volumenM3;

    // Telemetría GPS en vivo (Modo Chofer / Traccar / OsmAnd / Webhooks)
    private Double velocidadKmh;

    private Integer bateriaPct;

    private Double precisionGpsM;

    @Column(length = 40)
    private String fuenteUltimaSenal; // CHOFER_MOVIL_GPS, TELEMETRIA_GPS, WEBHOOK_OPERADOR, API_EXTERNA, MANUAL

    private LocalDateTime ultimaTelemetriaFecha;

    @Column(length = 260)
    private String urlSeguimientoCorreo;

    // Origen
    @Column(nullable = false, length = 100)
    private String origenCiudad;
    @Column(nullable = false)
    private Double origenLat;
    @Column(nullable = false)
    private Double origenLng;

    // Destino
    @Column(nullable = false, length = 100)
    private String destinoCiudad;
    @Column(nullable = false)
    private Double destinoLat;
    @Column(nullable = false)
    private Double destinoLng;

    // Posición Actual en Tiempo Real
    @Column(nullable = false, length = 140)
    private String ubicacionActual;
    @Column(nullable = false)
    private Double latitudActual;
    @Column(nullable = false)
    private Double longitudActual;

    @Builder.Default
    @Column(nullable = false)
    private Double distanciaTotalKm = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double distanciaRestanteKm = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Integer progresoPct = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 35)
    private EstadoEnvio estado;

    private LocalDate fechaEstimadaEntrega;

    @Column(length = 120)
    private String receptorNombreDni;

    @Column(length = 220)
    private String firmaEntregaEd25519;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaUltimaActualizacion = LocalDateTime.now();

    @Builder.Default
    @OneToMany(mappedBy = "seguimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fechaHora ASC, id ASC")
    private List<EventoSeguimientoEnvio> eventos = new ArrayList<>();

    public enum TipoOperacion {
        VENTA, COMPRA
    }

    public enum ModoTransporte {
        CAMION_PROPIO,
        CAMION_TERCERO,
        CORREO,
        AVION,
        BARCO,
        MULTIMODAL
    }

    public enum EstadoEnvio {
        PREPARANDO,
        DESPACHADO_CORREO,
        EN_TRANSITO,
        EN_DISTRIBUCION_ULTIMA_MILLA,
        DEMORADO,
        ENTREGADO
    }
}
