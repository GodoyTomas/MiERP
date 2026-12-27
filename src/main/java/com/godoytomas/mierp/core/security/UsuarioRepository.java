package com.godoytomas.mierp.core.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmpresaIdAndEmail(Long empresaId, String email);
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findAllByEmail(String email);
    List<Usuario> findByEmpresaIdAndActivoTrue(Long empresaId);
}
