package com.godoytomas.mierp.core.tenant;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final ConfiguradorModulosService configuradorModulosService;
    private final ValidadorModuloAspect validadorModuloAspect;

    public EmpresaController(EmpresaRepository empresaRepository,
                             SucursalRepository sucursalRepository,
                             ConfiguradorModulosService configuradorModulosService,
                             ValidadorModuloAspect validadorModuloAspect) {
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.configuradorModulosService = configuradorModulosService;
        this.validadorModuloAspect = validadorModuloAspect;
    }

    @PostMapping("/onboarding")
    @Transactional
    public ResponseEntity<Empresa> registrarEmpresa(@RequestBody Empresa nuevaEmpresa) {
        if (nuevaEmpresa.getRazonSocial() == null || nuevaEmpresa.getRazonSocial().isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
        if (nuevaEmpresa.getCuit() == null || nuevaEmpresa.getCuit().isBlank()) {
            throw new IllegalArgumentException("El CUIT es obligatorio.");
        }
        if (empresaRepository.findByCuit(nuevaEmpresa.getCuit().trim()).isPresent()) {
            throw new IllegalStateException("Ya existe una empresa registrada con el CUIT: " + nuevaEmpresa.getCuit());
        }
        if (nuevaEmpresa.getCondicionIva() == null) {
            nuevaEmpresa.setCondicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO);
        }
        if (nuevaEmpresa.getTamano() == null) {
            nuevaEmpresa.setTamano(Empresa.TamanoEmpresa.PYME);
        }
        if (nuevaEmpresa.getFechaAlta() == null) {
            nuevaEmpresa.setFechaAlta(LocalDateTime.now());
        }

        nuevaEmpresa.setCuit(nuevaEmpresa.getCuit().trim());
        configuradorModulosService.autoconfigurarModulos(nuevaEmpresa);
        Empresa guardada = empresaRepository.save(nuevaEmpresa);
        validadorModuloAspect.invalidarCache(guardada.getId());

        // Crear Casa Central por defecto para habilitar operación inmediata en ventas/compras/RRHH
        sucursalRepository.save(Sucursal.builder()
                .empresa(guardada)
                .codigo("SUC-001")
                .nombre("Casa Central")
                .puntoVentaArca(1)
                .esCasaMatriz(true)
                .activa(true)
                .build());

        return ResponseEntity.ok(guardada);
    }

    @GetMapping
    public ResponseEntity<List<Empresa>> listarEmpresas() {
        return ResponseEntity.ok(empresaRepository.findAll());
    }
}
