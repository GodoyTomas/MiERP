package com.godoytomas.mierp.modules.manufacturing;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdenProduccionRepository extends JpaRepository<OrdenProduccion, Long> {
    @EntityGraph(attributePaths = {"formula", "depositoOrigenInsumos", "depositoDestinoTerminados"})
    List<OrdenProduccion> findByEmpresaIdOrderByFechaInicioDesc(Long empresaId);
}
