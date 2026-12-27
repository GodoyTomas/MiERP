package com.godoytomas.mierp.modules.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoTesoreriaRepository extends JpaRepository<MovimientoTesoreria, Long> {
    List<MovimientoTesoreria> findByEmpresaIdOrderByFechaMovimientoDesc(Long empresaId);
    boolean existsByEmpresaIdAndReferenciaExternaIgnoreCase(Long empresaId, String referenciaExterna);
}
