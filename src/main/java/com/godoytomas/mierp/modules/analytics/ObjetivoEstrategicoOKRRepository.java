package com.godoytomas.mierp.modules.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObjetivoEstrategicoOKRRepository extends JpaRepository<ObjetivoEstrategicoOKR, Long> {
    List<ObjetivoEstrategicoOKR> findByEmpresaIdAndActivoTrueOrderByIdDesc(Long empresaId);
}
