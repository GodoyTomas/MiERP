package com.godoytomas.mierp.modules.verticals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HojaRutaEntregaRepository extends JpaRepository<HojaRutaEntrega, Long> {
    List<HojaRutaEntrega> findByEmpresaIdOrderByIdDesc(Long empresaId);
}
