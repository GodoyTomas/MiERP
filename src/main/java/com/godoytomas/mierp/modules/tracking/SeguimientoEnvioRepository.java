package com.godoytomas.mierp.modules.tracking;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeguimientoEnvioRepository extends JpaRepository<SeguimientoEnvio, Long> {

    @EntityGraph(attributePaths = {"eventos"})
    List<SeguimientoEnvio> findByEmpresaIdOrderByFechaUltimaActualizacionDesc(Long empresaId);

    @EntityGraph(attributePaths = {"eventos"})
    Optional<SeguimientoEnvio> findByEmpresaIdAndCodigoInternoIgnoreCase(Long empresaId, String codigoInterno);

    @EntityGraph(attributePaths = {"eventos"})
    Optional<SeguimientoEnvio> findByEmpresaIdAndCodigoCorreoIgnoreCase(Long empresaId, String codigoCorreo);

    @EntityGraph(attributePaths = {"eventos"})
    Optional<SeguimientoEnvio> findByCodigoInternoIgnoreCase(String codigoInterno);

    @EntityGraph(attributePaths = {"eventos"})
    Optional<SeguimientoEnvio> findFirstByEmpresaIdAndIdentificadorVehiculoContainingIgnoreCaseOrderByFechaUltimaActualizacionDesc(
            Long empresaId, String identificadorVehiculo);

    long countByEmpresaId(Long empresaId);
}
