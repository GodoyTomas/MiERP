package com.godoytomas.mierp.modules.automation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReglaWorkflowRepository extends JpaRepository<ReglaWorkflow, Long> {
    List<ReglaWorkflow> findByEmpresaIdOrderByIdDesc(Long empresaId);
    List<ReglaWorkflow> findByEmpresaIdAndDisparadorAndActivaTrue(Long empresaId, ReglaWorkflow.TipoDisparador disparador);
}
