package com.godoytomas.mierp.modules.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetricaEvolucionMensualRepository extends JpaRepository<MetricaEvolucionMensual, Long> {
    List<MetricaEvolucionMensual> findByEmpresaIdOrderByPeriodoAnioMesAsc(Long empresaId);
    Optional<MetricaEvolucionMensual> findByEmpresaIdAndPeriodoAnioMes(Long empresaId, String periodoAnioMes);
}
