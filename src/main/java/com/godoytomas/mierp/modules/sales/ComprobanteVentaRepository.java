package com.godoytomas.mierp.modules.sales;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComprobanteVentaRepository extends JpaRepository<ComprobanteVenta, Long> {
    @EntityGraph(attributePaths = {"cliente", "sucursal", "items", "items.producto"})
    List<ComprobanteVenta> findByEmpresaIdOrderByFechaEmisionDesc(Long empresaId);

    @Query("SELECT COALESCE(MAX(c.numeroComprobante), 140) FROM ComprobanteVenta c WHERE c.empresa.id = :empresaId")
    Long findMaxNumeroComprobante(Long empresaId);
}
