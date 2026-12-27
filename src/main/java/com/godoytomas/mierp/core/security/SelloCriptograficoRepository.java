package com.godoytomas.mierp.core.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SelloCriptograficoRepository extends JpaRepository<SelloCriptografico, Long> {
    long countByEmpresaId(Long empresaId);
    List<SelloCriptografico> findByEmpresaIdOrderByIdAsc(Long empresaId);
    List<SelloCriptografico> findByEmpresaIdOrderByIdDesc(Long empresaId);
    Optional<SelloCriptografico> findTopByEmpresaIdOrderByIdDesc(Long empresaId);
    Optional<SelloCriptografico> findByEmpresaIdAndTipoDocumentoAndDocumentoId(Long empresaId, String tipoDocumento, Long documentoId);

    @Modifying
    @Query("DELETE FROM SelloCriptografico s WHERE s.empresa.id = :empresaId AND s.clavePublicaFingerprint <> :fpVigente")
    int eliminarSellosDeClaveAnterior(Long empresaId, String fpVigente);
}
