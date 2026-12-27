package com.godoytomas.mierp.core.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Sello Criptográfico Asimétrico (Ed25519 + SHA-256 + Cadena Merkle) por documento/registro crítico.
 * Detecta cualquier alteración directa en la base de datos o manipulación documental.
 */
@Entity
@Table(name = "sellos_criptograficos", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"empresa_id", "tipoDocumento", "documentoId"})
}, indexes = {
        @Index(name = "idx_sello_empresa_tipo", columnList = "empresa_id, tipoDocumento")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SelloCriptografico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 40)
    private String tipoDocumento; // COMPROBANTE_VENTA, ASIENTO_CONTABLE, LIQUIDACION_SUELDO, ORDEN_COMPRA, ORDEN_PRODUCCION

    @Column(nullable = false)
    private Long documentoId;

    @Column(nullable = false, length = 120)
    private String referenciaDocumento;

    @Column(nullable = false, length = 64)
    private String huellaContenidoSha256;

    @Column(nullable = false, length = 64)
    private String selloAnteriorHash;

    @Column(nullable = false, length = 64)
    private String merkleRootBloque;

    @Column(nullable = false, length = 200)
    private String firmaDigitalEd25519;

    @Column(nullable = false, length = 32)
    private String clavePublicaFingerprint;

    @Column(nullable = false, length = 80)
    private String usuarioSellador;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaSellado = LocalDateTime.now();

    @PreRemove
    private void impedirBorrado() {
        throw new IllegalStateException("Violación de Inmutabilidad: Un sello criptográfico no puede eliminarse.");
    }
}
