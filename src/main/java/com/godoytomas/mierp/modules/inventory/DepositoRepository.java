package com.godoytomas.mierp.modules.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepositoRepository extends JpaRepository<Deposito, Long> {
    List<Deposito> findByEmpresaIdAndActivoTrue(Long empresaId);
    Optional<Deposito> findByEmpresaIdAndCodigo(Long empresaId, String codigo);
}
