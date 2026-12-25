package com.godoytomas.mierp.modules.automation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebhookSubscripcionRepository extends JpaRepository<WebhookSubscripcion, Long> {
    List<WebhookSubscripcion> findByEmpresaIdAndActivoTrue(Long empresaId);
}
