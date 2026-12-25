package com.godoytomas.mierp.modules.hr;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LiquidacionSueldoRepository extends JpaRepository<LiquidacionSueldo, Long> {
    @EntityGraph(attributePaths = {"empleado"})
    List<LiquidacionSueldo> findByEmpresaIdAndPeriodoAnioMes(Long empresaId, String periodoAnioMes);

    @EntityGraph(attributePaths = {"empleado"})
    List<LiquidacionSueldo> findByEmpresaIdOrderByFechaLiquidacionDesc(Long empresaId);

    Optional<LiquidacionSueldo> findByEmpleadoIdAndPeriodoAnioMes(Long empleadoId, String periodoAnioMes);
}
