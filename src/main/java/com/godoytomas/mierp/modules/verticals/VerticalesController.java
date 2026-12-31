package com.godoytomas.mierp.modules.verticals;

import com.godoytomas.mierp.core.audit.Auditable;
import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.RequiereModulo;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hub Futurista Multi-Vertical (Comercio POS 3.0, Servicios/Proyectos/Abonos, Logística PoD Ed25519).
 */
@RestController
@RequestMapping("/api/verticales")
@RequiereModulo(CodigoModulo.M01_DASHBOARD_PRINCIPAL)
public class VerticalesController {

    private final EmpresaRepository empresaRepository;
    private final ProyectoServicioRepository proyectoRepository;
    private final CajaPosTurnoRepository cajaPosRepository;
    private final HojaRutaEntregaRepository entregaRepository;
    private final BovedaCriptograficaService bovedaService;

    public VerticalesController(EmpresaRepository empresaRepository,
                                ProyectoServicioRepository proyectoRepository,
                                CajaPosTurnoRepository cajaPosRepository,
                                HojaRutaEntregaRepository entregaRepository,
                                BovedaCriptograficaService bovedaService) {
        this.empresaRepository = empresaRepository;
        this.proyectoRepository = proyectoRepository;
        this.cajaPosRepository = cajaPosRepository;
        this.entregaRepository = entregaRepository;
        this.bovedaService = bovedaService;
    }

    @GetMapping("/perfil-futurista")
    public ResponseEntity<Map<String, Object>> obtenerPerfilFuturista() {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa emp = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        Empresa.VerticalEmpresa vert = emp.getVertical() != null ? emp.getVertical() : Empresa.VerticalEmpresa.COMERCIO_RETAIL;
        Empresa.PlanComercial plan = emp.getPlanComercial() != null ? emp.getPlanComercial() : Empresa.PlanComercial.PRO;

        List<String> capacidades = switch (vert) {
            case COMERCIO_RETAIL -> List.of(
                    "POS Omnicanal 3.0 con Arqueo Ciego de Caja y Pagos Mixtos",
                    "Dynamic Pricing IA anti-inflación vinculado a USD BNA/MEP",
                    "Reposición Automática por Umbral Crítico de Stock",
                    "Verificador Público QR Ed25519 en Tickets y Facturas"
            );
            case INDUSTRIA_MANUFACTURA -> List.of(
                    "Explosión MRP Real contra Stock de Insumos y Recetas BOM",
                    "Descuento Automático de Materias Primas y Alta de Producto Terminado",
                    "Pasaporte Digital de Lote firmado con Ed25519 + Control de Calidad",
                    "Autopilot ERP + Regla Cuatro Ojos con 2da Firma Verificada"
            );
            case SERVICIOS_AGENCIA -> List.of(
                    "Gestión de Proyectos & Timesheets con Rentabilidad en Tiempo Real",
                    "Abonos Recurrentes con Cláusula de Ajuste IPC / USD MEP",
                    "Copiloto IA + OCR Multimodal Gemini Vision para Comprobantes",
                    "Certificados Públicos Ed25519 en Facturación de Servicios"
            );
            case DISTRIBUCION_LOGISTICA -> List.of(
                    "Hojas de Ruta Inteligentes con Prueba de Entrega (PoD) firmada Ed25519",
                    "Dynamic Pricing Mayorista + Control de Riesgo Crediticio",
                    "Reposición Predictiva de Depósitos y Portales B2B con Token HMAC"
            );
            default -> List.of(
                    "MiERP Vision Studio Multi-Ejercicio & Gemelo Digital What-If",
                    "Bóveda Criptográfica Ed25519 + Verificador Público QR",
                    "OCR Multimodal Gemini Vision + Autopilot Workflows"
            );
        };

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("empresaId", emp.getId());
        resp.put("razonSocial", emp.getRazonSocial());
        resp.put("vertical", vert.name());
        resp.put("planComercial", plan.name());
        resp.put("capacidadesFuturistas", capacidades);
        resp.put("proyectosActivos", proyectoRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(empresaId).size());
        resp.put("cajaPosAbierta", cajaPosRepository.findTopByEmpresaIdAndEstadoOrderByIdDesc(empresaId, CajaPosTurno.EstadoCaja.ABIERTA).isPresent());
        resp.put("entregasRegistradas", entregaRepository.findByEmpresaIdOrderByIdDesc(empresaId).size());
        return ResponseEntity.ok(resp);
    }

