package com.godoytomas.mierp.modules.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CotizacionMonedaRepository extends JpaRepository<CotizacionMoneda, Long> {
    List<CotizacionMoneda> findByEmpresaIdOrderByFechaVigenciaDesc(Long empresaId);
    Optional<CotizacionMoneda> findTopByEmpresaIdAndMonedaOrigenAndTipoCambioOrderByFechaVigenciaDesc(
            Long empresaId, String monedaOrigen, String tipoCambio);
}
