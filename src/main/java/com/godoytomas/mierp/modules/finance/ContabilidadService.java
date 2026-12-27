package com.godoytomas.mierp.modules.finance;

import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ContabilidadService {

    private final AsientoContableRepository asientoRepository;
    private final CuentaContableRepository cuentaRepository;
    private final BovedaCriptograficaService bovedaService;

    public ContabilidadService(AsientoContableRepository asientoRepository,
                               CuentaContableRepository cuentaRepository,
                               BovedaCriptograficaService bovedaService) {
        this.asientoRepository = asientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.bovedaService = bovedaService;
    }

    @Transactional
    public AsientoContable registrarAsiento(AsientoContable asiento) {
        if (asiento.getRenglones() == null || asiento.getRenglones().isEmpty()) {
            throw new IllegalArgumentException("El asiento contable debe contener al menos un renglón.");
        }
        if (asiento.getEmpresa() == null || asiento.getEmpresa().getId() == null) {
            throw new IllegalArgumentException("El asiento contable debe pertenecer a una empresa válida.");
        }
        Long empresaId = asiento.getEmpresa().getId();
        asiento.setId(null);

        BigDecimal sumaDebe = BigDecimal.ZERO;
        BigDecimal sumaHaber = BigDecimal.ZERO;

        for (RenglonAsiento renglon : asiento.getRenglones()) {
            renglon.setId(null);
            renglon.setAsiento(asiento);

            // Validar que la cuenta contable pertenezca al mismo tenant
            if (renglon.getCuenta() == null || renglon.getCuenta().getId() == null) {
                throw new IllegalArgumentException("Cada renglón del asiento debe especificar una cuenta contable válida.");
            }
            CuentaContable cuenta = cuentaRepository.findById(renglon.getCuenta().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cuenta contable no encontrada: " + renglon.getCuenta().getId()));
            if (!cuenta.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("La cuenta contable #" + cuenta.getId() + " no pertenece a la empresa activa.");
            }
            renglon.setCuenta(cuenta);

            BigDecimal debe = renglon.getDebe() != null ? renglon.getDebe() : BigDecimal.ZERO;
            BigDecimal haber = renglon.getHaber() != null ? renglon.getHaber() : BigDecimal.ZERO;
            if (debe.compareTo(BigDecimal.ZERO) < 0 || haber.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Los importes de Debe y Haber no pueden ser negativos.");
            }
            renglon.setDebe(debe);
            renglon.setHaber(haber);
            sumaDebe = sumaDebe.add(debe);
            sumaHaber = sumaHaber.add(haber);
        }

        if (sumaDebe.compareTo(sumaHaber) != 0 || sumaDebe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Asiento desbalanceado o en cero: Total Debe (" + sumaDebe + ") vs Total Haber (" + sumaHaber + ")."
            );
        }

        if (asiento.getFechaContable() == null) {
            asiento.setFechaContable(LocalDate.now());
        }
        if (asiento.getFechaRegistro() == null) {
            asiento.setFechaRegistro(LocalDateTime.now());
        }
        asiento.setTotalDebe(sumaDebe);
        asiento.setTotalHaber(sumaHaber);
        AsientoContable guardado = asientoRepository.save(asiento);
        bovedaService.sellarAsientoContable(guardado);
        return guardado;
    }

    @Transactional
    public CuentaContable obtenerOCrearCuenta(Empresa empresa, String codigo, String nombre, CuentaContable.TipoCuenta tipo) {
        return cuentaRepository.findByEmpresaIdAndCodigo(empresa.getId(), codigo)
                .orElseGet(() -> cuentaRepository.save(
                        CuentaContable.builder()
                                .empresa(empresa)
                                .codigo(codigo)
                                .nombre(nombre)
                                .tipo(tipo)
                                .imputable(true)
                                .activa(true)
                                .build()
                ));
    }
}
