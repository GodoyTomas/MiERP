package com.godoytomas.mierp.core.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, Long> {
    List<RegistroAuditoria> findByEmpresaIdOrderByIdDesc(Long empresaId);
    List<RegistroAuditoria> findByEmpresaIdOrderByIdAsc(Long empresaId);
    Optional<RegistroAuditoria> findTopByEmpresaIdOrderByIdDesc(Long empresaId);
}
