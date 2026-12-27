package com.godoytomas.mierp.modules.verticals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CajaPosTurnoRepository extends JpaRepository<CajaPosTurno, Long> {
    List<CajaPosTurno> findByEmpresaIdOrderByIdDesc(Long empresaId);
    Optional<CajaPosTurno> findTopByEmpresaIdAndEstadoOrderByIdDesc(Long empresaId, CajaPosTurno.EstadoCaja estado);
}
