package com.godoytomas.mierp.modules.hr;

import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.List;

@Service
public class RecursosHumanosService {

    private final EmpleadoRepository empleadoRepository;
    private final LiquidacionSueldoRepository liquidacionRepository;
    private final RegistroAsistenciaRepository asistenciaRepository;
    private final BovedaCriptograficaService bovedaService;

    public RecursosHumanosService(EmpleadoRepository empleadoRepository,
                                  LiquidacionSueldoRepository liquidacionRepository,
                                  RegistroAsistenciaRepository asistenciaRepository,
                                  BovedaCriptograficaService bovedaService) {
        this.empleadoRepository = empleadoRepository;
        this.liquidacionRepository = liquidacionRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.bovedaService = bovedaService;
    }

    @Transactional
    public LiquidacionSueldo liquidarSueldoMensual(Long empresaId, Long empleadoId, String periodoAnioMes, boolean incluirSac) {
        Empleado emp = empleadoRepository.findById(empleadoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado: " + empleadoId));

        if (!emp.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El empleado no pertenece a la empresa activa.");
        }

        if (periodoAnioMes == null || periodoAnioMes.isBlank()) {
            throw new IllegalArgumentException("El período de liquidación (YYYY-MM) es obligatorio.");
        }

        if (liquidacionRepository.findByEmpleadoIdAndPeriodoAnioMes(empleadoId, periodoAnioMes).isPresent()) {
            throw new IllegalStateException("Ya existe una liquidación registrada para el empleado en el período " + periodoAnioMes + ".");
        }

        BigDecimal basico = emp.getSueldoBasicoBruto();
        if (basico == null || basico.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El sueldo básico del empleado debe ser mayor a cero.");
        }

        // 1% por año de antigüedad
        LocalDate fechaIngreso = emp.getFechaIngreso() != null ? emp.getFechaIngreso() : LocalDate.now();
        int aniosAntiguedad = Math.max(0, Period.between(fechaIngreso, LocalDate.now()).getYears());
        BigDecimal antiguedad = basico.multiply(new BigDecimal(aniosAntiguedad))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Evaluar asistencia del período: faltas injustificadas quitan presentismo y suman horas extras 50%/100%
        boolean pierdePresentismo = false;
        BigDecimal totalHoras50 = BigDecimal.ZERO;
        BigDecimal totalHoras100 = BigDecimal.ZERO;
        try {
            YearMonth ym = YearMonth.parse(periodoAnioMes);
            List<RegistroAsistencia> asistencias = asistenciaRepository.findByEmpleadoIdAndFechaBetween(
                    empleadoId, ym.atDay(1), ym.atEndOfMonth()
            );
            for (RegistroAsistencia reg : asistencias) {
                if (reg.getEstado() == RegistroAsistencia.EstadoPresencia.AUSENTE_INJUSTIFICADO) {
                    pierdePresentismo = true;
                }
                if (reg.getHorasExtras50() != null) totalHoras50 = totalHoras50.add(reg.getHorasExtras50());
                if (reg.getHorasExtras100() != null) totalHoras100 = totalHoras100.add(reg.getHorasExtras100());
            }
        } catch (Exception ignored) {
            // Si el período no sigue formato YYYY-MM estándar, liquida con parámetros base
        }

        // Valor hora base (200 hs mensuales LCT) + recargo 50% y 100%
        BigDecimal valorHora = basico.divide(new BigDecimal("200"), 4, RoundingMode.HALF_UP);
        BigDecimal importeExtras = valorHora.multiply(new BigDecimal("1.5")).multiply(totalHoras50)
                .add(valorHora.multiply(new BigDecimal("2.0")).multiply(totalHoras100))
                .setScale(2, RoundingMode.HALF_UP);

        // 8.33% de Presentismo (CCT 130/75 estándar) si no registró ausencias injustificadas
        BigDecimal presentismo = pierdePresentismo
                ? BigDecimal.ZERO
                : basico.add(antiguedad).multiply(new BigDecimal("0.0833")).setScale(2, RoundingMode.HALF_UP);

        BigDecimal subtotalMensual = basico.add(antiguedad).add(presentismo).add(importeExtras);

        // SAC (Aguinaldo - 50% de la mejor remuneración mensual) opcional en junio/diciembre
        BigDecimal sac = incluirSac
                ? subtotalMensual.multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal bruto = subtotalMensual.add(sac);

        // Descuentos de ley: 11% Jubilación, 3% Ley 19.032, 3% Obra Social
        BigDecimal jubilacion = bruto.multiply(new BigDecimal("0.11")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal ley19032 = bruto.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal obraSocial = bruto.multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuentos = jubilacion.add(ley19032).add(obraSocial);

        LiquidacionSueldo recibo = LiquidacionSueldo.builder()
                .empresa(emp.getEmpresa())
                .empleado(emp)
                .periodoAnioMes(periodoAnioMes)
                .sueldoBasico(basico)
                .adicionalAntiguedad(antiguedad.add(importeExtras))
                .adicionalPresentismo(presentismo.add(sac))
                .totalBrutoRemunerativo(bruto)
                .retencionJubilacion(jubilacion)
                .retencionLey19032(ley19032)
                .retencionObraSocial(obraSocial)
                .totalDescuentos(descuentos)
                .netoACobrar(bruto.subtract(descuentos))
                .fechaLiquidacion(LocalDate.now())
                .pagado(false)
                .build();

        LiquidacionSueldo guardada = liquidacionRepository.save(recibo);
        bovedaService.sellarLiquidacionSueldo(guardada);
        return guardada;
    }

    /**
     * Exporta el Libro de Sueldos Digital / F.931 (ARCA) en formato CSV listo para importar.
     */
    @Transactional(readOnly = true)
    public String exportarLibroSueldosF931Csv(Long empresaId, String periodo) {
        List<LiquidacionSueldo> lista = (periodo != null && !periodo.isBlank())
                ? liquidacionRepository.findByEmpresaIdAndPeriodoAnioMes(empresaId, periodo)
                : liquidacionRepository.findByEmpresaIdOrderByFechaLiquidacionDesc(empresaId);

        StringBuilder sb = new StringBuilder();
        sb.append("Periodo;CUIL;Legajo;Apellido_Nombre;Convenio;Basico;Antiguedad_y_Extras;Presentismo_y_SAC;Bruto_Remunerativo;SIPA_11;PAMI_3;ObraSocial_3;Total_Descuentos;Neto_A_Pagar\n");
        for (LiquidacionSueldo l : lista) {
            Empleado e = l.getEmpleado();
            String nombre = sanitizarCsv(e != null ? (e.getApellido() + " " + e.getNombre()) : "");
            sb.append(sanitizarCsv(l.getPeriodoAnioMes())).append(';')
                    .append(sanitizarCsv(e != null ? e.getCuil() : "")).append(';')
                    .append(sanitizarCsv(e != null ? e.getLegajo() : "")).append(';')
                    .append(nombre).append(';')
                    .append(sanitizarCsv(e != null ? e.getConvenioColectivo() : "")).append(';')
                    .append(l.getSueldoBasico()).append(';')
                    .append(l.getAdicionalAntiguedad()).append(';')
                    .append(l.getAdicionalPresentismo()).append(';')
                    .append(l.getTotalBrutoRemunerativo()).append(';')
                    .append(l.getRetencionJubilacion()).append(';')
                    .append(l.getRetencionLey19032()).append(';')
                    .append(l.getRetencionObraSocial()).append(';')
                    .append(l.getTotalDescuentos()).append(';')
                    .append(l.getNetoACobrar()).append('\n');
        }
        return sb.toString();
    }

    private String sanitizarCsv(String v) {
        if (v == null) return "";
        String clean = v.replace(";", ",").replace("\r", " ").replace("\n", " ");
        if (!clean.isEmpty()) {
            char c = clean.charAt(0);
            if (c == '=' || c == '+' || c == '-' || c == '@' || c == '\t') return "'" + clean;
        }
        return clean;
    }
}