    // =========================================================================
    // 1. SERVICIOS / AGENCIAS / CONSTRUCCIÓN: PROYECTOS & ABONOS RECURRENTES
    // =========================================================================
    @GetMapping("/proyectos")
    public ResponseEntity<List<Map<String, Object>>> listarProyectos() {
        Long empresaId = TenantContext.getEmpresaId();
        List<Map<String, Object>> out = proyectoRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(empresaId).stream()
                .map(p -> {
                    BigDecimal costoAcum = p.getHorasImputadas().multiply(p.getCostoHoraInterno()).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal margen = p.getPresupuestoAcordado().subtract(costoAcum);
                    BigDecimal margenPct = p.getPresupuestoAcordado().compareTo(BigDecimal.ZERO) > 0
                            ? margen.multiply(new BigDecimal("100")).divide(p.getPresupuestoAcordado(), 1, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.getId());
                    m.put("nombreProyecto", p.getNombreProyecto());
                    m.put("clienteNombre", p.getClienteNombre());
                    m.put("modalidad", p.getModalidad().name());
                    m.put("presupuestoAcordado", p.getPresupuestoAcordado());
                    m.put("horasImputadas", p.getHorasImputadas());
                    m.put("costoHoraInterno", p.getCostoHoraInterno());
                    m.put("costoAcumulado", costoAcum);
                    m.put("margenActual", margen);
                    m.put("margenPct", margenPct);
                    m.put("avancePorcentaje", p.getAvancePorcentaje());
                    m.put("indiceAjuste", p.getIndiceAjuste());
                    m.put("estadoSalud", margenPct.compareTo(new BigDecimal("20")) >= 0 ? "RENTABLE"
                            : (margenPct.compareTo(BigDecimal.ZERO) >= 0 ? "AJUSTADO" : "EN_PERDIDA"));
                    return m;
                }).toList();
        return ResponseEntity.ok(out);
    }

