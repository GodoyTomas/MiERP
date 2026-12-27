package com.godoytomas.mierp.modules.inventory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {
    @EntityGraph(attributePaths = {"producto", "deposito"})
    List<MovimientoStock> findTop50ByEmpresaIdOrderByFechaHoraDesc(Long empresaId);
    List<MovimientoStock> findByEmpresaIdOrderByFechaHoraDesc(Long empresaId);
}
