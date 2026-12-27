package com.godoytomas.mierp.modules.hr;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RegistroAsistenciaRepository extends JpaRepository<RegistroAsistencia, Long> {
    List<RegistroAsistencia> findByEmpleadoIdAndFechaBetween(Long empleadoId, LocalDate desde, LocalDate hasta);
    @EntityGraph(attributePaths = {"empleado"})
    List<RegistroAsistencia> findByEmpleadoEmpresaIdOrderByFechaDesc(Long empresaId);
}
