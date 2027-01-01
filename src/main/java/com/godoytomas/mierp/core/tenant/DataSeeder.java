package com.godoytomas.mierp.core.tenant;

import com.godoytomas.mierp.core.audit.AuditoriaService;
import com.godoytomas.mierp.core.audit.RegistroAuditoriaRepository;
import com.godoytomas.mierp.core.security.AprobacionProcesoCritico;
import com.godoytomas.mierp.core.security.AprobacionProcesoCriticoRepository;
import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.security.Rol;
import com.godoytomas.mierp.core.security.RolRepository;
import com.godoytomas.mierp.core.security.SelloCriptograficoRepository;
import com.godoytomas.mierp.core.security.Usuario;
import com.godoytomas.mierp.core.security.UsuarioRepository;
import com.godoytomas.mierp.modules.decision.DecisionEstrategica;
import com.godoytomas.mierp.modules.decision.DecisionEstrategicaRepository;
import com.godoytomas.mierp.modules.tracking.EventoSeguimientoEnvio;
import com.godoytomas.mierp.modules.tracking.SeguimientoEnvio;
import com.godoytomas.mierp.modules.tracking.SeguimientoEnvioRepository;
import com.godoytomas.mierp.modules.tracking.SeguimientoEnvioService;
import com.godoytomas.mierp.modules.verticals.CajaPosTurno;
import com.godoytomas.mierp.modules.verticals.CajaPosTurnoRepository;
import com.godoytomas.mierp.modules.verticals.HojaRutaEntrega;
import com.godoytomas.mierp.modules.verticals.HojaRutaEntregaRepository;
import com.godoytomas.mierp.modules.verticals.ProyectoServicio;
import com.godoytomas.mierp.modules.verticals.ProyectoServicioRepository;
import com.godoytomas.mierp.modules.analytics.MetricaEvolucionMensual;
import com.godoytomas.mierp.modules.analytics.MetricaEvolucionMensualRepository;
import com.godoytomas.mierp.modules.analytics.ObjetivoEstrategicoOKR;
import com.godoytomas.mierp.modules.analytics.ObjetivoEstrategicoOKRRepository;
import com.godoytomas.mierp.modules.automation.EventoOutbox;
import com.godoytomas.mierp.modules.automation.EventoOutboxRepository;
import com.godoytomas.mierp.modules.automation.ReglaWorkflow;
import com.godoytomas.mierp.modules.automation.ReglaWorkflowRepository;
import com.godoytomas.mierp.modules.automation.WebhookSubscripcion;
import com.godoytomas.mierp.modules.automation.WebhookSubscripcionRepository;
import com.godoytomas.mierp.modules.finance.AsientoContable;
import com.godoytomas.mierp.modules.finance.AsientoContableRepository;
import com.godoytomas.mierp.modules.finance.ContabilidadService;
import com.godoytomas.mierp.modules.finance.CotizacionMoneda;
import com.godoytomas.mierp.modules.finance.CotizacionMonedaRepository;
import com.godoytomas.mierp.modules.finance.CuentaContable;
import com.godoytomas.mierp.modules.finance.MovimientoTesoreria;
import com.godoytomas.mierp.modules.finance.MovimientoTesoreriaRepository;
import com.godoytomas.mierp.modules.finance.RenglonAsiento;
import com.godoytomas.mierp.modules.hr.Empleado;
import com.godoytomas.mierp.modules.hr.EmpleadoRepository;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldo;
import com.godoytomas.mierp.modules.hr.LiquidacionSueldoRepository;
import com.godoytomas.mierp.modules.hr.RecursosHumanosService;
import com.godoytomas.mierp.modules.hr.RegistroAsistencia;
import com.godoytomas.mierp.modules.hr.RegistroAsistenciaRepository;
import com.godoytomas.mierp.modules.inventory.Deposito;
import com.godoytomas.mierp.modules.inventory.DepositoRepository;
import com.godoytomas.mierp.modules.inventory.ExistenciaStock;
import com.godoytomas.mierp.modules.inventory.ExistenciaStockRepository;
import com.godoytomas.mierp.modules.inventory.MovimientoStock;
import com.godoytomas.mierp.modules.inventory.MovimientoStockRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import com.godoytomas.mierp.modules.manufacturing.ComponenteBOM;
import com.godoytomas.mierp.modules.manufacturing.FormulaMaterialBOM;
import com.godoytomas.mierp.modules.manufacturing.FormulaMaterialBOMRepository;
import com.godoytomas.mierp.modules.manufacturing.OrdenProduccion;
import com.godoytomas.mierp.modules.manufacturing.OrdenProduccionRepository;
import com.godoytomas.mierp.modules.purchases.DetalleOrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompra;
import com.godoytomas.mierp.modules.purchases.OrdenCompraRepository;
import com.godoytomas.mierp.modules.purchases.Proveedor;
import com.godoytomas.mierp.modules.purchases.ProveedorRepository;
import com.godoytomas.mierp.modules.sales.Cliente;
import com.godoytomas.mierp.modules.sales.ClienteRepository;
import com.godoytomas.mierp.modules.sales.ComprobanteVenta;
import com.godoytomas.mierp.modules.sales.ComprobanteVentaRepository;
import com.godoytomas.mierp.modules.sales.DetalleComprobanteVenta;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final ConfiguradorModulosService configuradorModulos;
    private final DepositoRepository depositoRepository;
    private final ProductoRepository productoRepository;
    private final ExistenciaStockRepository existenciaStockRepository;
    private final MovimientoStockRepository movimientoStockRepository;
    private final ClienteRepository clienteRepository;
    private final ComprobanteVentaRepository comprobanteVentaRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraRepository ordenCompraRepository;
    private final ContabilidadService contabilidadService;
    private final AsientoContableRepository asientoContableRepository;
    private final MovimientoTesoreriaRepository movimientoTesoreriaRepository;
    private final CotizacionMonedaRepository cotizacionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final LiquidacionSueldoRepository liquidacionSueldoRepository;
    private final RegistroAsistenciaRepository asistenciaRepository;
    private final RecursosHumanosService recursosHumanosService;
    private final FormulaMaterialBOMRepository formulaBomRepository;
    private final OrdenProduccionRepository ordenProduccionRepository;
    private final ReglaWorkflowRepository workflowRepository;
    private final WebhookSubscripcionRepository webhookRepository;
    private final EventoOutboxRepository outboxRepository;
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;
    private final RegistroAuditoriaRepository auditoriaRepository;
    private final MetricaEvolucionMensualRepository evolucionRepository;
    private final ObjetivoEstrategicoOKRRepository okrRepository;
    private final BovedaCriptograficaService bovedaService;
    private final SelloCriptograficoRepository selloRepository;
    private final AprobacionProcesoCriticoRepository aprobacionProcesoRepository;
    private final ProyectoServicioRepository proyectoServicioRepository;
    private final CajaPosTurnoRepository cajaPosTurnoRepository;
    private final HojaRutaEntregaRepository hojaRutaEntregaRepository;
    private final DecisionEstrategicaRepository decisionEstrategicaRepository;
    private final SeguimientoEnvioRepository seguimientoEnvioRepository;

    public DataSeeder(EmpresaRepository empresaRepository,
                      SucursalRepository sucursalRepository,
                      ConfiguradorModulosService configuradorModulos,
                      DepositoRepository depositoRepository,
                      ProductoRepository productoRepository,
                      ExistenciaStockRepository existenciaStockRepository,
                      MovimientoStockRepository movimientoStockRepository,
                      ClienteRepository clienteRepository,
                      ComprobanteVentaRepository comprobanteVentaRepository,
                      ProveedorRepository proveedorRepository,
                      OrdenCompraRepository ordenCompraRepository,
                      ContabilidadService contabilidadService,
                      AsientoContableRepository asientoContableRepository,
                      MovimientoTesoreriaRepository movimientoTesoreriaRepository,
                      CotizacionMonedaRepository cotizacionRepository,
                      EmpleadoRepository empleadoRepository,
                      LiquidacionSueldoRepository liquidacionSueldoRepository,
                      RegistroAsistenciaRepository asistenciaRepository,
                      RecursosHumanosService recursosHumanosService,
                      FormulaMaterialBOMRepository formulaBomRepository,
                      OrdenProduccionRepository ordenProduccionRepository,
                      ReglaWorkflowRepository workflowRepository,
                      WebhookSubscripcionRepository webhookRepository,
                      EventoOutboxRepository outboxRepository,
                      RolRepository rolRepository,
                      UsuarioRepository usuarioRepository,
                      PasswordEncoder passwordEncoder,
                      AuditoriaService auditoriaService,
                      RegistroAuditoriaRepository auditoriaRepository,
                      MetricaEvolucionMensualRepository evolucionRepository,
                      ObjetivoEstrategicoOKRRepository okrRepository,
                      BovedaCriptograficaService bovedaService,
                      SelloCriptograficoRepository selloRepository,
                      AprobacionProcesoCriticoRepository aprobacionProcesoRepository,
                      ProyectoServicioRepository proyectoServicioRepository,
                      CajaPosTurnoRepository cajaPosTurnoRepository,
                      HojaRutaEntregaRepository hojaRutaEntregaRepository,
                      DecisionEstrategicaRepository decisionEstrategicaRepository,
                      SeguimientoEnvioRepository seguimientoEnvioRepository) {
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.configuradorModulos = configuradorModulos;
        this.depositoRepository = depositoRepository;
        this.productoRepository = productoRepository;
        this.existenciaStockRepository = existenciaStockRepository;
        this.movimientoStockRepository = movimientoStockRepository;
        this.clienteRepository = clienteRepository;
        this.comprobanteVentaRepository = comprobanteVentaRepository;
        this.proveedorRepository = proveedorRepository;
        this.ordenCompraRepository = ordenCompraRepository;
        this.contabilidadService = contabilidadService;
        this.asientoContableRepository = asientoContableRepository;
        this.movimientoTesoreriaRepository = movimientoTesoreriaRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.empleadoRepository = empleadoRepository;
        this.liquidacionSueldoRepository = liquidacionSueldoRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.recursosHumanosService = recursosHumanosService;
        this.formulaBomRepository = formulaBomRepository;
        this.ordenProduccionRepository = ordenProduccionRepository;
        this.workflowRepository = workflowRepository;
        this.webhookRepository = webhookRepository;
        this.outboxRepository = outboxRepository;
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
        this.auditoriaRepository = auditoriaRepository;
        this.evolucionRepository = evolucionRepository;
        this.okrRepository = okrRepository;
        this.bovedaService = bovedaService;
        this.selloRepository = selloRepository;
        this.aprobacionProcesoRepository = aprobacionProcesoRepository;
        this.proyectoServicioRepository = proyectoServicioRepository;
        this.cajaPosTurnoRepository = cajaPosTurnoRepository;
        this.hojaRutaEntregaRepository = hojaRutaEntregaRepository;
        this.decisionEstrategicaRepository = decisionEstrategicaRepository;
        this.seguimientoEnvioRepository = seguimientoEnvioRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Tenant 1: PyME Comercial en Posadas
        Empresa pyme = empresaRepository.findByCuit("30-71548921-4").orElseGet(() -> {
            Empresa nueva = Empresa.builder()
                    .razonSocial("Comercial Posadas S.R.L.")
                    .nombreFantasia("Posadas Tech")
                    .cuit("30-71548921-4")
                    .condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .tamano(Empresa.TamanoEmpresa.PYME)
                    .tienePuntoDeVenta(true)
                    .manejaStock(true)
                    .realizaManufactura(false)
                    .tieneEmpleados(true)
                    .tieneFlotaPropia(false)
                    .requiereContabilidadFormal(false)
                    .fechaAlta(LocalDateTime.now())
                    .build();
            configuradorModulos.autoconfigurarModulos(nueva);
            return empresaRepository.save(nueva);
        });

        // 2. Tenant 2: Gran Empresa Industrial con los 66/66 módulos activos
        Empresa industrial = empresaRepository.findByCuit("30-68991234-9").orElseGet(() -> {
            Empresa nueva = Empresa.builder()
                    .razonSocial("Industrias Metalúrgicas del NEA S.A.")
                    .nombreFantasia("MetalNEA")
                    .cuit("30-68991234-9")
                    .condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .tamano(Empresa.TamanoEmpresa.GRAN_EMPRESA)
                    .tienePuntoDeVenta(true)
                    .manejaStock(true)
                    .realizaManufactura(true)
                    .tieneEmpleados(true)
                    .tieneFlotaPropia(true)
                    .requiereContabilidadFormal(true)
                    .fechaAlta(LocalDateTime.now())
                    .build();
            configuradorModulos.autoconfigurarModulos(nueva);
            return empresaRepository.save(nueva);
        });

        // Asegurar Vertical, Plan y módulos actualizados en ambas empresas
        boolean pymeCambio = false;
        if (pyme.getVertical() == null) {
            pyme.setVertical(Empresa.VerticalEmpresa.COMERCIO_RETAIL);
            pymeCambio = true;
        }
        if (pyme.getPlanComercial() == null) {
            pyme.setPlanComercial(Empresa.PlanComercial.PRO);
            pymeCambio = true;
        }
        if (!pyme.getModulosActivos().contains(CodigoModulo.M59_SEGURIDAD_AVANZADA)) {
            configuradorModulos.autoconfigurarModulos(pyme);
            pymeCambio = true;
        }
        if (pymeCambio) {
            pyme = empresaRepository.save(pyme);
        }

        boolean indCambio = false;
        if (industrial.getVertical() == null) {
            industrial.setVertical(Empresa.VerticalEmpresa.INDUSTRIA_MANUFACTURA);
            indCambio = true;
        }
        if (industrial.getPlanComercial() == null) {
            industrial.setPlanComercial(Empresa.PlanComercial.ENTERPRISE_AI);
            indCambio = true;
        }
        if (industrial.getModulosActivos().contains(CodigoModulo.M64_APLICACION_MOVIL)
                || industrial.getModulosActivos().size() < 60) {
            configuradorModulos.autoconfigurarModulos(industrial);
            indCambio = true;
        }
        if (indCambio) {
            industrial = empresaRepository.save(industrial);
        }

        // 3. Sembrar 2-3 ejemplos completos de CADA módulo y documento para ambas empresas (100% idempotente)
        sembrarTodoParaEmpresa(pyme, "posadastech.com.ar", new BigDecimal("1850000.00"), 141L);
        sembrarTodoParaEmpresa(industrial, "metalnea.com.ar", new BigDecimal("4200000.00"), 241L);
    }

    private void sembrarTodoParaEmpresa(Empresa emp, String dominioEmail, BigDecimal netoBase, Long nroBase) {
        // Fast-path de arranque ultrarrápido para Filess.io: si la empresa ya fue sembrada con todos los módulos v3,
        // solo verificamos que la clave Ed25519 esté vigente y salteamos las ~40 queries idempotentes redundantes.
        boolean yaSembradaCompleta = usuarioRepository.findByEmpresaIdAndEmail(emp.getId(), "cfo@" + dominioEmail).isPresent()
                && !proyectoServicioRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(emp.getId()).isEmpty()
                && selloRepository.countByEmpresaId(emp.getId()) > 0;
        if (yaSembradaCompleta) {
            boolean claveVigente = selloRepository.findTopByEmpresaIdOrderByIdDesc(emp.getId())
                    .map(s -> bovedaService.getPublicKeyFingerprint().equals(s.getClavePublicaFingerprint()))
                    .orElse(false);
            if (!claveVigente) {
                bovedaService.migrarSiCambioClaveMaestra(emp.getId());
            }
            if (decisionEstrategicaRepository.countByEmpresaId(emp.getId()) == 0) {
                sembrarDecisionesEstrategicas(emp, dominioEmail, netoBase);
            }
            if (seguimientoEnvioRepository.countByEmpresaId(emp.getId()) < 6) {
                sembrarSeguimientosEnvios(emp, dominioEmail);
            }
            return;
        }

        // --- A. SUCURSALES (2 ejemplos) ---
        List<Sucursal> sucursales = sembrarSucursales(emp);
        Sucursal sucCentral = sucursales.get(0);
        Sucursal sucSecundaria = sucursales.size() > 1 ? sucursales.get(1) : sucCentral;

        // --- B. DEPÓSITOS (2 ejemplos) ---
        List<Deposito> depositos = sembrarDepositos(emp, sucCentral, sucSecundaria);
        Deposito depCentral = depositos.get(0);
        Deposito depPlanta = depositos.size() > 1 ? depositos.get(1) : depCentral;

        // --- C. PRODUCTOS (3-4 ejemplos) + EXISTENCIAS DE STOCK + KARDEX ---
        List<Producto> productos = sembrarProductos(emp);
        sembrarStockYMovimientos(emp, productos, depCentral, depPlanta);

        // --- D. CLIENTES (3 ejemplos) + COMPROBANTES DE VENTA ARCA (3 ejemplos) ---
        List<Cliente> clientes = sembrarClientes(emp);
        sembrarVentas(emp, sucCentral, sucSecundaria, clientes, productos, netoBase, nroBase);

        // --- E. PROVEEDORES (3 ejemplos) + ÓRDENES DE COMPRA (3 ejemplos) ---
        List<Proveedor> proveedores = sembrarProveedores(emp);
        sembrarOrdenesCompra(emp, sucCentral, depCentral, proveedores, productos);

        // --- F. FINANZAS: PLAN DE CUENTAS, LIBRO DIARIO (3), TESORERÍA (3), COTIZACIONES USD (3) ---
        sembrarFinanzas(emp, sucCentral, clientes.get(0), proveedores.get(0), netoBase);

        // --- G. RRHH: EMPLEADOS (3), ASISTENCIAS (3), LIQUIDACIONES DE SUELDO (3) ---
        sembrarRecursosHumanos(emp, sucCentral);

        // --- H. PRODUCCIÓN: FÓRMULAS BOM (2) + ÓRDENES DE PRODUCCIÓN (3) (solo si realiza manufactura) ---
        if (emp.isRealizaManufactura()) {
            sembrarProduccion(emp, depCentral, depPlanta, productos);
        }

        // --- I. AUTOMATIZACIÓN: WORKFLOWS (3), WEBHOOKS (2), OUTBOX (3) ---
        sembrarAutomatizacion(emp);

        // --- J. SEGURIDAD (ROLES RBAC, USUARIOS JWT) & AUDITORÍA SHA-256 (3 bloques encadenados) ---
        sembrarSeguridadYAuditoria(emp, dominioEmail);

        // --- K. ANALÍTICA 360°: 6 MESES DE EVOLUCIÓN HISTÓRICA + 3 OBJETIVOS OKR ---
        sembrarEvolucionYOkrs(emp, netoBase);

        // --- L. BÓVEDA ZERO-TRUST: SELLADO Ed25519 DE DOCUMENTOS & PROCESOS CUATRO OJOS ---
        sembrarBovedaYProcesosCriticos(emp, dominioEmail);

        // --- M. HUB MULTI-VERTICAL FUTURISTA (PROYECTOS/ABONOS, CAJA POS 3.0, LOGÍSTICA POD Ed25519) ---
        sembrarVerticalesFuturistas(emp, dominioEmail);

        // --- N. DECISION INTELLIGENCE OS (DIARIO DE DECISIONES Ed25519) ---
        sembrarDecisionesEstrategicas(emp, dominioEmail, netoBase);

        // --- O. MIERP GEOTRACK (SEGUIMIENTO EN MAPA DE COMPRAS Y VENTAS) ---
        sembrarSeguimientosEnvios(emp, dominioEmail);
    }

    private void sembrarSeguimientosEnvios(Empresa emp, String dominioEmail) {
        String sufijoEmp = dominioEmail.startsWith("posadas") ? "01" : "02";
        String usr = "admin@" + dominioEmail;
        LocalDateTime ahora = LocalDateTime.now().withNano(0);

        // 1. CORREO (Venta hacia Buenos Aires, actualmente en Rosario)
        String cod1 = "MTRK-VTA-2027-" + sufijoEmp + "01";
        var opt1 = seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod1);
        if (opt1.isEmpty()) {
            double dist1Total = Math.round(SeguimientoEnvioService.haversineKm(-27.3671, -55.8961, -34.6037, -58.3816) * 10.0) / 10.0;
            double dist1Rest = Math.round(SeguimientoEnvioService.haversineKm(-32.9442, -60.6505, -34.6037, -58.3816) * 10.0) / 10.0;
            SeguimientoEnvio e1 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod1).codigoCorreo("CA-AR-98451" + sufijoEmp + "01")
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.VENTA).modoTransporte(SeguimientoEnvio.ModoTransporte.CORREO)
                    .referenciaOperacion("FACTURA_A 0001-00000142").contraparteNombre("Distribuidora Litoral S.R.L.")
                    .correoOperador("CORREO_ARGENTINO").identificadorVehiculo("SUC-POSADAS-01").choferOOperador("Correo Argentino E-Commerce")
                    .descripcionCarga("2x Lectores QR + Repuestos Electrónicos").pesoKg(14.5)
                    .urlSeguimientoCorreo("https://www.correoargentino.com.ar/formularios/e-commerce")
                    .origenCiudad("Posadas, Misiones").origenLat(-27.3671).origenLng(-55.8961)
                    .destinoCiudad("Buenos Aires (CABA)").destinoLat(-34.6037).destinoLng(-58.3816)
                    .ubicacionActual("Rosario, Santa Fe").latitudActual(-32.9442).longitudActual(-60.6505)
                    .distanciaTotalKm(dist1Total).distanciaRestanteKm(dist1Rest).progresoPct(68)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).fechaEstimadaEntrega(LocalDate.now().plusDays(2))
                    .fechaCreacion(ahora.minusDays(2)).fechaUltimaActualizacion(ahora.minusHours(3)).build();
            e1.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e1).ubicacion("Posadas, Misiones").latitud(-27.3671).longitud(-55.8961)
                    .estado(SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO).descripcion("Imposición en sucursal Correo Argentino Posadas.").usuarioRegistro(usr).fechaHora(ahora.minusDays(2)).build());
            e1.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e1).ubicacion("Rosario, Santa Fe").latitud(-32.9442).longitud(-60.6505)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).descripcion("En viaje hacia Planta Buenos Aires (CABA).").usuarioRegistro(usr).fechaHora(ahora.minusHours(3)).build());
            seguimientoEnvioRepository.save(e1);
        } else if (opt1.get().getModoTransporte() == null) {
            SeguimientoEnvio ex = opt1.get();
            ex.setModoTransporte(SeguimientoEnvio.ModoTransporte.CORREO);
            ex.setIdentificadorVehiculo("SUC-POSADAS-01");
            ex.setChoferOOperador("Correo Argentino E-Commerce");
            ex.setDescripcionCarga("2x Lectores QR + Repuestos Electrónicos");
            ex.setPesoKg(14.5);
            seguimientoEnvioRepository.save(ex);
        }

        // 2. CAMION_TERCERO (Compra desde proveedor en Córdoba, actualmente en Resistencia)
        String cod2 = "MTRK-CMP-2027-" + sufijoEmp + "02";
        var opt2 = seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod2);
        if (opt2.isEmpty()) {
            double dist2Total = Math.round(SeguimientoEnvioService.haversineKm(-31.4201, -64.1888, -27.3671, -55.8961) * 10.0) / 10.0;
            double dist2Rest = Math.round(SeguimientoEnvioService.haversineKm(-27.4514, -58.9867, -27.3671, -55.8961) * 10.0) / 10.0;
            SeguimientoEnvio e2 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod2).codigoCorreo("AND-3600-884" + sufijoEmp)
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.COMPRA).modoTransporte(SeguimientoEnvio.ModoTransporte.CAMION_TERCERO)
                    .referenciaOperacion("OC-2026-0090").contraparteNombre("Mayorista Tecnológico Sur S.A.")
                    .correoOperador("EXPRESO_LITORAL").identificadorVehiculo("AF-889-KT (Semi 28t)").choferOOperador("Transportes Litoral — R. Ramírez")
                    .descripcionCarga("12x Pallets Mercadería Mayorista").pesoKg(4800.0)
                    .origenCiudad("Córdoba, Córdoba").origenLat(-31.4201).origenLng(-64.1888)
                    .destinoCiudad("Posadas, Misiones").destinoLat(-27.3671).destinoLng(-55.8961)
                    .ubicacionActual("Resistencia, Chaco").latitudActual(-27.4514).longitudActual(-58.9867)
                    .distanciaTotalKm(dist2Total).distanciaRestanteKm(dist2Rest).progresoPct(74)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA).fechaEstimadaEntrega(LocalDate.now().plusDays(1))
                    .fechaCreacion(ahora.minusDays(3)).fechaUltimaActualizacion(ahora.minusHours(2)).build();
            e2.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e2).ubicacion("Córdoba, Córdoba").latitud(-31.4201).longitud(-64.1888)
                    .estado(SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO).descripcion("Carga precintada en depósito proveedor Córdoba.").usuarioRegistro(usr).fechaHora(ahora.minusDays(3)).build());
            e2.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e2).ubicacion("Resistencia, Chaco").latitud(-27.4514).longitud(-58.9867)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA).descripcion("Cruce puente Chaco-Corrientes rumbo a Posadas.").usuarioRegistro(usr).fechaHora(ahora.minusHours(2)).build());
            seguimientoEnvioRepository.save(e2);
        } else if (opt2.get().getModoTransporte() == null) {
            SeguimientoEnvio ex = opt2.get();
            ex.setModoTransporte(SeguimientoEnvio.ModoTransporte.CAMION_TERCERO);
            ex.setCorreoOperador("EXPRESO_LITORAL");
            ex.setIdentificadorVehiculo("AF-889-KT (Semi 28t)");
            ex.setChoferOOperador("Transportes Litoral — R. Ramírez");
            ex.setDescripcionCarga("12x Pallets Mercadería Mayorista");
            ex.setPesoKg(4800.0);
            seguimientoEnvioRepository.save(ex);
        }

        // 3. CORREO ENTREGADO (Venta en Puerto Iguazú con firma Ed25519)
        String cod3 = "MTRK-VTA-2027-" + sufijoEmp + "03";
        var opt3 = seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod3);
        if (opt3.isEmpty()) {
            double dist3Total = Math.round(SeguimientoEnvioService.haversineKm(-27.3671, -55.8961, -25.5991, -54.5735) * 10.0) / 10.0;
            String sigPod = bovedaService.firmarEd25519(emp.getId() + "|TRACK_POD|" + cod3 + "|OCA-774129" + sufijoEmp);
            SeguimientoEnvio e3 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod3).codigoCorreo("OCA-774129" + sufijoEmp)
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.VENTA).modoTransporte(SeguimientoEnvio.ModoTransporte.CORREO)
                    .referenciaOperacion("FACTURA_A 0001-00000143").contraparteNombre("Constructora Misiones S.A.")
                    .correoOperador("OCA").identificadorVehiculo("OCA-MISIONES").choferOOperador("OCA Express")
                    .descripcionCarga("Insumos y Equipamiento Técnico").pesoKg(18.0)
                    .origenCiudad("Posadas, Misiones").origenLat(-27.3671).origenLng(-55.8961)
                    .destinoCiudad("Puerto Iguazú, Misiones").destinoLat(-25.5991).destinoLng(-54.5735)
                    .ubicacionActual("Puerto Iguazú, Misiones").latitudActual(-25.5991).longitudActual(-54.5735)
                    .distanciaTotalKm(dist3Total).distanciaRestanteKm(0.0).progresoPct(100)
                    .estado(SeguimientoEnvio.EstadoEnvio.ENTREGADO).fechaEstimadaEntrega(LocalDate.now().minusDays(1))
                    .receptorNombreDni("Laura Gómez (DNI 35.812.440)").firmaEntregaEd25519(sigPod)
                    .fechaCreacion(ahora.minusDays(4)).fechaUltimaActualizacion(ahora.minusDays(1)).build();
            e3.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e3).ubicacion("Puerto Iguazú, Misiones").latitud(-25.5991).longitud(-54.5735)
                    .estado(SeguimientoEnvio.EstadoEnvio.ENTREGADO).descripcion("Entregado conforme con firma criptográfica Ed25519.").usuarioRegistro(usr).fechaHora(ahora.minusDays(1)).build());
            seguimientoEnvioRepository.save(e3);
        } else if (opt3.get().getModoTransporte() == null) {
            SeguimientoEnvio ex = opt3.get();
            ex.setModoTransporte(SeguimientoEnvio.ModoTransporte.CORREO);
            ex.setIdentificadorVehiculo("OCA-MISIONES");
            ex.setChoferOOperador("OCA Express");
            ex.setDescripcionCarga("Insumos y Equipamiento Técnico");
            ex.setPesoKg(18.0);
            seguimientoEnvioRepository.save(ex);
        }

        // 4. AVION (Compra internacional urgente Miami MIA -> Ezeiza EZE -> Posadas PSS)
        String cod4 = "MTRK-CMP-AIR-2027-" + sufijoEmp + "04";
        if (seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod4).isEmpty()) {
            double dist4Total = Math.round(SeguimientoEnvioService.haversineKm(25.7959, -80.2870, -27.3858, -55.9707) * 10.0) / 10.0;
            double dist4Rest = Math.round(SeguimientoEnvioService.haversineKm(-34.8222, -58.5358, -27.3858, -55.9707) * 10.0) / 10.0;
            SeguimientoEnvio e4 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod4).codigoCorreo("AWB-044-8821" + sufijoEmp)
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.COMPRA).modoTransporte(SeguimientoEnvio.ModoTransporte.AVION)
                    .referenciaOperacion("OC-IMP-2027-014").contraparteNombre("Global Silicon Supply Corp. (USA)")
                    .correoOperador("AEROLINEAS_CARGO").identificadorVehiculo("Vuelo AR-1305 / AWB-044").choferOOperador("Aerolíneas Argentinas Cargo")
                    .descripcionCarga("Servidores Rack & Placas Electrónicas Urgentes").pesoKg(220.0).volumenM3(1.8)
                    .origenCiudad("Aeropuerto Miami (MIA), EE.UU.").origenLat(25.7959).origenLng(-80.2870)
                    .destinoCiudad("Aeropuerto Posadas (PSS)").destinoLat(-27.3858).destinoLng(-55.9707)
                    .ubicacionActual("Aeropuerto Ezeiza (EZE), Bs.As.").latitudActual(-34.8222).longitudActual(-58.5358)
                    .distanciaTotalKm(dist4Total).distanciaRestanteKm(dist4Rest).progresoPct(84)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).fechaEstimadaEntrega(LocalDate.now().plusDays(1))
                    .fechaCreacion(ahora.minusDays(2)).fechaUltimaActualizacion(ahora.minusHours(4)).build();
            e4.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e4).ubicacion("Aeropuerto Miami (MIA), EE.UU.").latitud(25.7959).longitud(-80.2870)
                    .estado(SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO).descripcion("Despegue carga aérea MIA con guía AWB verificada.").usuarioRegistro(usr).fechaHora(ahora.minusDays(2)).build());
            e4.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e4).ubicacion("Aeropuerto Ezeiza (EZE), Bs.As.").latitud(-34.8222).longitud(-58.5358)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).descripcion("Liberación aduanera en Ezeiza; embarcando tramo doméstico a PSS.").usuarioRegistro(usr).fechaHora(ahora.minusHours(4)).build());
            seguimientoEnvioRepository.save(e4);
        }

        // 5. BARCO (Compra marítimo-fluvial Contenedor 40ft Puerto Santos -> Puerto Buenos Aires -> Puerto Posadas Hidrovía)
        String cod5 = "MTRK-CMP-MAR-2027-" + sufijoEmp + "05";
        if (seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod5).isEmpty()) {
            double dist5Total = Math.round(SeguimientoEnvioService.haversineKm(-23.9608, -46.3040, -27.3480, -55.8810) * 10.0) / 10.0;
            double dist5Rest = Math.round(SeguimientoEnvioService.haversineKm(-32.9587, -60.6250, -27.3480, -55.8810) * 10.0) / 10.0;
            SeguimientoEnvio e5 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod5).codigoCorreo("BL-MSCU-7419" + sufijoEmp)
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.COMPRA).modoTransporte(SeguimientoEnvio.ModoTransporte.BARCO)
                    .referenciaOperacion("OC-MAR-2027-008").contraparteNombre("Siderúrgica Paulista Ltda. (Brasil)")
                    .correoOperador("MSC_HIDROVIA").identificadorVehiculo("Contenedor MSCU-482910-7 (40ft)").choferOOperador("Naviera MSC / Barcaza Paraná #4")
                    .descripcionCarga("18 Tn Bobinas Acero Laminado + Materia Prima").pesoKg(18000.0).volumenM3(28.0)
                    .origenCiudad("Puerto Santos, Brasil").origenLat(-23.9608).origenLng(-46.3040)
                    .destinoCiudad("Puerto Posadas (Hidrovía)").destinoLat(-27.3480).destinoLng(-55.8810)
                    .ubicacionActual("Puerto Rosario (Hidrovía)").latitudActual(-32.9587).longitudActual(-60.6250)
                    .distanciaTotalKm(dist5Total).distanciaRestanteKm(dist5Rest).progresoPct(62)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).fechaEstimadaEntrega(LocalDate.now().plusDays(3))
                    .fechaCreacion(ahora.minusDays(6)).fechaUltimaActualizacion(ahora.minusHours(5)).build();
            e5.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e5).ubicacion("Puerto Santos, Brasil").latitud(-23.9608).longitud(-46.3040)
                    .estado(SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO).descripcion("Zarpado buque portacontenedores desde Santos (B/L emitido).").usuarioRegistro(usr).fechaHora(ahora.minusDays(6)).build());
            e5.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e5).ubicacion("Puerto Buenos Aires (TRP)").latitud(-34.5880).longitud(-58.3680)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).descripcion("Trasbordo a barcaza fluvial Hidrovía Paraná.").usuarioRegistro(usr).fechaHora(ahora.minusDays(2)).build());
            e5.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e5).ubicacion("Puerto Rosario (Hidrovía)").latitud(-32.9587).longitud(-60.6250)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_TRANSITO).descripcion("Navegando aguas arriba rumbo a Puerto Posadas.").usuarioRegistro(usr).fechaHora(ahora.minusHours(5)).build());
            seguimientoEnvioRepository.save(e5);
        }

        // 6. CAMION_PROPIO (Venta regional con flota propia de la empresa: Posadas -> Oberá -> Eldorado)
        String cod6 = "MTRK-VTA-FLP-2027-" + sufijoEmp + "06";
        if (seguimientoEnvioRepository.findByCodigoInternoIgnoreCase(cod6).isEmpty()) {
            double dist6Total = Math.round(SeguimientoEnvioService.haversineKm(-27.3671, -55.8961, -26.4084, -54.6246) * 10.0) / 10.0;
            double dist6Rest = Math.round(SeguimientoEnvioService.haversineKm(-27.4871, -55.1199, -26.4084, -54.6246) * 10.0) / 10.0;
            SeguimientoEnvio e6 = SeguimientoEnvio.builder()
                    .empresa(emp).codigoInterno(cod6).codigoCorreo("RTO-FP-2027-" + sufijoEmp + "06")
                    .tipoOperacion(SeguimientoEnvio.TipoOperacion.VENTA).modoTransporte(SeguimientoEnvio.ModoTransporte.CAMION_PROPIO)
                    .referenciaOperacion("FACTURA_A 0001-00000144").contraparteNombre("Aserradero Alto Paraná S.R.L.")
                    .correoOperador("FLOTA_PROPIA").identificadorVehiculo("Iveco Daily #2 · Patente AG-412-MN").choferOOperador("Carlos Benítez (Chofer Planta)")
                    .descripcionCarga("Estructuras Metálicas y Tableros Industriales").pesoKg(2650.0).volumenM3(9.5)
                    .origenCiudad("Posadas, Misiones").origenLat(-27.3671).origenLng(-55.8961)
                    .destinoCiudad("Eldorado, Misiones").destinoLat(-26.4084).destinoLng(-54.6246)
                    .ubicacionActual("Oberá, Misiones").latitudActual(-27.4871).longitudActual(-55.1199)
                    .distanciaTotalKm(dist6Total).distanciaRestanteKm(dist6Rest).progresoPct(52)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA).fechaEstimadaEntrega(LocalDate.now())
                    .fechaCreacion(ahora.minusHours(5)).fechaUltimaActualizacion(ahora.minusMinutes(45)).build();
            e6.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e6).ubicacion("Posadas, Misiones").latitud(-27.3671).longitud(-55.8961)
                    .estado(SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO).descripcion("Salida de Casa Central Posadas con hoja de ruta interna.").usuarioRegistro(usr).fechaHora(ahora.minusHours(5)).build());
            e6.getEventos().add(EventoSeguimientoEnvio.builder().seguimiento(e6).ubicacion("Oberá, Misiones").latitud(-27.4871).longitud(-55.1199)
                    .estado(SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA).descripcion("Parada técnica Oberá · GPS vehículo activo rumbo a Eldorado.").usuarioRegistro(usr).fechaHora(ahora.minusMinutes(45)).build());
            seguimientoEnvioRepository.save(e6);
        }
    }

    private void sembrarDecisionesEstrategicas(Empresa emp, String dominioEmail, BigDecimal netoBase) {
        if (decisionEstrategicaRepository.countByEmpresaId(emp.getId()) > 0) {
            return;
        }
        String autor = "admin@" + dominioEmail;
        LocalDateTime hace18Dias = LocalDateTime.now().minusDays(18).withNano(0);
        LocalDateTime hace4Dias = LocalDateTime.now().minusDays(4).withNano(0);

        BigDecimal baseVentas1 = netoBase.multiply(new BigDecimal("0.82")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal impacto1 = netoBase.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        String sig1 = bovedaService.firmarEd25519(emp.getId() + "|DECISION|Indexacion Dinamica USD-MEP|PRECIOS|" + impacto1 + "|" + baseVentas1);

        decisionEstrategicaRepository.save(DecisionEstrategica.builder()
                .empresa(emp)
                .titulo("Indexación dinámica de precios y tope 12% en Deal Advisor")
                .categoria("PRECIOS")
                .hipotesisContexto("Evitar erosión de márgenes frente a inflación mensual exigiendo validación automática en ventas con descuento superior al 12%.")
                .impactoEsperadoArs(impacto1)
                .responsable("Dirección Comercial & Finanzas")
                .autorUsuario(autor)
                .baselineVentas(baseVentas1)
                .baselinePorCobrar(netoBase.multiply(new BigDecimal("0.42")).setScale(2, RoundingMode.HALF_UP))
                .baselineDeudaProveedores(netoBase.multiply(new BigDecimal("0.35")).setScale(2, RoundingMode.HALF_UP))
                .estado(DecisionEstrategica.EstadoDecision.EXITO_VALIDADO)
                .impactoRealMedidoArs(impacto1.multiply(new BigDecimal("1.12")).setScale(2, RoundingMode.HALF_UP))
                .resultadoPostMortem("Éxito validado (112.0% del objetivo). Margen bruto protegido y reducción de descuentos no autorizados.")
                .firmaEd25519(sig1)
                .fechaDecision(hace18Dias)
                .fechaEvaluacion(LocalDateTime.now().minusDays(2).withNano(0))
                .build());

        BigDecimal baseVentas2 = netoBase.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal impacto2 = netoBase.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
        String sig2 = bovedaService.firmarEd25519(emp.getId() + "|DECISION|Pronto Pago 4% Cuentas Corrientes|CREDITO|" + impacto2 + "|" + baseVentas2);

        decisionEstrategicaRepository.save(DecisionEstrategica.builder()
                .empresa(emp)
                .titulo("Campaña de pronto pago 4% para liberar cuentas corrientes")
                .categoria("CREDITO")
                .hipotesisContexto("Reducir DSO de cobranzas en 12 días ofreciendo bonificación acotada del 4% por transferencia en 48 hs y financiar stock crítico sin deuda bancaria.")
                .impactoEsperadoArs(impacto2)
                .responsable("ventas@" + dominioEmail)
                .autorUsuario(autor)
                .baselineVentas(baseVentas2)
                .baselinePorCobrar(netoBase.multiply(new BigDecimal("0.55")).setScale(2, RoundingMode.HALF_UP))
                .baselineDeudaProveedores(netoBase.multiply(new BigDecimal("0.38")).setScale(2, RoundingMode.HALF_UP))
                .estado(DecisionEstrategica.EstadoDecision.EN_CURSO)
                .firmaEd25519(sig2)
                .fechaDecision(hace4Dias)
                .build());
    }

    private void sembrarVerticalesFuturistas(Empresa emp, String dominioEmail) {
        if (proyectoServicioRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(emp.getId()).isEmpty()) {
            proyectoServicioRepository.save(ProyectoServicio.builder()
                    .empresa(emp)
                    .nombreProyecto("Implementación ERP + Integración E-Commerce")
                    .clienteNombre("Distribuidora Litoral S.R.L.")
                    .modalidad(ProyectoServicio.ModalidadFacturacion.PROYECTO_CERRADO)
                    .presupuestoAcordado(new BigDecimal("3400000.00"))
                    .horasImputadas(new BigDecimal("68.5"))
                    .costoHoraInterno(new BigDecimal("21000.00"))
                    .avancePorcentaje(72)
                    .indiceAjuste("USD_MEP")
                    .activo(true)
                    .build());
            proyectoServicioRepository.save(ProyectoServicio.builder()
                    .empresa(emp)
                    .nombreProyecto("Abono Mensual Soporte & Evolución Cloud")
                    .clienteNombre("Constructora Misiones S.A.")
                    .modalidad(ProyectoServicio.ModalidadFacturacion.ABONO_RECURRENTE)
                    .presupuestoAcordado(new BigDecimal("950000.00"))
                    .horasImputadas(new BigDecimal("18.0"))
                    .costoHoraInterno(new BigDecimal("18000.00"))
                    .avancePorcentaje(100)
                    .indiceAjuste("IPC")
                    .activo(true)
                    .build());
        }

        if (cajaPosTurnoRepository.findByEmpresaIdOrderByIdDesc(emp.getId()).isEmpty()) {
            cajaPosTurnoRepository.save(CajaPosTurno.builder()
                    .empresa(emp)
                    .cajero("ventas@" + dominioEmail)
                    .saldoApertura(new BigDecimal("85000.00"))
                    .totalVentasEfectivo(new BigDecimal("342500.00"))
                    .totalVentasDigitales(new BigDecimal("618900.00"))
                    .estado(CajaPosTurno.EstadoCaja.ABIERTA)
                    .fechaApertura(LocalDateTime.now().minusHours(4))
                    .build());
        }

        if (hojaRutaEntregaRepository.findByEmpresaIdOrderByIdDesc(emp.getId()).isEmpty()) {
            hojaRutaEntregaRepository.save(HojaRutaEntrega.builder()
                    .empresa(emp)
                    .codigoRuta("RUTA-NEA-01")
                    .destinatario("Distribuidora Litoral S.R.L.")
                    .direccionZona("Av. Uruguay 4120, Posadas")
                    .vehiculoChofer("Iveco Daily #2 — Carlos Benítez")
                    .kilometrosEstimados(new BigDecimal("18.50"))
                    .estado(HojaRutaEntrega.EstadoEntrega.EN_CAMINO)
                    .build());

            String podSig = bovedaService.firmarEd25519(emp.getId() + "|POD|RUTA-NEA-02|Constructora Misiones S.A.|Juan Silva DNI 34998123");
            hojaRutaEntregaRepository.save(HojaRutaEntrega.builder()
                    .empresa(emp)
                    .codigoRuta("RUTA-NEA-02")
                    .destinatario("Constructora Misiones S.A.")
                    .direccionZona("Parque Industrial Posadas Lote 14")
                    .vehiculoChofer("Sprinter #1 — Marcos Duarte")
                    .kilometrosEstimados(new BigDecimal("26.00"))
                    .estado(HojaRutaEntrega.EstadoEntrega.ENTREGADA_POD_ED25519)
                    .receptorDniNombre("Juan Silva (DNI 34.998.123)")
                    .firmaPodEd25519(podSig)
                    .fechaEntrega(LocalDateTime.now().minusHours(2))
                    .build());
        }
    }

    private void sembrarBovedaYProcesosCriticos(Empresa emp, String dominioEmail) {
        // Optimización arranque Filess.io: solo re-sella si está vacía o rotó la clave maestra Ed25519 HKDF
        bovedaService.migrarSiCambioClaveMaestra(emp.getId());

        if (aprobacionProcesoRepository.findByEmpresaIdOrderByIdDesc(emp.getId()).isEmpty()) {
            String adminEmail = "admin@" + dominioEmail;
            String cfoEmail = "cfo@" + dominioEmail;

            bovedaService.solicitarProcesoCritico(
                    emp.getId(),
                    "TRANSFERENCIA_ALTO_MONTO",
                    "Pago extraordinario de importación a proveedor Siderúrgica Sur S.A.",
                    new BigDecimal("4850000.00"),
                    adminEmail
            );

            AprobacionProcesoCritico aprobada = bovedaService.solicitarProcesoCritico(
                    emp.getId(),
                    "MODIFICACION_LIMITE_CREDITO",
                    "Ampliación límite de crédito Distribuidora Litoral S.R.L. a $7.500.000",
                    new BigDecimal("7500000.00"),
                    cfoEmail
            );
            bovedaService.decidirProcesoCuatroOjos(
                    emp.getId(), aprobada.getId(), adminEmail, "MiERP2026!", true,
                    "Aprobado con doble control gerencial y firma digital Ed25519"
            );
        }
    }

    private void sembrarEvolucionYOkrs(Empresa emp, BigDecimal netoBase) {
        // Dos ejercicios completos/semestrales (2025 vs 2026) para análisis interanual (YoY) en MiERP Vision Studio
        String[] periodos = {
                "2025-07", "2025-08", "2025-09", "2025-10", "2025-11", "2025-12",
                "2026-01", "2026-02", "2026-03", "2026-04", "2026-05", "2026-06",
                "2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12"
        };
        double[] factores = {
                0.50, 0.53, 0.56, 0.59, 0.63, 0.69,
                0.58, 0.61, 0.65, 0.68, 0.70, 0.75,
                0.72, 0.78, 0.85, 0.91, 0.96, 1.08
        };
        double[] inflaciones = {
                4.1, 3.9, 3.7, 3.6, 3.5, 3.4,
                3.4, 3.3, 3.2, 3.1, 3.1, 3.0,
                3.2, 3.0, 2.9, 2.7, 2.5, 2.4
        };
        int[] clientesMes = {
                11, 12, 13, 14, 15, 17,
                14, 15, 16, 17, 18, 20,
                18, 21, 24, 27, 31, 36
        };

        double base = netoBase.doubleValue() * 1.21;
        for (int i = 0; i < periodos.length; i++) {
            String per = periodos[i];
            if (evolucionRepository.findByEmpresaIdAndPeriodoAnioMes(emp.getId(), per).isEmpty()) {
                BigDecimal ventas = BigDecimal.valueOf(base * factores[i]).setScale(2, RoundingMode.HALF_UP);
                BigDecimal costos = ventas.multiply(new BigDecimal(per.startsWith("2025") ? "0.59" : "0.55")).setScale(2, RoundingMode.HALF_UP);
                BigDecimal fijos = BigDecimal.valueOf(base * (per.startsWith("2025") ? 0.15 : 0.17)).setScale(2, RoundingMode.HALF_UP);
                BigDecimal util = ventas.subtract(costos).subtract(fijos);
                BigDecimal margen = ventas.compareTo(BigDecimal.ZERO) > 0
                        ? util.multiply(new BigDecimal("100")).divide(ventas, 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                BigDecimal ticket = ventas.divide(BigDecimal.valueOf(clientesMes[i]), 2, RoundingMode.HALF_UP);

                evolucionRepository.save(MetricaEvolucionMensual.builder()
                        .empresa(emp).periodoAnioMes(per).ventasTotales(ventas).costosDirectos(costos)
                        .gastosOperativosFijos(fijos).utilidadNeta(util).margenNetoPct(margen)
                        .clientesActivos(clientesMes[i]).ticketPromedio(ticket)
                        .inflacionMensualPct(BigDecimal.valueOf(inflaciones[i])).build());
            }
        }

        List<ObjetivoEstrategicoOKR> okrs = okrRepository.findByEmpresaIdAndActivoTrueOrderByIdDesc(emp.getId());
        if (okrs.stream().noneMatch(o -> o.getTitulo().startsWith("Facturación Trimestral"))) {
            okrRepository.save(ObjetivoEstrategicoOKR.builder()
                    .empresa(emp).titulo("Facturación Trimestral Q4 2026")
                    .area(ObjetivoEstrategicoOKR.AreaEstrategica.VENTAS).trimestre("2026-Q4")
                    .valorMeta(BigDecimal.valueOf(base * 3.5).setScale(2, RoundingMode.HALF_UP))
                    .valorActual(BigDecimal.valueOf(base * 2.95).setScale(2, RoundingMode.HALF_UP))
                    .unidad("ARS").responsable("Dirección Comercial").activo(true).build());
        }
        if (okrs.stream().noneMatch(o -> o.getTitulo().startsWith("Margen Neto Operativo"))) {
            okrRepository.save(ObjetivoEstrategicoOKR.builder()
                    .empresa(emp).titulo("Margen Neto Operativo Sostenido")
                    .area(ObjetivoEstrategicoOKR.AreaEstrategica.FINANZAS).trimestre("2026-Q4")
                    .valorMeta(new BigDecimal("28.00")).valorActual(new BigDecimal("26.40"))
                    .unidad("%").responsable("Gerencia Financiera").activo(true).build());
        }
        if (okrs.stream().noneMatch(o -> o.getTitulo().startsWith("Crecimiento Cartera"))) {
            okrRepository.save(ObjetivoEstrategicoOKR.builder()
                    .empresa(emp).titulo("Crecimiento Cartera Clientes Activos")
                    .area(ObjetivoEstrategicoOKR.AreaEstrategica.CLIENTES).trimestre("2026-Q4")
                    .valorMeta(new BigDecimal("40")).valorActual(new BigDecimal("36"))
                    .unidad("UN").responsable("Equipo CRM & POS").activo(true).build());
        }
    }

    private List<Sucursal> sembrarSucursales(Empresa emp) {
        List<Sucursal> existentes = sucursalRepository.findByEmpresaId(emp.getId());
        boolean tieneSuc1 = existentes.stream().anyMatch(s -> "SUC-001".equals(s.getCodigo()));
        boolean tieneSuc2 = existentes.stream().anyMatch(s -> "SUC-002".equals(s.getCodigo()));

        if (!tieneSuc1) {
            sucursalRepository.save(Sucursal.builder()
                    .empresa(emp).codigo("SUC-001").nombre("Casa Central Posadas")
                    .direccion("Av. Mitre 1250").localidad("Posadas").provincia("Misiones")
                    .puntoVentaArca(1).esCasaMatriz(true).activa(true).build());
        }
        if (!tieneSuc2) {
            sucursalRepository.save(Sucursal.builder()
                    .empresa(emp).codigo("SUC-002")
                    .nombre(emp.isRealizaManufactura() ? "Planta Parque Industrial" : "Sucursal Oberá Centro")
                    .direccion(emp.isRealizaManufactura() ? "Parque Industrial Posadas Lote 14" : "Av. Libertad 840")
                    .localidad(emp.isRealizaManufactura() ? "Posadas" : "Oberá")
                    .provincia("Misiones").puntoVentaArca(2).esCasaMatriz(false).activa(true).build());
        }
        return sucursalRepository.findByEmpresaId(emp.getId());
    }

    private List<Deposito> sembrarDepositos(Empresa emp, Sucursal suc1, Sucursal suc2) {
        if (depositoRepository.findByEmpresaIdAndCodigo(emp.getId(), "DEP-CENTRAL").isEmpty()) {
            depositoRepository.save(Deposito.builder()
                    .empresa(emp).sucursal(suc1).codigo("DEP-CENTRAL")
                    .nombre("Depósito Central Posadas").permiteDespacho(true).activo(true).build());
        }
        if (depositoRepository.findByEmpresaIdAndCodigo(emp.getId(), "DEP-SECUNDARIO").isEmpty()) {
            depositoRepository.save(Deposito.builder()
                    .empresa(emp).sucursal(suc2).codigo("DEP-SECUNDARIO")
                    .nombre(emp.isRealizaManufactura() ? "Depósito Planta Terminados" : "Depósito Sucursal Oberá")
                    .permiteDespacho(true).activo(true).build());
        }
        return depositoRepository.findByEmpresaIdAndActivoTrue(emp.getId());
    }

    private List<Producto> sembrarProductos(Empresa emp) {
        String suf = "-" + emp.getId();
        if (productoRepository.findByEmpresaIdAndSku(emp.getId(), "INF-001" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("INF-001" + suf).codigoBarras("7790001000012")
                    .nombre("Servidor Rack Empresarial 32GB").descripcion("Servidor para infraestructura crítica")
                    .tipo(Producto.TipoProducto.MERCADERIA).unidadMedida("UN")
                    .costoReposicion(new BigDecimal("1450000.00")).precioVentaBase(new BigDecimal("2100000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("3.00"))
                    .controlaLote(true).activo(true).build());
        }
        if (productoRepository.findByEmpresaIdAndSku(emp.getId(), "INF-002" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("INF-002" + suf).codigoBarras("7790001000029")
                    .nombre("Lector Código de Barras Industrial QR").descripcion("Escáner láser inalámbrico para depósitos")
                    .tipo(Producto.TipoProducto.MERCADERIA).unidadMedida("UN")
                    .costoReposicion(new BigDecimal("48000.00")).precioVentaBase(new BigDecimal("82000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("10.00"))
                    .controlaLote(false).activo(true).build());
        }
        if (productoRepository.findByEmpresaIdAndSku(emp.getId(), "INS-003" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("INS-003" + suf).codigoBarras("7790001000036")
                    .nombre(emp.isRealizaManufactura() ? "Chapa Acero Inoxidable 304 2mm" : "Rollo Etiquetas Térmicas ARCA x1000")
                    .descripcion(emp.isRealizaManufactura() ? "Materia prima base para manufactura de gabinetes" : "Insumo operativo para etiquetado y despacho")
                    .tipo(Producto.TipoProducto.INSUMO)
                    .unidadMedida(emp.isRealizaManufactura() ? "KG" : "UN")
                    .costoReposicion(new BigDecimal("95000.00")).precioVentaBase(new BigDecimal("148000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("8.00"))
                    .controlaLote(emp.isRealizaManufactura()).activo(true).build());
        }
        if (productoRepository.findByEmpresaIdAndSku(emp.getId(), "MP-005" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("MP-005" + suf).codigoBarras("7790001000050")
                    .nombre(emp.isRealizaManufactura() ? "Perfil Estructural Galvanizado 40x40" : "Cableado Estructurado UTP Cat6 Bobina 305m")
                    .descripcion(emp.isRealizaManufactura() ? "Materia prima estructural para bastidores industriales" : "Insumo técnico para instalaciones empresariales")
                    .tipo(Producto.TipoProducto.INSUMO)
                    .unidadMedida(emp.isRealizaManufactura() ? "MT" : "UN")
                    .costoReposicion(new BigDecimal("62000.00")).precioVentaBase(new BigDecimal("98000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("15.00"))
                    .controlaLote(true).activo(true).build());
        }
        if (productoRepository.findByEmpresaIdAndSku(emp.getId(), "MP-006" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("MP-006" + suf).codigoBarras("7790001000067")
                    .nombre(emp.isRealizaManufactura() ? "Pintura Epoxi Industrial Horno Negro" : "Kit Empaque Anti-Estático & Embalaje")
                    .descripcion(emp.isRealizaManufactura() ? "Materia prima terminación superficial anticorrosiva" : "Insumo de embalaje y logística")
                    .tipo(Producto.TipoProducto.INSUMO)
                    .unidadMedida("KG")
                    .costoReposicion(new BigDecimal("34000.00")).precioVentaBase(new BigDecimal("56000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("20.00"))
                    .controlaLote(true).activo(true).build());
        }
        if (emp.isRealizaManufactura() && productoRepository.findByEmpresaIdAndSku(emp.getId(), "TER-004" + suf).isEmpty()) {
            productoRepository.save(Producto.builder()
                    .empresa(emp).sku("TER-004" + suf).codigoBarras("7790001000043")
                    .nombre("Gabinete Metálico Rack Industrial 42U").descripcion("Producto terminado de línea metalúrgica")
                    .tipo(Producto.TipoProducto.PRODUCTO_TERMINADO).unidadMedida("UN")
                    .costoReposicion(new BigDecimal("420000.00")).precioVentaBase(new BigDecimal("690000.00"))
                    .alicuotaIva(new BigDecimal("21.00")).stockMinimoAlerta(new BigDecimal("5.00"))
                    .controlaLote(true).activo(true).build());
        }
        return productoRepository.findByEmpresaIdAndActivoTrue(emp.getId());
    }

    private void sembrarStockYMovimientos(Empresa emp, List<Producto> productos, Deposito depCentral, Deposito depPlanta) {
        if (productos.isEmpty()) return;

        // Existencias: el 2do producto y MP-006 quedan en alerta de stock bajo para ver alertas reales en MiERP Vision / Materia Prima
        BigDecimal[] cantidades = {
                new BigDecimal("14.000"), new BigDecimal("2.000"), new BigDecimal("28.000"),
                new BigDecimal("42.000"), new BigDecimal("12.000"), new BigDecimal("9.000")
        };
        String[] ubicaciones = {
                "Pasillo A - Rack 1", "Pasillo B - Estante 3", "Sector Insumos C2",
                "Zona Materias Primas M1", "Zona Químicos/Pintura M2", "Zona Despacho D1"
        };

        for (int i = 0; i < productos.size(); i++) {
            Producto prod = productos.get(i);
            Deposito dep = (i == 3) ? depPlanta : depCentral;
            if (existenciaStockRepository.findByProductoIdAndDepositoId(prod.getId(), dep.getId()).isEmpty()) {
                existenciaStockRepository.save(ExistenciaStock.builder()
                        .producto(prod).deposito(dep)
                        .cantidadDisponible(cantidades[Math.min(i, cantidades.length - 1)])
                        .cantidadReservada(BigDecimal.ZERO)
                        .ubicacionPasilloEstante(ubicaciones[Math.min(i, ubicaciones.length - 1)])
                        .build());
            }
        }

        if (movimientoStockRepository.findByEmpresaIdOrderByFechaHoraDesc(emp.getId()).size() < 3) {
            Producto p0 = productos.get(0);
            Producto p1 = productos.size() > 1 ? productos.get(1) : p0;
            movimientoStockRepository.save(MovimientoStock.builder()
                    .empresa(emp).producto(p0).deposito(depCentral)
                    .tipo(MovimientoStock.TipoMovimiento.INGRESO_COMPRA)
                    .cantidad(new BigDecimal("15.000")).saldoResultante(new BigDecimal("15.000"))
                    .numeroLote("LOTE-2026-A1").comprobanteReferencia("OC-2026-0089")
                    .motivoObservacion("Ingreso inicial de mercadería conforme").usuarioResponsable("ADMIN")
                    .fechaHora(LocalDateTime.now().minusDays(6)).build());

            movimientoStockRepository.save(MovimientoStock.builder()
                    .empresa(emp).producto(p0).deposito(depCentral)
                    .tipo(MovimientoStock.TipoMovimiento.EGRESO_VENTA)
                    .cantidad(new BigDecimal("-1.000")).saldoResultante(new BigDecimal("14.000"))
                    .comprobanteReferencia("FAC-A-0001-00000141")
                    .motivoObservacion("Despacho automático por factura confirmada").usuarioResponsable("SISTEMA")
                    .fechaHora(LocalDateTime.now().minusDays(3)).build());

            movimientoStockRepository.save(MovimientoStock.builder()
                    .empresa(emp).producto(p1).deposito(depCentral)
                    .tipo(MovimientoStock.TipoMovimiento.AJUSTE_INVENTARIO_NEGATIVO)
                    .cantidad(new BigDecimal("-3.000")).saldoResultante(new BigDecimal("2.000"))
                    .comprobanteReferencia("AJ-2026-004")
                    .motivoObservacion("Control físico de inventario — stock en nivel crítico").usuarioResponsable("ADMIN")
                    .fechaHora(LocalDateTime.now().minusDays(1)).build());
        }
    }

    private List<Cliente> sembrarClientes(Empresa emp) {
        List<Cliente> actuales = clienteRepository.findByEmpresaIdAndActivoTrue(emp.getId());
        if (actuales.stream().noneMatch(c -> "30-71009988-2".equals(c.getDocumentoFiscal()))) {
            clienteRepository.save(Cliente.builder()
                    .empresa(emp).razonSocialNombre("Distribuidora Litoral S.R.L.")
                    .documentoFiscal("30-71009988-2").condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .email("compras@distribuidoralitoral.com.ar").telefono("3764-458900")
                    .direccion("Av. Uruguay 3420, Posadas")
                    .limiteCredito(new BigDecimal("5000000.00")).saldoCuentaCorriente(new BigDecimal("420000.00"))
                    .activo(true).build());
        }
        if (actuales.stream().noneMatch(c -> "30-71445566-8".equals(c.getDocumentoFiscal()))) {
            // Exposición > 75% del límite para disparar alerta real en el Radar de Anomalías IA
            clienteRepository.save(Cliente.builder()
                    .empresa(emp).razonSocialNombre("Supermercados Misiones S.A.")
                    .documentoFiscal("30-71445566-8").condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .email("pagos@supermisiones.com.ar").telefono("3764-421190")
                    .direccion("Ruta 12 Km 7, Posadas")
                    .limiteCredito(new BigDecimal("4500000.00")).saldoCuentaCorriente(new BigDecimal("3850000.00"))
                    .activo(true).build());
        }
        if (actuales.stream().noneMatch(c -> "20-32884411-5".equals(c.getDocumentoFiscal()))) {
            clienteRepository.save(Cliente.builder()
                    .empresa(emp).razonSocialNombre("Estudio Contable Duarte & Asoc.")
                    .documentoFiscal("20-32884411-5").condicionIva(Empresa.CondicionIva.MONOTRIBUTO)
                    .email("administracion@estudioduarte.com.ar").telefono("3755-401290")
                    .direccion("Calle Bolívar 1680, Posadas")
                    .limiteCredito(new BigDecimal("1200000.00")).saldoCuentaCorriente(new BigDecimal("145000.00"))
                    .activo(true).build());
        }
        return clienteRepository.findByEmpresaIdAndActivoTrue(emp.getId());
    }

    private void sembrarVentas(Empresa emp, Sucursal suc1, Sucursal suc2, List<Cliente> clientes,
                               List<Producto> productos, BigDecimal netoBase, Long nroBase) {
        List<ComprobanteVenta> existentes = comprobanteVentaRepository.findByEmpresaIdOrderByFechaEmisionDesc(emp.getId());
        if (existentes.size() >= 3 || clientes.isEmpty() || productos.isEmpty()) {
            return;
        }

        Cliente cli0 = clientes.get(0);
        Cliente cli1 = clientes.size() > 1 ? clientes.get(1) : cli0;
        Cliente cli2 = clientes.size() > 2 ? clientes.get(2) : cli0;
        Producto p0 = productos.get(0);
        Producto p1 = productos.size() > 1 ? productos.get(1) : p0;

        if (existentes.isEmpty()) {
            guardarComprobanteConItem(emp, suc1, cli0, p0, ComprobanteVenta.TipoComprobante.FACTURA_A,
                    1, nroBase, BigDecimal.ONE, netoBase, new BigDecimal("0.21"), "74192837461920", LocalDateTime.now().minusDays(5));
        }
        if (existentes.size() < 2) {
            guardarComprobanteConItem(emp, suc1, cli1, p1, ComprobanteVenta.TipoComprobante.FACTURA_B,
                    1, nroBase + 1, new BigDecimal("5"), new BigDecimal("410000.00"), new BigDecimal("0.21"), "74192837468831", LocalDateTime.now().minusDays(2));
        }
        if (existentes.size() < 3) {
            guardarComprobanteConItem(emp, suc2, cli2, p1, ComprobanteVenta.TipoComprobante.TICKET_POS,
                    2, nroBase + 2, new BigDecimal("2"), new BigDecimal("164000.00"), new BigDecimal("0.21"), "74192837469942", LocalDateTime.now().minusHours(8));
        }
    }

    private void guardarComprobanteConItem(Empresa emp, Sucursal suc, Cliente cli, Producto prod,
                                           ComprobanteVenta.TipoComprobante tipo, int pv, long nro,
                                           BigDecimal cant, BigDecimal neto, BigDecimal tasaIva,
                                           String cae, LocalDateTime fecha) {
        BigDecimal iva = neto.multiply(tasaIva).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = neto.add(iva).setScale(2, RoundingMode.HALF_UP);

        ComprobanteVenta comp = ComprobanteVenta.builder()
                .empresa(emp).sucursal(suc).cliente(cli).tipo(tipo)
                .puntoVenta(pv).numeroComprobante(nro)
                .subtotalNeto(neto).totalIva(iva).totalFinal(total)
                .caeArca(cae).vencimientoCaeArca(LocalDate.now().plusDays(10))
                .fechaEmision(fecha).build();

        DetalleComprobanteVenta det = DetalleComprobanteVenta.builder()
                .comprobante(comp).producto(prod).cantidad(cant)
                .precioUnitario(neto).porcentajeDescuento(BigDecimal.ZERO).subtotalLinea(neto).build();
        comp.getItems().add(det);
        comprobanteVentaRepository.save(comp);
    }

    private List<Proveedor> sembrarProveedores(Empresa emp) {
        List<Proveedor> actuales = proveedorRepository.findByEmpresaIdAndActivoTrue(emp.getId());
        if (actuales.stream().noneMatch(p -> "30-50123456-7".equals(p.getCuit()))) {
            proveedorRepository.save(Proveedor.builder()
                    .empresa(emp).razonSocial("Siderúrgica & Tecnología Sur S.A.")
                    .cuit("30-50123456-7").condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .nombreContacto("Ing. Martín Benítez").email("ventas@sidetech.com.ar")
                    .telefono("11-4589-2210").cbuAliasBancario("SIDETECH.SUR.MP")
                    .plazoPagoDias(30).calificacionDesempeno(5).saldoDeuda(new BigDecimal("185000.00"))
                    .activo(true).build());
        }
        if (actuales.stream().noneMatch(p -> "30-70987654-1".equals(p.getCuit()))) {
            proveedorRepository.save(Proveedor.builder()
                    .empresa(emp).razonSocial("Mayorista Tecnológico del Plata S.A.")
                    .cuit("30-70987654-1").condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .nombreContacto("Lic. Sofía Pereyra").email("corporativo@mayoristaplata.com.ar")
                    .telefono("11-5210-8834").cbuAliasBancario("MAYORISTA.PLATA.BNA")
                    .plazoPagoDias(45).calificacionDesempeno(4).saldoDeuda(new BigDecimal("310000.00"))
                    .activo(true).build());
        }
        if (actuales.stream().noneMatch(p -> "30-69442211-3".equals(p.getCuit()))) {
            // Calificación 2/5 para que aparezca en el Radar de Anomalías IA
            proveedorRepository.save(Proveedor.builder()
                    .empresa(emp).razonSocial("Insumos Logísticos NEA S.R.L.")
                    .cuit("30-69442211-3").condicionIva(Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                    .nombreContacto("Carlos Mendoza").email("pedidos@insumosnea.com.ar")
                    .telefono("3764-482200").cbuAliasBancario("INSUMOS.NEA.GALICIA")
                    .plazoPagoDias(15).calificacionDesempeno(2).saldoDeuda(new BigDecimal("95000.00"))
                    .activo(true).build());
        }
        return proveedorRepository.findByEmpresaIdAndActivoTrue(emp.getId());
    }

    private void sembrarOrdenesCompra(Empresa emp, Sucursal suc, Deposito dep, List<Proveedor> proveedores, List<Producto> productos) {
        List<OrdenCompra> existentesOc = ordenCompraRepository.findByEmpresaIdOrderByFechaCreacionDesc(emp.getId());
        if (proveedores.isEmpty() || productos.isEmpty()) {
            return;
        }
        Proveedor pr0 = proveedores.get(0);
        Proveedor pr1 = proveedores.size() > 1 ? proveedores.get(1) : pr0;
        Proveedor pr2 = proveedores.size() > 2 ? proveedores.get(2) : pr0;
        Producto p0 = productos.get(0);
        Producto p1 = productos.size() > 1 ? productos.get(1) : p0;
        Producto p2 = productos.size() > 2 ? productos.get(2) : p0;

        String oc1 = "OC-2026-0089-" + emp.getId();
        String oc2 = "OC-2026-0090-" + emp.getId();
        String oc3 = "OC-2026-0091-" + emp.getId();

        if (existentesOc.stream().noneMatch(o -> oc1.equals(o.getNumeroOrden()))) {
            guardarOrdenCompra(emp, suc, dep, pr0, p0, oc1,
                    OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA, new BigDecimal("2"), new BigDecimal("1450000.00"),
                    LocalDateTime.now().minusDays(8), "Recepción conforme con control de calidad OK");
        }
        if (existentesOc.stream().noneMatch(o -> oc2.equals(o.getNumeroOrden()))) {
            guardarOrdenCompra(emp, suc, dep, pr1, p1, oc2,
                    OrdenCompra.EstadoOrden.APROBADA, new BigDecimal("15"), new BigDecimal("48000.00"),
                    LocalDateTime.now().minusDays(3), "Aprobada por Gerencia de Compras — en tránsito");
        }
        if (existentesOc.stream().noneMatch(o -> oc3.equals(o.getNumeroOrden()))) {
            guardarOrdenCompra(emp, suc, dep, pr2, p2, oc3,
                    OrdenCompra.EstadoOrden.PENDIENTE_AUTORIZACION, new BigDecimal("10"), new BigDecimal("95000.00"),
                    LocalDateTime.now().minusHours(5), "Pendiente autorización presupuestaria");
        }
    }

    private void guardarOrdenCompra(Empresa emp, Sucursal suc, Deposito dep, Proveedor prov, Producto prod,
                                    String nroOrden, OrdenCompra.EstadoOrden estado, BigDecimal cant,
                                    BigDecimal costo, LocalDateTime fecha, String obs) {
        BigDecimal total = cant.multiply(costo);
        OrdenCompra oc = OrdenCompra.builder()
                .empresa(emp).sucursal(suc).proveedor(prov).depositoDestino(dep)
                .numeroOrden(nroOrden).estado(estado)
                .fechaEntregaEstimada(LocalDate.now().plusDays(5))
                .totalEstimado(total).usuarioAutorizador("ADMIN")
                .observacionesRecepcion(obs).fechaCreacion(fecha)
                .fechaRecepcion(estado == OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA ? fecha.plusDays(2) : null)
                .build();

        DetalleOrdenCompra det = DetalleOrdenCompra.builder()
                .ordenCompra(oc).producto(prod).cantidadPedida(cant)
                .cantidadRecibida(estado == OrdenCompra.EstadoOrden.RECIBIDA_COMPLETA ? cant : BigDecimal.ZERO)
                .costoUnitarioPactado(costo).subtotal(total).build();
        oc.getItems().add(det);
        ordenCompraRepository.save(oc);
    }

    private void sembrarFinanzas(Empresa emp, Sucursal suc, Cliente cli, Proveedor prov, BigDecimal netoBase) {
        // 1. Cotizaciones Bimoneda USD (3 tipos: BNA, MEP, CCL)
        List<CotizacionMoneda> cots = cotizacionRepository.findByEmpresaIdOrderByFechaVigenciaDesc(emp.getId());
        if (cots.stream().noneMatch(c -> "BNA_OFICIAL".equals(c.getTipoCambio()))) {
            cotizacionRepository.save(CotizacionMoneda.builder()
                    .empresa(emp).monedaOrigen("USD").monedaDestino("ARS").tipoCambio("BNA_OFICIAL")
                    .valorCompra(new BigDecimal("1120.00")).valorVenta(new BigDecimal("1160.00")).build());
        }
        if (cots.stream().noneMatch(c -> "MEP".equals(c.getTipoCambio()))) {
            cotizacionRepository.save(CotizacionMoneda.builder()
                    .empresa(emp).monedaOrigen("USD").monedaDestino("ARS").tipoCambio("MEP")
                    .valorCompra(new BigDecimal("1185.00")).valorVenta(new BigDecimal("1205.00")).build());
        }
        if (cots.stream().noneMatch(c -> "CCL".equals(c.getTipoCambio()))) {
            cotizacionRepository.save(CotizacionMoneda.builder()
                    .empresa(emp).monedaOrigen("USD").monedaDestino("ARS").tipoCambio("CCL")
                    .valorCompra(new BigDecimal("1200.00")).valorVenta(new BigDecimal("1225.00")).build());
        }

        // 2. Plan de Cuentas + 3 Asientos en Libro Diario (si tiene Contabilidad General)
        if (emp.getModulosActivos().contains(CodigoModulo.M26_CONTABILIDAD_GENERAL)) {
            CuentaContable ctaCaja = contabilidadService.obtenerOCrearCuenta(emp, "1.1.01.001", "Caja y Bancos Moneda Nacional", CuentaContable.TipoCuenta.ACTIVO);
            CuentaContable ctaDeudores = contabilidadService.obtenerOCrearCuenta(emp, "1.1.02.001", "Deudores por Ventas", CuentaContable.TipoCuenta.ACTIVO);
            CuentaContable ctaMerc = contabilidadService.obtenerOCrearCuenta(emp, "1.1.04.001", "Mercaderías e Insumos", CuentaContable.TipoCuenta.ACTIVO);
            CuentaContable ctaProv = contabilidadService.obtenerOCrearCuenta(emp, "2.1.01.001", "Proveedores Locales", CuentaContable.TipoCuenta.PASIVO);
            CuentaContable ctaIva = contabilidadService.obtenerOCrearCuenta(emp, "2.1.03.001", "IVA Débito Fiscal (ARCA)", CuentaContable.TipoCuenta.PASIVO);
            CuentaContable ctaVentas = contabilidadService.obtenerOCrearCuenta(emp, "4.1.01.001", "Ventas de Productos y Servicios", CuentaContable.TipoCuenta.INGRESO_RESULTADO_POSITIVO);

            List<AsientoContable> existentesAsientos = asientoContableRepository.findByEmpresaIdOrderByFechaContableDesc(emp.getId());
            if (existentesAsientos.stream().noneMatch(a -> "FAC-A-241".equals(a.getComprobanteOrigen()))) {
                BigDecimal iva = netoBase.multiply(new BigDecimal("0.21")).setScale(2, RoundingMode.HALF_UP);
                BigDecimal total = netoBase.add(iva).setScale(2, RoundingMode.HALF_UP);

                // Asiento 1: Venta con IVA
                AsientoContable a1 = AsientoContable.builder()
                        .empresa(emp).fechaContable(LocalDate.now().minusDays(5))
                        .concepto("Asiento automático Venta FACTURA_A 0001-00000241 (" + cli.getRazonSocialNombre() + ")")
                        .comprobanteOrigen("FAC-A-241").automatico(true)
                        .renglones(new ArrayList<>(List.of(
                                RenglonAsiento.builder().cuenta(ctaDeudores).debe(total).haber(BigDecimal.ZERO).leyenda("Deudor por venta").build(),
                                RenglonAsiento.builder().cuenta(ctaVentas).debe(BigDecimal.ZERO).haber(netoBase).leyenda("Ingreso neto venta").build(),
                                RenglonAsiento.builder().cuenta(ctaIva).debe(BigDecimal.ZERO).haber(iva).leyenda("IVA Débito Fiscal ARCA").build()
                        ))).build();
                contabilidadService.registrarAsiento(a1);
            }
            if (existentesAsientos.stream().noneMatch(a -> "OC-2026-0089".equals(a.getComprobanteOrigen()))) {
                // Asiento 2: Recepción de Compra
                BigDecimal compraMonto = new BigDecimal("2900000.00");
                AsientoContable a2 = AsientoContable.builder()
                        .empresa(emp).fechaContable(LocalDate.now().minusDays(3))
                        .concepto("Asiento automático Recepción Compra OC-2026-0089 (" + prov.getRazonSocial() + ")")
                        .comprobanteOrigen("OC-2026-0089").automatico(true)
                        .renglones(new ArrayList<>(List.of(
                                RenglonAsiento.builder().cuenta(ctaMerc).debe(compraMonto).haber(BigDecimal.ZERO).leyenda("Alta mercaderías stock").build(),
                                RenglonAsiento.builder().cuenta(ctaProv).debe(BigDecimal.ZERO).haber(compraMonto).leyenda("Deuda proveedor local").build()
                        ))).build();
                contabilidadService.registrarAsiento(a2);
            }
            if (existentesAsientos.stream().noneMatch(a -> "TRF-99812".equals(a.getComprobanteOrigen()))) {
                // Asiento 3: Cobranza en Banco
                BigDecimal cobroMonto = new BigDecimal("420000.00");
                AsientoContable a3 = AsientoContable.builder()
                        .empresa(emp).fechaContable(LocalDate.now().minusDays(1))
                        .concepto("Cobranza Transferencia Bancaria TRF-99812 (" + cli.getRazonSocialNombre() + ")")
                        .comprobanteOrigen("TRF-99812").automatico(false)
                        .renglones(new ArrayList<>(List.of(
                                RenglonAsiento.builder().cuenta(ctaCaja).debe(cobroMonto).haber(BigDecimal.ZERO).leyenda("Ingreso banco Nación").build(),
                                RenglonAsiento.builder().cuenta(ctaDeudores).debe(BigDecimal.ZERO).haber(cobroMonto).leyenda("Cancelación parcial cta cte").build()
                        ))).build();
                contabilidadService.registrarAsiento(a3);
            }
        }

        // 3. Movimientos de Tesorería (3 ejemplos — 2 pendientes con refs TRF-99812 y DEB-77410 listos para el Conciliador!)
        List<MovimientoTesoreria> movsTes = movimientoTesoreriaRepository.findByEmpresaIdOrderByFechaMovimientoDesc(emp.getId());
        if (movsTes.stream().noneMatch(m -> "TRF-99812".equals(m.getReferenciaExterna()))) {
            movimientoTesoreriaRepository.save(MovimientoTesoreria.builder()
                    .empresa(emp).sucursal(suc).tipoFlujo(MovimientoTesoreria.TipoFlujo.INGRESO_COBRANZA)
                    .medioPago(MovimientoTesoreria.MedioPago.TRANSFERENCIA_BANCARIA)
                    .monto(new BigDecimal("420000.00")).concepto("Cobro Factura Distribuidora Litoral S.R.L.")
                    .referenciaExterna("TRF-99812").conciliadoBanco(false)
                    .fechaMovimiento(LocalDateTime.now().minusDays(2)).build());
        }
        if (movsTes.stream().noneMatch(m -> "DEB-77410".equals(m.getReferenciaExterna()))) {
            movimientoTesoreriaRepository.save(MovimientoTesoreria.builder()
                    .empresa(emp).sucursal(suc).tipoFlujo(MovimientoTesoreria.TipoFlujo.EGRESO_PAGO)
                    .medioPago(MovimientoTesoreria.MedioPago.TRANSFERENCIA_BANCARIA)
                    .monto(new BigDecimal("185000.00")).concepto("Orden de Pago Siderúrgica & Tecnología Sur S.A.")
                    .referenciaExterna("DEB-77410").conciliadoBanco(false)
                    .fechaMovimiento(LocalDateTime.now().minusDays(1)).build());
        }
        if (movsTes.stream().noneMatch(m -> "QR-MP-55102".equals(m.getReferenciaExterna()))) {
            movimientoTesoreriaRepository.save(MovimientoTesoreria.builder()
                    .empresa(emp).sucursal(suc).tipoFlujo(MovimientoTesoreria.TipoFlujo.INGRESO_COBRANZA)
                    .medioPago(MovimientoTesoreria.MedioPago.QR_BILLETERA)
                    .monto(new BigDecimal("198440.00")).concepto("Cobro POS QR Mercado Pago — Caja 01")
                    .referenciaExterna("QR-MP-55102").conciliadoBanco(true)
                    .fechaMovimiento(LocalDateTime.now().minusHours(4)).build());
        }
    }

    private void sembrarRecursosHumanos(Empresa emp, Sucursal suc) {
        List<Empleado> empleados = empleadoRepository.findByEmpresaIdAndActivoTrue(emp.getId());
        if (empleados.stream().noneMatch(e -> "LEG-001".equals(e.getLegajo()))) {
            empleadoRepository.save(Empleado.builder()
                    .empresa(emp).sucursal(suc).legajo("LEG-001").cuil("20-34891203-9")
                    .apellido("Pérez").nombre("Juan Ignacio").puestoCargo("Analista Contable Senior")
                    .convenioColectivo("Comercio 130/75").fechaIngreso(LocalDate.now().minusYears(3))
                    .sueldoBasicoBruto(new BigDecimal("950000.00")).cbuHaberes("0110401530040112345678")
                    .puntajeDesempeno(95).activo(true).build());
        }
        if (empleados.stream().noneMatch(e -> "LEG-002".equals(e.getLegajo()))) {
            empleadoRepository.save(Empleado.builder()
                    .empresa(emp).sucursal(suc).legajo("LEG-002").cuil("27-36120984-4")
                    .apellido("Gómez").nombre("Laura Belén").puestoCargo("Responsable Comercial & POS")
                    .convenioColectivo("Comercio 130/75").fechaIngreso(LocalDate.now().minusYears(4))
                    .sueldoBasicoBruto(new BigDecimal("1180000.00")).cbuHaberes("0170204640000034567891")
                    .puntajeDesempeno(98).activo(true).build());
        }
        if (empleados.stream().noneMatch(e -> "LEG-003".equals(e.getLegajo()))) {
            empleadoRepository.save(Empleado.builder()
                    .empresa(emp).sucursal(suc).legajo("LEG-003").cuil("20-38441092-7")
                    .apellido("Martínez").nombre("Carlos Ariel")
                    .puestoCargo(emp.isRealizaManufactura() ? "Supervisor de Planta & Calidad" : "Encargado de Depósito y Logística")
                    .convenioColectivo(emp.isRealizaManufactura() ? "UOM Metalúrgicos" : "Comercio 130/75")
                    .fechaIngreso(LocalDate.now().minusYears(2))
                    .sueldoBasicoBruto(new BigDecimal("1050000.00")).cbuHaberes("2850001040094812345670")
                    .puntajeDesempeno(91).activo(true).build());
        }

        empleados = empleadoRepository.findByEmpresaIdAndActivoTrue(emp.getId());

        // Asistencias (3 ejemplos con horas extras 50% y 100%)
        if (asistenciaRepository.findByEmpleadoEmpresaIdOrderByFechaDesc(emp.getId()).size() < 3 && !empleados.isEmpty()) {
            Empleado e0 = empleados.get(0);
            Empleado e1 = empleados.size() > 1 ? empleados.get(1) : e0;
            Empleado e2 = empleados.size() > 2 ? empleados.get(2) : e0;

            asistenciaRepository.save(RegistroAsistencia.builder()
                    .empleado(e0).fecha(LocalDate.now().withDayOfMonth(5))
                    .horaEntrada(LocalTime.of(8, 0)).horaSalida(LocalTime.of(19, 0))
                    .estado(RegistroAsistencia.EstadoPresencia.PRESENTE)
                    .horasExtras50(new BigDecimal("4.00")).horasExtras100(BigDecimal.ZERO)
                    .observacionJustificacion("Cierre contable mensual").build());

            asistenciaRepository.save(RegistroAsistencia.builder()
                    .empleado(e1).fecha(LocalDate.now().withDayOfMonth(12))
                    .horaEntrada(LocalTime.of(8, 30)).horaSalida(LocalTime.of(17, 30))
                    .estado(RegistroAsistencia.EstadoPresencia.PRESENTE)
                    .horasExtras50(BigDecimal.ZERO).horasExtras100(new BigDecimal("3.00"))
                    .observacionJustificacion("Inventario fin de semana").build());

            asistenciaRepository.save(RegistroAsistencia.builder()
                    .empleado(e2).fecha(LocalDate.now().withDayOfMonth(15))
                    .estado(RegistroAsistencia.EstadoPresencia.LICENCIA_MEDICA)
                    .horasExtras50(BigDecimal.ZERO).horasExtras100(BigDecimal.ZERO)
                    .observacionJustificacion("Certificado médico presentado en RRHH").build());
        }

        // Liquidaciones de Sueldo (3 recibos para período actual YYYY-MM)
        String periodoActual = LocalDate.now().toString().substring(0, 7);
        for (int i = 0; i < Math.min(3, empleados.size()); i++) {
            Empleado e = empleados.get(i);
            if (liquidacionSueldoRepository.findByEmpleadoIdAndPeriodoAnioMes(e.getId(), periodoActual).isEmpty()) {
                LiquidacionSueldo liq = recursosHumanosService.liquidarSueldoMensual(emp.getId(), e.getId(), periodoActual, i == 0);
                if (i == 0) {
                    liq.setPagado(true);
                    liquidacionSueldoRepository.save(liq);
                }
            }
        }
    }

    private void sembrarProduccion(Empresa emp, Deposito depInsumos, Deposito depTerminados, List<Producto> productos) {
        if (productos.size() < 2) return;
        Producto terminado = productos.stream()
                .filter(p -> p.getTipo() == Producto.TipoProducto.PRODUCTO_TERMINADO)
                .findFirst().orElse(productos.get(0));
        Producto insumo = productos.stream()
                .filter(p -> p.getTipo() == Producto.TipoProducto.INSUMO)
                .findFirst().orElse(productos.get(1));

        List<FormulaMaterialBOM> formulas = formulaBomRepository.findByEmpresaIdAndActivaTrue(emp.getId());
        if (formulas.size() < 2) {
            FormulaMaterialBOM f1 = FormulaMaterialBOM.builder()
                    .empresa(emp).productoTerminado(terminado)
                    .nombreFormula("Fórmula Estándar Estructura Metálica Rack 42U v2")
                    .costoManoObraUnitario(new BigDecimal("85000.00")).activa(true).build();
            f1.getInsumosRequeridos().add(ComponenteBOM.builder()
                    .formula(f1).insumo(insumo).cantidadNecesariaPorUnidad(new BigDecimal("4.500"))
                    .porcentajeMerma(new BigDecimal("2.50")).build());
            formulaBomRepository.save(f1);

            FormulaMaterialBOM f2 = FormulaMaterialBOM.builder()
                    .empresa(emp).productoTerminado(terminado)
                    .nombreFormula("Fórmula Reforzada Tablero Industrial IP65 v1")
                    .costoManoObraUnitario(new BigDecimal("110000.00")).activa(true).build();
            f2.getInsumosRequeridos().add(ComponenteBOM.builder()
                    .formula(f2).insumo(insumo).cantidadNecesariaPorUnidad(new BigDecimal("6.000"))
                    .porcentajeMerma(new BigDecimal("3.00")).build());
            formulaBomRepository.save(f2);

            formulas = formulaBomRepository.findByEmpresaIdAndActivaTrue(emp.getId());
        }

        if (ordenProduccionRepository.findByEmpresaIdOrderByFechaInicioDesc(emp.getId()).size() < 3 && !formulas.isEmpty()) {
            FormulaMaterialBOM f1 = formulas.get(0);
            FormulaMaterialBOM f2 = formulas.size() > 1 ? formulas.get(1) : f1;

            ordenProduccionRepository.save(OrdenProduccion.builder()
                    .empresa(emp).formula(f1).depositoOrigenInsumos(depInsumos).depositoDestinoTerminados(depTerminados)
                    .numeroOrden("OP-2026-0014").cantidadPlanificada(new BigDecimal("50"))
                    .cantidadAprobadaCalidad(new BigDecimal("49")).cantidadRechazadaCalidad(new BigDecimal("1"))
                    .costoTotalFabricacion(new BigDecimal("3450000.00"))
                    .estado(OrdenProduccion.EstadoProduccion.FINALIZADA)
                    .dictamenControlCalidad("Lote aprobado norma ISO 9001 — 1 unidad con merma de pintura")
                    .fechaInicio(LocalDateTime.now().minusDays(10)).fechaFinalizacion(LocalDateTime.now().minusDays(4)).build());

            ordenProduccionRepository.save(OrdenProduccion.builder()
                    .empresa(emp).formula(f2).depositoOrigenInsumos(depInsumos).depositoDestinoTerminados(depTerminados)
                    .numeroOrden("OP-2026-0015").cantidadPlanificada(new BigDecimal("30"))
                    .cantidadAprobadaCalidad(BigDecimal.ZERO).cantidadRechazadaCalidad(BigDecimal.ZERO)
                    .costoTotalFabricacion(new BigDecimal("2640000.00"))
                    .estado(OrdenProduccion.EstadoProduccion.EN_PROCESO)
                    .fechaInicio(LocalDateTime.now().minusDays(2)).build());

            ordenProduccionRepository.save(OrdenProduccion.builder()
                    .empresa(emp).formula(f1).depositoOrigenInsumos(depInsumos).depositoDestinoTerminados(depTerminados)
                    .numeroOrden("OP-2026-0016").cantidadPlanificada(new BigDecimal("20"))
                    .cantidadAprobadaCalidad(new BigDecimal("18")).cantidadRechazadaCalidad(BigDecimal.ZERO)
                    .costoTotalFabricacion(new BigDecimal("1380000.00"))
                    .estado(OrdenProduccion.EstadoProduccion.CONTROL_CALIDAD)
                    .dictamenControlCalidad("En inspección dimensional de laboratorio")
                    .fechaInicio(LocalDateTime.now().minusDays(1)).build());
        }
    }

    private void sembrarAutomatizacion(Empresa emp) {
        // 3 Workflows No-Code (idempotente por nombre)
        List<ReglaWorkflow> wfs = workflowRepository.findByEmpresaIdOrderByIdDesc(emp.getId());
        if (wfs.stream().noneMatch(w -> "Alerta Gerencial en Ventas > $1.000.000".equals(w.getNombre()))) {
            workflowRepository.save(ReglaWorkflow.builder()
                    .empresa(emp).nombre("Alerta Gerencial en Ventas > $1.000.000")
                    .disparador(ReglaWorkflow.TipoDisparador.VENTA_ALTO_MONTO)
                    .montoUmbral(new BigDecimal("1000000.00"))
                    .accion(ReglaWorkflow.TipoAccion.NOTIFICAR_GERENCIA)
                    .destinoNotificacion("gerencia@mierp.com.ar").vecesEjecutada(4).activa(true).build());
        }
        if (wfs.stream().noneMatch(w -> "Reposición Automática ante Stock Crítico".equals(w.getNombre()))) {
            workflowRepository.save(ReglaWorkflow.builder()
                    .empresa(emp).nombre("Reposición Automática ante Stock Crítico")
                    .disparador(ReglaWorkflow.TipoDisparador.STOCK_BAJO)
                    .montoUmbral(BigDecimal.ZERO)
                    .accion(ReglaWorkflow.TipoAccion.CREAR_OC_BORRADOR)
                    .destinoNotificacion("compras@mierp.com.ar").vecesEjecutada(2).activa(true).build());
        }
        if (wfs.stream().noneMatch(w -> "Sincronizar E-Commerce al Confirmar Venta".equals(w.getNombre()))) {
            workflowRepository.save(ReglaWorkflow.builder()
                    .empresa(emp).nombre("Sincronizar E-Commerce al Confirmar Venta")
                    .disparador(ReglaWorkflow.TipoDisparador.VENTA_CONFIRMADA)
                    .montoUmbral(BigDecimal.ZERO)
                    .accion(ReglaWorkflow.TipoAccion.DISPARAR_WEBHOOK)
                    .destinoNotificacion("https://api.tiendanube.com/v1/webhooks/stock").vecesEjecutada(7).activa(true).build());
        }

        // 2 Webhooks HMAC-SHA256 (idempotente por nombreIntegracion)
        List<WebhookSubscripcion> whs = webhookRepository.findByEmpresaIdAndActivoTrue(emp.getId());
        if (whs.stream().noneMatch(w -> "Tiendanube Sync".equals(w.getNombreIntegracion()))) {
            webhookRepository.save(WebhookSubscripcion.builder()
                    .empresa(emp).nombreIntegracion("Tiendanube Sync")
                    .urlDestino("https://api.tiendanube.com/v1/mierp-hook")
                    .eventoSuscripto("VENTA_CONFIRMADA").secretoHmac("whsec_tiendanube_2026_demo").activo(true).build());
        }
        if (whs.stream().noneMatch(w -> "Mercado Libre Full".equals(w.getNombreIntegracion()))) {
            webhookRepository.save(WebhookSubscripcion.builder()
                    .empresa(emp).nombreIntegracion("Mercado Libre Full")
                    .urlDestino("https://api.mercadolibre.com/mierp-events")
                    .eventoSuscripto("TODOS").secretoHmac("whsec_meli_2026_demo").activo(true).build());
        }

        // 3 Eventos Outbox (idempotente por agregadoId)
        List<EventoOutbox> outboxes = outboxRepository.findByEmpresaIdOrderByIdDesc(emp.getId());
        if (outboxes.stream().noneMatch(o -> "FAC-A-141".equals(o.getAgregadoId()))) {
            outboxRepository.save(EventoOutbox.builder()
                    .empresa(emp).tipoEvento("VENTA_CONFIRMADA").agregadoId("FAC-A-141")
                    .payloadJson("{\"tipo\":\"FACTURA_A\",\"total\":2238500,\"cae\":\"74192837461920\"}")
                    .estado(EventoOutbox.EstadoOutbox.ENTREGADO).reintentos(1)
                    .ultimoResultado("Tiendanube Sync:HTTP 200").fechaProcesamiento(LocalDateTime.now().minusDays(2)).build());
        }
        if (outboxes.stream().noneMatch(o -> "OC-2026-0089".equals(o.getAgregadoId()))) {
            outboxRepository.save(EventoOutbox.builder()
                    .empresa(emp).tipoEvento("COMPRA_RECIBIDA").agregadoId("OC-2026-0089")
                    .payloadJson("{\"numeroOrden\":\"OC-2026-0089\",\"totalEstimado\":2900000}")
                    .estado(EventoOutbox.EstadoOutbox.ENTREGADO).reintentos(1)
                    .ultimoResultado("Mercado Libre Full:HTTP 200").fechaProcesamiento(LocalDateTime.now().minusDays(1)).build());
        }
        if (outboxes.stream().noneMatch(o -> "TIENDANUBE".equals(o.getAgregadoId()))) {
            outboxRepository.save(EventoOutbox.builder()
                    .empresa(emp).tipoEvento("ECOMMERCE_CATALOG_SYNC").agregadoId("TIENDANUBE")
                    .payloadJson("{\"canal\":\"TIENDANUBE\",\"cantidadArticulos\":3}")
                    .estado(EventoOutbox.EstadoOutbox.PENDIENTE).reintentos(0).build());
        }
    }

    private void sembrarSeguridadYAuditoria(Empresa emp, String dominioEmail) {
        // 3 Roles RBAC
        Rol rolAdmin = rolRepository.findByEmpresaIdAndNombre(emp.getId(), "ADMIN")
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .empresa(emp).nombre("ADMIN").descripcion("Administrador General del Tenant")
                        .modulosPermitidos(new HashSet<>(emp.getModulosActivos())).activo(true).build()));

        Rol rolVentas = rolRepository.findByEmpresaIdAndNombre(emp.getId(), "VENDEDOR_POS")
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .empresa(emp).nombre("VENDEDOR_POS").descripcion("Operador de Ventas, Clientes y Caja POS")
                        .modulosPermitidos(new HashSet<>(EnumSet.of(
                                CodigoModulo.M01_DASHBOARD_PRINCIPAL, CodigoModulo.M06_VENTAS,
                                CodigoModulo.M08_CLIENTES_CTA_CTE, CodigoModulo.M09_FACTURACION_ARCA,
                                CodigoModulo.M10_PUNTO_DE_VENTA_POS, CodigoModulo.M18_INVENTARIO_STOCK)))
                        .activo(true).build()));

        Rol rolContador = rolRepository.findByEmpresaIdAndNombre(emp.getId(), "CONTADOR")
                .orElseGet(() -> rolRepository.save(Rol.builder()
                        .empresa(emp).nombre("CONTADOR").descripcion("Estudio Contable / CFO — Libro Diario, IVA, Sueldos y Doble Control")
                        .modulosPermitidos(new HashSet<>(EnumSet.of(
                                CodigoModulo.M01_DASHBOARD_PRINCIPAL, CodigoModulo.M26_CONTABILIDAD_GENERAL,
                                CodigoModulo.M27_TESORERIA, CodigoModulo.M28_CAJA_BANCOS,
                                CodigoModulo.M31_IMPUESTOS, CodigoModulo.M35_LIQUIDACION_SUELDOS,
                                CodigoModulo.M58_AUDITORIA_SISTEMA)))
                        .activo(true).build()));

        // 3 Usuarios por empresa (clave demo: MiERP2026!)
        String emailAdmin = "admin@" + dominioEmail;
        if (usuarioRepository.findByEmpresaIdAndEmail(emp.getId(), emailAdmin).isEmpty()) {
            usuarioRepository.save(Usuario.builder()
                    .empresa(emp).nombreCompleto("Administrador " + emp.getNombreFantasia())
                    .email(emailAdmin).passwordHash(passwordEncoder.encode("MiERP2026!"))
                    .roles(new HashSet<>(Set.of(rolAdmin))).activo(true).build());
        }

        String emailVendedor = "ventas@" + dominioEmail;
        if (usuarioRepository.findByEmpresaIdAndEmail(emp.getId(), emailVendedor).isEmpty()) {
            usuarioRepository.save(Usuario.builder()
                    .empresa(emp).nombreCompleto("Laura Gómez (POS)")
                    .email(emailVendedor).passwordHash(passwordEncoder.encode("MiERP2026!"))
                    .roles(new HashSet<>(Set.of(rolVentas))).activo(true).build());
        }

        String emailCfo = "cfo@" + dominioEmail;
        if (usuarioRepository.findByEmpresaIdAndEmail(emp.getId(), emailCfo).isEmpty()) {
            usuarioRepository.save(Usuario.builder()
                    .empresa(emp).nombreCompleto("Cr. Martín Paredes (CFO / 2da Firma)")
                    .email(emailCfo).passwordHash(passwordEncoder.encode("MiERP2026!"))
                    .roles(new HashSet<>(Set.of(rolContador))).activo(true).build());
        }

        // 3 Bloques encadenados SHA-256 en Auditoría Inmutable
        long totalAuditoria = auditoriaRepository.findByEmpresaIdOrderByIdDesc(emp.getId()).size();
        if (totalAuditoria == 0) {
            auditoriaService.registrarEvento(emp.getId(), "SISTEMA", "M58_AUDITORIA_SISTEMA", "GENESIS_TENANT",
                    "Empresa", String.valueOf(emp.getId()),
                    "Inicialización criptográfica SHA-256 de auditoría para " + emp.getRazonSocial(), "127.0.0.1");
            totalAuditoria++;
        }
        if (totalAuditoria < 2) {
            auditoriaService.registrarEvento(emp.getId(), emailAdmin, "M09_FACTURACION_ARCA", "EMITIR_COMPROBANTE_ARCA",
                    "ComprobanteVenta", "FAC-A-0001",
                    "Autorización CAE ARCA y contabilización automática en Libro Diario", "127.0.0.1");
            totalAuditoria++;
        }
        if (totalAuditoria < 3) {
            auditoriaService.registrarEvento(emp.getId(), emailAdmin, "M35_LIQUIDACION_SUELDOS", "LIQUIDAR_SUELDO",
                    "LiquidacionSueldo", LocalDate.now().toString().substring(0, 7),
                    "Liquidación mensual de haberes de ley y generación de F.931", "127.0.0.1");
        }
    }
}
