package com.godoytomas.mierp.core.audit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.godoytomas.mierp.core.tenant.Empresa;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registros_auditoria", indexes = {
        @Index(name = "idx_auditoria_empresa_fecha", columnList = "empresa_id, fechaHora")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 80)
    private String usuario;

    @Column(nullable = false, length = 60)
    private String modulo;

    @Column(nullable = false, length = 80)
    private String accion;

    @Column(length = 120)
    private String entidadAfectada;

    @Column(length = 60)
    private String entidadId;

    @Column(length = 500)
    private String detalle;

    @Column(length = 45)
    private String ipOrigen;

    // Cadena criptográfica inmutable SHA-256 (estilo Ledger anti-manipulación)
    @Column(nullable = false, length = 64)
    private String hashAnterior;

    @Column(nullable = false, length = 64)
    private String hashActual;

    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();

    @PreUpdate
    private void impedirModificacion() {
        throw new IllegalStateException("Violación de Inmutabilidad: Un registro de auditoría no puede modificarse.");
    }

    @PreRemove
    private void impedirEliminacion() {
        throw new IllegalStateException("Violación de Inmutabilidad: Un registro de auditoría no puede eliminarse.");
    }
}
