package com.godoytomas.mierp.core.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AprobacionProcesoCriticoRepository extends JpaRepository<AprobacionProcesoCritico, Long> {
    List<AprobacionProcesoCritico> findByEmpresaIdOrderByIdDesc(Long empresaId);
}
