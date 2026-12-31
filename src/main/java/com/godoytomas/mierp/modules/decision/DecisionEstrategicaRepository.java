package com.godoytomas.mierp.modules.decision;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DecisionEstrategicaRepository extends JpaRepository<DecisionEstrategica, Long> {
    List<DecisionEstrategica> findByEmpresaIdOrderByFechaDecisionDesc(Long empresaId);
    long countByEmpresaId(Long empresaId);
}
