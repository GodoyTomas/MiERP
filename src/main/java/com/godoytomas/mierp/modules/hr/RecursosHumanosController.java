package com.godoytomas.mierp.modules.hr;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import com.godoytomas.mierp.core.tenant.Sucursal;
import com.godoytomas.mierp.core.tenant.SucursalRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/rrhh")
@RequiereModulo(CodigoModulo.M34_GESTION_EMPLEADOS)
public class RecursosHumanosController {

    private final EmpleadoRepository empleadoRepository;
    private final LiquidacionSueldoRepository liquidacionRepository;
    private final RegistroAsistenciaRepository asistenciaRepository;
    private final RecursosHumanosService rrhhService;
    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;

    public RecursosHumanosController(EmpleadoRepository empleadoRepository,
                                     LiquidacionSueldoRepository liquidacionRepository,
                                     RegistroAsistenciaRepository asistenciaRepository,
                                     RecursosHumanosService rrhhService,
                                     EmpresaRepository empresaRepository,
                                     SucursalRepository sucursalRepository) {
        this.empleadoRepository = empleadoRepository;
        this.liquidacionRepository = liquidacionRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.rrhhService = rrhhService;
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
    }

    @GetMapping("/empleados")
    public ResponseEntity<List<Empleado>> listarEmpleados() {
        return ResponseEntity.ok(empleadoRepository.findByEmpresaIdAndActivoTrue(TenantContext.getEmpresaId()));
    }

    @PostMapping("/empleados")
    @Auditable(modulo = "M34_GESTION_EMPLEADOS", accion = "ALTA_EMPLEADO")
    public ResponseEntity<Empleado> registrarEmpleado(@RequestBody Empleado empleado) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        empleado.setId(null); // Prevenir Mass Assignment
        empleado.setEmpresa(empresa);

        if (empleado.getSucursal() != null && empleado.getSucursal().getId() != null) {
            Sucursal suc = sucursalRepository.findById(empleado.getSucursal().getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada."));
            if (!suc.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("La sucursal indicada no pertenece a la empresa activa.");
            }
            empleado.setSucursal(suc);
        } else {
            Sucursal sucursal = sucursalRepository.findByEmpresaId(empresaId).stream()
                    .findFirst()
                    .orElseGet(() -> sucursalRepository.save(Sucursal.builder()
                            .empresa(empresa)
                            .codigo("SUC-001")
                            .nombre("Casa Central")
                            .puntoVentaArca(1)
                            .esCasaMatriz(true)
                            .activa(true)
                            .build()));
            empleado.setSucursal(sucursal);
        }

        if (empleado.getLegajo() == null || empleado.getLegajo().isBlank()) {
            empleado.setLegajo("LEG-" + ThreadLocalRandom.current().nextInt(100, 9999));
        }
        if (empleado.getCuil() == null || empleado.getCuil().isBlank()) {
            empleado.setCuil("20-" + ThreadLocalRandom.current().nextInt(20000000, 45000000) + "-5");
        }
        if (empleado.getApellido() == null || empleado.getApellido().isBlank()) empleado.setApellido("Sin Apellido");
        if (empleado.getNombre() == null || empleado.getNombre().isBlank()) empleado.setNombre("Sin Nombre");
        if (empleado.getPuestoCargo() == null || empleado.getPuestoCargo().isBlank()) empleado.setPuestoCargo("Administración General");
        if (empleado.getConvenioColectivo() == null || empleado.getConvenioColectivo().isBlank()) empleado.setConvenioColectivo("Comercio 130/75");
        if (empleado.getFechaIngreso() == null) empleado.setFechaIngreso(LocalDate.now().minusYears(1));
        if (empleado.getPuntajeDesempeno() == null) empleado.setPuntajeDesempeno(100);
        empleado.setActivo(true);

        return ResponseEntity.ok(empleadoRepository.save(empleado));
    }

    @PostMapping("/liquidar/{empleadoId}")
    @RequiereModulo(CodigoModulo.M35_LIQUIDACION_SUELDOS)
    @Auditable(modulo = "M35_LIQUIDACION_SUELDOS", accion = "LIQUIDAR_SUELDO")
    public ResponseEntity<LiquidacionSueldo> liquidarSueldo(
            @PathVariable Long empleadoId,
            @RequestParam String periodo,
            @RequestParam(defaultValue = "false") boolean incluirSac) {
        return ResponseEntity.ok(rrhhService.liquidarSueldoMensual(TenantContext.getEmpresaId(), empleadoId, periodo, incluirSac));
    }

    @GetMapping("/liquidaciones")
    @RequiereModulo(CodigoModulo.M35_LIQUIDACION_SUELDOS)
    public ResponseEntity<List<LiquidacionSueldo>> listarRecibos(@RequestParam(required = false) String periodo) {
        Long empresaId = TenantContext.getEmpresaId();
        if (periodo != null && !periodo.isBlank()) {
            return ResponseEntity.ok(liquidacionRepository.findByEmpresaIdAndPeriodoAnioMes(empresaId, periodo));
        }
        return ResponseEntity.ok(liquidacionRepository.findByEmpresaIdOrderByFechaLiquidacionDesc(empresaId));
    }

    @GetMapping("/asistencias")
    @RequiereModulo(CodigoModulo.M36_CONTROL_ASISTENCIA)
    public ResponseEntity<List<RegistroAsistencia>> listarAsistencias() {
        return ResponseEntity.ok(asistenciaRepository.findByEmpleadoEmpresaIdOrderByFechaDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/asistencias")
    @RequiereModulo(CodigoModulo.M36_CONTROL_ASISTENCIA)
    public ResponseEntity<RegistroAsistencia> registrarAsistencia(@RequestBody RegistroAsistencia registro) {
        Long empresaId = TenantContext.getEmpresaId();
        if (registro.getEmpleado() == null || registro.getEmpleado().getId() == null) {
            throw new IllegalArgumentException("Debe indicar el empleado para registrar la asistencia.");
        }
        Empleado emp = empleadoRepository.findById(registro.getEmpleado().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado."));
        if (!emp.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El empleado no pertenece a la empresa activa.");
        }
        registro.setId(null); // Prevenir Mass Assignment
        registro.setEmpleado(emp);
        if (registro.getFecha() == null) registro.setFecha(LocalDate.now());
        return ResponseEntity.ok(asistenciaRepository.save(registro));
    }

    @GetMapping(value = "/libro-sueldos-f931", produces = "text/csv")
    @RequiereModulo(CodigoModulo.M35_LIQUIDACION_SUELDOS)
    public ResponseEntity<String> exportarLibroSueldosF931(@RequestParam(required = false) String periodo) {
        String csv = rrhhService.exportarLibroSueldosF931Csv(TenantContext.getEmpresaId(), periodo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"libro-sueldos-digital-f931.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
