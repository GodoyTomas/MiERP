package com.godoytomas.mierp.modules.manufacturing;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormulaMaterialBOMRepository extends JpaRepository<FormulaMaterialBOM, Long> {
    @EntityGraph(attributePaths = {"productoTerminado", "insumosRequeridos", "insumosRequeridos.insumo"})
    List<FormulaMaterialBOM> findByEmpresaIdAndActivaTrue(Long empresaId);
}