    @PostMapping("/proyectos")
    @Auditable(modulo = "M33_COSTOS_RENTABILIDAD", accion = "CREAR_PROYECTO_SERVICIO")
    public ResponseEntity<ProyectoServicio> crearProyecto(@RequestBody ProyectoServicio req) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa emp = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        if (req.getNombreProyecto() == null || req.getNombreProyecto().isBlank()) {
            throw new IllegalArgumentException("El nombre del proyecto o abono es obligatorio.");
        }
        if (req.getPresupuestoAcordado() == null || req.getPresupuestoAcordado().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El presupuesto acordado debe ser mayor a cero.");
        }
        req.setId(null);
        req.setEmpresa(emp);
        if (req.getClienteNombre() == null || req.getClienteNombre().isBlank()) req.setClienteNombre("Cliente Corporativo");
        if (req.getModalidad() == null) req.setModalidad(ProyectoServicio.ModalidadFacturacion.PROYECTO_CERRADO);
        if (req.getHorasImputadas() == null) req.setHorasImputadas(BigDecimal.ZERO);
        if (req.getCostoHoraInterno() == null) req.setCostoHoraInterno(new BigDecimal("18000.00"));
        if (req.getAvancePorcentaje() == null) req.setAvancePorcentaje(0);
        if (req.getIndiceAjuste() == null || req.getIndiceAjuste().isBlank()) req.setIndiceAjuste("IPC");
        req.setFechaInicio(LocalDate.now());
        req.setActivo(true);
        return ResponseEntity.ok(proyectoRepository.save(req));
    }

    @PostMapping("/proyectos/{proyectoId}/imputar-horas")
    @Transactional
    public ResponseEntity<ProyectoServicio> imputarHoras(
            @PathVariable Long proyectoId,
            @RequestParam BigDecimal horas,
            @RequestParam(required = false) Integer nuevoAvance) {
        Long empresaId = TenantContext.getEmpresaId();
        if (horas == null || horas.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Las horas a imputar deben ser mayores a cero.");
        }
        ProyectoServicio p = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado: " + proyectoId));
        if (!p.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El proyecto no pertenece a la empresa activa.");
        }
        p.setHorasImputadas(p.getHorasImputadas().add(horas));
        if (nuevoAvance != null) {
            p.setAvancePorcentaje(Math.max(0, Math.min(100, nuevoAvance)));
        }
        return ResponseEntity.ok(proyectoRepository.save(p));
    }

    // =========================================================================
    // 2. COMERCIO / RETAIL: CAJA POS 3.0 CON APERTURA Y ARQUEO CIEGO
    // =========================================================================
    @GetMapping("/caja-pos")
    public ResponseEntity<List<CajaPosTurno>> listarTurnosCaja() {
        return ResponseEntity.ok(cajaPosRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/caja-pos/abrir")
    @Auditable(modulo = "M10_PUNTO_DE_VENTA_POS", accion = "ABRIR_CAJA_POS")
    public ResponseEntity<CajaPosTurno> abrirCajaPos(@RequestParam(defaultValue = "50000") BigDecimal saldoApertura) {
        Long empresaId = TenantContext.getEmpresaId();
        if (cajaPosRepository.findTopByEmpresaIdAndEstadoOrderByIdDesc(empresaId, CajaPosTurno.EstadoCaja.ABIERTA).isPresent()) {
            throw new IllegalStateException("Ya existe un turno de Caja POS abierto. Cerralo antes de abrir uno nuevo.");
        }
        Empresa emp = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        return ResponseEntity.ok(cajaPosRepository.save(CajaPosTurno.builder()
                .empresa(emp)
                .cajero(TenantContext.getUsuarioActual())
                .saldoApertura(saldoApertura.max(BigDecimal.ZERO))
                .estado(CajaPosTurno.EstadoCaja.ABIERTA)
                .fechaApertura(LocalDateTime.now())
                .build()));
    }

    @PostMapping("/caja-pos/{turnoId}/cerrar")
    @Auditable(modulo = "M10_PUNTO_DE_VENTA_POS", accion = "ARQUEO_CIERRE_CAJA_POS")
    @Transactional
    public ResponseEntity<CajaPosTurno> cerrarCajaPos(
            @PathVariable Long turnoId,
            @RequestParam BigDecimal arqueoDeclarado) {
        Long empresaId = TenantContext.getEmpresaId();
        CajaPosTurno turno = cajaPosRepository.findById(turnoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Turno de caja no encontrado: " + turnoId));
        if (!turno.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El turno no pertenece a la empresa activa.");
        }
        if (turno.getEstado() == CajaPosTurno.EstadoCaja.CERRADA) {
            throw new IllegalStateException("Este turno de caja ya fue cerrado.");
        }
        BigDecimal esperadoEfectivo = turno.getSaldoApertura().add(turno.getTotalVentasEfectivo());
        turno.setArqueoDeclarado(arqueoDeclarado);
        turno.setDiferenciaArqueo(arqueoDeclarado.subtract(esperadoEfectivo));
        turno.setEstado(CajaPosTurno.EstadoCaja.CERRADA);
        turno.setFechaCierre(LocalDateTime.now());
        return ResponseEntity.ok(cajaPosRepository.save(turno));
    }

    // =========================================================================
    // 3. DISTRIBUCIÓN / LOGÍSTICA: HOJAS DE RUTA CON PRUEBA DE ENTREGA Ed25519
    // =========================================================================
    @GetMapping("/entregas")
    public ResponseEntity<List<HojaRutaEntrega>> listarEntregas() {
        return ResponseEntity.ok(entregaRepository.findByEmpresaIdOrderByIdDesc(TenantContext.getEmpresaId()));
    }

    @PostMapping("/entregas")
    @Auditable(modulo = "M24_LOGISTICA_DISTRIBUCION", accion = "CREAR_HOJA_RUTA")
    public ResponseEntity<HojaRutaEntrega> crearHojaRuta(@RequestBody HojaRutaEntrega req) {
        Long empresaId = TenantContext.getEmpresaId();
        Empresa emp = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));
        if (req.getDestinatario() == null || req.getDestinatario().isBlank()) {
            throw new IllegalArgumentException("El destinatario de la entrega es obligatorio.");
        }
        req.setId(null);
        req.setEmpresa(emp);
        if (req.getCodigoRuta() == null || req.getCodigoRuta().isBlank()) {
            req.setCodigoRuta("RUTA-" + (System.currentTimeMillis() % 100000));
        }
        if (req.getDireccionZona() == null || req.getDireccionZona().isBlank()) req.setDireccionZona("Zona Centro");
        if (req.getVehiculoChofer() == null || req.getVehiculoChofer().isBlank()) req.setVehiculoChofer("Utilitario #1");
        if (req.getKilometrosEstimados() == null) req.setKilometrosEstimados(new BigDecimal("15.00"));
        req.setEstado(HojaRutaEntrega.EstadoEntrega.EN_CAMINO);
        req.setFechaCreacion(LocalDateTime.now());
        return ResponseEntity.ok(entregaRepository.save(req));
    }

    @PostMapping("/entregas/{entregaId}/firmar-pod")
    @Auditable(modulo = "M24_LOGISTICA_DISTRIBUCION", accion = "FIRMAR_POD_ED25519")
    @Transactional
    public ResponseEntity<HojaRutaEntrega> firmarPruebaEntregaPod(
            @PathVariable Long entregaId,
            @RequestParam String receptorDniNombre) {
        Long empresaId = TenantContext.getEmpresaId();
        if (receptorDniNombre == null || receptorDniNombre.isBlank()) {
            throw new IllegalArgumentException("Debe indicar nombre y DNI del receptor para firmar la Prueba de Entrega.");
        }
        HojaRutaEntrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrega no encontrada: " + entregaId));
        if (!entrega.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("La entrega no pertenece a la empresa activa.");
        }
        LocalDateTime now = LocalDateTime.now();
        String payloadPod = empresaId + "|POD|" + entrega.getCodigoRuta() + "|" + entrega.getDestinatario()
                + "|" + receptorDniNombre.trim() + "|" + now;
        entrega.setReceptorDniNombre(receptorDniNombre.trim());
        entrega.setFechaEntrega(now);
        entrega.setEstado(HojaRutaEntrega.EstadoEntrega.ENTREGADA_POD_ED25519);
        entrega.setFirmaPodEd25519(bovedaService.firmarEd25519(payloadPod));
        return ResponseEntity.ok(entregaRepository.save(entrega));
    }
}
