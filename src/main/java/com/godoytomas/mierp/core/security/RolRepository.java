package com.godoytomas.mierp.core.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {
    List<Rol> findByEmpresaIdAndActivoTrue(Long empresaId);
    Optional<Rol> findByEmpresaIdAndNombre(Long empresaId, String nombre);
}
