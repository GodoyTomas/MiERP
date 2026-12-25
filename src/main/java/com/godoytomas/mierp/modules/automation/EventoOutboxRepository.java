package com.godoytomas.mierp.modules.automation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventoOutboxRepository extends JpaRepository<EventoOutbox, Long> {
    List<EventoOutbox> findByEmpresaIdOrderByIdDesc(Long empresaId);
    List<EventoOutbox> findByEmpresaIdAndEstado(Long empresaId, EventoOutbox.EstadoOutbox estado);
}
