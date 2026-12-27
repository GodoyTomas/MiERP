package com.godoytomas.mierp.modules.verticals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProyectoServicioRepository extends JpaRepository<ProyectoServicio, Long> {
    List<ProyectoServicio> findByEmpresaIdAndActivoTrueOrderByIdDesc(Long empresaId);
}
