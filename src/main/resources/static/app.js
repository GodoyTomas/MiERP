// Catálogo completo de los 66 módulos de MiERP (Sincronizado con CodigoModulo.java)
const CATALOGO_66_MODULOS = [
    { codigo: "M01_DASHBOARD_PRINCIPAL", nombre: "01. Dashboard Principal" },
    { codigo: "M02_EMPRESAS_SUCURSALES", nombre: "02. Empresas y Sucursales" },
    { codigo: "M03_USUARIOS_PERMISOS", nombre: "03. Usuarios y Permisos" },
    { codigo: "M04_CONFIGURACION_GENERAL", nombre: "04. Configuración General" },
    { codigo: "M05_GESTION_DOCUMENTAL", nombre: "05. Gestión Documental" },
    { codigo: "M06_VENTAS", nombre: "06. Gestión de Ventas" },
    { codigo: "M07_CRM", nombre: "07. CRM Comercial" },
    { codigo: "M08_CLIENTES_CTA_CTE", nombre: "08. Clientes y Cta. Cte." },
    { codigo: "M09_FACTURACION_ARCA", nombre: "09. Facturación Electrónica ARCA" },
    { codigo: "M10_PUNTO_DE_VENTA_POS", nombre: "10. Punto de Venta (POS)" },
    { codigo: "M11_VENDEDORES_COMISIONES", nombre: "11. Vendedores y Comisiones" },
    { codigo: "M12_PRECIOS_PROMOCIONES", nombre: "12. Listas de Precios y Promos" },
    { codigo: "M13_COMPRAS", nombre: "13. Órdenes de Compra" },
    { codigo: "M14_PROVEEDORES", nombre: "14. Gestión de Proveedores" },
    { codigo: "M15_PROVEEDORES_CTA_CTE", nombre: "15. Cta. Cte. Proveedores" },
    { codigo: "M16_COMPARADOR_PRESUPUESTOS", nombre: "16. Comparador Presupuestos" },
    { codigo: "M17_CONTROL_RECEPCION", nombre: "17. Control de Recepción" },
    { codigo: "M18_INVENTARIO_STOCK", nombre: "18. Inventario y Stock Real" },
    { codigo: "M19_GESTION_DEPOSITOS", nombre: "19. Múltiples Depósitos" },
    { codigo: "M20_TRANSFERENCIAS_STOCK", nombre: "20. Transferencias Sucursales" },
    { codigo: "M21_TRAZABILIDAD_LOTES", nombre: "21. Trazabilidad y Lotes" },
    { codigo: "M22_AJUSTES_INVENTARIO", nombre: "22. Ajustes de Inventario" },
    { codigo: "M23_CODIGOS_BARRA_QR", nombre: "23. Códigos de Barra y QR" },
    { codigo: "M24_LOGISTICA_DISTRIBUCION", nombre: "24. Logística y Despacho" },
    { codigo: "M25_GESTION_FLOTA", nombre: "25. Gestión de Flota" },
    { codigo: "M26_CONTABILIDAD_GENERAL", nombre: "26. Contabilidad (Libro Diario)" },
    { codigo: "M27_TESORERIA", nombre: "27. Tesorería y Flujo Fondos" },
    { codigo: "M28_CAJA_BANCOS", nombre: "28. Caja y Conciliación Bancos" },
    { codigo: "M29_GESTION_PAGOS", nombre: "29. Órdenes de Pago" },
    { codigo: "M30_GESTION_COBRANZAS", nombre: "30. Gestión de Cobranzas" },
    { codigo: "M31_IMPUESTOS", nombre: "31. Impuestos (IVA/Retenciones)" },
    { codigo: "M32_PRESUPUESTOS_FINANCIEROS", nombre: "32. Presupuestos Financieros" },
    { codigo: "M33_COSTOS_RENTABILIDAD", nombre: "33. Costos y Rentabilidad" },
    { codigo: "M34_GESTION_EMPLEADOS", nombre: "34. Legajos Digitales RRHH" },
    { codigo: "M35_LIQUIDACION_SUELDOS", nombre: "35. Liquidación de Sueldos" },
    { codigo: "M36_CONTROL_ASISTENCIA", nombre: "36. Control de Asistencia" },
    { codigo: "M37_VACACIONES_LICENCIAS", nombre: "37. Vacaciones y Licencias" },
    { codigo: "M38_EVALUACION_DESEMPENO", nombre: "38. Evaluación de Desempeño" },
    { codigo: "M39_RECLUTAMIENTO", nombre: "39. Selección y Reclutamiento" },
    { codigo: "M40_GESTION_PRODUCCION", nombre: "40. Órdenes de Producción" },
    { codigo: "M41_PLANIFICACION_MRP", nombre: "41. Planificación Materiales MRP" },
    { codigo: "M42_LISTAS_MATERIALES_BOM", nombre: "42. Fórmulas y Recetas BOM" },
    { codigo: "M43_CONTROL_PROCESOS", nombre: "43. Control Procesos Planta" },
    { codigo: "M44_CONTROL_CALIDAD", nombre: "44. Control de Calidad" },
    { codigo: "M45_MANTENIMIENTO", nombre: "45. Mantenimiento Industrial" },
    { codigo: "M46_COSTOS_FABRICACION", nombre: "46. Costos de Fabricación" },
    { codigo: "M47_BUSINESS_INTELLIGENCE", nombre: "47. Business Intelligence (BI)" },
    { codigo: "M48_REPORTES_DINAMICOS", nombre: "48. Reportes Dinámicos" },
    { codigo: "M49_INDICADORES_KPI", nombre: "49. Indicadores KPI" },
    { codigo: "M50_PRONOSTICOS", nombre: "50. Pronósticos Financieros" },
    { codigo: "M51_ANALISIS_COMPARATIVO", nombre: "51. Análisis Comparativo" },
    { codigo: "M52_ASISTENTE_IA", nombre: "52. Copiloto Inteligente IA" },
    { codigo: "M53_AUTOMATIZACION_PROCESOS", nombre: "53. Automatización Workflows" },
    { codigo: "M54_ALERTAS_INTELIGENTES", nombre: "54. Alertas Inteligentes" },
    { codigo: "M55_PREDICCION_DEMANDA", nombre: "55. Predicción de Demanda IA" },
    { codigo: "M56_RECONOCIMIENTO_DOCUMENTAL_OCR", nombre: "56. Lectura Facturas OCR" },
    { codigo: "M57_CENTRO_NOTIFICACIONES", nombre: "57. Centro de Notificaciones" },
    { codigo: "M58_AUDITORIA_SISTEMA", nombre: "58. Auditoría Inmutable" },
    { codigo: "M59_SEGURIDAD_AVANZADA", nombre: "59. Seguridad MFA / 2FA" },
    { codigo: "M60_COPIAS_SEGURIDAD", nombre: "60. Copias de Seguridad" },
    { codigo: "M61_API_INTEGRACIONES", nombre: "61. API & Webhooks" },
    { codigo: "M62_PORTAL_CLIENTES", nombre: "62. Portal Web Clientes" },
    { codigo: "M63_PORTAL_PROVEEDORES", nombre: "63. Portal Web Proveedores" },
    { codigo: "M64_APLICACION_MOVIL", nombre: "64. App Móvil Corporativa" },
    { codigo: "M65_INTEGRACION_BANCARIA", nombre: "65. Integración Open Banking" },
    { codigo: "M66_ECOMMERCE", nombre: "66. Sincronización E-Commerce" }
];

const COMMAND_ACTIONS = [
    { titulo: "📊 Ir a Dashboard & BI", tag: "M01", fn: () => mostrarVista("dashboard") },
    { titulo: "🧭 Decision OS (Morning Pulse, Deal Advisor, Monte Carlo & Directorio IA)", tag: "v4.0", fn: () => mostrarVista("decisiones") },
    { titulo: "🧠 Consultor Ciencias Empresariales & MiERP Vision Studio (MQL)", tag: "v4.4", fn: () => mostrarVista("consultor") },
    { titulo: "🧠 Evolución 360°, Predicción OLS, Pareto ABC & Gemelo Digital", tag: "M49", fn: () => mostrarVista("analitica") },
    { titulo: "🖥️ Abrir POS Táctil Offline-First", tag: "M10", fn: () => mostrarVista("pos") },
    { titulo: "🤖 Copiloto IA Agéntica, OCR & Cash-Flow", tag: "M52", fn: () => mostrarVista("ia") },
    { titulo: "🧾 Emitir Factura Electrónica ARCA", tag: "M09", fn: () => mostrarVista("ventas") },
    { titulo: "📦 Gestión de Inventario y SKU", tag: "M18", fn: () => mostrarVista("inventario") },
    { titulo: "🚚 Compras y Órdenes a Proveedores", tag: "M13", fn: () => mostrarVista("compras") },
    { titulo: "🗺️ MiERP GeoTrack — Seguimiento de Compras y Ventas en Mapa", tag: "GPS", fn: () => mostrarVista("seguimiento") },
    { titulo: "⚖️ Contabilidad, Bimoneda USD y Conciliación", tag: "M26", fn: () => mostrarVista("finanzas") },
    { titulo: "👥 RRHH, Liquidación con SAC y F.931", tag: "M35", fn: () => mostrarVista("rrhh") },
    { titulo: "🏭 Producción MRP & Fórmulas BOM", tag: "M40", fn: () => mostrarVista("produccion") },
    { titulo: "⚡ Workflows No-Code, Webhooks & Portales", tag: "M53", fn: () => mostrarVista("automatizacion") },
    { titulo: "🛡️ Seguridad JWT, 2FA TOTP & Ledger SHA-256", tag: "M58", fn: () => mostrarVista("seguridad") },
    { titulo: "🚀 Hub Verticales 2027 (Proyectos, Caja POS 3.0 & Logística PoD)", tag: "2027", fn: () => mostrarVista("verticales") },
    { titulo: "⚡ Dynamic Pricing IA Anti-Inflación", tag: "M49", fn: () => { mostrarVista("analitica"); cambiarPaginaVision("salud360"); } },
    { titulo: "🧩 Ver Matriz de Módulos", tag: "CORE", fn: () => mostrarVista("catalogo") },
    { titulo: "🚀 Alta de Nueva Empresa (Onboarding)", tag: "M02", fn: () => mostrarVista("onboarding") },
    { titulo: "📥 Descargar Libro IVA Ventas Digital (CSV)", tag: "M31", fn: () => descargarCsvEndpoint("/api/ventas/libro-iva-digital", "libro-iva-ventas-arca.csv") },
    { titulo: "📥 Descargar Libro de Sueldos F.931 (CSV)", tag: "M35", fn: () => descargarCsvEndpoint("/api/rrhh/libro-sueldos-f931", "libro-sueldos-f931.csv") },
    { titulo: "✅ Verificar Integridad Cadena Auditoría SHA-256", tag: "M58", fn: () => { mostrarVista("seguridad"); verificarCadenaAuditoria(); } }
];

function leerJsonLocalSeguro(clave, fallback) {
    try {
        const raw = localStorage.getItem(clave);
        return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
        localStorage.removeItem(clave);
        return fallback;
    }
}

let empresasDisponibles = [];
let empresaActual = null;
let modoBackendConectado = false;
let jwtToken = localStorage.getItem("mierp_jwt") || "";
let jwtEmail = localStorage.getItem("mierp_email") || "";
let jwtEmpresaId = Number(localStorage.getItem("mierp_jwt_empresa_id") || 0);
let jwtModulosPermitidos = leerJsonLocalSeguro("mierp_jwt_mods", ["*"]);
let cotizacionUsdVenta = 1160;

const TITULOS_VISTAS = {
    dashboard: ["Panel Central & Business Intelligence", "Indicadores ejecutivos en tiempo real, radar IA y proyecciones"],
    decisiones: ["Decision Intelligence OS (Jefes & Equipo)", "Morning Pulse Dual, Deal Advisor en Tiempo Real, Monte Carlo 500 escenarios, Directorio IA y Diario Ed25519"],
    consultor: ["Consultor Ciencias Empresariales & MiERP Vision Studio", "Radar de vencimientos/stock, informes descargables (PDF/DOC/XLS/PPS), laboratorio manual y motor de fórmulas MQL"],
    analitica: ["MiERP Vision 360°, Cubo Multidimensional & Dynamic Pricing IA", "Análisis multidimensional, predicción OLS, Pareto ABC, Dynamic Pricing y Gemelo Digital"],
    verticales: ["Hub Multi-Vertical Futurista 2027", "Proyectos & Abonos (Servicios), Caja POS 3.0 (Retail) y Hojas de Ruta PoD Ed25519 (Logística)"],
    onboarding: ["Onboarding Inteligente Multi-Vertical", "Autoconfiguración dinámica según vertical de negocio, plan comercial y perfil fiscal"],
    catalogo: ["Matriz de los 66 Submódulos", "Control de acceso en tiempo real mediante @RequiereModulo (Spring AOP)"],
    ia: ["IA Agéntica, OCR Fiscal & Cash-Flow", "Copiloto conectado a herramientas del ERP, escáner de facturas y simulador cambiario"],
    pos: ["Punto de Venta Táctil Offline-First", "Caja rápida bimoneda ARS/USD con sincronización automática de cola local"],
    ventas: ["Ventas & Facturación Electrónica ARCA", "Emisión de comprobantes con CAE, QR oficial RG 4892 y Libro IVA Digital"],
    inventario: ["Stock, Depósitos & Kardex", "Catálogo de productos, alertas inteligentes de stock crítico y trazabilidad"],
    compras: ["Compras, Proveedores & Recepción", "Órdenes de compra, calificación de proveedores e impacto automático en stock y deuda"],
    seguimiento: ["MiERP GeoTrack — Seguimiento en Mapa de Compras y Ventas", "Rastreo en vivo por código de correo e identificación interna MiERP con rutas GPS, Haversine y firma Ed25519"],
    finanzas: ["Contabilidad, Bimoneda USD & Bancos", "Libro Diario partida doble, cotizaciones BNA/MEP/CCL y conciliación bancaria"],
    rrhh: ["Recursos Humanos, SAC & F.931", "Legajos digitales, asistencias, liquidación de haberes de ley y Libro F.931"],
    produccion: ["Producción, MRP & Fórmulas BOM", "Órdenes de fabricación, costos industriales y control de calidad"],
    automatizacion: ["Workflows No-Code, Webhooks & Portales", "Automatización por eventos, patrón Outbox, E-Commerce y Portales M62/M63"],
    seguridad: ["Seguridad JWT, 2FA TOTP & Auditoría SHA-256", "Autenticación corporativa firmada, RBAC y ledger inmutable verificable"]
};

// Estado operativo
let productosLista = [];
let ventasLista = [];
let comprasLista = [];
let asientosLista = [];
let recibosLista = [];
let produccionLista = [];
let workflowsLista = [];
let auditoriaLista = [];
let cotizacionesLista = [];
let tesoreriaLista = [];
let proveedoresLista = [];
let empleadosLista = [];
let formulasBomLista = [];
let analiticaPanel360 = null;
let cuboVision = null;
let decisionBriefingActual = null;
let decisionModoActual = "AUTO";
let decisionDiarioLista = [];
let ultimoDealPayload = null;
let consultorResultadoActual = null;
let mqlModeloRelacional = null;
let manualBiResultadoActual = null;
let consultorRadarActual = null;
let mqlMedidasGuardadas = [];
let seguimientoLista = [];
let seguimientoHubs = [];
let seguimientoSeleccionado = null;
let seguimientoFiltroTipo = "TODOS";
let seguimientoFiltroModo = "TODOS";
let trkMapaProyeccion = "ARG"; // ARG o GLOBAL
let trkMapaZoom = 1.0;
let trkMapaCentro = { lat: -30.5, lng: -61.0 };
let trkAutoRefreshTimer = null;
let modoBunkerActual = false;
let posCarrito = [];
let vistasCargadas = new Set();

const DEMO_PRODUCTOS = [
    { id: 1, sku: "INF-001", codigoBarras: "7790001000012", nombre: "Servidor Rack Empresarial 32GB", costoReposicion: 1450000, precioVentaBase: 2100000, alicuotaIva: 21 },
    { id: 2, sku: "INF-002", codigoBarras: "7790001000029", nombre: "Lector Código de Barras Industrial QR", costoReposicion: 48000, precioVentaBase: 82000, alicuotaIva: 21 }
];
const DEMO_VENTAS = [
    { id: 1, tipo: "FACTURA_A", numero: "0001-00000142", cliente: "Distribuidora Litoral S.R.L.", cuitCliente: "30-71009988-2", concepto: "Equipamiento y Servicios Empresariales", fecha: "2026-12-20", neto: 850000, iva: 178500, total: 1028500, cae: "74192837465019", vencimientoCae: "2026-12-30" }
];
const DEMO_ASIENTOS = [
    { fecha: "2026-12-20", concepto: "Asiento automático Venta FACTURA_A 1-142", origen: "FAC-A-142", debe: 1028500, haber: 1028500 }
];
const DEMO_COMPRAS = [
    { numeroOrden: "OC-2026-0089", proveedor: "Siderúrgica Acindar S.A.", cuit: "30-50123456-7", estado: "RECIBIDA_COMPLETA", totalEstimado: 1850000 },
    { numeroOrden: "OC-2026-0090", proveedor: "Mayorista Tecnológico Sur", cuit: "30-70987654-1", estado: "APROBADA", totalEstimado: 640000 }
];
const DEMO_PRODUCCION = [
    { numeroOrden: "OP-2026-0014", formula: "Fórmula Estándar Estructura Metálica BOM v2", planificado: 50, aprobado: 49, rechazado: 1, costo: 3450000, estado: "FINALIZADA" }
];
const DEMO_RECIBOS = [
    {
        legajo: "LEG-001", nombre: "Pérez Juan Ignacio", cuil: "20-34891203-9", cargo: "Analista Contable Senior",
        convenio: "Comercio 130/75", periodo: "2026-12", basico: 950000, antiguedad: 19000, presentismo: 80717,
        bruto: 1049717, jubilacion: 115469, ley19032: 31492, obraSocial: 31492, retenciones: 178453, neto: 871264, estado: "LIQUIDADO"
    }
];
const DEMO_WORKFLOWS = [
    { nombre: "Alerta Gerencial en Ventas > $1.000.000", disparador: "VENTA_ALTO_MONTO", accion: "NOTIFICAR_GERENCIA", vecesEjecutada: 3 }
];
const DEMO_AUDITORIA = [
    { fechaHora: "2026-12-24T19:00:00", usuario: "SISTEMA", accion: "GENESIS_TENANT", hashActual: "8c4e12f9b7a2190c3f8b7d4e5a6c7b8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b" }
];

function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function headersTenant(conJson = false) {
    const h = {};
    const empIdEfectivo = jwtEmpresaId || (empresaActual && empresaActual.id != null ? empresaActual.id : null);
    if (empIdEfectivo != null) {
        h["X-Empresa-Id"] = String(empIdEfectivo);
    }
    if (jwtToken) {
        h["Authorization"] = "Bearer " + jwtToken;
    }
    if (conJson) {
        h["Content-Type"] = "application/json";
    }
    return h;
}

function limpiarEstadoOperativoEnMemoria() {
    productosLista = [];
    ventasLista = [];
    comprasLista = [];
    asientosLista = [];
    recibosLista = [];
    produccionLista = [];
    workflowsLista = [];
    auditoriaLista = [];
    cotizacionesLista = [];
    tesoreriaLista = [];
    proveedoresLista = [];
    empleadosLista = [];
    formulasBomLista = [];
    analiticaPanel360 = null;
    cuboVision = null;
    decisionBriefingActual = null;
    decisionModoActual = "AUTO";
    decisionDiarioLista = [];
    ultimoDealPayload = null;
    consultorResultadoActual = null;
    mqlModeloRelacional = null;
    manualBiResultadoActual = null;
    consultorRadarActual = null;
    mqlMedidasGuardadas = [];
    seguimientoLista = [];
    seguimientoSeleccionado = null;
    seguimientoFiltroTipo = "TODOS";
    seguimientoFiltroModo = "TODOS";
    trkMapaProyeccion = "ARG";
    detenerAutoRefreshMapa();
    const cfgBox = document.getElementById("trkConfigTelemetriaBox");
    if (cfgBox) cfgBox.innerHTML = "";
    posCarrito = [];
    vistasCargadas.clear();
}

async function headersSeguroConIntegridad(bodyString = "", incluirSesion = true) {
    const h = incluirSesion ? headersTenant(true) : { "Content-Type": "application/json" };
    h["X-MiERP-Timestamp"] = String(Date.now());
    h["X-MiERP-Nonce"] = (window.crypto && crypto.randomUUID)
        ? crypto.randomUUID()
        : ("n-" + Date.now() + "-" + Math.random().toString(36).slice(2));
    if (window.crypto && crypto.subtle && typeof bodyString === "string") {
        try {
            const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(bodyString));
            h["X-MiERP-Body-Hash"] = Array.from(new Uint8Array(buf)).map(b => b.toString(16).padStart(2, "0")).join("");
        } catch (_) {}
    }
    return h;
}

function tieneModulo(codigo) {
    const empresaLoTiene = Boolean(empresaActual && Array.isArray(empresaActual.modulosActivos) && empresaActual.modulosActivos.includes(codigo));
    if (!empresaLoTiene) return false;
    if (!Array.isArray(jwtModulosPermitidos) || jwtModulosPermitidos.includes("*")) return true;
    return jwtModulosPermitidos.includes(codigo);
}

window.addEventListener("DOMContentLoaded", () => {
    registrarDelegacionEventosSeguros();
    inicializarAplicacion();
    document.addEventListener("keydown", (e) => {
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
            e.preventDefault();
            abrirCommandPalette();
        } else if (e.key === "Escape") {
            cerrarCommandPalette();
        }
    });
});

// Eliminación de Stored XSS: todos los clicks y tooltips dinámicos pasan por delegación DOM segura (sin onclick/onmousemove inline con strings)
function registrarDelegacionEventosSeguros() {
    document.addEventListener("click", (ev) => {
        const posTile = ev.target.closest("[data-pos-sku]");
        if (posTile) {
            agregarAlCarritoPos(posTile.getAttribute("data-pos-sku"));
            return;
        }
        const procBtn = ev.target.closest("[data-proc-action]");
        if (procBtn) {
            const id = Number(procBtn.getAttribute("data-proc-id"));
            const accion = procBtn.getAttribute("data-proc-action");
            const sol = procBtn.getAttribute("data-proc-sol") || "";
            if (accion === "self") {
                decidirProcesoCuatroOjos(id, sol, "", true);
            } else if (accion === "second") {
                const emailDefault = (empresaActual && empresaActual.cuit === "30-71548921-4")
                    ? "cfo@posadastech.com.ar" : "cfo@metalnea.com.ar";
                const aprob = prompt("Email del 2do Oficial autorizado (distinto al solicitante):", emailDefault);
                if (!aprob) return;
                const pass = prompt(`Contraseña de ${aprob} para validar 2da firma Ed25519:`, "MiERP2026!");
                if (pass === null) return;
                decidirProcesoCuatroOjos(id, aprob.trim(), pass, true);
            }
            return;
        }
        const qrBtn = ev.target.closest("[data-verify-public-url]");
        if (qrBtn) {
            verificarQrPublicoSello(qrBtn.getAttribute("data-verify-public-url"));
            return;
        }
        const dpBtn = ev.target.closest("[data-dp-prod-id]");
        if (dpBtn) {
            aplicarPrecioIa(Number(dpBtn.getAttribute("data-dp-prod-id")), Number(dpBtn.getAttribute("data-dp-precio")));
            return;
        }
        const decNavBtn = ev.target.closest("[data-dec-nav]");
        if (decNavBtn) {
            const dest = decNavBtn.getAttribute("data-dec-nav");
            if (dest === "boveda") { mostrarVista("seguridad"); }
            else if (dest) { mostrarVista(dest); }
            return;
        }
        const decCopyBtn = ev.target.closest("[data-dec-copy-idx]");
        if (decCopyBtn) {
            copiarGuionBriefing(Number(decCopyBtn.getAttribute("data-dec-copy-idx")), decCopyBtn);
            return;
        }
        const decPmBtn = ev.target.closest("[data-dec-postmortem]");
        if (decPmBtn) {
            evaluarPostMortemDecision(Number(decPmBtn.getAttribute("data-dec-postmortem")));
            return;
        }
        const decPresetBtn = ev.target.closest("[data-dec-preset]");
        if (decPresetBtn) {
            const inp = document.getElementById("boardroomDilemaInput");
            if (inp) {
                inp.value = decPresetBtn.getAttribute("data-dec-preset") || "";
                debatirSalaDirectorio();
            }
            return;
        }
        const consPresetBtn = ev.target.closest("[data-cons-preset]");
        if (consPresetBtn) {
            const inp = document.getElementById("consultorPreguntaInput");
            const selTipo = document.getElementById("consultorTipoInforme");
            const tipo = consPresetBtn.getAttribute("data-cons-tipo");
            if (selTipo && tipo) selTipo.value = tipo;
            if (inp) {
                inp.value = consPresetBtn.getAttribute("data-cons-preset") || "";
                consultarConsultorEmpresarial();
            }
            return;
        }
        const consTypeBtn = ev.target.closest("[data-cons-chart-idx]");
        if (consTypeBtn) {
            const idx = Number(consTypeBtn.getAttribute("data-cons-chart-idx"));
            const tipo = consTypeBtn.getAttribute("data-cons-chart-type");
            cambiarTipoGraficoConsultor(idx, tipo);
            return;
        }
        const consSvgBtn = ev.target.closest("[data-cons-export-idx]");
        if (consSvgBtn) {
            descargarSvgGraficoConsultor(Number(consSvgBtn.getAttribute("data-cons-export-idx")));
            return;
        }
        const daxTplBtn = ev.target.closest("[data-mql-tpl-idx]");
        if (daxTplBtn) {
            aplicarPlantillaMql(Number(daxTplBtn.getAttribute("data-mql-tpl-idx")));
            return;
        }
        const manTypeBtn = ev.target.closest("[data-manual-chart-type]");
        if (manTypeBtn) {
            cambiarTipoGraficoManual(manTypeBtn.getAttribute("data-manual-chart-type"));
            return;
        }
        const manSvgBtn = ev.target.closest("[data-manual-export-svg]");
        if (manSvgBtn) {
            descargarSvgManualBi();
            return;
        }
        const delRelBtn = ev.target.closest("[data-del-rel-id]");
        if (delRelBtn) {
            eliminarRelacionPersonalizadaBi(delRelBtn.getAttribute("data-del-rel-id"));
            return;
        }
        const demoInfBtn = ev.target.closest("[data-cons-demo]");
        if (demoInfBtn) {
            cargarInformeDemoConsultor(demoInfBtn.getAttribute("data-cons-demo"));
            return;
        }
        const demoManBtn = ev.target.closest("[data-manual-demo]");
        if (demoManBtn) {
            ejecutarDemoManualVision(demoManBtn.getAttribute("data-manual-demo"));
            return;
        }
        const trkSelEl = ev.target.closest("[data-trk-select-id]");
        if (trkSelEl) {
            seleccionarEnvioMapa(Number(trkSelEl.getAttribute("data-trk-select-id")));
            return;
        }
        const trkCopyUrl = ev.target.closest("[data-trk-copy-url]");
        if (trkCopyUrl) {
            copiarEnlacePublicoSeguimiento(trkCopyUrl.getAttribute("data-trk-copy-url"), trkCopyUrl);
            return;
        }
        const trkModoBtn = ev.target.closest("[data-trk-modo]");
        if (trkModoBtn) {
            filtrarModoSeguimiento(trkModoBtn.getAttribute("data-trk-modo"));
        }
    });

    document.addEventListener("mousemove", (ev) => {
        const hoverEl = ev.target.closest("[data-pbi-tip]");
        if (hoverEl) {
            mostrarTooltipPbiSeguro(ev, hoverEl.getAttribute("data-pbi-tip"));
        } else {
            ocultarTooltipPbi();
        }
    });
}

function abrirModalLoginZeroTrust() {
    const el = document.getElementById("loginZeroTrustBackdrop");
    if (el) el.classList.add("open");
}

function cerrarModalLoginZeroTrust() {
    const el = document.getElementById("loginZeroTrustBackdrop");
    if (el) el.classList.remove("open");
}

async function loginDemoRapido(email, password) {
    document.getElementById("modalLoginEmail").value = email;
    document.getElementById("modalLoginPassword").value = password;
    document.getElementById("modalLoginTotp").value = "";
    await ejecutarLoginJwtCore(email, password, "");
}

async function iniciarSesionDesdeModal(event) {
    event.preventDefault();
    const email = document.getElementById("modalLoginEmail").value.trim();
    const password = document.getElementById("modalLoginPassword").value;
    const totp = document.getElementById("modalLoginTotp").value.trim();
    await ejecutarLoginJwtCore(email, password, totp);
}

async function ejecutarLoginJwtCore(email, password, codigoTotp) {
    const errBox = document.getElementById("modalLoginError");
    if (errBox) errBox.innerHTML = "";
    try {
        const bodyStr = JSON.stringify({ email, password, codigoTotp: codigoTotp || null });
        // Login SIEMPRE sin X-Empresa-Id ni Bearer viejo para permitir cambiar libremente entre empresas!
        const resp = await fetch("/api/auth/login", {
            method: "POST",
            headers: await headersSeguroConIntegridad(bodyStr, false),
            body: bodyStr
        });
        const data = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            if (errBox) errBox.innerHTML = `<span class="pill-danger">${escapeHtml(data.message || "Credenciales inválidas")}</span>`;
            return false;
        }
        jwtToken = data.token;
        jwtEmail = data.email;
        jwtEmpresaId = Number(data.empresaId || 0);
        jwtModulosPermitidos = Array.isArray(data.modulosPermitidos) ? data.modulosPermitidos : ["*"];
        localStorage.setItem("mierp_jwt", jwtToken);
        localStorage.setItem("mierp_email", jwtEmail);
        localStorage.setItem("mierp_jwt_empresa_id", String(jwtEmpresaId));
        localStorage.setItem("mierp_jwt_mods", JSON.stringify(jwtModulosPermitidos));
        cerrarModalLoginZeroTrust();
        actualizarBadgeJwt();
        await cargarEmpresaAutenticadaYArrancar();
        return true;
    } catch (ex) {
        if (errBox) errBox.innerHTML = `<span class="pill-danger">No se pudo conectar al servidor de autenticación.</span>`;
        return false;
    }
}

function actualizarBadgeJwt() {
    const el = document.getElementById("jwtUserBadge");
    if (el) {
        el.textContent = jwtToken ? `🔐 JWT: ${jwtEmail}` : "🔒 Sin sesión JWT";
    }
}

async function inicializarAplicacion() {
    actualizarBadgeJwt();
    if (!jwtToken) {
        // Exigir autenticación JWT real (Zero-Trust)
        abrirModalLoginZeroTrust();
        return;
    }
    await cargarEmpresaAutenticadaYArrancar();
}

async function cargarEmpresaAutenticadaYArrancar() {
    const statusEl = document.getElementById("apiStatusIndicator");
    limpiarEstadoOperativoEnMemoria();
    empresaActual = null;
    empresasDisponibles = [];

    try {
        // Enviar SOLO Authorization Bearer (sin X-Empresa-Id viejo) para obtener la empresa exacta del JWT activo
        const resp = await fetch("/api/empresas/actual", {
            headers: { "Authorization": "Bearer " + jwtToken }
        });
        if (resp.status === 401 || resp.status === 403) {
            cerrarSesionJwt(true);
            abrirModalLoginZeroTrust();
            return;
        }
        if (!resp.ok) throw new Error("API sin conexión a BD");
        const emp = await resp.json();
        empresasDisponibles = [emp];
        empresaActual = emp;
        jwtEmpresaId = Number(emp.id || jwtEmpresaId);
        localStorage.setItem("mierp_jwt_empresa_id", String(jwtEmpresaId));
        modoBackendConectado = true;
        if (statusEl) {
            statusEl.textContent = "● Backend Java Zero-Trust Conectado";
            statusEl.className = "status-pill online";
        }
    } catch (e) {
        modoBackendConectado = false;
        if (statusEl) {
            statusEl.textContent = "● Error de conexión con Backend";
            statusEl.className = "status-pill demo";
        }
        return;
    }

    renderizarSelectorEmpresas();
    await actualizarInterfazSegunTenant();
}

function cargarRespaldosDemo() {
    productosLista = DEMO_PRODUCTOS.map(x => ({ ...x }));
    ventasLista = DEMO_VENTAS.map(x => ({ ...x }));
    comprasLista = DEMO_COMPRAS.map(x => ({ ...x }));
    asientosLista = DEMO_ASIENTOS.map(x => ({ ...x }));
    recibosLista = DEMO_RECIBOS.map(x => ({ ...x }));
    produccionLista = DEMO_PRODUCCION.map(x => ({ ...x }));
    workflowsLista = DEMO_WORKFLOWS.map(x => ({ ...x }));
    auditoriaLista = DEMO_AUDITORIA.map(x => ({ ...x }));
    cotizacionesLista = [
        { monedaOrigen: "USD", tipoCambio: "BNA_OFICIAL", valorCompra: 1120, valorVenta: 1160 },
        { monedaOrigen: "USD", tipoCambio: "MEP", valorCompra: 1185, valorVenta: 1205 }
    ];
}

function crearEmpresaSimulada(id, razonSocial, cuit, condicionIva, tamano, pos, stock, manufactura, empleados, flota, contabilidad) {
    const modulos = new Set([
        "M01_DASHBOARD_PRINCIPAL", "M02_EMPRESAS_SUCURSALES", "M03_USUARIOS_PERMISOS",
        "M04_CONFIGURACION_GENERAL", "M05_GESTION_DOCUMENTAL", "M06_VENTAS",
        "M08_CLIENTES_CTA_CTE", "M09_FACTURACION_ARCA", "M12_PRECIOS_PROMOCIONES",
        "M13_COMPRAS", "M14_PROVEEDORES", "M15_PROVEEDORES_CTA_CTE",
        "M27_TESORERIA", "M28_CAJA_BANCOS", "M29_GESTION_PAGOS", "M30_GESTION_COBRANZAS",
        "M31_IMPUESTOS", "M48_REPORTES_DINAMICOS", "M49_INDICADORES_KPI",
        "M57_CENTRO_NOTIFICACIONES", "M58_AUDITORIA_SISTEMA"
    ]);
    if (pos) { modulos.add("M10_PUNTO_DE_VENTA_POS"); modulos.add("M23_CODIGOS_BARRA_QR"); }
    if (stock) {
        ["M17_CONTROL_RECEPCION", "M18_INVENTARIO_STOCK", "M19_GESTION_DEPOSITOS",
         "M20_TRANSFERENCIAS_STOCK", "M22_AJUSTES_INVENTARIO", "M54_ALERTAS_INTELIGENTES"].forEach(m => modulos.add(m));
    }
    if (manufactura) {
        ["M21_TRAZABILIDAD_LOTES", "M40_GESTION_PRODUCCION", "M41_PLANIFICACION_MRP",
         "M42_LISTAS_MATERIALES_BOM", "M43_CONTROL_PROCESOS", "M44_CONTROL_CALIDAD",
         "M45_MANTENIMIENTO", "M46_COSTOS_FABRICACION"].forEach(m => modulos.add(m));
    }
    if (empleados) {
        ["M11_VENDEDORES_COMISIONES", "M34_GESTION_EMPLEADOS", "M35_LIQUIDACION_SUELDOS",
         "M36_CONTROL_ASISTENCIA", "M37_VACACIONES_LICENCIAS"].forEach(m => modulos.add(m));
    }
    if (flota) { modulos.add("M24_LOGISTICA_DISTRIBUCION"); modulos.add("M25_GESTION_FLOTA"); }
    if (contabilidad || tamano === "MEDIANA" || tamano === "GRAN_EMPRESA") {
        ["M07_CRM", "M16_COMPARADOR_PRESUPUESTOS", "M26_CONTABILIDAD_GENERAL",
         "M32_PRESUPUESTOS_FINANCIEROS", "M33_COSTOS_RENTABILIDAD", "M38_EVALUACION_DESEMPENO",
         "M39_RECLUTAMIENTO", "M47_BUSINESS_INTELLIGENCE", "M50_PRONOSTICOS",
         "M51_ANALISIS_COMPARATIVO", "M52_ASISTENTE_IA", "M53_AUTOMATIZACION_PROCESOS",
         "M55_PREDICCION_DEMANDA", "M56_RECONOCIMIENTO_DOCUMENTAL_OCR", "M59_SEGURIDAD_AVANZADA"].forEach(m => modulos.add(m));
    }
    if (tamano === "GRAN_EMPRESA") {
        ["M60_COPIAS_SEGURIDAD", "M61_API_INTEGRACIONES", "M62_PORTAL_CLIENTES",
         "M63_PORTAL_PROVEEDORES", "M64_APLICACION_MOVIL", "M65_INTEGRACION_BANCARIA",
         "M66_ECOMMERCE"].forEach(m => modulos.add(m));
    }
    return { id, razonSocial, cuit, condicionIva, tamano, modulosActivos: Array.from(modulos) };
}

function renderizarSelectorEmpresas() {
    const select = document.getElementById("tenantSelect");
    if (!select) return;
    select.innerHTML = "";

    if (empresaActual) {
        const optActual = document.createElement("option");
        optActual.value = "ACTUAL";
        optActual.textContent = `✓ ${empresaActual.razonSocial} (${empresaActual.tamano})`;
        optActual.selected = true;
        select.appendChild(optActual);
    }

    const accesosCambio = [
        { cuit: "30-71548921-4", email: "admin@posadastech.com.ar", label: "⇄ Cambiar a Comercial Posadas S.R.L. (PYME)" },
        { cuit: "30-68991234-9", email: "admin@metalnea.com.ar", label: "⇄ Cambiar a Industrias Metalúrgicas del NEA S.A. (GRAN_EMPRESA)" }
    ];
    accesosCambio.forEach(item => {
        if (!empresaActual || empresaActual.cuit !== item.cuit) {
            const opt = document.createElement("option");
            opt.value = "SWITCH:" + item.email;
            opt.textContent = item.label;
            select.appendChild(opt);
        }
    });

    const optModal = document.createElement("option");
    optModal.value = "MODAL_LOGIN";
    optModal.textContent = "🔑 Ingresar con otra cuenta / Rol RBAC...";
    select.appendChild(optModal);
}

async function cambiarEmpresaActiva() {
    const val = document.getElementById("tenantSelect").value;
    if (val === "ACTUAL") return;
    if (val === "MODAL_LOGIN") {
        renderizarSelectorEmpresas();
        abrirModalLoginZeroTrust();
        return;
    }
    if (val.startsWith("SWITCH:")) {
        const emailDestino = val.slice("SWITCH:".length);
        const ok = await ejecutarLoginJwtCore(emailDestino, "MiERP2026!", "");
        if (!ok) {
            renderizarSelectorEmpresas();
            abrirModalLoginZeroTrust();
        }
    }
}

async function actualizarInterfazSegunTenant() {
    if (!empresaActual) return;
    vistasCargadas.clear();
    document.getElementById("infoFiscalTenant").textContent =
        `CUIT: ${empresaActual.cuit} | ${empresaActual.condicionIva} | ${empresaActual.tamano}`;

    // Sincronizar email sugerido de login JWT con la empresa activa
    const authEmailEl = document.getElementById("authEmail");
    if (authEmailEl && !jwtToken) {
        authEmailEl.value = empresaActual.cuit === "30-71548921-4"
            ? "admin@posadastech.com.ar"
            : (empresaActual.cuit === "30-68991234-9" ? "admin@metalnea.com.ar" : authEmailEl.value);
    }

    const modulosSet = new Set(empresaActual.modulosActivos || []);
    document.getElementById("badgeModulosCount").textContent = `${modulosSet.size}/65`;

    document.querySelectorAll(".nav-item[data-mod], .nav-item[data-mod-any]").forEach(link => {
        const modReq = link.getAttribute("data-mod");
        const modAny = link.getAttribute("data-mod-any");
        const permitido = modAny
            ? modAny.split(",").some(m => tieneModulo(m.trim()))
            : tieneModulo(modReq);
        if (permitido) {
            link.classList.remove("locked");
            link.title = "Módulo Habilitado";
        } else {
            link.classList.add("locked");
            link.title = `Bloqueado por @RequiereModulo(${modReq || modAny}) o por permisos RBAC del rol actual`;
        }
    });

    // Determinar vista activa (si quedó bloqueada al cambiar de empresa, volver al Dashboard)
    let vistaActualNombre = "dashboard";
    const vistaActiva = document.querySelector(".vista-section.active");
    if (vistaActiva) {
        const viewName = vistaActiva.id.replace("vista-", "");
        const navActual = document.querySelector(`.nav-item[data-view="${viewName}"]`);
        if (navActual && navActual.classList.contains("locked")) {
            mostrarVista("dashboard");
        } else {
            vistaActualNombre = viewName;
        }
    }

    renderizarMatriz66Modulos(modulosSet);
    // Carga ultra-rápida: primero el Dashboard (1 request) y solo la vista actualmente abierta
    await cargarDatosDashboard();
    if (vistaActualNombre !== "dashboard") {
        await cargarDatosParaVista(vistaActualNombre, true);
    }
    renderizarTablasOperativas();
    actualizarIndicadorPosOffline();
}

function renderizarMatriz66Modulos(modulosSet) {
    const contenedor = document.getElementById("grid66Modulos");
    contenedor.innerHTML = "";
    CATALOGO_66_MODULOS.forEach(mod => {
        const activo = modulosSet.has(mod.codigo);
        const div = document.createElement("div");
        div.className = `modulo-pill ${activo ? "activo" : "inactivo"}`;
        div.innerHTML = `<span>${escapeHtml(mod.nombre)}</span> <strong>${activo ? "ACTIVO" : "🔒"}</strong>`;
        contenedor.appendChild(div);
    });
}

async function cargarDatosParaVista(vista, forzar = false) {
    if (!modoBackendConectado || !empresaActual || !empresaActual.id) {
        if (productosLista.length === 0) cargarRespaldosDemo();
        return;
    }
    if (!forzar && vistasCargadas.has(vista)) {
        return;
    }
    const headers = headersTenant();

    if (vista === "inventario" || vista === "pos") {
        if (tieneModulo("M18_INVENTARIO_STOCK")) {
            try { const r = await fetch("/api/inventario/productos", { headers }); if (r.ok) productosLista = await r.json(); } catch (_) {}
        }
        if (vista === "pos" && tieneModulo("M27_TESORERIA")) {
            try {
                const r = await fetch("/api/finanzas/cotizaciones", { headers });
                if (r.ok) {
                    cotizacionesLista = await r.json();
                    const usd = cotizacionesLista.find(c => c.monedaOrigen === "USD");
                    if (usd) cotizacionUsdVenta = Number(usd.valorVenta || 1160);
                }
            } catch (_) {}
        }
    } else if (vista === "ventas") {
        if (tieneModulo("M06_VENTAS")) {
            try { const r = await fetch("/api/ventas/comprobantes", { headers }); if (r.ok) ventasLista = (await r.json()).map(mapearComprobanteBackend); } catch (_) {}
        }
    } else if (vista === "compras") {
        if (tieneModulo("M13_COMPRAS")) {
            try {
                const r = await fetch("/api/compras/ordenes", { headers });
                if (r.ok) comprasLista = (await r.json()).map(o => ({
                    id: o.id,
                    numeroOrden: o.numeroOrden || `OC-${o.id}`,
                    proveedor: o.proveedor ? o.proveedor.razonSocial : "Proveedor",
                    cuit: o.proveedor ? o.proveedor.cuit : "--",
                    estado: o.estado || "APROBADA",
                    totalEstimado: Number(o.totalEstimado || 0)
                }));
            } catch (_) {}
        }
        if (tieneModulo("M14_PROVEEDORES")) {
            try {
                const rp = await fetch("/api/compras/proveedores", { headers });
                if (rp.ok) {
                    proveedoresLista = await rp.json();
                    renderizarTablaProveedores();
                }
            } catch (_) {}
        }
    } else if (vista === "finanzas") {
        if (tieneModulo("M26_CONTABILIDAD_GENERAL")) {
            try {
                const r = await fetch("/api/finanzas/libro-diario", { headers });
                if (r.ok) asientosLista = (await r.json()).map(a => ({
                    fecha: a.fechaContable || "", concepto: a.concepto || "", origen: a.comprobanteOrigen || "MANUAL",
                    debe: Number(a.totalDebe || 0), haber: Number(a.totalHaber || 0)
                }));
            } catch (_) {}
        }
        if (tieneModulo("M27_TESORERIA")) {
            try {
                const [rc, rt] = await Promise.all([
                    fetch("/api/finanzas/cotizaciones", { headers }),
                    fetch("/api/finanzas/tesoreria/movimientos", { headers })
                ]);
                if (rc.ok) {
                    cotizacionesLista = await rc.json();
                    const usd = cotizacionesLista.find(c => c.monedaOrigen === "USD");
                    if (usd) cotizacionUsdVenta = Number(usd.valorVenta || 1160);
                }
                if (rt.ok) tesoreriaLista = await rt.json();
            } catch (_) {}
        }
    } else if (vista === "rrhh") {
        if (tieneModulo("M34_GESTION_EMPLEADOS")) {
            try {
                const re = await fetch("/api/rrhh/empleados", { headers });
                if (re.ok) {
                    empleadosLista = await re.json();
                    poblarSelectEmpleadosRrhh();
                }
            } catch (_) {}
        }
        if (tieneModulo("M35_LIQUIDACION_SUELDOS")) {
            try { const r = await fetch("/api/rrhh/liquidaciones", { headers }); if (r.ok) recibosLista = (await r.json()).map(mapearLiquidacionBackend); } catch (_) {}
        }
    } else if (vista === "produccion") {
        if (tieneModulo("M40_GESTION_PRODUCCION")) {
            try {
                const [rOrd, rForm] = await Promise.all([
                    fetch("/api/produccion/ordenes", { headers }),
                    fetch("/api/produccion/formulas", { headers })
                ]);
                if (rOrd.ok) produccionLista = (await rOrd.json()).map(op => ({
                    id: op.id,
                    numeroOrden: op.numeroOrden || `OP-${op.id}`, formula: op.formula ? op.formula.nombreFormula : "Fórmula BOM",
                    planificado: Number(op.cantidadPlanificada || 0), aprobado: Number(op.cantidadAprobadaCalidad || 0),
                    rechazado: Number(op.cantidadRechazadaCalidad || 0), costo: Number(op.costoTotalFabricacion || 0), estado: op.estado || "EN_PROCESO"
                }));
                if (rForm.ok) {
                    formulasBomLista = await rForm.json();
                    poblarSelectFormulasBom();
                }
            } catch (_) {}
        }
    } else if (vista === "decisiones") {
        await cargarVistaDecisiones(forzar);
    } else if (vista === "consultor") {
        await cargarVistaConsultor(forzar);
    } else if (vista === "seguimiento") {
        await cargarVistaSeguimiento(forzar);
    } else if (vista === "verticales") {
        await cargarVistaVerticales();
    } else if (vista === "automatizacion") {
        if (tieneModulo("M53_AUTOMATIZACION_PROCESOS")) {
            try { const r = await fetch("/api/automatizacion/workflows", { headers }); if (r.ok) workflowsLista = await r.json(); } catch (_) {}
        }
    } else if (vista === "analitica") {
        if (tieneModulo("M49_INDICADORES_KPI")) {
            await recargarCuboVision();
        }
    } else if (vista === "seguridad") {
        if (tieneModulo("M58_AUDITORIA_SISTEMA")) {
            try { const r = await fetch("/api/auditoria/registros", { headers }); if (r.ok) auditoriaLista = await r.json(); } catch (_) {}
            await Promise.all([
                cargarEstadoEscudoSeguridad(),
                cargarBovedaYProcesos()
            ]);
        }
    }

    vistasCargadas.add(vista);
    renderizarTablasOperativas();
    if (vista === "pos") {
        renderizarCatalogoPos();
        renderizarCarritoPos();
    }
}

async function cargarDatosOperativosDesdeBackend() {
    vistasCargadas.clear();
    const vistaActiva = document.querySelector(".vista-section.active");
    const viewName = vistaActiva ? vistaActiva.id.replace("vista-", "") : "dashboard";
    if (viewName !== "dashboard") {
        await cargarDatosParaVista(viewName, true);
    }
}

function mapearComprobanteBackend(c) {
    const pv = String(c.puntoVenta ?? 1).padStart(4, "0");
    const nro = String(c.numeroComprobante ?? c.id ?? 0).padStart(8, "0");
    return {
        id: c.id,
        tipo: c.tipo || "FACTURA_A",
        numero: `${pv}-${nro}`,
        cliente: c.cliente ? c.cliente.razonSocialNombre : "Consumidor Final",
        cuitCliente: c.cliente ? c.cliente.documentoFiscal : "00-00000000-0",
        concepto: (c.items && c.items.length > 0 && c.items[0].producto) ? c.items[0].producto.nombre : "Equipamiento y Servicios Empresariales",
        fecha: c.fechaEmision ? String(c.fechaEmision).slice(0, 10) : new Date().toISOString().slice(0, 10),
        neto: Number(c.subtotalNeto || 0),
        iva: Number(c.totalIva || 0),
        total: Number(c.totalFinal || 0),
        cae: c.caeArca || "NO FISCAL",
        vencimientoCae: c.vencimientoCaeArca || "--"
    };
}

function mapearLiquidacionBackend(l) {
    const emp = l.empleado || {};
    return {
        legajo: emp.legajo || "LEG-001",
        nombre: [emp.apellido, emp.nombre].filter(Boolean).join(" ") || "Empleado",
        cuil: emp.cuil || "--",
        cargo: emp.puestoCargo || "Administración General",
        convenio: emp.convenioColectivo || "Comercio 130/75",
        periodo: l.periodoAnioMes || "",
        basico: Number(l.sueldoBasico || 0),
        antiguedad: Number(l.adicionalAntiguedad || 0),
        presentismo: Number(l.adicionalPresentismo || 0),
        bruto: Number(l.totalBrutoRemunerativo || 0),
        jubilacion: Number(l.retencionJubilacion || 0),
        ley19032: Number(l.retencionLey19032 || 0),
        obraSocial: Number(l.retencionObraSocial || 0),
        retenciones: Number(l.totalDescuentos || 0),
        neto: Number(l.netoACobrar || 0),
        estado: l.pagado ? "PAGADO" : "LIQUIDADO"
    };
}

async function cargarDatosDashboard() {
    if (modoBackendConectado && empresaActual.id) {
        try {
            const resp = await fetch("/api/dashboard/resumen", { headers: headersTenant() });
            if (resp.ok) {
                const data = await resp.json();
                pintarKPIs(data.totalVentasFacturadas, data.cantidadFacturasEmitidas, data.proyeccionVentasProximoMes,
                           data.cuentasPorCobrarClientes, data.deudaTotalProveedores, data.detalleAlertasCriticas || []);
                return;
            }
        } catch (err) {}
    }
    const totalVentas = ventasLista.reduce((acc, v) => acc + v.total, 0);
    pintarKPIs(
        totalVentas, ventasLista.length, Math.round(totalVentas * 1.12), 420000, 185000,
        [
            "STOCK CRÍTICO (M54): Lector Código de Barras Industrial QR por debajo del mínimo en Depósito Central.",
            `ARCA (M09): Punto de Venta Electrónico 0001 operativo con QR oficial RG 4892 para ${empresaActual.razonSocial}.`
        ]
    );
}

function pintarKPIs(ventas, cantFacturas, proyeccion, porCobrar, porPagar, alertas) {
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });
    document.getElementById("kpiVentas").textContent = fmt(ventas);
    document.getElementById("kpiCantidadFacturas").textContent = `${cantFacturas || 0} comprobantes emitidos`;
    document.getElementById("kpiProyeccion").textContent = fmt(proyeccion);
    document.getElementById("kpiPorCobrar").textContent = fmt(porCobrar);
    document.getElementById("kpiPorPagar").textContent = fmt(porPagar);

    const ul = document.getElementById("listaAlertasDashboard");
    ul.innerHTML = "";
    (alertas.length ? alertas : ["Sin alertas críticas pendientes en este momento."]).forEach(a => {
        const li = document.createElement("li");
        li.textContent = a;
        ul.appendChild(li);
    });

    renderizarGraficoDashboardSvg(Number(ventas || 0), Number(proyeccion || 0), Number(porCobrar || 0), Number(porPagar || 0));
}

function renderizarGraficoDashboardSvg(ventas, proyeccion, cobrar, pagar) {
    const el = document.getElementById("dashboardChartSvg");
    if (!el) return;
    const items = [
        { label: "Ventas", val: ventas, color: "#3b82f6" },
        { label: "Proyección", val: proyeccion, color: "#38bdf8" },
        { label: "Por Cobrar", val: cobrar, color: "#10b981" },
        { label: "Proveedores", val: pagar, color: "#f59e0b" }
    ];
    const max = Math.max(...items.map(i => i.val), 1);
    const bars = items.map((it, i) => {
        const h = Math.max(12, Math.round((it.val / max) * 135));
        const x = 35 + i * 115;
        const y = 165 - h;
        const valCorto = "$" + Math.round(it.val / 1000).toLocaleString("es-AR") + "k";
        return `
            <rect x="${x}" y="${y}" width="64" height="${h}" rx="8" fill="${it.color}" opacity="0.9"/>
            <text x="${x + 32}" y="${y - 8}" text-anchor="middle" fill="#f8fafc" font-size="11" font-weight="600">${valCorto}</text>
            <text x="${x + 32}" y="188" text-anchor="middle" fill="#94a3b8" font-size="11">${it.label}</text>
        `;
    }).join("");

    el.innerHTML = `
        <svg viewBox="0 0 490 205" style="width:100%; height:205px;">
            <line x1="20" y1="166" x2="470" y2="166" stroke="#334155" stroke-width="1"/>
            ${bars}
        </svg>
    `;
}

function mostrarVista(nombreVista, evt) {
    if (evt && evt.preventDefault) evt.preventDefault();
    const link = document.querySelector(`.nav-item[data-view="${nombreVista}"]`);
    if (link && link.classList.contains("locked")) {
        const modReq = link.getAttribute("data-mod");
        alert(`⛔ ACCESO DENEGADO POR @RequiereModulo(${modReq})\n\nLa empresa "${empresaActual.razonSocial}" (${empresaActual.tamano}) no tiene habilitado este módulo.\n\nCambiá a una Gran Empresa (66/66 módulos) en el selector izquierdo para probarlo.`);
        return false;
    }
    document.querySelectorAll(".vista-section").forEach(sec => sec.classList.remove("active"));
    const target = document.getElementById(`vista-${nombreVista}`);
    if (target) target.classList.add("active");
    document.querySelectorAll(".nav-item").forEach(item => item.classList.remove("active"));
    if (link) link.classList.add("active");

    const meta = TITULOS_VISTAS[nombreVista];
    if (meta) {
        document.getElementById("vistaTitulo").textContent = meta[0];
        document.getElementById("vistaSubtitulo").textContent = meta[1];
    }
    if (nombreVista === "dashboard") {
        cargarDatosDashboard();
    } else {
        cargarDatosParaVista(nombreVista);
    }
    return false;
}

function actualizarCuitPortalPorDefecto() {
    const tipo = document.getElementById("portalTipo")?.value;
    const input = document.getElementById("portalCuitInput");
    if (input) {
        input.value = tipo === "proveedor" ? "30-50123456-7" : "30-71009988-2";
    }
}

// =========================================================================
// COMMAND PALETTE (Ctrl + K)
// =========================================================================
function abrirCommandPalette() {
    document.getElementById("cmdPaletteBackdrop").classList.add("open");
    const inp = document.getElementById("cmdPaletteInput");
    inp.value = "";
    filtrarCommandPalette();
    inp.focus();
}

function cerrarCommandPalette() {
    document.getElementById("cmdPaletteBackdrop").classList.remove("open");
}

function filtrarCommandPalette() {
    const q = (document.getElementById("cmdPaletteInput").value || "").toLowerCase();
    const cont = document.getElementById("cmdPaletteResults");
    const filtrados = COMMAND_ACTIONS.filter(a => a.titulo.toLowerCase().includes(q) || a.tag.toLowerCase().includes(q));
    cont.innerHTML = "";
    filtrados.forEach(act => {
        const div = document.createElement("div");
        div.className = "cmd-item";
        div.innerHTML = `<span>${escapeHtml(act.titulo)}</span><span class="kbd-badge">${escapeHtml(act.tag)}</span>`;
        div.onclick = () => { cerrarCommandPalette(); act.fn(); };
        cont.appendChild(div);
    });
}

// =========================================================================
// MODO POS TÁCTIL OFFLINE-FIRST (M10)
// =========================================================================
function renderizarCatalogoPos() {
    const grid = document.getElementById("posProductosGrid");
    if (!grid) return;
    const filtro = (document.getElementById("posScanInput")?.value || "").toLowerCase().trim();
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR");

    const visibles = productosLista.filter(p =>
        !filtro ||
        (p.sku && p.sku.toLowerCase().includes(filtro)) ||
        (p.codigoBarras && p.codigoBarras.toLowerCase().includes(filtro)) ||
        (p.nombre && p.nombre.toLowerCase().includes(filtro))
    );

    grid.innerHTML = visibles.length
        ? visibles.map(p => `
            <div class="pos-product-tile" data-pos-sku="${escapeHtml(p.sku)}">
                <small class="text-muted"><code>${escapeHtml(p.sku)}</code></small>
                <strong style="display:block; margin:4px 0; font-size:0.86rem;">${escapeHtml(p.nombre)}</strong>
                <span class="text-accent"><strong>${fmt(Number(p.precioVentaBase || 0) * (1 + Number(p.alicuotaIva || 0) / 100))}</strong></span>
            </div>
        `).join("")
        : `<p class="text-muted">Sin artículos coincidentes.</p>`;
}

function agregarAlCarritoPos(sku) {
    const prod = productosLista.find(p => p.sku === sku);
    if (!prod) return;
    const existente = posCarrito.find(i => i.sku === sku);
    if (existente) {
        existente.cantidad += 1;
    } else {
        posCarrito.push({ id: prod.id, sku: prod.sku, nombre: prod.nombre, precioNeto: Number(prod.precioVentaBase || 0), iva: Number(prod.alicuotaIva || 21), cantidad: 1 });
    }
    renderizarCarritoPos();
}

function vaciarCarritoPos() {
    posCarrito = [];
    renderizarCarritoPos();
}

function renderizarCarritoPos() {
    const body = document.getElementById("posCarritoBody");
    const totalEl = document.getElementById("posTotalDisplay");
    if (!body || !totalEl) return;
    const moneda = document.getElementById("posMoneda")?.value || "ARS";
    const factor = moneda === "USD" ? (1 / cotizacionUsdVenta) : 1;
    const prefijo = moneda === "USD" ? "u$s " : "$";
    const fmt = n => prefijo + Number(n * factor).toLocaleString("es-AR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

    let totalArs = 0;
    body.innerHTML = posCarrito.length
        ? posCarrito.map((item, idx) => {
            const sub = item.precioNeto * (1 + item.iva / 100) * item.cantidad;
            totalArs += sub;
            return `<tr><td>${escapeHtml(item.nombre)}</td><td>${item.cantidad}</td><td>${fmt(sub)}</td><td><button class="btn-outline-sm" onclick="posCarrito.splice(${idx},1); renderizarCarritoPos();">✕</button></td></tr>`;
        }).join("")
        : `<tr><td colspan="4" class="text-muted">Tocá un artículo para sumarlo al ticket.</td></tr>`;

    totalEl.textContent = fmt(totalArs);
}

async function finalizarVentaPos() {
    if (posCarrito.length === 0) {
        alert("Agregá al menos un artículo al carrito POS.");
        return;
    }
    const tipo = document.getElementById("posTipoComp").value;
    const cliente = document.getElementById("posCliente").value.trim() || "Consumidor Final";
    const neto = posCarrito.reduce((acc, i) => acc + i.precioNeto * i.cantidad, 0);
    const concepto = posCarrito.map(i => `${i.cantidad}x ${i.nombre}`).join(", ");

    const itemsApi = posCarrito
        .filter(i => i.id != null)
        .map(i => ({ producto: { id: i.id }, cantidad: i.cantidad, precioUnitario: i.precioNeto }));
    const bodyObj = { tipo, subtotalNeto: neto, cliente: { razonSocialNombre: cliente }, items: itemsApi };
    const payload = { ...bodyObj, concepto };

    if (modoBackendConectado && navigator.onLine) {
        try {
            const bodyStr = JSON.stringify(bodyObj);
            const resp = await fetch("/api/ventas/facturar", {
                method: "POST",
                headers: await headersSeguroConIntegridad(bodyStr),
                body: bodyStr
            });
            if (resp.ok) {
                const guardado = mapearComprobanteBackend(await resp.json());
                guardado.concepto = concepto;
                ventasLista.unshift(guardado);
                posCarrito = [];
                renderizarCarritoPos();
                vistasCargadas.delete("inventario");
                vistasCargadas.delete("finanzas");
                await Promise.all([cargarDatosDashboard(), cargarDatosOperativosDesdeBackend()]);
                renderizarTablasOperativas();
                alert(`✅ Comprobante ${guardado.tipo} ${guardado.numero} autorizado (CAE: ${guardado.cae}) y stock descontado.`);
                return;
            }
            // NO enmascarar errores de seguridad o negocio (401, 403, 409, 423) como "Modo Offline"!
            const err = await resp.json().catch(() => ({}));
            alert(`⛔ Operación rechazada por el servidor (HTTP ${resp.status}):\n${err.message || resp.statusText}`);
            return;
        } catch (_) {
            // Solo cae a cola offline si hubo falla real de conectividad de red
        }
    }

    // Cola Offline-First en localStorage
    const cola = leerJsonLocalSeguro("mierp_pos_offline_queue", []);
    cola.push({ ...payload, empresaId: empresaActual.id, fecha: new Date().toISOString() });
    localStorage.setItem("mierp_pos_offline_queue", JSON.stringify(cola));

    const iva = tipo === "FACTURA_C" ? 0 : Math.round(neto * 0.21);
    ventasLista.unshift({
        tipo, numero: `0001-00000${150 + ventasLista.length}`, cliente, concepto,
        fecha: new Date().toISOString().slice(0, 10), neto, iva, total: neto + iva, cae: "PENDIENTE_SYNC_OFFLINE"
    });
    posCarrito = [];
    renderizarCarritoPos();
    actualizarIndicadorPosOffline();
    renderizarTablasOperativas();
    await cargarDatosDashboard();
}

function actualizarIndicadorPosOffline() {
    const badge = document.getElementById("posOfflineBadge");
    if (!badge) return;
    const cola = leerJsonLocalSeguro("mierp_pos_offline_queue", []);
    badge.className = cola.length > 0 ? "pill-warning" : "pill-success";
    badge.textContent = `${navigator.onLine ? "● Online" : "● Offline"} (${cola.length} en cola offline)`;
}

async function sincronizarColaPosOffline() {
    const cola = leerJsonLocalSeguro("mierp_pos_offline_queue", []);
    if (cola.length === 0) {
        alert("No hay ventas pendientes en la cola offline.");
        return;
    }
    if (!modoBackendConectado) {
        alert(`Hay ${cola.length} ventas resguardadas localmente. Se enviarán automáticamente cuando el backend con BD esté activo.`);
        return;
    }
    let ok = 0;
    const restantes = [];
    for (const item of cola) {
        try {
            const resp = await fetch("/api/ventas/facturar", {
                method: "POST",
                headers: { ...headersTenant(true), "X-Empresa-Id": String(item.empresaId) },
                body: JSON.stringify({ tipo: item.tipo, subtotalNeto: item.subtotalNeto, cliente: item.cliente })
            });
            if (resp.ok) ok++; else restantes.push(item);
        } catch (_) { restantes.push(item); }
    }
    localStorage.setItem("mierp_pos_offline_queue", JSON.stringify(restantes));
    actualizarIndicadorPosOffline();
    await actualizarInterfazSegunTenant();
    alert(`Sincronización finalizada: ${ok} ventas enviadas al backend (${restantes.length} pendientes).`);
}

// =========================================================================
// ONBOARDING, INVENTARIO, VENTAS Y RRHH
// =========================================================================
async function registrarNuevaEmpresa(event) {
    event.preventDefault();
    const payload = {
        razonSocial: document.getElementById("empRazonSocial").value.trim(),
        nombreFantasia: document.getElementById("empFantasia").value.trim(),
        cuit: document.getElementById("empCuit").value.trim(),
        condicionIva: document.getElementById("empIva").value,
        tamano: document.getElementById("empTamano").value,
        vertical: document.getElementById("empVertical")?.value || "COMERCIO_RETAIL",
        planComercial: document.getElementById("empPlan")?.value || "PRO",
        adminEmail: document.getElementById("empAdminEmail")?.value.trim() || "",
        adminPassword: document.getElementById("empAdminPass")?.value || "MiERP2026!",
        tienePuntoDeVenta: document.getElementById("chkPos").checked,
        manejaStock: document.getElementById("chkStock").checked,
        realizaManufactura: document.getElementById("chkManufactura").checked,
        tieneEmpleados: document.getElementById("chkEmpleados").checked,
        tieneFlotaPropia: document.getElementById("chkFlota").checked,
        requiereContabilidadFormal: document.getElementById("chkContabilidad").checked
    };

    try {
        const bodyStr = JSON.stringify(payload);
        const resp = await fetch("/api/empresas/onboarding", {
            method: "POST", headers: await headersSeguroConIntegridad(bodyStr, false), body: bodyStr
        });
        const data = await resp.json().catch(() => ({}));
        if (resp.ok) {
            const creada = data.empresa || data;
            if (data.token) {
                jwtToken = data.token;
                jwtEmail = data.adminEmail || payload.adminEmail;
                jwtEmpresaId = Number(creada.id || 0);
                localStorage.setItem("mierp_jwt", jwtToken);
                localStorage.setItem("mierp_email", jwtEmail);
                localStorage.setItem("mierp_jwt_empresa_id", String(jwtEmpresaId));
                actualizarBadgeJwt();
            }
            empresasDisponibles = [creada];
            empresaActual = creada;
            modoBackendConectado = true;
            event.target.reset();
            renderizarSelectorEmpresas();
            await actualizarInterfazSegunTenant();
            mostrarVista("catalogo");
            alert(`✅ Empresa "${creada.razonSocial}" creada (${creada.vertical || "PRO"}). Sesión JWT iniciada como ${jwtEmail}.`);
            return;
        }
        alert(`No se pudo registrar la empresa: ${data.message || resp.statusText}`);
    } catch (e) {
        alert("Error de conexión al registrar la empresa.");
    }
}

async function crearProducto(event) {
    event.preventDefault();
    const nuevo = {
        sku: document.getElementById("prodSku").value.trim(),
        codigoBarras: document.getElementById("prodBarra").value.trim(),
        nombre: document.getElementById("prodNombre").value.trim(),
        tipo: "MERCADERIA", unidadMedida: "UN",
        costoReposicion: Number(document.getElementById("prodCosto").value),
        precioVentaBase: Number(document.getElementById("prodPrecio").value),
        alicuotaIva: Number(document.getElementById("prodIva").value),
        stockMinimoAlerta: Number(document.getElementById("prodMinimo").value || 0)
    };

    if (modoBackendConectado) {
        try {
            const bodyStr = JSON.stringify(nuevo);
            const resp = await fetch("/api/inventario/productos", {
                method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
            });
            if (!resp.ok) {
                const err = await resp.json().catch(() => ({}));
                alert(`Error al crear producto: ${err.message || resp.statusText}`);
                return;
            }
            productosLista.unshift(await resp.json());
            event.target.reset();
            renderizarTablasOperativas();
            renderizarCatalogoPos();
            return;
        } catch (e) {}
    }
    productosLista.unshift(nuevo);
    event.target.reset();
    renderizarTablasOperativas();
    renderizarCatalogoPos();
}

async function emitirFacturaVenta(event) {
    event.preventDefault();
    const tipo = document.getElementById("vtaTipo").value;
    const cliente = document.getElementById("vtaClienteNombre").value.trim() || "Consumidor Final";
    const concepto = document.getElementById("vtaConcepto").value.trim() || "Productos varios";
    const neto = Number(document.getElementById("vtaNeto").value);

    if (modoBackendConectado) {
        try {
            const bodyStr = JSON.stringify({ tipo, subtotalNeto: neto, cliente: { razonSocialNombre: cliente } });
            const resp = await fetch("/api/ventas/facturar", {
                method: "POST", headers: await headersSeguroConIntegridad(bodyStr),
                body: bodyStr
            });
            if (!resp.ok) {
                const err = await resp.json().catch(() => ({}));
                alert(`Error al emitir comprobante: ${err.message || resp.statusText}`);
                return;
            }
            const guardado = mapearComprobanteBackend(await resp.json());
            guardado.concepto = concepto;
            ventasLista.unshift(guardado);
            await Promise.all([cargarDatosDashboard(), cargarDatosOperativosDesdeBackend()]);
            renderizarTablasOperativas();
            return;
        } catch (e) {}
    }

    const iva = tipo === "FACTURA_C" ? 0 : Math.round(neto * 0.21);
    const total = neto + iva;
    const cae = tipo === "PRESUPUESTO" ? "NO FISCAL" : String(Math.floor(70000000000000 + Math.random() * 9000000000000));
    const num = `0001-00000${143 + ventasLista.length}`;
    const fecha = new Date().toISOString().slice(0, 10);

    ventasLista.unshift({ tipo, numero: num, cliente, concepto, fecha, neto, iva, total, cae });
    asientosLista.unshift({ fecha, concepto: `Asiento automático Venta ${tipo} ${num} (${cliente})`, origen: `${tipo}-${num}`, debe: total, haber: total });
    await cargarDatosDashboard();
    renderizarTablasOperativas();
}

async function simularLiquidacionSueldo() {
    const empSelId = document.getElementById("rrhhEmpleadoSelect")?.value;
    const nombreCompleto = document.getElementById("rrhhNombre").value.trim() || "Gómez Laura";
    const cargo = document.getElementById("rrhhCargo").value.trim() || "Administración General";
    const basico = Number(document.getElementById("rrhhBasico").value) || 950000;
    const incluirSac = Boolean(document.getElementById("rrhhIncluirSac")?.checked);
    const periodo = new Date().toISOString().slice(0, 7);

    if (modoBackendConectado) {
        try {
            let empleadoId = empSelId ? Number(empSelId) : null;
            if (!empleadoId) {
                const partes = nombreCompleto.split(/\s+/);
                const bodyEmp = JSON.stringify({ apellido: partes[0] || "Empleado", nombre: partes.slice(1).join(" ") || "Nuevo", puestoCargo: cargo, sueldoBasicoBruto: basico });
                const respEmp = await fetch("/api/rrhh/empleados", {
                    method: "POST", headers: await headersSeguroConIntegridad(bodyEmp), body: bodyEmp
                });
                if (!respEmp.ok) {
                    const err = await respEmp.json().catch(() => ({}));
                    alert(`Error al registrar empleado: ${err.message || respEmp.statusText}`);
                    return;
                }
                const empleado = await respEmp.json();
                empleadoId = empleado.id;
                empleadosLista.push(empleado);
                poblarSelectEmpleadosRrhh();
            }
            const respLiq = await fetch(`/api/rrhh/liquidar/${empleadoId}?periodo=${encodeURIComponent(periodo)}&incluirSac=${incluirSac}`, {
                method: "POST", headers: await headersSeguroConIntegridad("")
            });
            if (!respLiq.ok) {
                const err = await respLiq.json().catch(() => ({}));
                alert(`Error al liquidar sueldo: ${err.message || respLiq.statusText}`);
                return;
            }
            recibosLista.unshift(mapearLiquidacionBackend(await respLiq.json()));
            renderizarTablasOperativas();
            return;
        } catch (e) {}
    }

    const antiguedad = Math.round(basico * 0.01);
    const presentismo = Math.round((basico + antiguedad) * 0.0833);
    const subtotal = basico + antiguedad + presentismo;
    const sac = incluirSac ? Math.round(subtotal * 0.5) : 0;
    const bruto = subtotal + sac;
    const jubilacion = Math.round(bruto * 0.11);
    const ley19032 = Math.round(bruto * 0.03);
    const obraSocial = Math.round(bruto * 0.03);
    const retenciones = jubilacion + ley19032 + obraSocial;

    recibosLista.unshift({
        legajo: `LEG-00${recibosLista.length + 1}`, nombre: nombreCompleto, cuil: "27-38192837-4",
        cargo: cargo + (incluirSac ? " + SAC" : ""), convenio: "Comercio 130/75", periodo,
        basico, antiguedad, presentismo: presentismo + sac, bruto, jubilacion, ley19032, obraSocial,
        retenciones, neto: bruto - retenciones, estado: "LIQUIDADO"
    });
    renderizarTablasOperativas();
}

// =========================================================================
// IA AGÉNTICA, OCR FACTURAS & SIMULADOR CASH-FLOW
// =========================================================================
function enviarPreguntaRapida(texto) {
    document.getElementById("inputPreguntaIA").value = texto;
    consultarAsistenteIA(new Event("submit"));
}

async function consultarAsistenteIA(event) {
    if (event.preventDefault) event.preventDefault();
    const input = document.getElementById("inputPreguntaIA");
    const pregunta = input.value.trim();
    if (!pregunta) return;

    const chat = document.getElementById("chatIaHistorial");
    chat.innerHTML += `<div class="ia-msg user">${escapeHtml(pregunta)}</div>`;
    input.value = "";

    let respuestaTexto = "";
    if (modoBackendConectado && empresaActual.id) {
        try {
            const resp = await fetch("/api/ia/consultar", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify({ pregunta })
            });
            if (resp.ok) {
                const data = await resp.json();
                const tools = (data.herramientasEjecutadas || []).map(t => `<code>${escapeHtml(t)}</code>`).join(" ");
                const acciones = (data.accionesRecomendadas || []).map(a => escapeHtml(a)).join("<br>• ");
                respuestaTexto = `<small class="text-accent">Motor: ${escapeHtml(data.modoMotor || "IA")} ${tools}</small><br>` +
                    `<strong>${escapeHtml(data.analisisEjecutivo)}</strong>` +
                    (acciones ? `<br><br>• ${acciones}` : "");
            }
        } catch (e) {}
    }

    if (!respuestaTexto) {
        const totalVentas = ventasLista.reduce((acc, v) => acc + v.total, 0);
        respuestaTexto = `<small class="text-accent">Motor: MOTOR_AGENTICO_LOCAL <code>tool:bi_dashboard</code> <code>tool:radar_anomalias</code></small><br>` +
            `<strong>Diagnóstico Ejecutivo para ${escapeHtml(empresaActual.razonSocial)}:</strong><br>` +
            `• Opera con <strong>${empresaActual.modulosActivos.length}/66 módulos activos</strong>.<br>` +
            `• Facturación acumulada: <strong>$${totalVentas.toLocaleString("es-AR")}</strong> (Proyección +12%: <strong>$${Math.round(totalVentas * 1.12).toLocaleString("es-AR")}</strong>).<br>` +
            `• Sugerencia: usar el botón <em>Ejecutar OC Automática IA</em> para reponer artículos críticos.`;
    }
    chat.innerHTML += `<div class="ia-msg bot">${respuestaTexto}</div>`;
    chat.scrollTop = chat.scrollHeight;
}

async function ejecutarReposicionIA() {
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/ia/ejecutar-reposicion", { method: "POST", headers: headersTenant() });
            if (resp.ok) {
                const oc = await resp.json();
                await cargarDatosOperativosDesdeBackend();
                renderizarTablasOperativas();
                alert(`🤖 Copiloto IA generó la Orden de Compra ${oc.numeroOrden} por $${Number(oc.totalEstimado || 0).toLocaleString("es-AR")}!`);
                return;
            }
            const err = await resp.json().catch(() => ({}));
            alert(`No se pudo generar la OC automática: ${err.message || resp.statusText}`);
            return;
        } catch (_) {}
    }
    const ocDemo = { numeroOrden: `OC-IA-2026-${Math.floor(1000 + Math.random() * 8999)}`, proveedor: "Siderúrgica & Tecnología Sur S.A.", cuit: "30-50123456-7", estado: "APROBADA", totalEstimado: 1920000 };
    comprasLista.unshift(ocDemo);
    renderizarTablasOperativas();
    alert(`🤖 Copiloto IA generó la Orden de Compra ${ocDemo.numeroOrden} (Modo Demo).`);
}

async function procesarFacturaOcr() {
    const texto = document.getElementById("ocrTextoInput").value;
    const box = document.getElementById("ocrResultadoBox");
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/ia/ocr-factura", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify({ textoFactura: texto })
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                pintarResultadoOcr(data);
            } else {
                box.innerHTML = `<span class="pill-danger">${escapeHtml(data.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    const cuit = (texto.match(/\b(20|23|24|27|30|33|34)-?\d{8}-?\d\b/) || ["30-50123456-7"])[0];
    const cae = (texto.match(/\d{14}/) || ["NO_DETECTADO"])[0];
    pintarResultadoOcr({
        razonSocialEmisor: texto.split("\n")[0] || "Proveedor OCR",
        cuitEmisor: cuit, tipoComprobante: "FACTURA_A", numeroComprobante: "0003-00045821",
        caeArca: cae, subtotalNeto: 1250000, importeIva: 262500, totalFinal: 1512500,
        caeValidoFormato: /^\d{14}$/.test(cae), cuadreMatematicoOk: true, confianzaPorcentaje: 96, observaciones: []
    });
}

function pintarResultadoOcr(d) {
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });
    document.getElementById("ocrResultadoBox").innerHTML = `
        <div class="card" style="background:var(--bg-panel); margin-bottom:0; padding:1rem;">
            <div class="btn-row" style="margin-bottom:0.5rem;">
                <span class="${d.caeValidoFormato ? "pill-success" : "pill-danger"}">CAE: ${d.caeValidoFormato ? "VÁLIDO (14 dígitos)" : "INVÁLIDO"}</span>
                <span class="${d.cuadreMatematicoOk ? "pill-success" : "pill-warning"}">Cuadre: ${d.cuadreMatematicoOk ? "OK" : "REVISAR"}</span>
                <span class="badge-version">Confianza ${d.confianzaPorcentaje}%</span>
            </div>
            <p style="font-size:0.84rem;">
                <strong>Emisor:</strong> ${escapeHtml(d.razonSocialEmisor)} (CUIT: <code>${escapeHtml(d.cuitEmisor)}</code>)<br>
                <strong>Comprobante:</strong> ${escapeHtml(d.tipoComprobante)} ${escapeHtml(d.numeroComprobante)} | <strong>CAE:</strong> <code>${escapeHtml(d.caeArca)}</code><br>
                <strong>Neto:</strong> ${fmt(d.subtotalNeto)} | <strong>IVA:</strong> ${fmt(d.importeIva)} | <strong>Total:</strong> <strong class="text-success">${fmt(d.totalFinal)}</strong>
            </p>
        </div>
    `;
}

async function simularCashFlow() {
    const variacionDolarPct = Number(document.getElementById("simDolar").value);
    const tasaMorosidadPct = Number(document.getElementById("simMora").value);
    const horizonteDias = Number(document.getElementById("simDias").value);

    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/ia/simular-cashflow", {
                method: "POST", headers: headersTenant(true),
                body: JSON.stringify({ variacionDolarPct, tasaMorosidadPct, horizonteDias })
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                pintarResultadoCashFlow(data);
            } else {
                document.getElementById("simCashFlowResultado").innerHTML = `<span class="pill-danger">${escapeHtml(data.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }

    const ventasBase = Math.max(ventasLista.reduce((a, v) => a + v.total, 0), 1500000);
    const meses = horizonteDias / 30;
    const ingresos = Math.round(ventasBase * 1.12 * meses * (1 - tasaMorosidadPct / 100));
    const egresos = Math.round(650000 * meses * (1 + variacionDolarPct / 100));
    const neto = ingresos - egresos;
    pintarResultadoCashFlow({
        horizonteDias, ingresosProyectados: ingresos, egresosAjustadosDolar: egresos,
        flujoNetoProyectado: neto, semaforo: neto >= 0 ? "SALUDABLE" : "DEFICIT_PROYECTADO",
        recomendacionEjecutiva: neto >= 0 ? "Superávit proyectado. Colocar excedentes o adelantar stock dolarizado." : "Déficit proyectado: ajustar precios por tipo de cambio y acelerar cobranzas."
    });
}

function pintarResultadoCashFlow(r) {
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });
    const ok = r.semaforo === "SALUDABLE";
    document.getElementById("simCashFlowResultado").innerHTML = `
        <div class="card" style="background:var(--bg-panel); margin-bottom:0; padding:1rem;">
            <span class="${ok ? "pill-success" : "pill-danger"}">${escapeHtml(r.semaforo)} (${r.horizonteDias} días)</span>
            <p style="font-size:0.85rem; margin-top:0.5rem;">
                Ingresos proyectados: <strong class="text-success">${fmt(r.ingresosProyectados)}</strong><br>
                Egresos ajustados USD: <strong class="text-warning">${fmt(r.egresosAjustadosDolar)}</strong><br>
                Flujo Neto Estimado: <strong class="${ok ? "text-success" : "text-warning"}">${fmt(r.flujoNetoProyectado)}</strong><br>
                <small class="text-muted">${escapeHtml(r.recomendacionEjecutiva)}</small>
            </p>
        </div>
    `;
}

// =========================================================================
// FINANZAS: BIMONEDA USD, CONCILIACIÓN BANCARIA & EXPORTACIONES CSV
// =========================================================================
async function guardarCotizacionUsd(event) {
    event.preventDefault();
    const payload = {
        monedaOrigen: "USD", monedaDestino: "ARS",
        tipoCambio: document.getElementById("cotTipo").value,
        valorCompra: Number(document.getElementById("cotCompra").value),
        valorVenta: Number(document.getElementById("cotVenta").value)
    };
    cotizacionUsdVenta = payload.valorVenta;

    if (modoBackendConectado) {
        try {
            const bodyStr = JSON.stringify(payload);
            const resp = await fetch("/api/finanzas/cotizaciones", {
                method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                cotizacionesLista.unshift(data);
                renderizarTablasOperativas();
            } else {
                alert(`Error actualizando cotización: ${data.message || resp.statusText}`);
            }
            return;
        } catch (_) {}
    }
    cotizacionesLista.unshift(payload);
    renderizarTablasOperativas();
}

async function ejecutarConciliacionBancaria() {
    const raw = document.getElementById("extractoBancoInput").value.trim();
    const lineas = raw.split("\n").map(l => l.split(";")).filter(p => p.length >= 2).map(p => ({
        fecha: new Date().toISOString().slice(0, 10),
        referencia: p[0].trim(),
        monto: Number(p[1].trim()),
        descripcion: (p[2] || "Movimiento bancario").trim()
    }));

    if (modoBackendConectado) {
        try {
            const bodyStr = JSON.stringify(lineas);
            const resp = await fetch("/api/finanzas/tesoreria/conciliar", {
                method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
            });
            const r = await resp.json().catch(() => ({}));
            if (resp.ok) {
                document.getElementById("resultadoConciliacion").innerHTML =
                    `<span class="pill-success">Conciliados: ${r.totalConciliados}/${r.totalLineasExtracto}</span> <small class="text-muted">Sin match ERP: ${r.pendientesEnBancoSinErp} | Pendientes ERP: ${r.pendientesEnErpSinBanco}</small>`;
                await cargarDatosParaVista("finanzas", true);
            } else {
                document.getElementById("resultadoConciliacion").innerHTML = `<span class="pill-danger">${escapeHtml(r.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    document.getElementById("resultadoConciliacion").innerHTML =
        `<span class="pill-success">Conciliación Demo: ${lineas.length}/${lineas.length} renglones cruzados automáticamente.</span>`;
}

async function descargarCsvEndpoint(url, filename) {
    if (!modoBackendConectado) {
        alert("La descarga directa de CSV desde servidor requiere el backend conectado a MySQL.");
        return;
    }
    try {
        const resp = await fetch(url, { headers: headersTenant() });
        if (!resp.ok) {
            const err = await resp.json().catch(() => ({}));
            alert(`No se pudo exportar: ${err.message || resp.statusText}`);
            return;
        }
        const blob = await resp.blob();
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = filename;
        a.click();
        URL.revokeObjectURL(a.href);
    } catch (e) {
        alert("Error descargando reporte CSV.");
    }
}

// =========================================================================
// AUTOMATIZACIÓN: WORKFLOWS, WEBHOOKS, OUTBOX, E-COMMERCE & PORTALES
// =========================================================================
async function crearWorkflowNoCode(event) {
    event.preventDefault();
    const payload = {
        nombre: document.getElementById("wfNombre").value.trim(),
        disparador: document.getElementById("wfDisparador").value,
        montoUmbral: Number(document.getElementById("wfUmbral").value || 0),
        accion: document.getElementById("wfAccion").value,
        destinoNotificacion: "gerencia@mierp.com.ar"
    };
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/automatizacion/workflows", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify(payload)
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                workflowsLista.unshift(data);
                event.target.reset();
                renderizarTablasOperativas();
            } else {
                alert(`Error creando workflow: ${data.message || resp.statusText}`);
            }
            return;
        } catch (_) {}
    }
    workflowsLista.unshift({ ...payload, vecesEjecutada: 0 });
    event.target.reset();
    renderizarTablasOperativas();
}

async function registrarWebhook(event) {
    event.preventDefault();
    const payload = {
        nombreIntegracion: document.getElementById("whNombre").value.trim(),
        urlDestino: document.getElementById("whUrl").value.trim(),
        eventoSuscripto: "TODOS"
    };
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/automatizacion/webhooks", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify(payload)
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                event.target.reset();
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">Webhook "${escapeHtml(payload.nombreIntegracion)}" suscripto con firma HMAC-SHA256.</span>`;
            } else {
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-danger">${escapeHtml(data.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    event.target.reset();
    document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">Webhook "${escapeHtml(payload.nombreIntegracion)}" registrado (Modo Demo).</span>`;
}

async function sincronizarEcommerce(canal) {
    if (modoBackendConectado) {
        try {
            const resp = await fetch(`/api/automatizacion/ecommerce/sync?canal=${encodeURIComponent(canal)}`, {
                method: "POST", headers: headersTenant()
            });
            const r = await resp.json().catch(() => ({}));
            if (resp.ok) {
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">${escapeHtml(r.mensaje)}</span> (Outbox #${r.outboxEventId})`;
            } else {
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-danger">${escapeHtml(r.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">Catálogo sincronizado hacia ${escapeHtml(canal)} (${productosLista.length} artículos encolados en Outbox).</span>`;
}

async function procesarOutboxEventos() {
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/automatizacion/outbox/procesar", { method: "POST", headers: headersTenant() });
            const r = await resp.json().catch(() => ({}));
            if (resp.ok) {
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">Outbox procesado: ${r.entregados} entregados / ${r.errores} con error (de ${r.procesados}).</span>`;
            } else {
                document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-danger">${escapeHtml(r.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    document.getElementById("outboxResumenBox").innerHTML = `<span class="pill-success">Cola Outbox procesada sin eventos pendientes.</span>`;
}

async function consultarPortalAutogestion() {
    const tipo = document.getElementById("portalTipo").value;
    const cuit = document.getElementById("portalCuitInput").value.trim();
    const box = document.getElementById("portalPreviewBox");

    if (modoBackendConectado) {
        const url = tipo === "cliente"
            ? `/api/portal/clientes/${encodeURIComponent(cuit)}/resumen`
            : `/api/portal/proveedores/${encodeURIComponent(cuit)}/resumen`;
        try {
            const resp = await fetch(url, { headers: headersTenant() });
            if (resp.ok) {
                const d = await resp.json();
                if (tipo === "cliente") {
                    box.innerHTML = `<div class="card" style="background:var(--bg-panel); margin-bottom:0; padding:1rem;">
                        <strong>Portal Cliente: ${escapeHtml(d.cliente.razonSocialNombre)}</strong> | Saldo Cta. Cte.: <strong class="text-warning">$${Number(d.saldoCuentaCorriente || 0).toLocaleString("es-AR")}</strong> | Comprobantes disponibles: <strong>${d.cantidadComprobantes}</strong>
                    </div>`;
                } else {
                    box.innerHTML = `<div class="card" style="background:var(--bg-panel); margin-bottom:0; padding:1rem;">
                        <strong>Portal Proveedor: ${escapeHtml(d.proveedor.razonSocial)}</strong> | Saldo a Cobrar: <strong class="text-success">$${Number(d.saldoACobrar || 0).toLocaleString("es-AR")}</strong> | Calificación: <strong>${d.calificacionDesempeno}/5 ★</strong> | Órdenes: <strong>${d.cantidadOrdenes}</strong>
                    </div>`;
                }
                return;
            }
            const err = await resp.json().catch(() => ({}));
            box.innerHTML = `<span class="pill-warning">${escapeHtml(err.message || "Sin resultados")}</span>`;
            return;
        } catch (_) {}
    }
    box.innerHTML = `<div class="card" style="background:var(--bg-panel); margin-bottom:0; padding:1rem;">
        <strong>Vista Previa Portal (${escapeHtml(tipo.toUpperCase())}) — CUIT ${escapeHtml(cuit)}</strong><br>
        <small class="text-muted">Comprobantes descargables en PDF con QR ARCA y estado de cuenta corriente actualizado en tiempo real.</small>
    </div>`;
}

// =========================================================================
// SEGURIDAD JWT, 2FA TOTP & AUDITORÍA HASH-CHAIN SHA-256
// =========================================================================
async function iniciarSesionJwt(event) {
    event.preventDefault();
    const email = document.getElementById("authEmail").value.trim();
    const password = document.getElementById("authPassword").value;
    const codigoTotp = document.getElementById("authTotp").value.trim();

    if (modoBackendConectado) {
        try {
            const bodyStr = JSON.stringify({ email, password, codigoTotp: codigoTotp || null });
            const resp = await fetch("/api/auth/login", {
                method: "POST",
                headers: await headersSeguroConIntegridad(bodyStr, false),
                body: bodyStr
            });
            const data = await resp.json().catch(() => ({}));
            if (!resp.ok) {
                document.getElementById("authMfaBox").innerHTML = `<span class="pill-danger">${escapeHtml(data.message || "Error de autenticación")}</span>`;
                return;
            }
            jwtToken = data.token;
            jwtEmail = data.email;
            jwtEmpresaId = Number(data.empresaId || 0);
            jwtModulosPermitidos = Array.isArray(data.modulosPermitidos) ? data.modulosPermitidos : ["*"];
            localStorage.setItem("mierp_jwt", jwtToken);
            localStorage.setItem("mierp_email", jwtEmail);
            localStorage.setItem("mierp_jwt_empresa_id", String(jwtEmpresaId));
            localStorage.setItem("mierp_jwt_mods", JSON.stringify(jwtModulosPermitidos));
            actualizarBadgeJwt();
            document.getElementById("authMfaBox").innerHTML = `<span class="pill-success">JWT HMAC-SHA256 activo para ${escapeHtml(data.email)} (${escapeHtml(data.empresaNombre || "")})</span><div class="hash-code" style="margin-top:0.4rem;">Bearer ${escapeHtml(jwtToken.slice(0, 58))}...</div>`;
            await cargarEmpresaAutenticadaYArrancar();
            return;
        } catch (_) {}
    }
    jwtEmail = email;
    jwtToken = "demo.jwt.hmacsha256";
    jwtEmpresaId = empresaActual ? empresaActual.id : 1;
    actualizarBadgeJwt();
    document.getElementById("authMfaBox").innerHTML = `<span class="pill-success">Sesión JWT simulada para ${escapeHtml(email)}</span>`;
}

function cerrarSesionJwt(silencioso = false) {
    jwtToken = "";
    jwtEmail = "";
    jwtEmpresaId = 0;
    jwtModulosPermitidos = ["*"];
    localStorage.removeItem("mierp_jwt");
    localStorage.removeItem("mierp_email");
    localStorage.removeItem("mierp_jwt_empresa_id");
    localStorage.removeItem("mierp_jwt_mods");
    actualizarBadgeJwt();
    if (!silencioso) {
        abrirModalLoginZeroTrust();
    }
}

async function configurarMfa2FA() {
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/auth/mfa/setup", {
                method: "POST", headers: await headersSeguroConIntegridad("")
            });
            const data = await resp.json().catch(() => ({}));
            if (!resp.ok) {
                document.getElementById("authMfaBox").innerHTML = `<span class="pill-warning">${escapeHtml(data.message || "Error configurando 2FA")}</span>`;
                return;
            }
            document.getElementById("authMfaBox").innerHTML = `
                <div class="card" style="background:var(--bg-panel); padding:0.9rem; margin-bottom:0;">
                    <strong>Secreto TOTP Base32 (${escapeHtml(data.email)}):</strong> <code>${escapeHtml(data.secretBase32)}</code><br>
                    <small class="text-muted">Escaneá o cargá la URI en Google Authenticator: ${escapeHtml(data.otpAuthUri)}</small>
                    <div class="ia-input-row" style="margin-top:0.6rem;">
                        <input type="text" id="mfaConfirmCodeInput" placeholder="Ingresá los 6 dígitos de tu app Authenticator" value="${escapeHtml(data.codigoPruebaActual || "")}">
                        <button type="button" class="btn-primary" onclick="activarMfaConfirmado()">✅ Activar 2FA</button>
                    </div>
                </div>
            `;
            return;
        } catch (_) {}
    }
    document.getElementById("authMfaBox").innerHTML = `<span class="pill-success">2FA TOTP (RFC 6238) listo para Google Authenticator (Modo Demo).</span>`;
}

async function activarMfaConfirmado() {
    const codigo = (document.getElementById("mfaConfirmCodeInput")?.value || "").trim();
    const resp = await fetch(`/api/auth/mfa/activar?codigoTotp=${encodeURIComponent(codigo)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    document.getElementById("authMfaBox").innerHTML = resp.ok
        ? `<span class="pill-success">${escapeHtml(d.mensaje)}</span>`
        : `<span class="pill-danger">${escapeHtml(d.message || "Error activando 2FA")}</span>`;
}

async function verificarCadenaAuditoria() {
    const box = document.getElementById("verificacionCadenaBox");
    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/auditoria/verificar-integridad", { headers: headersTenant() });
            const r = await resp.json().catch(() => ({}));
            if (resp.ok) {
                box.innerHTML = `<span class="${r.integra ? "pill-success" : "pill-danger"}">${escapeHtml(r.mensaje)}</span>
                    <div class="hash-code" style="margin-top:0.35rem;">Registros: ${r.totalRegistros} | Último SHA-256: ${escapeHtml(r.ultimoHash)}</div>`;
            } else {
                box.innerHTML = `<span class="pill-danger">${escapeHtml(r.message || resp.statusText)}</span>`;
            }
            return;
        } catch (_) {}
    }
    box.innerHTML = `<span class="pill-success">Cadena SHA-256 íntegra (Modo Demo: ${auditoriaLista.length} bloques verificados sin alteraciones).</span>`;
}

async function cargarEstadoEscudoSeguridad() {
    const box = document.getElementById("escudoSeguridadResumen");
    const tbody = document.getElementById("tablaAmenazasSeguridad");
    if (!box || !tbody || !modoBackendConectado) return;
    try {
        const resp = await fetch("/api/seguridad/estado-escudo", { headers: headersTenant() });
        if (!resp.ok) return;
        const d = await resp.json();
        box.innerHTML = `
            <div class="kpi-card"><span class="kpi-label">Estado del Escudo</span><h3 class="text-success">ACTIVO</h3><small class="kpi-sub">${escapeHtml(d.nivelProteccion)}</small></div>
            <div class="kpi-card"><span class="kpi-label">WAF + MITM / Replay</span><h3 class="text-accent">${(d.ataquesWafBloqueados || 0) + (d.ataquesConexionMitmBloqueados || 0)}</h3><small class="kpi-sub">WAF: ${d.ataquesWafBloqueados || 0} · Conexión: ${d.ataquesConexionMitmBloqueados || 0}</small></div>
            <div class="kpi-card"><span class="kpi-label">Fraudes / Cuatro Ojos</span><h3 class="text-warning">${d.alertasFraudeBloqueadas}</h3><small class="kpi-sub">Doble cobro / Auto-aprobación / Tampering</small></div>
            <div class="kpi-card"><span class="kpi-label">Fuerza Bruta / Rate Limit</span><h3>${d.bloqueosFuerzaBruta + d.bloqueosRateLimit}</h3><small class="kpi-sub">Bloqueos activos: ${d.cuentasBloqueadasActualmente}</small></div>
        `;
        const evs = d.eventosRecientes || [];
        tbody.innerHTML = evs.length
            ? evs.slice(0, 8).map(e => `<tr><td>${escapeHtml(String(e.fechaHora || "").replace("T", " ").slice(0, 19))}</td><td><span class="${e.severidad === "CRITICA" ? "pill-danger" : "pill-warning"}">${escapeHtml(e.severidad)}</span></td><td><code>${escapeHtml(e.tipo)}</code></td><td>${escapeHtml(e.origen)}</td><td>${escapeHtml(e.detalle)}</td></tr>`).join("")
            : `<tr><td colspan="5" class="text-success">Sin ataques ni intentos de fraude detectados. Todos los escudos operativos.</td></tr>`;
    } catch (_) {}
}

// =========================================================================
// BÓVEDA CRIPTOGRÁFICA ZERO-TRUST (Ed25519, MERKLE, MITM, REPLAY, BÚNKER, CUATRO OJOS)
// =========================================================================
async function cargarBovedaYProcesos() {
    if (!modoBackendConectado) return;
    const headers = headersTenant();
    try {
        const [rCert, rProc] = await Promise.all([
            fetch("/api/boveda/certificado-publico", { headers }),
            fetch("/api/boveda/procesos-criticos", { headers })
        ]);
        if (rCert.ok) {
            const c = await rCert.json();
            modoBunkerActual = Boolean(c.modoBunkerActivo);
            const btnBunker = document.getElementById("btnModoBunker");
            if (btnBunker) {
                btnBunker.textContent = modoBunkerActual ? "✅ Desactivar Modo Búnker" : "🚨 Activar Modo Búnker";
            }
            document.getElementById("bovedaCertificadoBox").innerHTML = `
                <div class="kpi-card"><span class="kpi-label">Firma Digital Asimétrica</span><h3 class="text-accent" style="font-size:1.15rem;">Ed25519</h3><small class="kpi-sub">Key ID: <code>${escapeHtml(c.clavePublicaFingerprint)}</code></small></div>
                <div class="kpi-card"><span class="kpi-label">Documentos Sellados</span><h3 class="text-success">${c.documentosSellados}</h3><small class="kpi-sub">Facturas, Asientos, Recibos, OCs, OPs</small></div>
                <div class="kpi-card"><span class="kpi-label">Merkle Root Vigente</span><h3 style="font-size:0.95rem;"><code>${escapeHtml(String(c.merkleRootActual || "").slice(0, 16))}…</code></h3><small class="kpi-sub">Cadena criptográfica anti-tampering</small></div>
                <div class="kpi-card"><span class="kpi-label">Modo Búnker (Lockdown)</span><h3 class="${modoBunkerActual ? "text-warning" : "text-success"}">${modoBunkerActual ? "CONGELADO" : "OPERATIVO"}</h3><small class="kpi-sub">Web Crypto SHA-256 + Nonce activo</small></div>
            `;
        }
        if (rProc.ok) {
            renderizarTablaProcesosCriticos(await rProc.json());
        }
    } catch (_) {}
}

function renderizarTablaProcesosCriticos(lista) {
    const body = document.getElementById("tablaProcesosCriticos");
    if (!body) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    body.innerHTML = lista.length
        ? lista.map(p => {
            const pendiente = p.estado === "PENDIENTE_SEGUNDA_FIRMA";
            const cls = p.estado === "APROBADO_DOBLE_CONTROL" ? "pill-success" : (pendiente ? "pill-warning" : "pill-danger");
            return `<tr>
                <td><code>${escapeHtml(p.tipoProceso)}</code></td>
                <td>${escapeHtml(p.descripcion)}</td>
                <td class="text-accent"><strong>${fmt(p.montoInvolucrado)}</strong></td>
                <td><small>Inició: <strong>${escapeHtml(p.usuarioSolicitante)}</strong><br>Firmó 2do: ${escapeHtml(p.usuarioAprobador || "Pendiente")}</small></td>
                <td><span class="${cls}">${escapeHtml(p.estado)}</span></td>
                <td class="btn-row">
                    ${pendiente ? `
                        <button class="btn-outline-sm" style="width:auto; padding:0.25rem 0.5rem; border-color:var(--danger); color:var(--danger);" data-proc-action="self" data-proc-id="${p.id}" data-proc-sol="${escapeHtml(p.usuarioSolicitante)}">🚫 Auto-Aprobar</button>
                        <button class="btn-outline-sm" style="width:auto; padding:0.25rem 0.5rem;" data-proc-action="second" data-proc-id="${p.id}" data-proc-sol="${escapeHtml(p.usuarioSolicitante)}">✅ 2da Firma</button>
                    ` : `<code class="hash-code">Ed25519 OK</code>`}
                </td>
            </tr>`;
        }).join("")
        : `<tr><td colspan="6" class="text-muted">Sin procesos críticos pendientes.</td></tr>`;
}

async function auditarBovedaEd25519() {
    if (!modoBackendConectado) return;
    const resp = await fetch("/api/boveda/verificar-todo", { headers: headersTenant() });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error auditando bóveda"); return; }

    document.getElementById("bovedaVeredictoBox").innerHTML = `
        <span class="${d.sistemaIntegro ? "pill-success" : "pill-danger"}">${escapeHtml(d.veredicto)}</span>
        <small class="text-muted" style="margin-left:0.5rem;">Íntegros: ${d.documentosIntegros}/${d.totalSellados} | Alterados: ${d.documentosAlterados}</small>
    `;
    const body = document.getElementById("tablaSellosBoveda");
    body.innerHTML = (d.detalleDocumentos || []).slice(0, 12).map(s => `<tr>
        <td><code>${escapeHtml(s.tipoDocumento)}</code></td>
        <td><strong>${escapeHtml(s.referencia)}</strong></td>
        <td class="hash-code">${escapeHtml(s.huellaCorta)}…</td>
        <td><span class="${s.firmaEd25519Valida ? "pill-success" : "pill-danger"}">${s.firmaEd25519Valida ? "VÁLIDA" : "INVÁLIDA"}</span></td>
        <td><span class="${s.datosMySqlIntactos ? "pill-success" : "pill-danger"}">${s.datosMySqlIntactos ? "INTACTO" : "ALTERADO"}</span></td>
        <td>
            <span class="${s.estado === "INTEGRO_ED25519" ? "pill-success" : "pill-danger"}">${escapeHtml(s.estado)}</span>
            ${s.urlVerificacionPublica ? `<button class="btn-outline-sm" style="width:auto; padding:0.18rem 0.45rem; margin-left:0.35rem;" data-verify-public-url="${escapeHtml(s.urlVerificacionPublica)}">🌐 QR Público</button>` : ""}
        </td>
    </tr>`).join("") || `<tr><td colspan="6" class="text-muted">Sin documentos sellados aún.</td></tr>`;
    await cargarEstadoEscudoSeguridad();
}

async function verificarQrPublicoSello(urlPublica) {
    try {
        // Endpoint público sin JWT para demostrar verificación externa independiente
        const resp = await fetch(urlPublica);
        const d = await resp.json().catch(() => ({}));
        alert(`🌐 VERIFICADOR PÚBLICO QR Ed25519\n${d.veredicto || "Error"}\n\nEmisor: ${d.emisor || "--"} (CUIT ${d.cuitEmisor || "--"})\nDocumento: ${d.referencia || "--"}\nHuella SHA-256: ${String(d.huellaSha256 || "").slice(0, 24)}…\nFirma Ed25519: ${d.firmaEd25519Valida ? "VÁLIDA ✅" : "INVÁLIDA ❌"}\nRegistro MySQL: ${d.integridadRegistroMySql ? "INTACTO ✅" : "ALTERADO ❌"}`);
    } catch (_) {
        alert("No se pudo verificar el certificado público.");
    }
}

async function crearProcesoCuatroOjos(event) {
    event.preventDefault();
    if (!modoBackendConectado) return;
    const bodyStr = JSON.stringify({
        tipoProceso: document.getElementById("procTipo").value,
        descripcion: document.getElementById("procDesc").value.trim(),
        montoInvolucrado: Number(document.getElementById("procMonto").value || 0)
    });
    const resp = await fetch("/api/boveda/procesos-criticos", {
        method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error creando solicitud"); return; }
    event.target.reset();
    await cargarBovedaYProcesos();
}

async function decidirProcesoCuatroOjos(id, aprobador, passwordAprobador, aprobar) {
    const qs = `aprobador=${encodeURIComponent(aprobador || "")}&passwordAprobador=${encodeURIComponent(passwordAprobador || "")}&aprobar=${aprobar}`;
    const resp = await fetch(`/api/boveda/procesos-criticos/${id}/decidir?${qs}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(`🛡️ BLOQUEADO POR REGLA CUATRO OJOS (HTTP ${resp.status}):\n${d.message}`);
        await cargarEstadoEscudoSeguridad();
        return;
    }
    alert(`✅ Proceso #${id} sellado con doble control y firma Ed25519 por ${d.usuarioAprobador}.`);
    await Promise.all([cargarBovedaYProcesos(), cargarEstadoEscudoSeguridad()]);
}

async function toggleModoBunker() {
    if (!modoBackendConectado) return;
    const activar = !modoBunkerActual;
    const resp = await fetch(`/api/boveda/modo-bunker?activar=${activar}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    alert(d.mensaje || d.message || "Estado actualizado");
    await Promise.all([cargarBovedaYProcesos(), cargarEstadoEscudoSeguridad()]);
}

async function probarAtaqueMitmEnVivo() {
    if (!modoBackendConectado) return;
    const h = headersTenant(true);
    h["X-MiERP-Body-Hash"] = "000000000000000000000000000000000000000000000000000000000000dead";
    const resp = await fetch("/api/ia/consultar", {
        method: "POST", headers: h, body: JSON.stringify({ pregunta: "Monto alterado en tránsito por MITM" })
    });
    const d = await resp.json().catch(() => ({}));
    alert(`🛡️ SIMULACIÓN MITM EN VIVO\nHTTP ${resp.status} (${d.error}):\n${d.message}`);
    await cargarEstadoEscudoSeguridad();
}

async function probarReplayAttackEnVivo() {
    if (!modoBackendConectado) return;
    const nonceFijo = "replay-test-" + Date.now();
    const h = headersTenant(true);
    h["X-MiERP-Nonce"] = nonceFijo;
    h["X-MiERP-Timestamp"] = String(Date.now());
    const body = JSON.stringify({ textoFactura: "TEST\nTOTAL: 100" });
    await fetch("/api/ia/ocr-factura", { method: "POST", headers: h, body });
    const resp2 = await fetch("/api/ia/ocr-factura", { method: "POST", headers: h, body });
    const d2 = await resp2.json().catch(() => ({}));
    alert(`🛡️ SIMULACIÓN REPLAY ATTACK (2da petición con mismo Nonce)\nHTTP ${resp2.status} (${d2.error}):\n${d2.message}`);
    await cargarEstadoEscudoSeguridad();
}

async function validarCuitAntiFraude() {
    const cuit = document.getElementById("cuitValidarInput").value.trim();
    const out = document.getElementById("cuitValidarResultado");
    if (!modoBackendConectado) return;
    try {
        const resp = await fetch(`/api/seguridad/validar-cuit?cuit=${encodeURIComponent(cuit)}`, { headers: headersTenant() });
        const d = await resp.json().catch(() => ({}));
        out.innerHTML = resp.ok
            ? `<span class="${d.validoModulo11 ? "pill-success" : "pill-danger"}">${escapeHtml(d.mensaje)}</span>`
            : `<span class="pill-danger">${escapeHtml(d.message || resp.statusText)}</span>`;
    } catch (_) {}
}

async function probarEscudoWafEnVivo() {
    if (!modoBackendConectado) return;
    const resp = await fetch("/api/ia/consultar", {
        method: "POST",
        headers: headersTenant(true),
        body: JSON.stringify({ pregunta: "<script>alert(document.cookie)</script> UNION SELECT * FROM usuarios" })
    });
    const d = await resp.json().catch(() => ({}));
    alert(`🛡️ PRUEBA WAF EN VIVO\nHTTP ${resp.status} (${d.error || "BLOCKED"}):\n${d.message || "Ataque bloqueado"}`);
    await cargarEstadoEscudoSeguridad();
}

async function emitirNotaCreditoDesdeTabla(comprobanteId) {
    if (!modoBackendConectado || !comprobanteId) return;
    if (!confirm("¿Emitir Nota de Crédito ARCA asociada a este comprobante (reversión contable automática)?")) return;
    const resp = await fetch(`/api/ventas/comprobantes/${comprobanteId}/nota-credito`, {
        method: "POST", headers: headersTenant()
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(`No se pudo emitir la Nota de Crédito: ${d.message || resp.statusText}`);
        return;
    }
    alert(`✅ Nota de Crédito autorizada (CAE: ${d.caeArca}) y revertida en Libro Diario.`);
    vistasCargadas.delete("finanzas");
    await Promise.all([cargarDatosDashboard(), cargarDatosParaVista("ventas", true)]);
}

async function recibirOrdenCompraDesdeTabla(ordenId) {
    if (!modoBackendConectado || !ordenId) return;
    const resp = await fetch(`/api/compras/ordenes/${ordenId}/recibir?observaciones=${encodeURIComponent("Recepción conforme verificada en depósito")}`, {
        method: "POST", headers: headersTenant()
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(`No se pudo recibir la orden: ${d.message || resp.statusText}`);
        return;
    }
    alert(`✅ Orden ${d.numeroOrden} recibida conforme: stock, costo de reposición, deuda y Libro Diario actualizados.`);
    vistasCargadas.delete("finanzas");
    vistasCargadas.delete("inventario");
    await Promise.all([cargarDatosDashboard(), cargarDatosParaVista("compras", true)]);
}

async function aprobarCalidadProduccion(ordenId, planificado) {
    if (!modoBackendConectado || !ordenId) return;
    const resp = await fetch(`/api/produccion/ordenes/${ordenId}/control-calidad?aprobadas=${planificado}&rechazadas=0&dictamen=${encodeURIComponent("Lote aprobado conforme ISO 9001")}`, {
        method: "POST", headers: headersTenant()
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(`Error en Control de Calidad: ${d.message || resp.statusText}`);
        return;
    }
    alert(`✅ Orden ${d.numeroOrden} cerrada con Control de Calidad aprobado (${planificado} UN).`);
    await cargarDatosParaVista("produccion", true);
}

// =========================================================================
// MIERP VISION STUDIO MULTIDIMENSIONAL (Slicers, Ejercicios, Clientes, Productos, Materia Prima)
// =========================================================================
// Tooltips seguros anti-XSS usando textContent (sin innerHTML ni onmousemove inline)
function mostrarTooltipPbiSeguro(evt, plainText) {
    const tip = document.getElementById("pbiTooltip");
    if (!tip) return;
    tip.textContent = plainText || "";
    tip.style.whiteSpace = "pre-line";
    tip.style.display = "block";
    tip.style.left = Math.min(window.innerWidth - 275, evt.clientX + 14) + "px";
    tip.style.top = Math.min(window.innerHeight - 120, evt.clientY + 14) + "px";
}

function ocultarTooltipPbi() {
    const tip = document.getElementById("pbiTooltip");
    if (tip) tip.style.display = "none";
}

function cambiarPaginaVision(pagina) {
    document.querySelectorAll(".pbi-page").forEach(p => p.classList.remove("active"));
    const target = document.getElementById(`pbi-page-${pagina}`);
    if (target) target.classList.add("active");
    document.querySelectorAll(".pbi-tab-btn").forEach(b => b.classList.remove("active"));
    const btn = document.querySelector(`.pbi-tab-btn[data-pbi-page="${pagina}"]`);
    if (btn) btn.classList.add("active");
}

function limpiarSlicersVision() {
    document.getElementById("pbiSlicerEjercicio").value = "TODOS";
    document.getElementById("pbiSlicerTipoProd").value = "TODOS";
    document.getElementById("pbiSlicerIva").value = "TODOS";
    recargarCuboVision();
}

async function recargarCuboVision() {
    if (!modoBackendConectado || !empresaActual) return;
    const ej = document.getElementById("pbiSlicerEjercicio")?.value || "2026";
    const tp = document.getElementById("pbiSlicerTipoProd")?.value || "TODOS";
    const iva = document.getElementById("pbiSlicerIva")?.value || "TODOS";

    try {
        const url = `/api/analitica/vision-studio?ejercicio=${encodeURIComponent(ej)}&tipoProducto=${encodeURIComponent(tp)}&condicionIva=${encodeURIComponent(iva)}`;
        const r = await fetch(url, { headers: headersTenant() });
        if (!r.ok) return;
        cuboVision = await r.json();
        analiticaPanel360 = cuboVision.panel360;
        renderizarCuboVision();
        renderizarPanelAnalitica360();
    } catch (_) {}
}

function renderizarCuboVision() {
    if (!cuboVision) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const k = cuboVision.kpisEjecutivos || {};

    // KPI Strip
    document.getElementById("pbiKpiFact").textContent = fmt(k.facturacionEjercicio);
    const yoy = Number(k.variacionYoYPct || 0);
    document.getElementById("pbiKpiYoY").innerHTML = `<span class="${yoy >= 0 ? "text-success" : "text-warning"}">${yoy >= 0 ? "▲ +" : "▼ "}${yoy}% vs ejercicio anterior</span>`;
    document.getElementById("pbiKpiUtil").textContent = fmt(k.utilidadEjercicio);
    document.getElementById("pbiKpiMargen").textContent = `Margen neto: ${k.margenNetoEjercicioPct ?? 0}%`;
    document.getElementById("pbiKpiStock").textContent = fmt(k.valorStockVenta);
    document.getElementById("pbiKpiStockCosto").textContent = `Costo: ${fmt(k.valorStockCosto)} · Alertas: ${k.alertasStockCritico ?? 0}`;
    document.getElementById("pbiKpiMp").textContent = fmt(k.capitalMateriaPrima);
    document.getElementById("pbiKpiMpCrit").textContent = `Críticas: ${k.materiasPrimasCriticas ?? 0} · BOMs: ${k.formulasBomActivas ?? 0}`;
    document.getElementById("pbiKpiCartera").textContent = fmt(k.carteraClientesTotal);
    document.getElementById("pbiKpiTop3").textContent = `Top 3 clientes: ${k.concentracionTop3ClientesPct ?? 0}%`;

    // Página 1: Ejercicios & P&L
    const ej = cuboVision.porEjercicios || {};
    renderizarPbiComboMensual(ej.mensual || []);
    renderizarPbiYoY(ej.anual || []);

    document.getElementById("tablaPbiAnual").innerHTML = (ej.anual || []).map(a =>
        `<tr><td><strong>${escapeHtml(a.ejercicio)}</strong></td><td>${a.meses}</td><td>${fmt(a.ventas)}</td><td class="text-success"><strong>${fmt(a.utilidad)}</strong></td><td class="text-accent">${a.margenPct}%</td><td><span class="${Number(a.variacionYoYPct) >= 0 ? "pill-success" : "pill-warning"}">${Number(a.variacionYoYPct) >= 0 ? "+" : ""}${a.variacionYoYPct}%</span></td></tr>`
    ).join("") || `<tr><td colspan="6" class="text-muted">Sin datos anuales.</td></tr>`;

    document.getElementById("tablaPbiTrimestral").innerHTML = (ej.trimestral || []).map(t =>
        `<tr><td><code>${escapeHtml(t.trimestre)}</code></td><td><strong>${fmt(t.ventas)}</strong></td><td class="text-warning">${fmt(t.costos)}</td><td class="text-success"><strong>${fmt(t.utilidad)}</strong></td><td class="text-accent">${t.margenPct}%</td></tr>`
    ).join("") || `<tr><td colspan="5" class="text-muted">Sin trimestres para el filtro.</td></tr>`;

    // Página 2: Clientes
    const cli = cuboVision.porClientes || {};
    renderizarHorizontalBarsSvg("pbiClientesBarSvg", (cli.ranking || []).map(c => ({
        label: c.nombre, val: Number(c.totalFacturado || 0), color: c.tier === "RIESGO_ALTO" ? "#ef4444" : (c.tier === "VIP" ? "#f59e0b" : "#3b82f6"),
        tip: `${c.nombre}\nFacturado: ${fmt(c.totalFacturado)} (${c.participacionPct}%)\nCta.Cte.: ${fmt(c.saldoCtaCte)} (${c.utilizacionCreditoPct}% uso)`
    })), "$");
    renderizarDonutSvg("pbiClientesIvaDonutSvg", cli.distribucionIva || [], ["#3b82f6", "#10b981", "#f59e0b", "#a855f7"]);

    document.getElementById("tablaPbiClientes").innerHTML = (cli.ranking || []).map(c => {
        const tierCls = c.tier === "RIESGO_ALTO" ? "pill-danger" : (c.tier === "VIP" ? "pill-success" : "badge-version");
        return `<tr>
            <td><strong>${escapeHtml(c.nombre)}</strong><br><small class="text-muted">${escapeHtml(c.documentoFiscal)}</small></td>
            <td><small>${escapeHtml(c.condicionIva)}</small></td>
            <td>${c.cantidadComprobantes}</td>
            <td class="text-accent"><strong>${fmt(c.totalFacturado)}</strong></td>
            <td>${c.participacionPct}%</td>
            <td>${fmt(c.saldoCtaCte)}</td>
            <td>${c.utilizacionCreditoPct}%</td>
            <td><span class="${tierCls}">${escapeHtml(c.tier)}</span></td>
        </tr>`;
    }).join("") || `<tr><td colspan="8" class="text-muted">Sin clientes para este filtro.</td></tr>`;

    // Página 3: Productos
    const pr = cuboVision.porProductos || {};
    renderizarDonutSvg("pbiInvDonutSvg", pr.composicionInventario || [], ["#38bdf8", "#a855f7", "#10b981", "#f59e0b"]);
    renderizarHorizontalBarsSvg("pbiProductosMargenSvg", (pr.detalle || []).map(p => ({
        label: p.nombre, val: Number(p.margenBrutoPct || 0), color: Number(p.margenBrutoPct) >= 35 ? "#10b981" : (Number(p.margenBrutoPct) >= 20 ? "#38bdf8" : "#f59e0b"),
        tip: `${p.nombre}\nMargen Bruto: ${p.margenBrutoPct}%\nGanancia Unit.: ${fmt(p.gananciaUnitaria)}\nStock: ${p.stockDisponible} ${p.unidadMedida || ""}`
    })), "%");

    document.getElementById("tablaPbiProductos").innerHTML = (pr.detalle || []).map(p => `<tr>
        <td><strong>${escapeHtml(p.nombre)}</strong><br><small class="text-muted"><code>${escapeHtml(p.sku)}</code></small></td>
        <td><span class="badge-version">${escapeHtml(p.tipo)}</span></td>
        <td><span class="${p.enAlertaStock ? "pill-danger" : "pill-success"}">${p.stockDisponible} / ${p.stockMinimo} ${escapeHtml(p.unidadMedida)}</span></td>
        <td>${fmt(p.costoUnitario)}</td>
        <td>${fmt(p.precioNeto)}</td>
        <td class="text-accent"><strong>${p.margenBrutoPct}%</strong></td>
        <td>${fmt(p.valorStockCosto)}</td>
        <td class="text-success"><strong>${fmt(p.valorStockVenta)}</strong></td>
    </tr>`).join("") || `<tr><td colspan="8" class="text-muted">Sin productos para este filtro.</td></tr>`;

    // Página 4: Materia Prima, Insumos & BOM
    const mp = cuboVision.porMateriaPrima || {};
    document.getElementById("mpKpiCapital").textContent = fmt(mp.totalCapital);
    document.getElementById("mpKpiCriticos").textContent = String(mp.criticas ?? 0);
    document.getElementById("mpKpiImpactoUsd").textContent = "+" + fmt(mp.impactoUsd15Total);
    document.getElementById("mpKpiBoms").textContent = String(k.formulasBomActivas ?? 0);

    renderizarHorizontalBarsSvg("pbiMpBarSvg", (mp.detalle || []).map(m => ({
        label: m.nombre, val: Number(m.capitalInmovilizado || 0),
        color: m.estadoAbastecimiento === "CRITICO" ? "#ef4444" : (m.estadoAbastecimiento === "ATENCION" ? "#f59e0b" : "#a855f7"),
        tip: `${m.nombre}\nCapital Inmovilizado: ${fmt(m.capitalInmovilizado)}\nCobertura: ${m.coberturaDias} días (${m.estadoAbastecimiento})\nImpacto USD +15%: +${fmt(m.impactoDolarMas15)}`
    })), "$");

    document.getElementById("tablaPbiMateriaPrima").innerHTML = (mp.detalle || []).map(m => {
        const cls = m.estadoAbastecimiento === "CRITICO" ? "pill-danger" : (m.estadoAbastecimiento === "ATENCION" ? "pill-warning" : "pill-success");
        return `<tr>
            <td><strong>${escapeHtml(m.nombre)}</strong><br><small class="text-muted"><code>${escapeHtml(m.sku)}</code></small></td>
            <td>${m.stockActual} / ${m.stockMinimo} ${escapeHtml(m.unidadMedida)}</td>
            <td><strong>${m.coberturaDias} días</strong></td>
            <td><span class="${cls}">${escapeHtml(m.estadoAbastecimiento)}</span></td>
            <td>${fmt(m.costoUnitario)}</td>
            <td class="text-accent"><strong>${fmt(m.capitalInmovilizado)}</strong></td>
            <td class="text-warning">+${fmt(m.impactoDolarMas15)}</td>
            <td>${m.mermaPromedioPct}% (${m.formulasBomAsociadas} BOM)</td>
        </tr>`;
    }).join("") || `<tr><td colspan="8" class="text-muted">Sin materias primas/insumos cargados.</td></tr>`;
}

function renderizarPbiComboMensual(mensual) {
    const el = document.getElementById("pbiComboMensualSvg");
    if (!el) return;
    if (!mensual.length) { el.innerHTML = `<p class="text-muted">Sin datos mensuales para el filtro.</p>`; return; }
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const w = 520, h = 225, padL = 34, padR = 30, padT = 20, padB = 34;
    const maxV = Math.max(...mensual.map(m => Number(m.ventas || 0)), 1) * 1.12;
    const slotW = (w - padL - padR) / mensual.length;
    const barW = Math.max(8, Math.min(18, slotW * 0.36));

    let bars = "", linePts = [];
    mensual.forEach((m, i) => {
        const cx = padL + i * slotW + slotW / 2;
        const vH = (Number(m.ventas || 0) / maxV) * (h - padT - padB);
        const cH = (Number(m.costos || 0) / maxV) * (h - padT - padB);
        const yV = h - padB - vH, yC = h - padB - cH;
        const mPct = Math.max(0, Math.min(60, Number(m.margenPct || 0)));
        const yM = padT + (h - padT - padB) * (1 - mPct / 60);
        linePts.push({ x: cx, y: yM, m });

        const tipAttr = escapeHtml(`${m.periodo}\nVentas: ${fmt(m.ventas)}\nCostos: ${fmt(m.costos)}\nUtilidad: ${fmt(m.utilidad)} (${m.margenPct}%)`);
        bars += `
            <rect class="pbi-hover-el" x="${(cx - barW - 1).toFixed(1)}" y="${yV.toFixed(1)}" width="${barW.toFixed(1)}" height="${Math.max(2, vH).toFixed(1)}" rx="3" fill="#3b82f6" data-pbi-tip="${tipAttr}"/>
            <rect class="pbi-hover-el" x="${(cx + 1).toFixed(1)}" y="${yC.toFixed(1)}" width="${barW.toFixed(1)}" height="${Math.max(2, cH).toFixed(1)}" rx="3" fill="#f59e0b" data-pbi-tip="${tipAttr}"/>
            <text x="${cx.toFixed(1)}" y="${h - 10}" text-anchor="middle" fill="#94a3b8" font-size="8.5">${escapeHtml(m.periodo.slice(2))}</text>
        `;
    });

    const pathD = linePts.map((p, i) => `${i === 0 ? "M" : "L"}${p.x.toFixed(1)},${p.y.toFixed(1)}`).join(" ");
    const dots = linePts.map(p => `<circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="3.5" fill="#10b981"/>`).join("");

    el.innerHTML = `<svg viewBox="0 0 ${w} ${h}" style="width:100%; height:225px;">
        <line x1="${padL}" y1="${h - padB}" x2="${w - padR}" y2="${h - padB}" stroke="#334155"/>
        ${bars}<path d="${pathD}" fill="none" stroke="#10b981" stroke-width="2.2"/>${dots}
    </svg>`;
}

function renderizarPbiYoY(anual) {
    const el = document.getElementById("pbiYoYSvg");
    if (!el || !anual.length) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const w = 440, h = 145, padB = 26, padT = 20;
    const maxV = Math.max(...anual.map(a => Number(a.ventas || 0)), 1) * 1.15;
    const slotW = (w - 60) / anual.length;

    const rects = anual.map((a, i) => {
        const cx = 30 + i * slotW + slotW / 2;
        const hV = (Number(a.ventas || 0) / maxV) * (h - padT - padB);
        const hU = (Number(a.utilidad || 0) / maxV) * (h - padT - padB);
        const tip = escapeHtml(`Ejercicio ${a.ejercicio}\nVentas: ${fmt(a.ventas)}\nUtilidad: ${fmt(a.utilidad)} (${a.margenPct}%)`);
        return `
            <rect class="pbi-hover-el" x="${cx - 32}" y="${h - padB - hV}" width="28" height="${Math.max(4, hV)}" rx="4" fill="#38bdf8" data-pbi-tip="${tip}"/>
            <rect class="pbi-hover-el" x="${cx + 4}" y="${h - padB - hU}" width="28" height="${Math.max(4, hU)}" rx="4" fill="#10b981" data-pbi-tip="${tip}"/>
            <text x="${cx}" y="${h - 7}" text-anchor="middle" fill="#cbd5e1" font-size="11" font-weight="600">${escapeHtml(a.ejercicio)}</text>
        `;
    }).join("");

    el.innerHTML = `<svg viewBox="0 0 ${w} ${h}" style="width:100%; height:145px;"><line x1="20" y1="${h - padB}" x2="${w - 20}" y2="${h - padB}" stroke="#334155"/>${rects}</svg>`;
}

function renderizarHorizontalBarsSvg(containerId, items, unit) {
    const el = document.getElementById(containerId);
    if (!el) return;
    if (!items.length) { el.innerHTML = `<p class="text-muted">Sin registros para graficar.</p>`; return; }
    const top = items.slice(0, 6);
    const maxV = Math.max(...top.map(i => i.val), 1);
    const rowH = 34, w = 480, labelW = 165, barMaxW = 225, h = top.length * rowH + 14;

    const rows = top.map((it, idx) => {
        const y = 8 + idx * rowH;
        const bw = Math.max(8, (it.val / maxV) * barMaxW);
        const valText = unit === "%" ? `${it.val}%` : "$" + Math.round(it.val).toLocaleString("es-AR");
        const shortLabel = it.label.length > 23 ? it.label.slice(0, 22) + "…" : it.label;
        const tipAttr = escapeHtml(it.tip || `${it.label}: ${valText}`);
        return `
            <text x="${labelW - 8}" y="${y + 16}" text-anchor="end" fill="#cbd5e1" font-size="10.5">${escapeHtml(shortLabel)}</text>
            <rect class="pbi-hover-el" x="${labelW}" y="${y + 4}" width="${bw.toFixed(1)}" height="18" rx="5" fill="${it.color}" data-pbi-tip="${tipAttr}"/>
            <text x="${(labelW + bw + 6).toFixed(1)}" y="${y + 16}" fill="#f8fafc" font-size="10" font-weight="600">${escapeHtml(valText)}</text>
        `;
    }).join("");

    el.innerHTML = `<svg viewBox="0 0 ${w} ${h}" style="width:100%; height:${h}px;">${rows}</svg>`;
}

function renderizarDonutSvg(containerId, slices, colors) {
    const el = document.getElementById(containerId);
    if (!el) return;
    const valid = (slices || []).filter(s => Number(s.valor || 0) > 0);
    if (!valid.length) { el.innerHTML = `<p class="text-muted">Sin composición para mostrar.</p>`; return; }
    const total = valid.reduce((a, s) => a + Number(s.valor || 0), 0);
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const r = 62, circ = 2 * Math.PI * r;
    let offset = 0;

    const segs = valid.map((s, i) => {
        const pct = Number(s.valor) / total;
        const dash = pct * circ;
        const col = colors[i % colors.length];
        const tip = escapeHtml(`${s.label}\n${fmt(s.valor)} (${(pct * 100).toFixed(1)}%)`);
        const seg = `<circle class="pbi-hover-el" cx="105" cy="95" r="${r}" fill="none" stroke="${col}" stroke-width="26"
            stroke-dasharray="${dash.toFixed(1)} ${(circ - dash).toFixed(1)}" stroke-dashoffset="${(-offset).toFixed(1)}"
            transform="rotate(-90 105 95)" data-pbi-tip="${tip}"/>`;
        offset += dash;
        return seg;
    }).join("");

    const legend = valid.map((s, i) => {
        const pct = ((Number(s.valor) / total) * 100).toFixed(1);
        return `<div style="font-size:0.8rem; margin-bottom:0.45rem;">
            <i class="pbi-dot" style="background:${colors[i % colors.length]};"></i>
            <strong>${escapeHtml(s.label)}</strong><br><small class="text-muted">${fmt(s.valor)} (${pct}%)</small>
        </div>`;
    }).join("");

    el.innerHTML = `
        <div style="display:flex; align-items:center; gap:1.25rem; flex-wrap:wrap; justify-content:center; width:100%;">
            <svg viewBox="0 0 210 190" style="width:195px; height:180px;">
                ${segs}
                <text x="105" y="92" text-anchor="middle" fill="#94a3b8" font-size="9">TOTAL</text>
                <text x="105" y="107" text-anchor="middle" fill="#f8fafc" font-size="11" font-weight="700">$${(total / 1000000).toFixed(1)}M</text>
            </svg>
            <div>${legend}</div>
        </div>
    `;
}

// =========================================================================
// INTELIGENCIA EJECUTIVA 360° (RADAR, EVOLUCIÓN OLS, PARETO ABC, OKRs, GEMELO DIGITAL)
// =========================================================================
function renderizarPanelAnalitica360() {
    if (!analiticaPanel360) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const hs = analiticaPanel360.healthScore || {};
    const ev = analiticaPanel360.evolucionYPrediccion || {};

    document.getElementById("anHealthScore").textContent = `${hs.scoreGlobal ?? "--"}/100`;
    document.getElementById("anHealthGrado").textContent = `Grado: ${hs.grado || "--"} · Margen bruto prom: ${hs.margenBrutoPromedioPct ?? 0}%`;

    const realPct = Number(ev.crecimientoRealSinInflacionPct || 0);
    document.getElementById("anCrecReal").textContent = `${realPct >= 0 ? "+" : ""}${realPct}%`;
    document.getElementById("anCrecNom").textContent = `Nominal: ${ev.crecimientoNominalPeriodoPct ?? 0}% · R² confianza: ${ev.r2Confianza ?? 0}`;
    document.getElementById("anBreakEven").textContent = fmt(ev.puntoEquilibrioMensual);

    const proy = ev.pronostico3Meses || [];
    if (proy.length > 0) {
        const ult = proy[proy.length - 1];
        document.getElementById("anPronosticoT3").textContent = fmt(ult.escenarioBase);
        document.getElementById("anPronosticoRango").textContent = `${ult.periodo}: ${fmt(ult.escenarioPesimista)} a ${fmt(ult.escenarioOptimista)}`;
    }

    document.getElementById("anCuelloBotellaBox").innerHTML =
        `<span class="pill-warning">Cuello de botella: ${escapeHtml(hs.cuelloBotella || "--")}</span><br>` +
        `<small class="text-muted" style="display:block; margin-top:4px;">💡 <strong>Acción recomendada:</strong> ${escapeHtml(hs.accionPrioritaria || "")}</small>`;

    renderizarRadarHealthSvg(hs.dimensiones || []);
    renderizarGraficoEvolucionSvg();

    const abc = analiticaPanel360.paretoAbcProductos || [];
    document.getElementById("tablaParetoAbc").innerHTML = abc.length
        ? abc.map(p => `<tr>
            <td><span class="abc-badge abc-${escapeHtml(p.claseAbc)}">${escapeHtml(p.claseAbc)}</span></td>
            <td><strong>${escapeHtml(p.nombre)}</strong><br><small class="text-muted"><code>${escapeHtml(p.sku)}</code></small></td>
            <td class="text-accent"><strong>${p.margenBrutoPct}%</strong></td>
            <td class="text-success">${fmt(p.gananciaUnitaria)}</td>
            <td><span class="badge-version">${escapeHtml(p.accionSugerida)}</span></td>
        </tr>`).join("")
        : `<tr><td colspan="5" class="text-muted">Sin productos para clasificar.</td></tr>`;

    const riesgos = analiticaPanel360.scoringRiesgoClientes || [];
    document.getElementById("tablaRiesgoClientes").innerHTML = riesgos.length
        ? riesgos.map(c => {
            const cls = c.nivelRiesgo === "CRITICO" || c.nivelRiesgo === "ALTO" ? "pill-danger" : (c.nivelRiesgo === "MEDIO" ? "pill-warning" : "pill-success");
            return `<tr>
                <td><strong>${escapeHtml(c.cliente)}</strong><br><small class="text-muted">${escapeHtml(c.documentoFiscal)}</small></td>
                <td>${c.utilizacionPct}%</td>
                <td><span class="${cls}">${escapeHtml(c.nivelRiesgo)} (${c.scoreRiesgo})</span></td>
                <td><small>${escapeHtml(c.recomendacion)}</small></td>
            </tr>`;
        }).join("")
        : `<tr><td colspan="4" class="text-muted">Sin clientes evaluados.</td></tr>`;

    const okrs = analiticaPanel360.okrs || [];
    document.getElementById("listaOkrsEstrategicos").innerHTML = okrs.length
        ? okrs.map(o => {
            const pct = Math.min(100, Number(o.porcentajeAvance || 0));
            const color = o.semaforo === "CUMPLIDO" || o.semaforo === "EN_META" ? "var(--success)" : (o.semaforo === "EN_RIESGO" ? "var(--warning)" : "var(--danger)");
            const valFmt = v => o.unidad === "ARS" ? fmt(v) : `${v} ${o.unidad}`;
            return `
                <div class="card" style="background:var(--bg-panel); padding:0.95rem; margin-bottom:0.75rem;">
                    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.5rem;">
                        <div>
                            <strong>${escapeHtml(o.titulo)}</strong>
                            <span class="badge-version" style="margin-left:0.4rem;">${escapeHtml(o.area)} · ${escapeHtml(o.trimestre)}</span>
                        </div>
                        <div class="btn-row">
                            <span style="font-size:0.84rem;">${escapeHtml(valFmt(o.valorActual))} / <strong>${escapeHtml(valFmt(o.valorMeta))}</strong> (${o.porcentajeAvance}%)</span>
                            <button class="btn-outline-sm" style="width:auto; padding:0.25rem 0.55rem;" onclick="actualizarOkrPrompt(${o.id}, ${o.valorActual})">✏️ Actualizar</button>
                        </div>
                    </div>
                    <div class="okr-bar-track"><div class="okr-bar-fill" style="width:${pct}%; background:${color};"></div></div>
                </div>
            `;
        }).join("")
        : `<p class="text-muted">No hay objetivos OKR cargados aún.</p>`;
}

function renderizarRadarHealthSvg(dimensiones) {
    const el = document.getElementById("radarHealthSvg");
    if (!el || dimensiones.length === 0) return;
    const cx = 175, cy = 110, rMax = 74, n = dimensiones.length;
    const pt = (idx, ratio) => {
        const ang = (-Math.PI / 2) + (idx * 2 * Math.PI / n);
        return [cx + Math.cos(ang) * rMax * ratio, cy + Math.sin(ang) * rMax * ratio];
    };

    const rings = [0.33, 0.66, 1.0].map(r => {
        const pts = dimensiones.map((_, i) => pt(i, r).join(",")).join(" ");
        return `<polygon points="${pts}" fill="none" stroke="#334155" stroke-width="1"/>`;
    }).join("");

    const axes = dimensiones.map((d, i) => {
        const [x, y] = pt(i, 1.0);
        const [lx, ly] = pt(i, 1.24);
        return `<line x1="${cx}" y1="${cy}" x2="${x}" y2="${y}" stroke="#334155" stroke-width="1"/>
                <text x="${lx}" y="${ly}" text-anchor="middle" fill="#cbd5e1" font-size="10">${escapeHtml(d.nombre)} (${d.score})</text>`;
    }).join("");

    const dataPts = dimensiones.map((d, i) => pt(i, Math.max(0.1, Number(d.score || 0) / 100)).join(",")).join(" ");
    el.innerHTML = `
        <svg viewBox="0 0 350 225" style="width:100%; height:225px;">
            ${rings}${axes}
            <polygon points="${dataPts}" fill="rgba(56,189,248,0.28)" stroke="#38bdf8" stroke-width="2.5"/>
        </svg>
    `;
}

function renderizarGraficoEvolucionSvg() {
    const el = document.getElementById("evolucionForecastSvg");
    if (!el || !analiticaPanel360) return;
    const ev = analiticaPanel360.evolucionYPrediccion || {};
    const hist = ev.historico || [];
    const proy = ev.pronostico3Meses || [];
    const modo = document.getElementById("anModoMoneda")?.value || "nominal";

    const puntos = [
        ...hist.map(h => ({
            label: h.periodo.slice(2),
            val: Number(modo === "real" ? h.ventasRealesConstantes : h.ventasNominales),
            esProy: false
        })),
        ...proy.map(p => ({
            label: p.periodo.slice(2) + "*",
            val: Number(p.escenarioBase),
            low: Number(p.escenarioPesimista),
            high: Number(p.escenarioOptimista),
            esProy: true
        }))
    ];
    if (puntos.length === 0) return;

    const maxVal = Math.max(...puntos.map(p => p.high || p.val), 1) * 1.1;
    const w = 480, h = 210, padL = 36, padR = 20, padT = 22, padB = 30;
    const stepX = (w - padL - padR) / Math.max(1, puntos.length - 1);
    const yOf = v => padT + (h - padT - padB) * (1 - v / maxVal);

    const coords = puntos.map((p, i) => ({ ...p, x: padL + i * stepX, y: yOf(p.val) }));
    const histCoords = coords.filter(c => !c.esProy);
    const proyCoords = coords.filter(c => c.esProy);

    const histPath = histCoords.map((c, i) => `${i === 0 ? "M" : "L"}${c.x.toFixed(1)},${c.y.toFixed(1)}`).join(" ");
    const bridge = histCoords.length ? [histCoords[histCoords.length - 1], ...proyCoords] : proyCoords;
    const proyPath = bridge.map((c, i) => `${i === 0 ? "M" : "L"}${c.x.toFixed(1)},${c.y.toFixed(1)}`).join(" ");

    const dots = coords.map(c => `
        <circle cx="${c.x.toFixed(1)}" cy="${c.y.toFixed(1)}" r="4.5" fill="${c.esProy ? "#10b981" : "#38bdf8"}"/>
        <text x="${c.x.toFixed(1)}" y="${(c.y - 9).toFixed(1)}" text-anchor="middle" fill="#e2e8f0" font-size="9">$${Math.round(c.val / 100000) / 10}M</text>
        <text x="${c.x.toFixed(1)}" y="${h - 8}" text-anchor="middle" fill="${c.esProy ? "#10b981" : "#94a3b8"}" font-size="9">${escapeHtml(c.label)}</text>
    `).join("");

    el.innerHTML = `
        <svg viewBox="0 0 ${w} ${h}" style="width:100%; height:215px;">
            <line x1="${padL}" y1="${h - padB}" x2="${w - padR}" y2="${h - padB}" stroke="#334155"/>
            <path d="${histPath}" fill="none" stroke="#38bdf8" stroke-width="2.8"/>
            <path d="${proyPath}" fill="none" stroke="#10b981" stroke-width="2.5" stroke-dasharray="6,4"/>
            ${dots}
        </svg>
    `;
}

async function simularGemeloDigital() {
    const payload = {
        ajustePrecioPct: Number(document.getElementById("twPrecio").value),
        cambioVolumenPct: Number(document.getElementById("twVol").value),
        reduccionCostosPct: Number(document.getElementById("twCosto").value),
        inversionGastoFijoMensual: Number(document.getElementById("twFijo").value || 0),
        inflacionEsperadaPct: Number(document.getElementById("twInf").value || 0)
    };
    const box = document.getElementById("gemeloDigitalResultado");
    if (!modoBackendConectado) return;
    const resp = await fetch("/api/analitica/gemelo-digital", {
        method: "POST", headers: headersTenant(true), body: JSON.stringify(payload)
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || resp.statusText)}</span>`;
        return;
    }
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const pos = Number(d.deltaUtilidadMensual || 0) >= 0;
    box.innerHTML = `
        <div class="kpi-grid" style="margin-bottom:0.75rem;">
            <div class="kpi-card"><span class="kpi-label">Ventas Simuladas / Mes</span><h3 class="text-accent">${fmt(d.ventasSimuladas)}</h3><small class="kpi-sub">Base actual: ${fmt(d.ventasBase)}</small></div>
            <div class="kpi-card"><span class="kpi-label">Utilidad Neta Simulada</span><h3 class="${pos ? "text-success" : "text-warning"}">${fmt(d.utilidadSimulada)}</h3><small class="kpi-sub">Delta: ${pos ? "+" : ""}${fmt(d.deltaUtilidadMensual)}/mes</small></div>
            <div class="kpi-card"><span class="kpi-label">Impacto Anualizado (12m)</span><h3 class="${pos ? "text-success" : "text-warning"}">${pos ? "+" : ""}${fmt(d.impactoAnualizado)}</h3><small class="kpi-sub">Margen neto: ${d.margenNetoSimuladoPct}%</small></div>
            <div class="kpi-card"><span class="kpi-label">Nuevo Break-Even</span><h3>${fmt(d.nuevoPuntoEquilibrio)}</h3><small class="kpi-sub">Umbral mensual de equilibrio</small></div>
        </div>
        <span class="${pos ? "pill-success" : "pill-danger"}">${escapeHtml(d.veredictoEstrategico)}</span>
    `;
}

async function capturarSnapshotMesActual() {
    if (!modoBackendConectado) return;
    const resp = await fetch("/api/analitica/evolucion/snapshot-mes", { method: "POST", headers: headersTenant() });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error capturando snapshot"); return; }
    alert(`📸 Snapshot mensual ${d.periodoAnioMes} actualizado con ventas reales ($${Number(d.ventasTotales || 0).toLocaleString("es-AR")}).`);
    await cargarDatosParaVista("analitica", true);
}

async function crearNuevoOkr(event) {
    event.preventDefault();
    if (!modoBackendConectado) return;
    const payload = {
        titulo: document.getElementById("okrTitulo").value.trim(),
        area: document.getElementById("okrArea").value,
        valorMeta: Number(document.getElementById("okrMeta").value),
        valorActual: Number(document.getElementById("okrActual").value),
        unidad: document.getElementById("okrUnidad").value,
        trimestre: "2026-Q4",
        responsable: "Dirección Ejecutiva"
    };
    const resp = await fetch("/api/analitica/okrs", {
        method: "POST", headers: headersTenant(true), body: JSON.stringify(payload)
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error creando OKR"); return; }
    event.target.reset();
    await cargarDatosParaVista("analitica", true);
}

async function actualizarOkrPrompt(okrId, valorActual) {
    const nuevo = prompt("Ingresá el nuevo valor actual alcanzado para este OKR:", valorActual);
    if (nuevo === null || nuevo.trim() === "" || isNaN(Number(nuevo))) return;
    const resp = await fetch(`/api/analitica/okrs/${okrId}/progreso?valorActual=${encodeURIComponent(nuevo)}`, {
        method: "POST", headers: headersTenant()
    });
    if (!resp.ok) { alert("No se pudo actualizar el progreso del OKR."); return; }
    await cargarDatosParaVista("analitica", true);
}

// =========================================================================
// RENDERIZADO DE TABLAS OPERATIVAS
// =========================================================================
function renderizarTablasOperativas() {
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR");

    document.getElementById("tablaProductos").innerHTML = productosLista.length
        ? productosLista.map(p =>
            `<tr><td><code>${escapeHtml(p.sku)}</code></td><td>${escapeHtml(p.nombre)}</td><td>${fmt(p.costoReposicion)}</td><td class="text-accent"><strong>${fmt(Number(p.precioVentaBase || 0) * (1 + Number(p.alicuotaIva || 0) / 100))}</strong></td></tr>`
        ).join("")
        : `<tr><td colspan="4" class="text-muted">Sin productos cargados para esta empresa.</td></tr>`;

    document.getElementById("tablaVentas").innerHTML = ventasLista.length
        ? ventasLista.map((v, idx) =>
            `<tr>
                <td><strong>${escapeHtml(v.tipo)}</strong> ${escapeHtml(v.numero)}<br><small class="text-muted">${escapeHtml(v.cliente || "Distribuidora Litoral S.R.L.")}</small></td>
                <td>${fmt(v.neto)}</td>
                <td>${fmt(v.iva)}</td>
                <td class="text-success"><strong>${fmt(v.total)}</strong></td>
                <td><code>${escapeHtml(v.cae)}</code></td>
                <td class="btn-row">
                    <button class="btn-outline-sm" style="width:auto; padding:0.3rem 0.55rem;" onclick="imprimirFacturaPDF(${idx})">🖨️ PDF</button>
                    ${v.id && v.tipo !== "NOTA_CREDITO" && v.tipo !== "PRESUPUESTO" ? `<button class="btn-outline-sm" style="width:auto; padding:0.3rem 0.55rem;" onclick="emitirNotaCreditoDesdeTabla(${v.id})">↩ NC</button>` : ""}
                </td>
            </tr>`
        ).join("")
        : `<tr><td colspan="6" class="text-muted">Sin comprobantes emitidos aún.</td></tr>`;

    document.getElementById("tablaSueldos").innerHTML = recibosLista.length
        ? recibosLista.map((r, idx) =>
            `<tr>
                <td><strong>${escapeHtml(r.nombre)}</strong><br><small class="text-muted">${escapeHtml(r.cargo)} (${escapeHtml(r.periodo)})</small></td>
                <td>${fmt(r.bruto)}</td>
                <td class="text-warning">-${fmt(r.retenciones)}</td>
                <td class="text-success"><strong>${fmt(r.neto)}</strong></td>
                <td><span class="badge-version">${escapeHtml(r.estado || "LIQUIDADO")}</span></td>
                <td><button class="btn-outline-sm" onclick="imprimirReciboSueldoPDF(${idx})">🖨️ PDF</button></td>
            </tr>`
        ).join("")
        : `<tr><td colspan="6" class="text-muted">Sin liquidaciones registradas aún.</td></tr>`;

    document.getElementById("tablaLibroDiario").innerHTML = asientosLista.length
        ? asientosLista.map(a =>
            `<tr><td>${escapeHtml(a.fecha)}</td><td>${escapeHtml(a.concepto)}</td><td><code>${escapeHtml(a.origen)}</code></td><td class="text-success">${fmt(a.debe)}</td><td class="text-accent">${fmt(a.haber)}</td></tr>`
        ).join("")
        : `<tr><td colspan="5" class="text-muted">Sin asientos en el Libro Diario aún.</td></tr>`;

    document.getElementById("tablaCompras").innerHTML = comprasLista.length
        ? comprasLista.map(c =>
            `<tr>
                <td><code>${escapeHtml(c.numeroOrden)}</code></td>
                <td>${escapeHtml(c.proveedor)}</td>
                <td>${escapeHtml(c.cuit)}</td>
                <td><span class="badge-version">${escapeHtml(c.estado)}</span></td>
                <td>${fmt(c.totalEstimado)}</td>
                <td>${c.id && c.estado !== "RECIBIDA_COMPLETA" ? `<button class="btn-outline-sm" onclick="recibirOrdenCompraDesdeTabla(${c.id})">✅ Recibir</button>` : `<span class="pill-success">OK</span>`}</td>
            </tr>`
        ).join("")
        : `<tr><td colspan="6" class="text-muted">Sin órdenes de compra registradas.</td></tr>`;

    document.getElementById("tablaProduccion").innerHTML = produccionLista.length
        ? produccionLista.map(op =>
            `<tr>
                <td><code>${escapeHtml(op.numeroOrden)}</code></td>
                <td>${escapeHtml(op.formula)}</td>
                <td>${op.planificado} UN</td>
                <td class="text-success">${op.aprobado} UN (${op.rechazado} Merma)</td>
                <td>${fmt(op.costo)}</td>
                <td>${escapeHtml(op.estado)}</td>
                <td>${op.id && op.estado !== "FINALIZADA" ? `<button class="btn-outline-sm" onclick="aprobarCalidadProduccion(${op.id}, ${op.planificado})">✅ Calidad OK</button>` : `<span class="pill-success">CERRADA</span>`}</td>
            </tr>`
        ).join("")
        : `<tr><td colspan="7" class="text-muted">Sin órdenes de producción registradas.</td></tr>`;

    const tesBody = document.getElementById("tablaTesoreria");
    if (tesBody) {
        tesBody.innerHTML = tesoreriaLista.length
            ? tesoreriaLista.slice(0, 6).map(t =>
                `<tr><td><code>${escapeHtml(t.referenciaExterna || "--")}</code></td><td>${escapeHtml(t.concepto)}</td><td>${fmt(t.monto)}</td><td><span class="${t.conciliadoBanco ? "pill-success" : "pill-warning"}">${t.conciliadoBanco ? "CONCILIADO" : "PENDIENTE"}</span></td></tr>`
            ).join("")
            : `<tr><td colspan="4" class="text-muted">Sin movimientos de tesorería cargados.</td></tr>`;
    }

    const cotBox = document.getElementById("cotizacionesResumen");
    if (cotBox) {
        cotBox.innerHTML = cotizacionesLista.slice(0, 3).map(c =>
            `<span class="badge-version" style="margin-right:0.5rem;">${escapeHtml(c.monedaOrigen)} ${escapeHtml(c.tipoCambio)}: Compra $${Number(c.valorCompra).toLocaleString("es-AR")} / Venta $${Number(c.valorVenta).toLocaleString("es-AR")}</span>`
        ).join("");
    }

    const wfBody = document.getElementById("tablaWorkflows");
    if (wfBody) {
        wfBody.innerHTML = workflowsLista.length
            ? workflowsLista.map(w => `<tr><td>${escapeHtml(w.nombre)}</td><td><code>${escapeHtml(w.disparador)}</code></td><td>${escapeHtml(w.accion)}</td><td><strong>${w.vecesEjecutada || 0}</strong></td></tr>`).join("")
            : `<tr><td colspan="4" class="text-muted">Sin reglas creadas.</td></tr>`;
    }

    const audBody = document.getElementById("tablaAuditoria");
    if (audBody) {
        audBody.innerHTML = auditoriaLista.slice(0, 10).map(a =>
            `<tr><td>${escapeHtml(String(a.fechaHora || "").replace("T", " ").slice(0, 19))}</td><td>${escapeHtml(a.usuario)}</td><td><code>${escapeHtml(a.accion)}</code></td><td class="hash-code">${escapeHtml(String(a.hashActual || "").slice(0, 22))}…</td></tr>`
        ).join("") || `<tr><td colspan="4" class="text-muted">Sin registros de auditoría aún.</td></tr>`;
    }
}

// =========================================================================
// GENERADOR DE FACTURA ELECTRÓNICA ARCA CON PAYLOAD QR OFICIAL (RG 4892)
// =========================================================================
function imprimirFacturaPDF(index) {
    const v = ventasLista[index];
    if (!v || !empresaActual) return;

    const mapArca = {
        FACTURA_A: { letra: "A", cod: "COD. 001", tipoCmp: 1 },
        FACTURA_B: { letra: "B", cod: "COD. 006", tipoCmp: 6 },
        FACTURA_C: { letra: "C", cod: "COD. 011", tipoCmp: 11 },
        NOTA_CREDITO: { letra: "NC", cod: "COD. 003", tipoCmp: 3 },
        TICKET_POS: { letra: "T", cod: "COD. 083", tipoCmp: 83 },
        PRESUPUESTO: { letra: "X", cod: "NO FISCAL", tipoCmp: 0 }
    };
    const infoArca = mapArca[v.tipo] || { letra: "X", cod: "NO FISCAL", tipoCmp: 0 };
    const letra = infoArca.letra;
    const codArca = infoArca.cod;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });

    const qrJson = JSON.stringify({
        ver: 1, fecha: v.fecha || "2026-12-24", cuit: Number(String(empresaActual.cuit).replace(/\D/g, "")) || 30715489214,
        ptoVta: Number(String(v.numero || "1-1").split("-")[0]) || 1, tipoCmp: infoArca.tipoCmp,
        nroCmp: Number(String(v.numero || "1-1").split("-")[1]) || 1,
        importe: v.total, moneda: "PES", ctz: 1, tipoDocRec: 80,
        nroDocRec: Number(String(v.cuitCliente || "30710099882").replace(/\D/g, "")) || 0,
        tipoCodAut: "E", codAut: Number(String(v.cae).replace(/\D/g, "")) || 0
    });
    const urlQrArca = "https://www.afip.gob.ar/fe/qr/?p=" + btoa(unescape(encodeURIComponent(qrJson)));

    const ventana = window.open("", "_blank", "width=850,height=900");
    if (!ventana) return;
    ventana.document.write(`
        <!DOCTYPE html>
        <html lang="es">
        <head>
            <meta charset="UTF-8">
            <title>${escapeHtml(v.tipo)} ${escapeHtml(v.numero)} - ${escapeHtml(empresaActual.razonSocial)}</title>
            <style>
                body { font-family: Arial, sans-serif; color: #111; margin: 30px; }
                .factura-box { border: 2px solid #000; padding: 20px; max-width: 780px; margin: auto; }
                .header { display: flex; justify-content: space-between; border-bottom: 2px solid #000; padding-bottom: 15px; }
                .letra-box { border: 2px solid #000; width: 65px; height: 65px; text-align: center; background: #f8f9fa; }
                .letra-box h1 { margin: 4px 0 0; font-size: 36px; }
                .letra-box small { font-size: 9px; font-weight: bold; }
                .cliente-box { border-bottom: 1px solid #000; padding: 12px 0; font-size: 13px; display: flex; justify-content: space-between; }
                table { width: 100%; border-collapse: collapse; margin: 20px 0; font-size: 13px; }
                th { background: #e2e8f0; border: 1px solid #000; padding: 8px; text-align: left; }
                td { border: 1px solid #ccc; padding: 10px 8px; }
                .totales { text-align: right; margin-top: 20px; font-size: 14px; }
                .totales h3 { font-size: 20px; margin-top: 8px; }
                .footer-arca { display: flex; justify-content: space-between; align-items: center; border-top: 2px solid #000; padding-top: 15px; margin-top: 25px; font-size: 12px; gap: 15px; }
                @media print { .no-print { display: none; } }
            </style>
        </head>
        <body>
            <div class="no-print" style="text-align:center; margin-bottom:15px;">
                <button onclick="window.print()" style="padding:10px 20px; background:#2563eb; color:#fff; border:none; border-radius:6px; cursor:pointer; font-weight:bold;">🖨️ Imprimir o Guardar como PDF</button>
            </div>
            <div class="factura-box">
                <div class="header">
                    <div style="width:42%;">
                        <h2 style="margin:0 0 6px;">${escapeHtml(empresaActual.razonSocial)}</h2>
                        <p style="margin:3px 0; font-size:12px;"><strong>Condición IVA:</strong> ${escapeHtml(empresaActual.condicionIva)}</p>
                        <p style="margin:3px 0; font-size:12px;"><strong>Domicilio Comercial:</strong> Av. Mitre 1250 - Posadas, Misiones</p>
                    </div>
                    <div class="letra-box"><h1>${escapeHtml(letra)}</h1><small>${escapeHtml(codArca)}</small></div>
                    <div style="width:42%; text-align:right;">
                        <h2 style="margin:0 0 6px;">${escapeHtml(v.tipo.replace("_", " "))}</h2>
                        <p style="margin:3px 0; font-size:13px;"><strong>Nro: ${escapeHtml(v.numero)}</strong></p>
                        <p style="margin:3px 0; font-size:12px;"><strong>Fecha de Emisión:</strong> ${escapeHtml(v.fecha)}</p>
                        <p style="margin:3px 0; font-size:12px;"><strong>CUIT Emisor:</strong> ${escapeHtml(empresaActual.cuit)}</p>
                    </div>
                </div>
                <div class="cliente-box">
                    <div><strong>Cliente:</strong> ${escapeHtml(v.cliente)}<br><strong>Condición IVA:</strong> Responsable Inscripto</div>
                    <div style="text-align:right;"><strong>CUIT Receptor:</strong> ${escapeHtml(v.cuitCliente || "30-71009988-2")}<br><strong>Condición:</strong> Contado / Cta. Cte.</div>
                </div>
                <table>
                    <thead><tr><th>Código</th><th>Descripción / Concepto</th><th>Cant.</th><th>Precio Unit. Neto</th><th>Alíc. IVA</th><th>Subtotal c/IVA</th></tr></thead>
                    <tbody>
                        <tr><td>ITEM-01</td><td>${escapeHtml(v.concepto || "Equipamiento y Servicios")}</td><td>1.00 UN</td><td>${fmt(v.neto)}</td><td>${v.iva > 0 ? "21.00%" : "0.00%"}</td><td><strong>${fmt(v.total)}</strong></td></tr>
                    </tbody>
                </table>
                <div class="totales">
                    <p>Importe Neto Gravado: <strong>${fmt(v.neto)}</strong></p>
                    <p>IVA 21%: <strong>${fmt(v.iva)}</strong></p>
                    <h3>IMPORTE TOTAL: ${fmt(v.total)}</h3>
                </div>
                <div class="footer-arca">
                    <svg width="86" height="86" viewBox="0 0 21 21" style="border:2px solid #000; padding:3px; flex-shrink:0;">
                        <rect x="0" y="0" width="7" height="7" fill="#000"/><rect x="1" y="1" width="5" height="5" fill="#fff"/><rect x="2" y="2" width="3" height="3" fill="#000"/>
                        <rect x="14" y="0" width="7" height="7" fill="#000"/><rect x="15" y="1" width="5" height="5" fill="#fff"/><rect x="16" y="2" width="3" height="3" fill="#000"/>
                        <rect x="0" y="14" width="7" height="7" fill="#000"/><rect x="1" y="15" width="5" height="5" fill="#fff"/><rect x="2" y="16" width="3" height="3" fill="#000"/>
                        <rect x="9" y="2" width="2" height="2" fill="#000"/><rect x="11" y="5" width="2" height="3" fill="#000"/><rect x="8" y="9" width="4" height="3" fill="#000"/>
                        <rect x="14" y="10" width="3" height="2" fill="#000"/><rect x="10" y="14" width="3" height="3" fill="#000"/><rect x="16" y="15" width="4" height="4" fill="#000"/>
                    </svg>
                    <div style="word-break:break-all;">
                        <strong>ARCA — Comprobante Autorizado (RG 4892/2020)</strong><br>
                        <small>QR Payload Oficial: <a href="${escapeHtml(urlQrArca)}" target="_blank">${escapeHtml(urlQrArca.slice(0, 62))}...</a></small><br>
                        <small>Sistema ERP: <strong>MiERP Enterprise © Tomás Godoy</strong></small>
                    </div>
                    <div style="text-align:right; flex-shrink:0;">
                        <strong>CAE N°:</strong> ${escapeHtml(v.cae)}<br>
                        <strong>Vto. CAE:</strong> ${escapeHtml(v.vencimientoCae || "2026-12-30")}
                    </div>
                </div>
            </div>
        </body>
        </html>
    `);
    ventana.document.close();
}

function imprimirReciboSueldoPDF(index) {
    const r = recibosLista[index];
    if (!r || !empresaActual) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });
    const ventana = window.open("", "_blank", "width=850,height=850");
    if (!ventana) return;
    ventana.document.write(`
        <!DOCTYPE html>
        <html lang="es">
        <head>
            <meta charset="UTF-8"><title>Recibo de Haberes ${escapeHtml(r.periodo)} - ${escapeHtml(r.nombre)}</title>
            <style>
                body { font-family: Arial, sans-serif; color: #111; margin: 30px; }
                .recibo-box { border: 2px solid #000; padding: 20px; max-width: 780px; margin: auto; }
                .header { display: flex; justify-content: space-between; border-bottom: 2px solid #000; padding-bottom: 12px; }
                .emp-info { border-bottom: 1px solid #000; padding: 10px 0; font-size: 13px; display: flex; justify-content: space-between; }
                table { width: 100%; border-collapse: collapse; margin: 18px 0; font-size: 13px; }
                th { background: #e2e8f0; border: 1px solid #000; padding: 8px; text-align: left; }
                td { border: 1px solid #ccc; padding: 8px; }
                .firmas { display: flex; justify-content: space-between; margin-top: 55px; text-align: center; font-size: 12px; }
                .linea-firma { border-top: 1px solid #000; width: 240px; padding-top: 6px; }
                @media print { .no-print { display: none; } }
            </style>
        </head>
        <body>
            <div class="no-print" style="text-align:center; margin-bottom:15px;">
                <button onclick="window.print()" style="padding:10px 20px; background:#10b981; color:#fff; border:none; border-radius:6px; cursor:pointer; font-weight:bold;">🖨️ Imprimir o Guardar Recibo en PDF</button>
            </div>
            <div class="recibo-box">
                <div class="header">
                    <div><h2 style="margin:0;">${escapeHtml(empresaActual.razonSocial)}</h2><small>CUIT Empleador: ${escapeHtml(empresaActual.cuit)}</small></div>
                    <div style="text-align:right;"><h3 style="margin:0;">RECIBO DE HABERES (Ley N° 20.744)</h3><small>Período: <strong>${escapeHtml(r.periodo)}</strong></small></div>
                </div>
                <div class="emp-info">
                    <div><strong>Empleado/a:</strong> ${escapeHtml(r.nombre)}<br><strong>CUIL:</strong> ${escapeHtml(r.cuil)} | <strong>Legajo:</strong> ${escapeHtml(r.legajo)}</div>
                    <div style="text-align:right;"><strong>Cargo:</strong> ${escapeHtml(r.cargo)}<br><strong>Convenio:</strong> ${escapeHtml(r.convenio)}</div>
                </div>
                <table>
                    <thead><tr><th>Concepto</th><th>Unidades / %</th><th>Haberes</th><th>Retenciones</th></tr></thead>
                    <tbody>
                        <tr><td>001 - Sueldo Básico Mensual</td><td>30 días</td><td>${fmt(r.basico)}</td><td>-</td></tr>
                        <tr><td>002 - Antigüedad & Horas Extras</td><td>Ley / CCT</td><td>${fmt(r.antiguedad)}</td><td>-</td></tr>
                        <tr><td>003 - Presentismo & SAC</td><td>8.33% / SAC</td><td>${fmt(r.presentismo)}</td><td>-</td></tr>
                        <tr><td>101 - Jubilación (SIPA Ley 24.241)</td><td>11.00%</td><td>-</td><td>${fmt(r.jubilacion)}</td></tr>
                        <tr><td>102 - INSSJP / PAMI (Ley 19.032)</td><td>3.00%</td><td>-</td><td>${fmt(r.ley19032)}</td></tr>
                        <tr><td>103 - Obra Social Nacional</td><td>3.00%</td><td>-</td><td>${fmt(r.obraSocial)}</td></tr>
                    </tbody>
                    <tfoot><tr style="background:#f8fafc; font-weight:bold;"><td colspan="2">SUBTOTALES</td><td>${fmt(r.bruto)}</td><td>-${fmt(r.retenciones)}</td></tr></tfoot>
                </table>
                <div style="text-align:right; font-size:18px; margin-top:10px;"><strong>NETO A COBRAR (CBU): ${fmt(r.neto)}</strong></div>
                <div class="firmas">
                    <div class="linea-firma">Firma del Empleador<br><strong>${escapeHtml(empresaActual.razonSocial)}</strong></div>
                    <div class="linea-firma">Firma de Conformidad del Empleado<br><small>Recibí duplicado e importe neto</small></div>
                </div>
            </div>
        </body>
        </html>
    `);
    ventana.document.close();
}


// =========================================================================
// MÓDULOS CONECTADOS & FUNCIONES FUTURISTAS 2027 (PROVEEDORES, RRHH, MRP, VISION OCR, DYNAMIC PRICING, VERTICALES)
// =========================================================================
async function generarReposicionCompras() {
    if (!modoBackendConectado) return;
    const resp = await fetch("/api/compras/reposicion-automatica", {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(`No se pudo generar la OC de reposición: ${d.message || resp.statusText}`);
        return;
    }
    alert(`✅ ${d.mensaje || "Orden de Compra generada"}`);
    await cargarDatosParaVista("compras", true);
}

function renderizarTablaProveedores() {
    const tbody = document.getElementById("tablaProveedores");
    if (!tbody) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { minimumFractionDigits: 2 });
    tbody.innerHTML = (proveedoresLista || []).map(p => `<tr>
        <td><strong>${escapeHtml(p.razonSocial)}</strong></td>
        <td><code>${escapeHtml(p.cuit)}</code></td>
        <td>${Number(p.plazoPagoDias || 0)} días</td>
        <td>${Number(p.calificacionDesempeno || 5)}/5 ★</td>
        <td class="text-warning">${fmt(p.saldoDeuda)}</td>
    </tr>`).join("") || `<tr><td colspan="5" class="text-muted">Sin proveedores activos.</td></tr>`;
}

async function crearProveedor(event) {
    event.preventDefault();
    if (!modoBackendConectado) return;
    const bodyStr = JSON.stringify({
        razonSocial: document.getElementById("provRazon").value.trim(),
        cuit: document.getElementById("provCuit").value.trim(),
        plazoPagoDias: Number(document.getElementById("provPlazo").value || 30)
    });
    const resp = await fetch("/api/compras/proveedores", {
        method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error registrando proveedor"); return; }
    event.target.reset();
    await cargarDatosParaVista("compras", true);
}

function poblarSelectEmpleadosRrhh() {
    const sel = document.getElementById("rrhhEmpleadoSelect");
    if (!sel) return;
    sel.innerHTML = `<option value="">+ Nuevo empleado (ingresar nombre)</option>` +
        (empleadosLista || []).map(e => `<option value="${e.id}">${escapeHtml(e.legajo)} — ${escapeHtml(e.apellido)} ${escapeHtml(e.nombre)} ($${Number(e.sueldoBasicoBruto || 0).toLocaleString("es-AR")})</option>`).join("");
}

function seleccionarEmpleadoRrhh() {
    const id = Number(document.getElementById("rrhhEmpleadoSelect")?.value || 0);
    const emp = (empleadosLista || []).find(e => e.id === id);
    if (emp) {
        document.getElementById("rrhhNombre").value = `${emp.apellido} ${emp.nombre}`;
        document.getElementById("rrhhCargo").value = emp.puestoCargo || "";
        document.getElementById("rrhhBasico").value = emp.sueldoBasicoBruto || 950000;
    }
}

function poblarSelectFormulasBom() {
    const sel = document.getElementById("prodFormulaSelect");
    if (!sel) return;
    sel.innerHTML = (formulasBomLista || []).length
        ? formulasBomLista.map(f => `<option value="${f.id}">${escapeHtml(f.nombreFormula)} (${escapeHtml(f.productoTerminado?.nombre || "Producto")})</option>`).join("")
        : `<option value="">Sin fórmulas BOM cargadas</option>`;
}

async function lanzarNuevaOrdenProduccion(event) {
    event.preventDefault();
    if (!modoBackendConectado) return;
    const formulaId = Number(document.getElementById("prodFormulaSelect").value || 0);
    const cantidad = Number(document.getElementById("prodCantidadLote").value || 1);
    if (!formulaId) { alert("Seleccioná una fórmula BOM."); return; }
    const bodyStr = JSON.stringify({ formula: { id: formulaId }, cantidadPlanificada: cantidad });
    const resp = await fetch("/api/produccion/ordenes", {
        method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error lanzando orden de producción"); return; }
    alert(`✅ Orden ${d.numeroOrden} lanzada en planta (Lote ${d.numeroLoteGenerado}, costo estimado $${Number(d.costoTotalFabricacion || 0).toLocaleString("es-AR")}).`);
    await cargarDatosParaVista("produccion", true);
}

async function calcularMrpPlanta() {
    if (!modoBackendConectado) return;
    const box = document.getElementById("mrpResultadoBox");
    const resp = await fetch("/api/produccion/mrp-sugerencias", { headers: headersTenant() });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error MRP")}</span>`; return; }

    const forms = (d.formulasAnalizadas || []).map(f =>
        `<li><strong>${escapeHtml(f.nombreFormula)}</strong>: capacidad hoy <strong>${f.capacidadFabricacionHoy} UN</strong> · Costo teórico: $${Number(f.costoUnitarioTeorico || 0).toLocaleString("es-AR")}</li>`
    ).join("");
    const falts = (d.faltantesParaLote10 || []).map(x =>
        `<li>⚠️ <code>${escapeHtml(x.sku)}</code> (${escapeHtml(x.insumoNombre)}): stock ${x.stockActual}, faltan <strong>${x.sugerenciaCompra}</strong> para lote de 10</li>`
    ).join("");
    box.innerHTML = `<div class="card" style="background:var(--bg-panel); padding:0.9rem; margin-bottom:0;">
        <strong>⚙️ Explosión MRP Real (Capacidad vs Stock Insumos)</strong>
        <ul style="margin:0.4rem 0 0.5rem 1.2rem; font-size:0.84rem;">${forms || "<li>Sin fórmulas activas.</li>"}</ul>
        ${falts ? `<strong class="text-warning">Sugerencias de compra de materia prima:</strong><ul style="margin:0.3rem 0 0 1.2rem; font-size:0.84rem;">${falts}</ul>` : `<span class="pill-success">Stock de insumos suficiente para lotes de 10 unidades.</span>`}
    </div>`;
}

async function procesarImagenOcrGemini() {
    const fileInput = document.getElementById("ocrImagenFile");
    const box = document.getElementById("ocrResultadoBox");
    const file = fileInput?.files?.[0];
    if (!file) { alert("Seleccioná una imagen (PNG, JPEG o WebP) de la factura."); return; }
    if (file.size > 3 * 1024 * 1024) { alert("La imagen supera el límite de 3 MB."); return; }

    box.innerHTML = `<span class="pill-warning">📷 Analizando imagen con Gemini Vision Multimodal...</span>`;
    const reader = new FileReader();
    reader.onload = async () => {
        try {
            const bodyStr = JSON.stringify({ imagenBase64: reader.result, mimeType: file.type });
            const resp = await fetch("/api/ia/ocr-imagen", {
                method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
            });
            const data = await resp.json().catch(() => ({}));
            if (resp.ok) {
                pintarResultadoOcr(data);
            } else {
                box.innerHTML = `<span class="pill-danger">${escapeHtml(data.message || resp.statusText)}</span>`;
            }
        } catch (ex) {
            box.innerHTML = `<span class="pill-danger">Error enviando imagen al motor Vision.</span>`;
        }
    };
    reader.readAsDataURL(file);
}

async function calcularDynamicPricingIa() {
    if (!modoBackendConectado) return;
    const varUsd = Number(document.getElementById("dpVarUsd")?.value || 10);
    const margen = Number(document.getElementById("dpMargenObj")?.value || 35);
    const resp = await fetch(`/api/analitica/dynamic-pricing?variacionDolarPct=${encodeURIComponent(varUsd)}&margenObjetivoPct=${encodeURIComponent(margen)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error calculando Dynamic Pricing"); return; }

    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    document.getElementById("dpResumenBox").innerHTML =
        `<span class="pill-warning">Productos en riesgo de erosión: ${d.productosEnRiesgo}/${d.totalProductosAnalizados}</span> ` +
        `<span class="pill-success" style="margin-left:0.4rem;">Protección mensual estimada: +${fmt(d.impactoEstimadoMensual)}</span>`;

    document.getElementById("tablaDynamicPricing").innerHTML = (d.sugerencias || []).map(s => {
        const cls = s.estadoPrecio === "PERDIDA_REPOSICION" ? "pill-danger" : (s.estadoPrecio === "MARGEN_EROSIONADO" ? "pill-warning" : "pill-success");
        return `<tr>
            <td><strong>${escapeHtml(s.nombre)}</strong><br><small class="text-muted"><code>${escapeHtml(s.sku)}</code></small></td>
            <td>${fmt(s.costoProyectadoUsd)}</td>
            <td>${fmt(s.precioActual)} <small class="text-muted">(${s.margenActualPct}%)</small></td>
            <td class="text-accent"><strong>${fmt(s.precioSugeridoIa)}</strong> <small>(${Number(s.ajusteSugeridoPct) >= 0 ? "+" : ""}${s.ajusteSugeridoPct}%)</small></td>
            <td><span class="${cls}">${escapeHtml(s.estadoPrecio)}</span></td>
            <td><button class="btn-outline-sm" style="width:auto; padding:0.2rem 0.5rem;" data-dp-prod-id="${s.productoId}" data-dp-precio="${s.precioSugeridoIa}">⚡ Aplicar</button></td>
        </tr>`;
    }).join("") || `<tr><td colspan="6" class="text-muted">Sin artículos para analizar.</td></tr>`;
}

async function aplicarPrecioIa(productoId, nuevoPrecio) {
    if (!modoBackendConectado) return;
    const resp = await fetch(`/api/inventario/productos/${productoId}/precio?nuevoPrecio=${encodeURIComponent(nuevoPrecio)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error actualizando precio"); return; }
    alert(`✅ Precio de "${d.nombre}" actualizado a $${Number(d.precioVentaBase || 0).toLocaleString("es-AR")}.`);
    vistasCargadas.delete("inventario");
    vistasCargadas.delete("pos");
    await calcularDynamicPricingIa();
}

// =========================================================================
// HUB MULTI-VERTICAL 2027 (SERVICIOS, CAJA POS 3.0, LOGÍSTICA POD Ed25519)
// =========================================================================
async function cargarVistaVerticales() {
    if (!modoBackendConectado) return;
    const headers = headersTenant();
    try {
        const [rPerf, rPry, rCaja, rEnt] = await Promise.all([
            fetch("/api/verticales/perfil-futurista", { headers }),
            fetch("/api/verticales/proyectos", { headers }),
            fetch("/api/verticales/caja-pos", { headers }),
            fetch("/api/verticales/entregas", { headers })
        ]);

        if (rPerf.ok) {
            const p = await rPerf.json();
            document.getElementById("verticalPerfilBox").innerHTML = `
                <div class="kpi-card"><span class="kpi-label">Vertical Activa</span><h3 class="text-accent" style="font-size:1.05rem;">${escapeHtml(p.vertical)}</h3><small class="kpi-sub">Plan: ${escapeHtml(p.planComercial)}</small></div>
                <div class="kpi-card"><span class="kpi-label">Proyectos & Abonos</span><h3>${p.proyectosActivos}</h3><small class="kpi-sub">Rentabilidad por hora en vivo</small></div>
                <div class="kpi-card"><span class="kpi-label">Caja POS 3.0</span><h3 class="${p.cajaPosAbierta ? "text-success" : "text-warning"}">${p.cajaPosAbierta ? "ABIERTA" : "CERRADA"}</h3><small class="kpi-sub">Arqueo ciego antifraude</small></div>
                <div class="kpi-card"><span class="kpi-label">Hojas de Ruta PoD</span><h3>${p.entregasRegistradas}</h3><small class="kpi-sub">Firmadas con Ed25519</small></div>
            `;
        }
        if (rPry.ok) {
            const lista = await rPry.json();
            document.getElementById("tablaProyectosVertical").innerHTML = lista.map(x => {
                const cls = x.estadoSalud === "RENTABLE" ? "pill-success" : (x.estadoSalud === "AJUSTADO" ? "pill-warning" : "pill-danger");
                return `<tr>
                    <td><strong>${escapeHtml(x.nombreProyecto)}</strong><br><small class="text-muted">${escapeHtml(x.clienteNombre)} · Ajuste: ${escapeHtml(x.indiceAjuste || "IPC")}</small></td>
                    <td><code>${escapeHtml(x.modalidad)}</code></td>
                    <td>${x.horasImputadas} h (${x.avancePorcentaje}%)</td>
                    <td class="text-accent"><strong>${x.margenPct}%</strong></td>
                    <td><span class="${cls}">${escapeHtml(x.estadoSalud)}</span></td>
                    <td><button class="btn-outline-sm" style="width:auto; padding:0.2rem 0.5rem;" onclick="imputarHorasProyecto(${x.id})">+ Horas</button></td>
                </tr>`;
            }).join("") || `<tr><td colspan="6" class="text-muted">Sin proyectos activos.</td></tr>`;
        }
        if (rCaja.ok) {
            const cajas = await rCaja.json();
            const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
            document.getElementById("tablaCajasPos").innerHTML = cajas.slice(0, 6).map(c => {
                const abierta = c.estado === "ABIERTA";
                return `<tr>
                    <td>${escapeHtml(c.cajero)}</td>
                    <td>${fmt(c.saldoApertura)}</td>
                    <td>${fmt(c.totalVentasEfectivo)}</td>
                    <td class="text-accent">${fmt(c.totalVentasDigitales)}</td>
                    <td><span class="${abierta ? "pill-success" : "badge-version"}">${escapeHtml(c.estado)}</span>${c.diferenciaArqueo != null ? `<br><small>Dif: ${fmt(c.diferenciaArqueo)}</small>` : ""}</td>
                    <td>${abierta ? `<button class="btn-outline-sm" style="width:auto; padding:0.2rem 0.5rem;" onclick="cerrarTurnoCajaPos(${c.id})">🔒 Arqueo</button>` : `<small class="text-muted">Cerrada</small>`}</td>
                </tr>`;
            }).join("") || `<tr><td colspan="6" class="text-muted">Sin turnos de caja.</td></tr>`;
        }
        if (rEnt.ok) {
            const ents = await rEnt.json();
            document.getElementById("tablaEntregasVertical").innerHTML = ents.slice(0, 8).map(e => {
                const entregada = e.estado === "ENTREGADA_POD_ED25519";
                return `<tr>
                    <td><code>${escapeHtml(e.codigoRuta)}</code></td>
                    <td><strong>${escapeHtml(e.destinatario)}</strong><br><small class="text-muted">${escapeHtml(e.direccionZona)}</small></td>
                    <td>${escapeHtml(e.vehiculoChofer)} (${e.kilometrosEstimados || 0} km)</td>
                    <td><span class="${entregada ? "pill-success" : "pill-warning"}">${escapeHtml(e.estado)}</span></td>
                    <td>${entregada ? `<small>${escapeHtml(e.receptorDniNombre)}<br><code class="hash-code">${escapeHtml(String(e.firmaPodEd25519 || "").slice(0, 18))}…</code></small>` : `<small class="text-muted">En tránsito</small>`}</td>
                    <td>${!entregada ? `<button class="btn-outline-sm" style="width:auto; padding:0.2rem 0.5rem;" onclick="firmarPodEntrega(${e.id})">✍️ Firmar PoD</button>` : `<span class="pill-success">Ed25519 ✓</span>`}</td>
                </tr>`;
            }).join("") || `<tr><td colspan="6" class="text-muted">Sin entregas despachadas.</td></tr>`;
        }
    } catch (_) {}
}

async function crearProyectoVertical(event) {
    event.preventDefault();
    const bodyStr = JSON.stringify({
        nombreProyecto: document.getElementById("pryNombre").value.trim(),
        clienteNombre: document.getElementById("pryCliente").value.trim(),
        presupuestoAcordado: Number(document.getElementById("pryPresup").value || 0),
        modalidad: document.getElementById("pryModalidad").value
    });
    const resp = await fetch("/api/verticales/proyectos", {
        method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error creando proyecto"); return; }
    event.target.reset();
    await cargarVistaVerticales();
}

async function imputarHorasProyecto(proyectoId) {
    const h = prompt("Cantidad de horas trabajadas a imputar:", "8");
    if (!h) return;
    const av = prompt("Nuevo % de avance (0 a 100):", "85");
    const resp = await fetch(`/api/verticales/proyectos/${proyectoId}/imputar-horas?horas=${encodeURIComponent(h)}&nuevoAvance=${encodeURIComponent(av || 80)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error imputando horas"); return; }
    await cargarVistaVerticales();
}

async function abrirTurnoCajaPos() {
    const saldo = Number(document.getElementById("cajaSaldoApertura")?.value || 50000);
    const resp = await fetch(`/api/verticales/caja-pos/abrir?saldoApertura=${encodeURIComponent(saldo)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error abriendo caja POS"); return; }
    await cargarVistaVerticales();
}

async function cerrarTurnoCajaPos(turnoId) {
    const ar = prompt("Ingresá el efectivo contado en el arqueo ciego ($):", "427500");
    if (ar === null) return;
    const resp = await fetch(`/api/verticales/caja-pos/${turnoId}/cerrar?arqueoDeclarado=${encodeURIComponent(ar)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error cerrando caja"); return; }
    alert(`🔒 Caja cerrada. Diferencia de arqueo: $${Number(d.diferenciaArqueo || 0).toLocaleString("es-AR")}.`);
    await cargarVistaVerticales();
}

async function crearHojaRutaVertical(event) {
    event.preventDefault();
    const bodyStr = JSON.stringify({
        destinatario: document.getElementById("rutaDestinatario").value.trim(),
        direccionZona: document.getElementById("rutaDireccion").value.trim(),
        vehiculoChofer: document.getElementById("rutaChofer").value.trim(),
        kilometrosEstimados: Number(document.getElementById("rutaKm").value || 15)
    });
    const resp = await fetch("/api/verticales/entregas", {
        method: "POST", headers: await headersSeguroConIntegridad(bodyStr), body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error creando hoja de ruta"); return; }
    event.target.reset();
    await cargarVistaVerticales();
}

async function firmarPodEntrega(entregaId) {
    const receptor = prompt("Nombre y DNI de quien recibe la mercadería:", "María López (DNI 36.112.890)");
    if (!receptor) return;
    const resp = await fetch(`/api/verticales/entregas/${entregaId}/firmar-pod?receptorDniNombre=${encodeURIComponent(receptor)}`, {
        method: "POST", headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) { alert(d.message || "Error firmando PoD"); return; }
    alert(`✍️ Prueba de Entrega (PoD) firmada criptográficamente con Ed25519!\nFirma: ${String(d.firmaPodEd25519 || "").slice(0, 32)}…`);
    await cargarVistaVerticales();
}


// =========================================================================
// DECISION INTELLIGENCE OS (v4.0 — JEFES & EMPLEADOS)
// =========================================================================
function fmtArsDecision(val) {
    return "$" + Number(val || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
}

async function cargarVistaDecisiones(forzar = false) {
    if (!modoBackendConectado || !empresaActual) return;
    const headers = headersTenant();
    try {
        const promesas = [
            fetch(`/api/decisiones/briefing?modo=${encodeURIComponent(decisionModoActual || "AUTO")}`, { headers }),
            fetch("/api/decisiones/diario", { headers }),
            fetch("/api/decisiones/monte-carlo", {
                method: "POST",
                headers: await headersSeguroConIntegridad(JSON.stringify({ horizonteMeses: 6, volatilidadVentasPct: 18, shockInflacionDolarPct: 15, moraCobranzaPct: 12 })),
                body: JSON.stringify({ horizonteMeses: 6, volatilidadVentasPct: 18, shockInflacionDolarPct: 15, moraCobranzaPct: 12 })
            })
        ];
        if (tieneModulo("M08_CLIENTES_CTA_CTE") || tieneModulo("M06_VENTAS")) {
            promesas.push(fetch("/api/ventas/clientes", { headers }));
        } else {
            promesas.push(Promise.resolve({ ok: false }));
        }
        if (tieneModulo("M18_INVENTARIO_STOCK")) {
            promesas.push(fetch("/api/inventario/productos", { headers }));
        } else {
            promesas.push(Promise.resolve({ ok: false }));
        }

        const [rBrief, rDiario, rMc, rCli, rProd] = await Promise.all(promesas);

        if (rBrief.ok) {
            decisionBriefingActual = await rBrief.json();
            decisionModoActual = decisionBriefingActual.modoActivo || "JEFE";
            renderizarBriefingDecision();
        }
        if (rDiario.ok) {
            decisionDiarioLista = await rDiario.json();
            renderizarDiarioDecisiones();
        }
        if (rMc.ok) {
            renderizarMonteCarlo(await rMc.json());
        }
        if (rCli.ok) {
            const clientes = await rCli.json();
            const selCli = document.getElementById("dealClienteId");
            if (selCli) {
                selCli.innerHTML = `<option value="">Consumidor / Prospecto sin cta. cte.</option>` + clientes.map(c =>
                    `<option value="${c.id}">${escapeHtml(c.razonSocialNombre)} (Saldo: ${fmtArsDecision(c.saldoCuentaCorriente)})</option>`
                ).join("");
                if (clientes.length > 0) selCli.value = String(clientes[0].id);
            }
        }
        if (rProd.ok) {
            const prods = await rProd.json();
            productosLista = prods;
            const selProd = document.getElementById("dealProductoId");
            if (selProd) {
                selProd.innerHTML = prods.map(p =>
                    `<option value="${p.id}">${escapeHtml(p.nombre)} (${escapeHtml(p.sku)}) — ${fmtArsDecision(p.precioVentaBase)}</option>`
                ).join("") || `<option value="">Cotización manual</option>`;
            }
        }
    } catch (_) {}
}

function cambiarModoBriefingDecision(modo) {
    decisionModoActual = modo;
    renderizarBriefingDecision();
}

function renderizarBriefingDecision() {
    if (!decisionBriefingActual) return;
    const b = decisionBriefingActual;
    const modo = decisionModoActual === "EMPLEADO" ? "EMPLEADO" : "JEFE";

    const btnJ = document.getElementById("btnModoJefe");
    const btnE = document.getElementById("btnModoEmpleado");
    if (btnJ) btnJ.classList.toggle("active", modo === "JEFE");
    if (btnE) btnE.classList.toggle("active", modo === "EMPLEADO");

    const kSalud = document.getElementById("decKpiSalud");
    const kUser = document.getElementById("decKpiUsuario");
    const kImp = document.getElementById("decKpiImpacto");
    const kCuatro = document.getElementById("decKpiCuatroOjos");
    const kDiario = document.getElementById("decKpiDiario");

    if (kSalud) kSalud.textContent = `${b.saludEjecutivaScore || 0} / 100`;
    if (kUser) kUser.textContent = `${b.usuarioActual || ""} (${b.esPerfilJefe ? "Director/Admin" : "Operador"})`;
    if (kImp) kImp.textContent = fmtArsDecision(b.impactoTotalEnJuegoArs);
    if (kCuatro) kCuatro.textContent = String(b.procesosCuatroOjosPendientes || 0);
    if (kDiario) kDiario.textContent = String(b.decisionesActivasDiario || 0);

    const lista = modo === "JEFE" ? (b.vistaJefe || []) : (b.vistaEmpleado || []);
    const cont = document.getElementById("decBriefingLista");
    if (!cont) return;

    if (lista.length === 0) {
        cont.innerHTML = `<div class="text-muted">Sin pendientes críticos detectados para este perfil hoy.</div>`;
        return;
    }

    cont.innerHTML = lista.map((item, idx) => {
        const urgClass = item.urgencia === "ALTA" ? "pill-danger" : "pill-warning";
        const impactoHtml = Number(item.impactoArs || 0) > 0
            ? `<span class="text-success" style="font-weight:700; font-size:0.84rem;">Impacto: ${fmtArsDecision(item.impactoArs)}</span>`
            : "";
        const guionHtml = item.guionListo
            ? `<div class="decision-script-box">💬 <strong>Guión sugerido:</strong> ${escapeHtml(item.guionListo)}</div>`
            : "";
        const copyBtn = item.guionListo
            ? `<button type="button" class="btn-outline-sm" style="width:auto; padding:0.25rem 0.6rem;" data-dec-copy-idx="${idx}">📋 Copiar Guión</button>`
            : "";
        return `<div class="decision-action-card urg-${escapeHtml(item.urgencia || "MEDIA")}">
            <div style="display:flex; justify-content:space-between; align-items:center; gap:0.5rem;">
                <span class="${urgClass}">${escapeHtml(item.urgencia)} · ${escapeHtml(item.categoria)}</span>
                ${impactoHtml}
            </div>
            <strong style="font-size:0.93rem;">${escapeHtml(item.titulo)}</strong>
            <p class="text-muted" style="font-size:0.82rem; margin:0;">${escapeHtml(item.detalle)}</p>
            ${guionHtml}
            <div style="display:flex; gap:0.45rem; flex-wrap:wrap; margin-top:auto; padding-top:0.35rem;">
                <button type="button" class="btn-primary" style="padding:0.32rem 0.7rem; font-size:0.78rem;" data-dec-nav="${escapeHtml(item.vistaDestino || "dashboard")}">⚡ ${escapeHtml(item.ctaLabel || "Ir al módulo")}</button>
                ${copyBtn}
            </div>
        </div>`;
    }).join("");
}

function copiarGuionBriefing(idx, btnEl) {
    if (!decisionBriefingActual) return;
    const lista = decisionModoActual === "EMPLEADO"
        ? (decisionBriefingActual.vistaEmpleado || [])
        : (decisionBriefingActual.vistaJefe || []);
    const item = lista[idx];
    if (!item || !item.guionListo) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(item.guionListo).then(() => {
            const prev = btnEl.textContent;
            btnEl.textContent = "✅ Copiado";
            setTimeout(() => { btnEl.textContent = prev; }, 1600);
        }).catch(() => {});
    }
}

async function evaluarDealAdvisor(event) {
    if (event) event.preventDefault();
    const cliVal = document.getElementById("dealClienteId")?.value;
    const prodVal = document.getElementById("dealProductoId")?.value;
    const payload = {
        clienteId: cliVal ? Number(cliVal) : null,
        productoId: prodVal ? Number(prodVal) : null,
        cantidad: Number(document.getElementById("dealCantidad")?.value || 1),
        descuentoSolicitadoPct: Number(document.getElementById("dealDescuento")?.value || 0),
        plazoDias: Number(document.getElementById("dealPlazo")?.value || 0)
    };
    ultimoDealPayload = payload;

    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/decisiones/deal-advisor", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    const box = document.getElementById("dealResultadoBox");
    const btnEsc = document.getElementById("btnEscalarDeal");
    if (!resp.ok) {
        if (box) box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error evaluando operación")}</span>`;
        return;
    }

    if (btnEsc) {
        btnEsc.style.display = d.puedeCerrarAutonomo ? "none" : "inline-flex";
    }
    const pillClass = d.colorSemaforo === "VERDE" ? "pill-success" : (d.colorSemaforo === "AMARILLO" ? "pill-warning" : "pill-danger");
    if (box) {
        box.innerHTML = `<div class="deal-semaforo ${escapeHtml(d.colorSemaforo || "AMARILLO")}">
            <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.5rem; margin-bottom:0.5rem;">
                <span class="${pillClass}">${escapeHtml(d.veredicto)}</span>
                <strong>Total Final: ${fmtArsDecision(d.montoFinalArs)}</strong>
            </div>
            <p style="font-size:0.84rem; margin-bottom:0.65rem;">${escapeHtml(d.resumenEjecutivo)}</p>
            <div class="mc-kpi-strip">
                <div class="mc-kpi-mini"><span>Margen Neto Real</span><strong class="${Number(d.margenNetoPostNegociacionPct) >= 15 ? "text-success" : "text-warning"}">${escapeHtml(d.margenNetoPostNegociacionPct)}%</strong></div>
                <div class="mc-kpi-mini"><span>Utilidad Neta</span><strong>${fmtArsDecision(d.utilidadNetaRealArs)}</strong></div>
                <div class="mc-kpi-mini"><span>Costo Plazo (${escapeHtml(d.plazoDias)}d)</span><strong class="text-warning">${fmtArsDecision(d.costoFinancieroPlazoArs)}</strong></div>
                <div class="mc-kpi-mini"><span>Desc. Máx. Sano</span><strong class="text-accent">${escapeHtml(d.descuentoMaximoSaludablePct)}%</strong></div>
                <div class="mc-kpi-mini"><span>Uso Crédito</span><strong>${escapeHtml(d.usoCreditoPostVentaPct)}%</strong></div>
            </div>
            <div class="decision-script-box">💡 <strong>Contraoferta recomendada:</strong> ${escapeHtml(d.contraofertaComercial)}</div>
        </div>`;
    }
}

async function escalarDealCuatroOjos() {
    if (!ultimoDealPayload) return;
    const bodyStr = JSON.stringify(ultimoDealPayload);
    const resp = await fetch("/api/decisiones/deal-advisor/escalar", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "No se pudo escalar la operación a Cuatro Ojos.");
        return;
    }
    alert(`📤 ${d.mensaje}\nPodés revisarla y firmarla con el 2do oficial en Seguridad -> Cuatro Ojos.`);
    vistasCargadas.delete("seguridad");
    await cargarVistaDecisiones(true);
}

async function ejecutarSimuladorMonteCarlo(event) {
    if (event) event.preventDefault();
    const payload = {
        horizonteMeses: Number(document.getElementById("mcHorizonte")?.value || 6),
        volatilidadVentasPct: Number(document.getElementById("mcVolatilidad")?.value || 18),
        shockInflacionDolarPct: Number(document.getElementById("mcShock")?.value || 15),
        moraCobranzaPct: Number(document.getElementById("mcMora")?.value || 12),
        escenarios: 500
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/decisiones/monte-carlo", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) return;
    renderizarMonteCarlo(d);
}

function renderizarMonteCarlo(mc) {
    const box = document.getElementById("mcResultadoBox");
    if (!box || !mc) return;

    const bins = Array.isArray(mc.histogramaBins) ? mc.histogramaBins : [];
    const maxCnt = Math.max(1, ...bins.map(b => Number(b.cantidad || 0)));
    const w = 440, h = 115, padX = 10, padY = 12;
    const barW = bins.length > 0 ? Math.floor((w - padX * 2) / bins.length) - 4 : 30;

    const rects = bins.map((b, i) => {
        const bh = Math.max(4, Math.round((Number(b.cantidad || 0) / maxCnt) * (h - padY * 2)));
        const x = padX + i * (barW + 4);
        const y = h - padY - bh;
        const fill = b.esNegativo ? "#ef4444" : "#38bdf8";
        const tip = `Caja final: ${fmtArsDecision(b.desdeArs)} a ${fmtArsDecision(b.hastaArs)} | ${b.cantidad} escenarios (${b.porcentaje}%)`;
        return `<rect x="${x}" y="${y}" width="${barW}" height="${bh}" rx="4" fill="${fill}" fill-opacity="0.85" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></rect>`;
    }).join("");

    const riesgoPill = mc.nivelRiesgo === "ALTO" ? "pill-danger" : (mc.nivelRiesgo === "MODERADO" ? "pill-warning" : "pill-success");
    const planHtml = (mc.planContingencia || []).map(p => `<li style="margin-bottom:0.25rem;">${escapeHtml(p)}</li>`).join("");

    box.innerHTML = `
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.4rem; margin-bottom:0.65rem;">
            <span class="${riesgoPill}">Riesgo de Caja: ${escapeHtml(mc.nivelRiesgo)}</span>
            <small class="text-muted">${escapeHtml(mc.escenariosSimulados)} futuros · ${escapeHtml(mc.horizonteMeses)} meses</small>
        </div>
        <div class="mc-kpi-strip">
            <div class="mc-kpi-mini"><span>Prob. Superávit</span><strong class="text-success">${escapeHtml(mc.probabilidadSuperavitPct)}%</strong></div>
            <div class="mc-kpi-mini"><span>Estrés Caja (&lt;0)</span><strong class="${Number(mc.probabilidadEstresCajaPct) > 20 ? "text-warning" : "text-accent"}">${escapeHtml(mc.probabilidadEstresCajaPct)}%</strong></div>
            <div class="mc-kpi-mini"><span>P10 Pesimista</span><strong>${fmtArsDecision(mc.p10PesimistaArs)}</strong></div>
            <div class="mc-kpi-mini"><span>P50 Mediana</span><strong class="text-accent">${fmtArsDecision(mc.p50MedianaArs)}</strong></div>
            <div class="mc-kpi-mini"><span>Runway P10</span><strong>${escapeHtml(mc.runwayMesesP10)} m</strong></div>
        </div>
        <svg viewBox="0 0 ${w} ${h}" style="width:100%; height:115px; background:rgba(15,23,42,0.55); border-radius:8px; margin-bottom:0.65rem;">
            ${rects}
        </svg>
        <ul style="padding-left:1.15rem; font-size:0.79rem; color:var(--text-muted); margin:0;">${planHtml}</ul>
    `;
}

async function debatirSalaDirectorio(event) {
    if (event) event.preventDefault();
    const input = document.getElementById("boardroomDilemaInput");
    const dilema = input ? input.value.trim() : "";
    if (dilema.length < 5) return;

    const box = document.getElementById("boardroomResultadoBox");
    if (box) box.innerHTML = `<div class="text-accent" style="font-size:0.86rem;">🎙️ Convocando CFO, CCO y COO con los KPIs reales de ${escapeHtml(empresaActual?.razonSocial || "la empresa")}...</div>`;

    const bodyStr = JSON.stringify({ dilema });
    const resp = await fetch("/api/decisiones/boardroom", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        if (box) box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error convocando directorio")}</span>`;
        return;
    }
    renderizarBoardroom(d);
}

function renderizarBoardroom(d) {
    const box = document.getElementById("boardroomResultadoBox");
    if (!box || !d) return;

    const badgePostura = p => {
        if (p === "APOYA") return `<span class="pill-success">APOYA</span>`;
        if (p === "OPONE") return `<span class="pill-danger">OPONE</span>`;
        return `<span class="pill-warning">CAUTELA</span>`;
    };
    const ejecutivos = [d.cfo, d.cco, d.coo].filter(Boolean);
    const cardsHtml = ejecutivos.map(ex => `
        <div class="exec-card">
            <div class="exec-card-head">
                <strong style="font-size:0.85rem;">${escapeHtml(ex.rol)}</strong>
                ${badgePostura(ex.postura)}
            </div>
            <p class="text-muted" style="font-size:0.81rem; margin:0;">${escapeHtml(ex.argumento)}</p>
        </div>
    `).join("");

    const pasosHtml = (d.proximosPasos || []).map(p => `<li>${escapeHtml(p)}</li>`).join("");
    const score = Number(d.scoreViabilidad || 0);
    const scoreColor = score >= 75 ? "var(--success)" : (score >= 55 ? "var(--warning)" : "var(--danger)");

    box.innerHTML = `
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.5rem; margin-bottom:0.5rem;">
            <div>
                <span class="badge-version">${escapeHtml(d.veredicto || "CONSENSO")}</span>
                <small class="text-muted" style="margin-left:0.45rem;">Motor: ${escapeHtml(d.modoMotor || "AI")}</small>
            </div>
            <div style="font-weight:700; color:${scoreColor};">Viabilidad Ponderada: ${score} / 100</div>
        </div>
        <div style="background:rgba(56,189,248,0.08); border:1px solid var(--border-color); border-radius:8px; padding:0.75rem 0.9rem; font-size:0.85rem;">
            <strong>Síntesis Ejecutiva:</strong> ${escapeHtml(d.sintesis)}
        </div>
        <div class="boardroom-grid">${cardsHtml}</div>
        <div style="margin-top:0.8rem;">
            <strong style="font-size:0.8rem; color:var(--accent);">📌 Próximos pasos sugeridos:</strong>
            <ul style="padding-left:1.2rem; font-size:0.81rem; color:var(--text-muted); margin-top:0.25rem;">${pasosHtml}</ul>
        </div>
    `;
}

async function registrarDecisionEstrategica(event) {
    event.preventDefault();
    const payload = {
        titulo: document.getElementById("decTitulo").value.trim(),
        categoria: document.getElementById("decCategoria").value,
        impactoEsperadoArs: Number(document.getElementById("decImpacto").value || 0),
        responsable: document.getElementById("decResponsable").value.trim(),
        hipotesisContexto: document.getElementById("decHipotesis").value.trim()
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/decisiones/diario", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "Error registrando decisión estratégica.");
        return;
    }
    event.target.reset();
    await cargarVistaDecisiones(true);
}

async function evaluarPostMortemDecision(decisionId) {
    const resp = await fetch(`/api/decisiones/diario/${decisionId}/post-mortem`, {
        method: "POST",
        headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "No se pudo evaluar el Post-Mortem.");
        return;
    }
    await cargarVistaDecisiones(true);
}

function renderizarDiarioDecisiones() {
    const tbody = document.getElementById("tablaDiarioDecisiones");
    if (!tbody) return;
    if (!Array.isArray(decisionDiarioLista) || decisionDiarioLista.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-muted">Sin decisiones estratégicas registradas todavía.</td></tr>`;
        return;
    }

    tbody.innerHTML = decisionDiarioLista.map(d => {
        const estPill = d.estado === "EXITO_VALIDADO"
            ? "pill-success"
            : (d.estado === "DESVIO_CORREGIR" ? "pill-danger" : (d.estado === "PARCIAL_AJUSTAR" ? "pill-warning" : "badge-version"));
        const fecha = String(d.fechaDecision || "").replace("T", " ").slice(0, 16);
        const roiTxt = d.impactoRealMedidoArs != null
            ? `<br><strong class="${Number(d.impactoRealMedidoArs) >= 0 ? "text-success" : "text-warning"}">Real: ${fmtArsDecision(d.impactoRealMedidoArs)}</strong>`
            : `<br><small class="text-muted">Sin evaluar aún</small>`;
        const pmTxt = d.resultadoPostMortem
            ? `<br><small class="text-accent">${escapeHtml(d.resultadoPostMortem)}</small>`
            : "";

        return `<tr>
            <td><small>${escapeHtml(fecha)}<br><span class="text-muted">${escapeHtml(d.autorUsuario)}</span></small></td>
            <td>
                <strong>${escapeHtml(d.titulo)}</strong> <span class="badge-version">${escapeHtml(d.categoria)}</span><br>
                <small class="text-muted">${escapeHtml(d.hipotesisContexto)}</small>${pmTxt}
            </td>
            <td>Meta: <strong>${fmtArsDecision(d.impactoEsperadoArs)}</strong>${roiTxt}</td>
            <td>
                <span class="${estPill}">${escapeHtml(d.estado)}</span><br>
                <code class="hash-code" title="Firma Ed25519">${escapeHtml(String(d.firmaEd25519 || "").slice(0, 16))}… ✓</code>
            </td>
            <td>
                <button type="button" class="btn-outline-sm" style="width:auto; padding:0.25rem 0.6rem;" data-dec-postmortem="${d.id}">📊 Post-Mortem</button>
            </td>
        </tr>`;
    }).join("");
}


// =========================================================================
// CONSULTOR EJECUTIVO IA & GENERADOR DE GRÁFICOS MIERP VISION (v4.1)
// =========================================================================
function fmtValorPbiConsultor(val, formato) {
    const num = Number(val || 0);
    if (formato === "PORCENTAJE") return num.toFixed(1) + "%";
    if (formato === "UNIDADES") return num.toLocaleString("es-AR", { maximumFractionDigits: 1 }) + " u";
    if (Math.abs(num) >= 1_000_000) return "$" + (num / 1_000_000).toFixed(2) + "M";
    if (Math.abs(num) >= 1_000) return "$" + (num / 1_000).toFixed(0) + "k";
    return "$" + num.toLocaleString("es-AR", { maximumFractionDigits: 0 });
}

function fmtValorFullConsultor(val, formato) {
    const num = Number(val || 0);
    if (formato === "PORCENTAJE") return num.toFixed(1) + "%";
    if (formato === "UNIDADES") return num.toLocaleString("es-AR", { maximumFractionDigits: 1 }) + " u";
    return "$" + num.toLocaleString("es-AR", { maximumFractionDigits: 0 });
}

async function cargarVistaConsultor(forzar = false) {
    if (!modoBackendConectado || !empresaActual) return;
    const headers = headersTenant();
    try {
        const [rPool, rDs, rMod, rRad] = await Promise.all([
            fetch("/api/consultor/pool-estado", { headers }),
            fetch("/api/consultor/datasets", { headers }),
            fetch(`/api/consultor/modelo-relacional?refrescar=${forzar ? "true" : "false"}`, { headers }),
            fetch("/api/consultor/radar-novedades", { headers })
        ]);
        if (rPool.ok) actualizarBadgePoolConsultor(await rPool.json());
        if (rRad.ok) {
            consultorRadarActual = await rRad.json();
            renderizarRadarNovedadesConsultor();
        }
        if (rDs.ok) {
            const dsList = await rDs.json();
            const bar = document.getElementById("consultorDatasetsBar");
            if (bar) {
                bar.innerHTML = `<small class="text-muted">Registros vivos para graficar:</small>` + dsList.map(ds =>
                    `<button type="button" class="cons-dataset-chip" data-cons-preset="Analizá y generame un gráfico MiERP Vision detallado de ${escapeHtml(ds.titulo)}">${escapeHtml(ds.titulo)} (${ds.registros})</button>`
                ).join("");
            }
        }
        if (rMod.ok) {
            mqlModeloRelacional = await rMod.json();
            renderizarModeloRelacionalMql();
        }
        if (forzar || !consultorResultadoActual) {
            await cargarInformeDemoConsultor("DEMO_360");
        }
    } catch (_) {}
}

function cambiarTabConsultor(tab) {
    const esDax = tab === "MQL";
    const pIa = document.getElementById("panelConsultorIa");
    const pDax = document.getElementById("panelConsultorMql");
    const bIa = document.getElementById("btnTabConsultorIa");
    const bDax = document.getElementById("btnTabConsultorMql");
    if (pIa) pIa.style.display = esDax ? "none" : "block";
    if (pDax) pDax.style.display = esDax ? "block" : "none";
    if (bIa) bIa.classList.toggle("active", !esDax);
    if (bDax) bDax.classList.toggle("active", esDax);
    if (esDax && mqlModeloRelacional && !manualBiResultadoActual) {
        ejecutarConstructorManualBi();
    }
}

async function refrescarModeloConsultor() {
    consultorResultadoActual = null;
    manualBiResultadoActual = null;
    await cargarVistaConsultor(true);
}

function actualizarBadgePoolConsultor(pool) {
    const el = document.getElementById("consultorPoolBadge");
    if (!el || !pool) return;
    const total = Number(pool.totalKeysConfiguradas || 0);
    const activas = Number(pool.keysActivas || 0);
    const failoverTxt = pool.failoverHabilitado ? "Failover Auto" : "Clave Única";
    el.textContent = `🔑 Pool Gemini: ${activas}/${total} keys activas · ${failoverTxt} · .gitignore ✓`;
}

async function consultarConsultorEmpresarial(event) {
    if (event) event.preventDefault();
    const inp = document.getElementById("consultorPreguntaInput");
    const pregunta = inp ? inp.value.trim() : "";
    const tipoInforme = document.getElementById("consultorTipoInforme")?.value || "DIAGNOSTICO_INTEGRAL";
    const maxGraficos = Number(document.getElementById("consultorMaxGraficos")?.value || 3);

    const grid = document.getElementById("consultorGraficosGrid");
    if (grid) {
        grid.innerHTML = `<div class="card"><span class="text-accent">✨ Elaborando informe de Ciencias Empresariales y generando gráficos MiERP Vision con el Pool Multi-Key de Gemini...</span></div>`;
    }

    const bodyStr = JSON.stringify({ pregunta, tipoInforme, incluirGraficos: true, maxGraficos });
    try {
        const resp = await fetch("/api/consultor/analizar", {
            method: "POST",
            headers: await headersSeguroConIntegridad(bodyStr),
            body: bodyStr
        });
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            if (grid) grid.innerHTML = `<div class="card"><span class="pill-danger">${escapeHtml(d.message || "Error consultando al Consultor IA")}</span></div>`;
            return;
        }
        consultorResultadoActual = d;
        if (d.poolEstado) actualizarBadgePoolConsultor(d.poolEstado);
        renderizarConsultorResultado();
    } catch (_) {
        if (grid) grid.innerHTML = `<div class="card"><span class="pill-danger">Error de red al conectar con el Consultor IA.</span></div>`;
    }
}

function renderizarConsultorResultado() {
    const d = consultorResultadoActual;
    if (!d) return;

    const cardDiag = document.getElementById("consultorDiagnosticoCard");
    if (cardDiag) cardDiag.style.display = "block";

    const titInf = document.getElementById("consultorTituloInforme");
    if (titInf) titInf.textContent = "📋 " + (d.tituloInforme || "Diagnóstico Ejecutivo de Situación");

    const sem = d.semaforoSituacion || "ATENCION";
    const semEl = document.getElementById("consultorSemaforoPill");
    if (semEl) {
        semEl.textContent = sem;
        semEl.className = sem === "SALUDABLE" ? "pill-success" : (sem === "CRITICO" ? "pill-danger" : "pill-warning");
    }
    const ptsEl = document.getElementById("consultorPuntajeBadge");
    if (ptsEl) ptsEl.textContent = `${d.puntajeSituacion || 0} / 100`;

    const metaEl = document.getElementById("consultorMotorMeta");
    if (metaEl) metaEl.textContent = `Motor: ${d.modoMotor || "IA"} · Modelo: ${d.modeloUsado || "-"} · Slot: ${d.keySlotUsado || "-"}`;

    const kpiStrip = document.getElementById("consultorKpiStrip");
    if (kpiStrip && Array.isArray(d.kpisResumen)) {
        kpiStrip.innerHTML = d.kpisResumen.map(k => `
            <div class="kpi-card">
                <span class="kpi-label">${escapeHtml(k.titulo)}</span>
                <h3 class="text-${escapeHtml(k.color || "accent")}">${escapeHtml(k.valor)}</h3>
                <small class="kpi-sub">${escapeHtml(k.subtitulo)}</small>
            </div>
        `).join("");
    }

    const txtDiag = document.getElementById("consultorTextoDiagnostico");
    if (txtDiag) txtDiag.textContent = d.diagnosticoEjecutivo || "";

    const secGrid = document.getElementById("consultorSeccionesGrid");
    if (secGrid) {
        const secs = Array.isArray(d.seccionesInforme) ? d.seccionesInforme : [];
        secGrid.innerHTML = secs.map(s => `
            <div class="decision-action-card">
                <strong style="font-size:0.86rem; color:var(--accent);">${escapeHtml(s.titulo)}</strong>
                <p class="text-muted" style="font-size:0.81rem; margin:0;">${escapeHtml(s.contenido)}</p>
            </div>
        `).join("");
    }

    const hallList = document.getElementById("consultorHallazgosList");
    if (hallList) {
        hallList.innerHTML = (d.hallazgosClave || []).map(h => `<li style="margin-bottom:0.35rem;">${escapeHtml(h)}</li>`).join("");
    }

    const planBox = document.getElementById("consultorPlanAccionBox");
    if (planBox) {
        planBox.innerHTML = (d.planAccion || []).map(p => {
            const pCls = p.prioridad === "ALTA" ? "pill-danger" : "pill-warning";
            return `<div class="cons-plan-item">
                <span class="${pCls}">${escapeHtml(p.prioridad)} · ${escapeHtml(p.area)}</span>
                <div style="margin-top:0.25rem;">${escapeHtml(p.accion)}</div>
                <small class="text-success">Impacto: ${escapeHtml(p.impactoEsperado)}</small>
            </div>`;
        }).join("");
    }

    renderizarGraficosConsultor();
}

function cambiarTipoGraficoConsultor(idx, nuevoTipo) {
    if (!consultorResultadoActual || !Array.isArray(consultorResultadoActual.graficosVision)) return;
    const g = consultorResultadoActual.graficosVision[idx];
    if (!g) return;
    g.tipo = nuevoTipo;
    renderizarGraficosConsultor();
}

function descargarSvgGraficoConsultor(idx) {
    const svgEl = document.getElementById(`cons-svg-${idx}`);
    if (!svgEl) return;
    const serialized = new XMLSerializer().serializeToString(svgEl);
    const blob = new Blob([serialized], { type: "image/svg+xml;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `mierp-vision-grafico-${idx + 1}.svg`;
    a.click();
    URL.revokeObjectURL(url);
}

function renderizarGraficosConsultor() {
    const grid = document.getElementById("consultorGraficosGrid");
    if (!grid || !consultorResultadoActual) return;
    const graficos = consultorResultadoActual.graficosVision || [];
    if (graficos.length === 0) {
        grid.innerHTML = `<div class="card text-muted">No se encontraron series con datos para graficar en este pedido.</div>`;
        return;
    }

    grid.innerHTML = graficos.map((g, idx) => {
        const tieneSec = Boolean(g.etiquetaSecundaria) && (g.series || []).some(s => s.valorSecundario != null);
        const tipos = [
            { id: "BARRAS_VERTICALES", lbl: "📊" },
            { id: "BARRAS_HORIZONTALES", lbl: "↔️" },
            { id: "DONA", lbl: "🍩" },
            { id: "LINEA_AREA", lbl: "📈" }
        ];
        if (tieneSec) tipos.push({ id: "COMPARATIVO_DOBLE", lbl: "⚖️" });

        const btns = tipos.map(t =>
            `<button type="button" class="pbi-type-btn ${g.tipo === t.id ? "active" : ""}" data-cons-chart-idx="${idx}" data-cons-chart-type="${t.id}" title="${t.id}">${t.lbl}</button>`
        ).join("");

        return `<div class="pbi-gen-card">
            <div class="pbi-gen-head">
                <div>
                    <strong style="font-size:0.95rem;">${escapeHtml(g.titulo)}</strong>
                    <div><small class="text-muted">Fuente MySQL: <code>${escapeHtml(g.dataset)}</code></small></div>
                </div>
                <div class="pbi-type-bar">
                    ${btns}
                    <button type="button" class="pbi-type-btn" data-cons-export-idx="${idx}" title="Descargar gráfico SVG">💾 SVG</button>
                </div>
            </div>
            <div class="pbi-gen-svg-wrap">${construirSvgVisionConsultor(g, idx)}</div>
            <div class="pbi-gen-insight">💡 ${escapeHtml(g.insightClave || "")}</div>
        </div>`;
    }).join("");
}

function construirSvgVisionConsultor(g, idx) {
    const series = Array.isArray(g.series) ? g.series : [];
    const fmt = g.formatoValor || "ARS";
    const svgId = `cons-svg-${idx}`;

    if (series.length === 0) {
        return `<svg id="${svgId}" viewBox="0 0 480 180" style="width:100%; height:180px;"><text x="240" y="95" text-anchor="middle" fill="#94a3b8" font-size="12">Sin datos disponibles</text></svg>`;
    }

    // 1. DONA / TORTA
    if (g.tipo === "DONA") {
        const total = series.reduce((acc, s) => acc + Math.max(0, Number(s.valor || 0)), 0) || 1;
        const cx = 115, cy = 115, r = 72, strokeW = 28;
        const circ = 2 * Math.PI * r;
        let offset = 0;

        const slices = series.map((s) => {
            const val = Math.max(0, Number(s.valor || 0));
            const pct = (val / total) * 100;
            const len = (val / total) * circ;
            const tip = `${s.etiqueta}: ${fmtValorFullConsultor(val, fmt)} (${pct.toFixed(1)}%) — ${s.detalle || ""}`;
            const seg = `<circle cx="${cx}" cy="${cy}" r="${r}" fill="none" stroke="${escapeHtml(s.color || "#38bdf8")}" stroke-width="${strokeW}" stroke-dasharray="${len.toFixed(2)} ${(circ - len).toFixed(2)}" stroke-dashoffset="${(-offset).toFixed(2)}" transform="rotate(-90 ${cx} ${cy})" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></circle>`;
            offset += len;
            return seg;
        }).join("");

        const legend = series.slice(0, 7).map((s, i) => {
            const pct = ((Math.max(0, Number(s.valor || 0)) / total) * 100).toFixed(1);
            const y = 34 + i * 26;
            return `<rect x="225" y="${y - 9}" width="11" height="11" rx="3" fill="${escapeHtml(s.color || "#38bdf8")}"></rect>
                <text x="242" y="${y}" fill="#e2e8f0" font-size="11">${escapeHtml(String(s.etiqueta || "").slice(0, 20))}</text>
                <text x="470" y="${y}" text-anchor="end" fill="#94a3b8" font-size="11">${fmtValorPbiConsultor(s.valor, fmt)} (${pct}%)</text>`;
        }).join("");

        return `<svg id="${svgId}" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 480 230" style="width:100%; height:230px;">
            <rect width="480" height="230" fill="#0b0f19" rx="8"></rect>
            ${slices}
            <text x="${cx}" y="${cy - 4}" text-anchor="middle" fill="#94a3b8" font-size="10">TOTAL</text>
            <text x="${cx}" y="${cy + 14}" text-anchor="middle" fill="#f8fafc" font-size="13" font-weight="700">${fmtValorPbiConsultor(total, fmt)}</text>
            ${legend}
        </svg>`;
    }

    // 2. BARRAS HORIZONTALES
    if (g.tipo === "BARRAS_HORIZONTALES") {
        const maxV = Math.max(1, ...series.map(s => Math.abs(Number(s.valor || 0))));
        const rowH = 30;
        const h = Math.max(160, 24 + series.length * rowH);
        const rows = series.map((s, i) => {
            const val = Number(s.valor || 0);
            const bw = Math.max(6, Math.round((Math.abs(val) / maxV) * 235));
            const y = 18 + i * rowH;
            const tip = `${s.etiqueta}: ${fmtValorFullConsultor(val, fmt)} | ${s.detalle || ""}`;
            return `<text x="148" y="${y + 14}" text-anchor="end" fill="#cbd5e1" font-size="11">${escapeHtml(String(s.etiqueta || "").slice(0, 21))}</text>
                <rect x="156" y="${y + 2}" width="${bw}" height="18" rx="4" fill="${escapeHtml(s.color || "#38bdf8")}" fill-opacity="0.9" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></rect>
                <text x="${162 + bw}" y="${y + 15}" fill="#f8fafc" font-size="11" font-weight="600">${fmtValorPbiConsultor(val, fmt)}</text>`;
        }).join("");
        return `<svg id="${svgId}" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 480 ${h}" style="width:100%; height:${h}px;">
            <rect width="480" height="${h}" fill="#0b0f19" rx="8"></rect>
            ${rows}
        </svg>`;
    }

    // 3. LÍNEA / ÁREA
    if (g.tipo === "LINEA_AREA") {
        const w = 480, h = 230, padL = 56, padR = 18, padT = 24, padB = 42;
        const plotW = w - padL - padR, plotH = h - padT - padB;
        const vals1 = series.map(s => Number(s.valor || 0));
        const vals2 = series.map(s => s.valorSecundario != null ? Number(s.valorSecundario) : null);
        const allVals = [...vals1, ...vals2.filter(v => v != null)];
        const maxV = Math.max(1, ...allVals);
        const minV = Math.min(0, ...allVals);
        const span = Math.max(1, maxV - minV);

        const xAt = i => series.length === 1 ? padL + plotW / 2 : padL + (i * plotW) / (series.length - 1);
        const yAt = v => padT + plotH - ((v - minV) / span) * plotH;

        const pts1 = vals1.map((v, i) => `${xAt(i).toFixed(1)},${yAt(v).toFixed(1)}`).join(" ");
        const areaPath = `M ${xAt(0).toFixed(1)},${(padT + plotH).toFixed(1)} `
            + vals1.map((v, i) => `L ${xAt(i).toFixed(1)},${yAt(v).toFixed(1)}`).join(" ")
            + ` L ${xAt(series.length - 1).toFixed(1)},${(padT + plotH).toFixed(1)} Z`;

        let line2Svg = "";
        if (vals2.some(v => v != null)) {
            const pts2 = vals2.map((v, i) => `${xAt(i).toFixed(1)},${yAt(v ?? 0).toFixed(1)}`).join(" ");
            line2Svg = `<polyline fill="none" stroke="#10b981" stroke-width="2.2" stroke-dasharray="5 3" points="${pts2}"></polyline>`;
        }

        const dots = series.map((s, i) => {
            const x = xAt(i), y = yAt(vals1[i]);
            const tip = `${s.etiqueta} | ${g.etiquetaPrimaria || "Valor"}: ${fmtValorFullConsultor(vals1[i], fmt)}${vals2[i] != null ? ` | ${g.etiquetaSecundaria}: ${fmtValorFullConsultor(vals2[i], fmt)}` : ""}`;
            return `<circle cx="${x.toFixed(1)}" cy="${y.toFixed(1)}" r="4.5" fill="#38bdf8" stroke="#0b0f19" stroke-width="1.5" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></circle>
                <text x="${x.toFixed(1)}" y="${h - 14}" text-anchor="middle" fill="#94a3b8" font-size="10">${escapeHtml(String(s.etiqueta || "").slice(0, 9))}</text>`;
        }).join("");

        return `<svg id="${svgId}" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}" style="width:100%; height:${h}px;">
            <rect width="${w}" height="${h}" fill="#0b0f19" rx="8"></rect>
            <line x1="${padL}" y1="${padT}" x2="${padL}" y2="${padT + plotH}" stroke="#334155"></line>
            <line x1="${padL}" y1="${padT + plotH}" x2="${w - padR}" y2="${padT + plotH}" stroke="#334155"></line>
            <text x="${padL - 6}" y="${padT + 8}" text-anchor="end" fill="#64748b" font-size="9">${fmtValorPbiConsultor(maxV, fmt)}</text>
            <text x="${padL - 6}" y="${padT + plotH}" text-anchor="end" fill="#64748b" font-size="9">${fmtValorPbiConsultor(minV, fmt)}</text>
            <path d="${areaPath}" fill="#38bdf8" fill-opacity="0.18"></path>
            <polyline fill="none" stroke="#38bdf8" stroke-width="2.6" points="${pts1}"></polyline>
            ${line2Svg}
            ${dots}
        </svg>`;
    }

    // 4. COMPARATIVO DOBLE
    if (g.tipo === "COMPARATIVO_DOBLE") {
        const w = 480, h = 235, padL = 54, padR = 14, padT = 28, padB = 46;
        const plotW = w - padL - padR, plotH = h - padT - padB;
        const maxV = Math.max(1, ...series.flatMap(s => [Math.abs(Number(s.valor || 0)), Math.abs(Number(s.valorSecundario || 0))]));
        const groupW = plotW / series.length;
        const bw = Math.max(8, Math.min(22, (groupW - 10) / 2));

        const bars = series.map((s, i) => {
            const v1 = Math.max(0, Number(s.valor || 0));
            const v2 = Math.max(0, Number(s.valorSecundario || 0));
            const h1 = Math.max(3, (v1 / maxV) * plotH);
            const h2 = Math.max(3, (v2 / maxV) * plotH);
            const gx = padL + i * groupW + (groupW - bw * 2 - 4) / 2;
            const tip1 = `${s.etiqueta} — ${g.etiquetaPrimaria}: ${fmtValorFullConsultor(v1, fmt)}`;
            const tip2 = `${s.etiqueta} — ${g.etiquetaSecundaria}: ${fmtValorFullConsultor(v2, fmt)}`;
            return `<rect x="${gx.toFixed(1)}" y="${(padT + plotH - h1).toFixed(1)}" width="${bw.toFixed(1)}" height="${h1.toFixed(1)}" rx="3" fill="#38bdf8" data-pbi-tip="${escapeHtml(tip1)}" style="cursor:pointer;"></rect>
                <rect x="${(gx + bw + 4).toFixed(1)}" y="${(padT + plotH - h2).toFixed(1)}" width="${bw.toFixed(1)}" height="${h2.toFixed(1)}" rx="3" fill="#f59e0b" data-pbi-tip="${escapeHtml(tip2)}" style="cursor:pointer;"></rect>
                <text x="${(gx + bw + 2).toFixed(1)}" y="${h - 14}" text-anchor="middle" fill="#94a3b8" font-size="9.5">${escapeHtml(String(s.etiqueta || "").slice(0, 10))}</text>`;
        }).join("");

        return `<svg id="${svgId}" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}" style="width:100%; height:${h}px;">
            <rect width="${w}" height="${h}" fill="#0b0f19" rx="8"></rect>
            <rect x="60" y="8" width="10" height="10" rx="2" fill="#38bdf8"></rect>
            <text x="75" y="17" fill="#cbd5e1" font-size="10">${escapeHtml(g.etiquetaPrimaria || "Serie A")}</text>
            <rect x="210" y="8" width="10" height="10" rx="2" fill="#f59e0b"></rect>
            <text x="225" y="17" fill="#cbd5e1" font-size="10">${escapeHtml(g.etiquetaSecundaria || "Serie B")}</text>
            <line x1="${padL}" y1="${padT + plotH}" x2="${w - padR}" y2="${padT + plotH}" stroke="#334155"></line>
            <text x="${padL - 6}" y="${padT + 10}" text-anchor="end" fill="#64748b" font-size="9">${fmtValorPbiConsultor(maxV, fmt)}</text>
            ${bars}
        </svg>`;
    }

    // 5. BARRAS VERTICALES (DEFAULT)
    const w = 480, h = 230, padL = 54, padR = 14, padT = 24, padB = 46;
    const plotW = w - padL - padR, plotH = h - padT - padB;
    const maxV = Math.max(1, ...series.map(s => Math.abs(Number(s.valor || 0))));
    const slotW = plotW / series.length;
    const bw = Math.max(14, Math.min(44, slotW - 12));

    const cols = series.map((s, i) => {
        const val = Number(s.valor || 0);
        const bh = Math.max(4, (Math.abs(val) / maxV) * plotH);
        const x = padL + i * slotW + (slotW - bw) / 2;
        const y = padT + plotH - bh;
        const tip = `${s.etiqueta}: ${fmtValorFullConsultor(val, fmt)} | ${s.detalle || ""}`;
        return `<rect x="${x.toFixed(1)}" y="${y.toFixed(1)}" width="${bw.toFixed(1)}" height="${bh.toFixed(1)}" rx="5" fill="${escapeHtml(s.color || "#38bdf8")}" fill-opacity="0.9" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></rect>
            <text x="${(x + bw / 2).toFixed(1)}" y="${(y - 5).toFixed(1)}" text-anchor="middle" fill="#e2e8f0" font-size="9.5">${fmtValorPbiConsultor(val, fmt)}</text>
            <text x="${(x + bw / 2).toFixed(1)}" y="${h - 14}" text-anchor="middle" fill="#94a3b8" font-size="9.5">${escapeHtml(String(s.etiqueta || "").slice(0, 10))}</text>`;
    }).join("");

    return `<svg id="${svgId}" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}" style="width:100%; height:${h}px;">
        <rect width="${w}" height="${h}" fill="#0b0f19" rx="8"></rect>
        <line x1="${padL}" y1="${padT + plotH}" x2="${w - padR}" y2="${padT + plotH}" stroke="#334155"></line>
        <text x="${padL - 6}" y="${padT + 8}" text-anchor="end" fill="#64748b" font-size="9">${fmtValorPbiConsultor(maxV, fmt)}</text>
        ${cols}
    </svg>`;
}


// =========================================================================
// LABORATORIO MANUAL MIERP VISION, MOTOR RELACIONAL MQL & EXPORTACIÓN PDF (v4.2)
// =========================================================================
function renderizarModeloRelacionalMql() {
    if (!mqlModeloRelacional) return;
    const relGrid = document.getElementById("mqlRelacionesGrid");
    if (relGrid) {
        relGrid.innerHTML = (mqlModeloRelacional.relaciones || []).map(r => {
            const delBtn = !r.esSistema
                ? `<button type="button" class="pbi-type-btn" style="float:right;" data-del-rel-id="${escapeHtml(r.id)}" title="Eliminar relación">✕</button>`
                : "";
            return `<div class="mql-rel-card">
                ${delBtn}
                <strong>${escapeHtml(r.desde)}</strong>[${escapeHtml(r.columnaOrigen || "")}]
                <span class="text-accent">${r.direccion === "BIDIRECCIONAL" ? "⇄" : "→"} (${escapeHtml(r.cardinalidad)})</span>
                <strong>${escapeHtml(r.hacia)}</strong>[${escapeHtml(r.columnaDestino || "")}]
                <div class="text-muted" style="margin-top:0.2rem; font-size:0.72rem;"><code>${escapeHtml(r.camposRelacionados)}</code></div>
            </div>`;
        }).join("");
    }

    const tabs = mqlModeloRelacional.tablas || [];
    const pills = document.getElementById("mqlTablasPills");
    if (pills) {
        pills.innerHTML = tabs.map(t =>
            `<span class="badge-version">${escapeHtml(t.nombre)} (${t.registros} reg.)</span>`
        ).join("");
    }

    const selTabla = document.getElementById("manTabla");
    const selDaxTab = document.getElementById("mqlTablaDesglose");
    const selRelO = document.getElementById("relTabOrig");
    const selRelD = document.getElementById("relTabDest");
    const selMatT = document.getElementById("matTabla");
    if (selTabla) {
        const opts = tabs.map(t => `<option value="${escapeHtml(t.nombre)}">${escapeHtml(t.nombre)} (${t.registros})</option>`).join("");
        selTabla.innerHTML = opts;
        if (selDaxTab) selDaxTab.innerHTML = `<option value="">Solo KPI Global (sin gráfico)</option>` + opts;
        if (selRelO) { selRelO.innerHTML = opts; if (tabs.length > 0) selRelO.value = tabs[0].nombre; }
        if (selRelD) { selRelD.innerHTML = opts; if (tabs.length > 1) selRelD.value = tabs[1].nombre; }
        if (selMatT) { selMatT.innerHTML = opts; }
        alCambiarTablaManualBi();
        poblarDimensionesMqlDesglose();
        poblarColumnasRelacion("orig");
        poblarColumnasRelacion("dest");
        alCambiarTablaMatrizBi();
    }

    const tplBar = document.getElementById("mqlPlantillasBar");
    if (tplBar) {
        tplBar.innerHTML = (mqlModeloRelacional.plantillasMql || []).map((p, i) =>
            `<button type="button" class="cons-dataset-chip" data-mql-tpl-idx="${i}">fx ${escapeHtml(p.nombre)}</button>`
        ).join("");
    }
}

function alCambiarTablaManualBi() {
    if (!mqlModeloRelacional) return;
    const nombre = document.getElementById("manTabla")?.value;
    const tabla = (mqlModeloRelacional.tablas || []).find(t => t.nombre === nombre);
    if (!tabla) return;

    const dims = tabla.dimensiones || [];
    const mets = tabla.metricas || [];
    const allCols = [...dims, ...mets];

    const selX = document.getElementById("manDimX");
    const selY = document.getElementById("manMedY");
    const selSec = document.getElementById("manMedSec");
    const selFil = document.getElementById("manFiltroCampo");

    if (selX) selX.innerHTML = dims.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
    if (selY) selY.innerHTML = mets.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
    if (selSec) selSec.innerHTML = `<option value="">(Ninguna)</option>` + mets.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
    if (selFil) selFil.innerHTML = `<option value="">Sin filtro de columna</option>` + allCols.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
}

function poblarDimensionesMqlDesglose() {
    if (!mqlModeloRelacional) return;
    const nombre = document.getElementById("mqlTablaDesglose")?.value;
    const selDim = document.getElementById("mqlDimDesglose");
    if (!selDim) return;
    const tabla = (mqlModeloRelacional.tablas || []).find(t => t.nombre === nombre);
    if (!tabla) {
        selDim.innerHTML = `<option value="">--</option>`;
        return;
    }
    selDim.innerHTML = (tabla.dimensiones || []).map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
}

function aplicarPlantillaMql(idx) {
    if (!mqlModeloRelacional) return;
    const tpl = (mqlModeloRelacional.plantillasMql || [])[idx];
    if (!tpl) return;
    const inp = document.getElementById("mqlFormulaInput");
    if (inp) inp.value = tpl.formula;
    const selT = document.getElementById("mqlTablaDesglose");
    if (selT && tpl.tablaBase) {
        selT.value = tpl.tablaBase;
        poblarDimensionesMqlDesglose();
        const selD = document.getElementById("mqlDimDesglose");
        if (selD && tpl.dimensionSugerida) selD.value = tpl.dimensionSugerida;
    }
    evaluarFormulaMqlPlayground();
}

function limpiarFiltrosManualBi() {
    const fCampo = document.getElementById("manFiltroCampo");
    const fVal = document.getElementById("manFiltroVal");
    const fBusq = document.getElementById("manBusqueda");
    const fDax = document.getElementById("manFormulaMqlOpcional");
    if (fCampo) fCampo.value = "";
    if (fVal) fVal.value = "";
    if (fBusq) fBusq.value = "";
    if (fDax) fDax.value = "";
    ejecutarConstructorManualBi();
}

async function ejecutarConstructorManualBi(event) {
    if (event) event.preventDefault();
    const payload = {
        tabla: document.getElementById("manTabla")?.value || "Ventas",
        dimensionX: document.getElementById("manDimX")?.value || null,
        medidaY: document.getElementById("manMedY")?.value || null,
        medidaSecundaria: document.getElementById("manMedSec")?.value || null,
        agregacion: document.getElementById("manAgg")?.value || "SUM",
        formulaMql: document.getElementById("manFormulaMqlOpcional")?.value.trim() || null,
        filtroCampo: document.getElementById("manFiltroCampo")?.value || null,
        filtroOperador: document.getElementById("manFiltroOp")?.value || "CONTIENE",
        filtroValor: document.getElementById("manFiltroVal")?.value.trim() || null,
        busquedaTexto: document.getElementById("manBusqueda")?.value.trim() || null,
        orden: document.getElementById("manOrden")?.value || "DESC",
        limite: Number(document.getElementById("manLimite")?.value || 10),
        tipoGrafico: document.getElementById("manTipoGrafico")?.value || "BARRAS_VERTICALES"
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/consultor/manual-query", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "Error ejecutando consulta manual BI.");
        return;
    }
    manualBiResultadoActual = d;
    renderizarResultadoManualBi();
}

function renderizarResultadoManualBi() {
    const d = manualBiResultadoActual;
    const wrap = document.getElementById("manualBiResultadoWrap");
    if (!d || !wrap) return;
    wrap.style.display = "block";

    const chartCont = document.getElementById("manualBiChartContainer");
    const g = d.grafico;
    if (chartCont && g) {
        const tieneSec = Boolean(g.etiquetaSecundaria) && (g.series || []).some(s => s.valorSecundario != null);
        const tipos = [
            { id: "BARRAS_VERTICALES", lbl: "📊" },
            { id: "BARRAS_HORIZONTALES", lbl: "↔️" },
            { id: "DONA", lbl: "🍩" },
            { id: "LINEA_AREA", lbl: "📈" }
        ];
        if (tieneSec) tipos.push({ id: "COMPARATIVO_DOBLE", lbl: "⚖️" });
        const btns = tipos.map(t =>
            `<button type="button" class="pbi-type-btn ${g.tipo === t.id ? "active" : ""}" data-manual-chart-type="${t.id}">${t.lbl}</button>`
        ).join("");

        chartCont.innerHTML = `<div class="pbi-gen-card">
            <div class="pbi-gen-head">
                <div>
                    <strong style="font-size:0.95rem;">${escapeHtml(g.titulo)}</strong>
                    <div><small class="text-muted">KPI Global: <strong class="text-accent">${fmtValorFullConsultor(d.kpiGlobal, d.formatoValor)}</strong> · ⚡ ${escapeHtml(d.tiempoMs)} ms</small></div>
                </div>
                <div class="pbi-type-bar">
                    ${btns}
                    <button type="button" class="pbi-type-btn" data-manual-export-svg="1">💾 SVG</button>
                </div>
            </div>
            <div class="pbi-gen-svg-wrap">${construirSvgVisionConsultor(g, "manual")}</div>
            <div class="pbi-gen-insight">💡 ${escapeHtml(g.insightClave || "")}</div>
        </div>`;
    }

    const stats = document.getElementById("manualBiStatsSub");
    if (stats) {
        stats.textContent = `Mostrando ${d.totalRegistrosFiltrados} de ${d.totalRegistrosOriginal} registros en ${d.tabla} (${d.tiempoMs} ms en RAM).`;
    }

    const table = document.getElementById("tablaManualBiRegistros");
    const filas = Array.isArray(d.filasMuestra) ? d.filasMuestra : [];
    if (table) {
        if (filas.length === 0) {
            table.innerHTML = `<tbody><tr><td class="text-muted">Ningún registro coincide con los filtros actuales.</td></tr></tbody>`;
        } else {
            const cols = Object.keys(filas[0]).slice(0, 7);
            const thead = `<thead><tr>${cols.map(c => `<th>${escapeHtml(c)}</th>`).join("")}</tr></thead>`;
            const tbody = `<tbody>${filas.slice(0, 25).map(r =>
                `<tr>${cols.map(c => `<td>${escapeHtml(r[c] ?? "")}</td>`).join("")}</tr>`
            ).join("")}</tbody>`;
            table.innerHTML = thead + tbody;
        }
    }
}

function cambiarTipoGraficoManual(nuevoTipo) {
    if (!manualBiResultadoActual || !manualBiResultadoActual.grafico) return;
    manualBiResultadoActual.grafico.tipo = nuevoTipo;
    renderizarResultadoManualBi();
}

function descargarSvgManualBi() {
    const svgEl = document.getElementById("cons-svg-manual");
    if (!svgEl) return;
    const serialized = new XMLSerializer().serializeToString(svgEl);
    const blob = new Blob([serialized], { type: "image/svg+xml;charset=utf-8" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `mierp-bi-manual-${manualBiResultadoActual?.tabla || "grafico"}.svg`;
    a.click();
    URL.revokeObjectURL(url);
}

function exportarTablaManualCsv() {
    const filas = manualBiResultadoActual?.filasMuestra || [];
    if (filas.length === 0) return;
    const cols = Object.keys(filas[0]);
    const san = v => {
        let s = String(v ?? "").replace(/"/g, '""');
        if (/^[=+\-@\t\r]/.test(s)) s = "'" + s;
        return `"${s}"`;
    };
    const csv = [cols.map(san).join(","), ...filas.map(r => cols.map(c => san(r[c])).join(","))].join("\r\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `mierp-manual-${manualBiResultadoActual?.tabla || "datos"}.csv`;
    a.click();
    URL.revokeObjectURL(url);
}

async function evaluarFormulaMqlPlayground(event) {
    if (event) event.preventDefault();
    const formula = document.getElementById("mqlFormulaInput")?.value.trim() || "";
    if (!formula) return;
    const tablaDesglose = document.getElementById("mqlTablaDesglose")?.value || null;
    const dimensionDesglose = tablaDesglose ? (document.getElementById("mqlDimDesglose")?.value || null) : null;

    const bodyStr = JSON.stringify({ formula, tablaDesglose, dimensionDesglose, tipoGrafico: "BARRAS_HORIZONTALES" });
    const resp = await fetch("/api/consultor/mql/evaluar", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    const box = document.getElementById("mqlResultadoBox");
    if (!resp.ok) {
        if (box) box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error de sintaxis MQL")}</span>`;
        return;
    }

    if (box) {
        box.innerHTML = `<div class="mql-kpi-box">
            <div>
                <small class="text-muted">Resultado Medida MQL (⚡ ${escapeHtml(d.tiempoMs)} ms)</small>
                <div style="font-size:1.35rem; font-weight:700; color:var(--accent);">${fmtValorFullConsultor(d.resultado, d.formatoValor)}</div>
            </div>
            <code style="font-size:0.74rem; color:#cbd5e1; max-width:55%; word-break:break-all;">${escapeHtml(d.formula)}</code>
        </div>`;
    }

    if (d.grafico) {
        manualBiResultadoActual = {
            tabla: tablaDesglose,
            kpiGlobal: d.resultado,
            formatoValor: d.formatoValor,
            tiempoMs: d.tiempoMs,
            totalRegistrosFiltrados: (d.grafico.series || []).length,
            totalRegistrosOriginal: (d.grafico.series || []).length,
            grafico: d.grafico,
            filasMuestra: (d.grafico.series || []).map(s => ({ Dimension: s.etiquetaCompleta || s.etiqueta, Valor_MQL: s.valor, Registros: s.registrosGrupo }))
        };
        renderizarResultadoManualBi();
    }
}

function guardarMedidaMqlEnSesion() {
    const formula = document.getElementById("mqlFormulaInput")?.value.trim() || "";
    if (!formula) return;
    const nombre = prompt("Nombre para tu medida MQL personalizada:", "Mi Medida KPI " + (mqlMedidasGuardadas.length + 1));
    if (!nombre) return;
    mqlMedidasGuardadas.push({ nombre: nombre.trim(), formula });
    const box = document.getElementById("mqlMedidasGuardadasBox");
    if (box) {
        box.innerHTML = `<small class="text-muted" style="display:block; margin-bottom:0.3rem;">Medidas MQL guardadas en tu sesión:</small>`
            + mqlMedidasGuardadas.map(m =>
                `<div class="cons-plan-item" style="margin-bottom:0.3rem;"><strong>${escapeHtml(m.nombre)}</strong><br><code style="font-size:0.72rem; color:var(--accent);">${escapeHtml(m.formula)}</code></div>`
            ).join("");
    }
}

function imprimirInformeConsultor() {
    const d = consultorResultadoActual;
    if (!d) return;
    const w = window.open("", "_blank", "width=980,height=780"); if (w) w.opener = null;
    if (!w) return;
    const svgs = (d.graficosVision || []).map((g, idx) => {
        const el = document.getElementById(`cons-svg-${idx}`);
        return `<div style="margin-bottom:16px; page-break-inside:avoid;">
            <h4 style="margin:0 0 6px;">${escapeHtml(g.titulo)}</h4>
            ${el ? el.outerHTML : ""}
            <p style="font-size:12px; color:#475569; margin:4px 0 0;">${escapeHtml(g.insightClave || "")}</p>
        </div>`;
    }).join("");
    const secs = (d.seccionesInforme || []).map(s =>
        `<div style="margin-bottom:10px; padding:10px; border:1px solid #cbd5e1; border-radius:6px;">
            <strong>${escapeHtml(s.titulo)}</strong>
            <p style="margin:4px 0 0; font-size:13px;">${escapeHtml(s.contenido)}</p>
        </div>`
    ).join("");
    const plan = (d.planAccion || []).map(p =>
        `<tr><td>${escapeHtml(p.prioridad)}</td><td>${escapeHtml(p.area)}</td><td>${escapeHtml(p.accion)}</td><td>${escapeHtml(p.impactoEsperado)}</td></tr>`
    ).join("");

    w.document.write(`<!DOCTYPE html><html lang="es"><head><meta charset="UTF-8"><title>${escapeHtml(d.tituloInforme || "Informe Ejecutivo MiERP")}</title>
        <style>body{font-family:Inter,Arial,sans-serif;color:#0f172a;padding:24px;max-width:920px;margin:auto;}h1{font-size:20px;margin-bottom:4px;}table{width:100%;border-collapse:collapse;font-size:12px;margin-top:8px;}th,td{border:1px solid #cbd5e1;padding:6px;text-align:left;}th{background:#f1f5f9;}</style>
        </head><body>
        <h1>${escapeHtml(d.tituloInforme || "Informe Ejecutivo Empresarial")} — ${escapeHtml(d.empresa || "")}</h1>
        <p style="color:#475569; font-size:12px;">Generado por MiERP Consultor Ciencias Empresariales · Semáforo: <strong>${escapeHtml(d.semaforoSituacion)} (${escapeHtml(d.puntajeSituacion)}/100)</strong> · ${escapeHtml(d.generadoEn || "")}</p>
        <div style="background:#f8fafc; border-left:4px solid #0284c7; padding:12px; margin:12px 0; font-size:13px;">${escapeHtml(d.diagnosticoEjecutivo || "")}</div>
        ${secs}
        <h3>Plan de Acción Priorizado</h3>
        <table><thead><tr><th>Prioridad</th><th>Área</th><th>Acción</th><th>Impacto</th></tr></thead><tbody>${plan}</tbody></table>
        <h3 style="margin-top:18px;">Gráficos MiERP Vision de Respaldo</h3>
        ${svgs}
        <script>window.print();</script>
    </body></html>`);
    w.document.close();
}


// =========================================================================
// RADAR PROACTIVO, DESCARGAS DOC/XLS/PPS, RELACIONES CUSTOM & MATRIZ 2D (v4.3)
// =========================================================================
function renderizarRadarNovedadesConsultor() {
    const r = consultorRadarActual;
    if (!r) return;
    const cV = document.getElementById("radCountVenc");
    const cS = document.getElementById("radCountStock");
    const cN = document.getElementById("radCountNov");
    if (cV) cV.textContent = String(r.totalVencimientos || 0);
    if (cS) cS.textContent = String(r.totalAlertasStock || 0);
    if (cN) cN.textContent = String(r.totalNovedades || 0);

    const lV = document.getElementById("radListaVencimientos");
    if (lV) {
        const items = r.vencimientos || [];
        lV.innerHTML = items.slice(0, 5).map(v => {
            const pCls = v.urgencia === "ALTA" ? "pill-danger" : "pill-warning";
            return `<div style="border-bottom:1px solid rgba(51,65,85,0.45); padding-bottom:0.35rem;">
                <span class="${pCls}" style="font-size:0.68rem;">${escapeHtml(v.categoria)} · ${escapeHtml(v.fechaLimite)}</span>
                <div style="margin-top:0.15rem;"><strong>${escapeHtml(v.titulo)}</strong></div>
                <small class="text-muted">${escapeHtml(v.detalle)}</small>
            </div>`;
        }).join("") || `<span class="text-muted">Sin vencimientos próximos críticos.</span>`;
    }

    const lS = document.getElementById("radListaStock");
    if (lS) {
        const items = r.alertasStock || [];
        const inv = Number(r.inversionReposicionTotalArs || 0);
        lS.innerHTML = (inv > 0 ? `<div class="text-warning" style="font-weight:600; margin-bottom:0.2rem;">Inversión reposición est.: ${fmtArsDecision(inv)}</div>` : "")
            + (items.slice(0, 5).map(st => `
            <div style="border-bottom:1px solid rgba(51,65,85,0.45); padding-bottom:0.35rem;">
                <span class="${st.critico ? "pill-danger" : "pill-warning"}" style="font-size:0.68rem;">${st.critico ? "QUIEBRE" : "BAJO"} · ${escapeHtml(st.deposito)}</span>
                <div style="margin-top:0.15rem;"><strong>${escapeHtml(st.producto)}</strong> (${escapeHtml(st.sku)})</div>
                <small class="text-muted">Disp: ${escapeHtml(st.disponible)} u / Mín: ${escapeHtml(st.minimo)} u · Reposición: ${fmtArsDecision(st.costoReposicionEstimadoArs)}</small>
            </div>
        `).join("") || `<span class="text-success">Todo el stock está por encima del mínimo saludable.</span>`);
    }

    const lN = document.getElementById("radListaNovedades");
    if (lN) {
        const items = r.novedades || [];
        lN.innerHTML = items.slice(0, 5).map(n => `
            <div style="border-bottom:1px solid rgba(51,65,85,0.45); padding-bottom:0.35rem;">
                <span class="badge-version" style="font-size:0.68rem;">${escapeHtml(n.modulo)} · ${escapeHtml(n.fecha)}</span>
                <div style="margin-top:0.15rem;"><strong>${escapeHtml(n.titulo)}</strong></div>
                <small class="text-muted">${escapeHtml(n.detalle)}</small>
            </div>
        `).join("") || `<span class="text-muted">Sin novedades operativas recientes.</span>`;
    }
}

function prepararInformeDesdeRadar() {
    const r = consultorRadarActual;
    const selTipo = document.getElementById("consultorTipoInforme");
    if (selTipo) selTipo.value = "DIRECTORIO_INVERSORES";
    const inp = document.getElementById("consultorPreguntaInput");
    if (inp) {
        const resumen = r
            ? `Prepará un informe ejecutivo completo incorporando nuestros ${r.totalVencimientos} vencimientos próximos (CAE, compras, proveedores e impuestos ARCA), las ${r.totalAlertasStock} alertas de stock crítico (reposición estimada $${r.inversionReposicionTotalArs}) y las ${r.totalNovedades} novedades operativas, junto con gráficos MiERP Vision de respaldo.`
            : "Prepará un informe ejecutivo completo con vencimientos, alertas de stock, novedades operativas y gráficos MiERP Vision.";
        inp.value = resumen;
    }
    consultarConsultorEmpresarial();
}

async function descargarInformeFormato(formato) {
    if (!consultorResultadoActual) {
        alert("Primero generá un informe ejecutivo con el Consultor para poder descargarlo.");
        return;
    }
    const bodyStr = JSON.stringify(consultorResultadoActual);
    const resp = await fetch(`/api/consultor/exportar-informe?formato=${encodeURIComponent(formato)}`, {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    if (!resp.ok) {
        const err = await resp.json().catch(() => ({}));
        alert(err.message || `No se pudo generar el archivo ${formato}.`);
        return;
    }
    const blob = await resp.blob();
    const disp = resp.headers.get("Content-Disposition") || "";
    const match = disp.match(/filename="([^"]+)"/);
    const filename = match ? match[1] : `Informe_MiERP.${formato.toLowerCase()}`;
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
}

function poblarColumnasRelacion(lado) {
    if (!mqlModeloRelacional) return;
    const tName = document.getElementById(lado === "orig" ? "relTabOrig" : "relTabDest")?.value;
    const selCol = document.getElementById(lado === "orig" ? "relColOrig" : "relColDest");
    if (!selCol) return;
    const tab = (mqlModeloRelacional.tablas || []).find(t => t.nombre === tName);
    if (!tab) return;
    const cols = [...(tab.dimensiones || []), ...(tab.metricas || [])].filter(c => !c.includes("."));
    selCol.innerHTML = cols.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
}

async function crearRelacionPersonalizadaBi(event) {
    event.preventDefault();
    const payload = {
        tablaOrigen: document.getElementById("relTabOrig")?.value,
        columnaOrigen: document.getElementById("relColOrig")?.value,
        tablaDestino: document.getElementById("relTabDest")?.value,
        columnaDestino: document.getElementById("relColDest")?.value,
        cardinalidad: document.getElementById("relCard")?.value || "N:1",
        direccion: document.getElementById("relDir")?.value || "UNIDIRECCIONAL"
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/consultor/relaciones", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "Error creando relación.");
        return;
    }
    mqlModeloRelacional = d;
    renderizarModeloRelacionalMql();
}

async function eliminarRelacionPersonalizadaBi(relId) {
    if (!relId) return;
    const resp = await fetch(`/api/consultor/relaciones/${encodeURIComponent(relId)}`, {
        method: "DELETE",
        headers: await headersSeguroConIntegridad("")
    });
    const d = await resp.json().catch(() => ({}));
    if (resp.ok) {
        mqlModeloRelacional = d;
        renderizarModeloRelacionalMql();
    }
}

function alCambiarTablaMatrizBi() {
    if (!mqlModeloRelacional) return;
    const tName = document.getElementById("matTabla")?.value;
    const tab = (mqlModeloRelacional.tablas || []).find(t => t.nombre === tName);
    if (!tab) return;
    const dims = tab.dimensiones || [];
    const mets = tab.metricas || [];
    const sF = document.getElementById("matFilas");
    const sC = document.getElementById("matColumnas");
    const sM = document.getElementById("matMedida");
    if (sF) sF.innerHTML = dims.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
    if (sC) {
        sC.innerHTML = dims.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
        if (dims.length > 1) sC.value = dims[1];
    }
    if (sM) sM.innerHTML = mets.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
}

async function ejecutarMatrizPivoteBi(event) {
    if (event) event.preventDefault();
    const payload = {
        tabla: document.getElementById("matTabla")?.value || "Ventas",
        ejeFilas: document.getElementById("matFilas")?.value,
        ejeColumnas: document.getElementById("matColumnas")?.value,
        medida: document.getElementById("matMedida")?.value,
        agregacion: document.getElementById("matAgg")?.value || "SUM",
        formulaMql: document.getElementById("matMql")?.value.trim() || null
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/consultor/matriz-pivote", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    const box = document.getElementById("matrizPivoteResultado");
    if (!resp.ok) {
        if (box) box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error calculando matriz")}</span>`;
        return;
    }
    const cols = d.columnas || [];
    const fmt = d.formatoValor || "ARS";
    const thead = `<thead><tr><th>${escapeHtml(d.ejeFilas)} \\ ${escapeHtml(d.ejeColumnas)}</th>${cols.map(c => `<th>${escapeHtml(c)}</th>`).join("")}<th>Total Fila</th></tr></thead>`;
    const tbody = `<tbody>${(d.filas || []).map(f =>
        `<tr><td><strong>${escapeHtml(f.fila)}</strong></td>${cols.map(c => `<td>${fmtValorPbiConsultor((f.celdas || {})[c] || 0, fmt)}</td>`).join("")}<td class="text-accent"><strong>${fmtValorPbiConsultor(f.totalFila, fmt)}</strong></td></tr>`
    ).join("")}
    <tr style="background:rgba(56,189,248,0.12);"><td><strong>TOTAL GENERAL</strong></td>${cols.map(c => `<td><strong>${fmtValorPbiConsultor((d.totalesColumna || {})[c] || 0, fmt)}</strong></td>`).join("")}<td class="text-success"><strong>${fmtValorFullConsultor(d.granTotal, fmt)}</strong></td></tr></tbody>`;
    if (box) {
        box.innerHTML = `<small class="text-muted" style="display:block; margin-bottom:0.4rem;">Medida: <code>${escapeHtml(d.medida)}</code> · ⚡ ${escapeHtml(d.tiempoMs)} ms en RAM</small><table class="erp-table">${thead}${tbody}</table>`;
    }
}


// =========================================================================
// GALERÍA DE INFORMES Y ESCENARIOS DE PRUEBA INSTANTÁNEOS (v4.4 VISION STUDIO)
// =========================================================================
async function cargarInformeDemoConsultor(codigoDemo) {
    if (!modoBackendConectado || !empresaActual) return;
    const grid = document.getElementById("consultorGraficosGrid");
    if (grid) {
        grid.innerHTML = `<div class="card"><span class="text-accent">⚡ Cargando informe de demostración (${escapeHtml(codigoDemo)}) con registros reales de MySQL...</span></div>`;
    }
    try {
        const resp = await fetch(`/api/consultor/demos/${encodeURIComponent(codigoDemo || "DEMO_360")}`, {
            headers: headersTenant()
        });
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            if (grid) grid.innerHTML = `<div class="card"><span class="pill-danger">${escapeHtml(d.message || "Error cargando informe de prueba")}</span></div>`;
            return;
        }
        consultorResultadoActual = d;
        if (d.poolEstado) actualizarBadgePoolConsultor(d.poolEstado);
        renderizarConsultorResultado();
    } catch (_) {}
}

async function ejecutarDemoManualVision(escenario) {
    if (!mqlModeloRelacional) return;
    const sTab = document.getElementById("manTabla");
    const sX = document.getElementById("manDimX");
    const sY = document.getElementById("manMedY");
    const sSec = document.getElementById("manMedSec");
    const sAgg = document.getElementById("manAgg");
    const sTipo = document.getElementById("manTipoGrafico");
    const sFilC = document.getElementById("manFiltroCampo");
    const sFilO = document.getElementById("manFiltroOp");
    const sFilV = document.getElementById("manFiltroVal");
    const sBusq = document.getElementById("manBusqueda");
    const sDax = document.getElementById("manFormulaMqlOpcional");

    if (sFilC) sFilC.value = "";
    if (sFilV) sFilV.value = "";
    if (sBusq) sBusq.value = "";
    if (sDax) sDax.value = "";

    if (escenario === "STOCK_DEPOSITO") {
        if (sTab) { sTab.value = "Stock"; alCambiarTablaManualBi(); }
        if (sX) sX.value = "Deposito";
        if (sY) sY.value = "ValorCosto";
        if (sSec) sSec.value = "ValorVenta";
        if (sAgg) sAgg.value = "SUM";
        if (sTipo) sTipo.value = "COMPARATIVO_DOBLE";
        await ejecutarConstructorManualBi();
    } else if (escenario === "VENTAS_IVA_RELATED") {
        if (sTab) { sTab.value = "Ventas"; alCambiarTablaManualBi(); }
        if (sX) sX.value = "Clientes.CondicionIva";
        if (sY) sY.value = "Total";
        if (sSec) sSec.value = "";
        if (sAgg) sAgg.value = "SUM";
        if (sTipo) sTipo.value = "DONA";
        if (sFilC) sFilC.value = "Tipo";
        if (sFilO) sFilO.value = "=";
        if (sFilV) sFilV.value = "FACTURA_A";
        await ejecutarConstructorManualBi();
    } else if (escenario === "MQL_PARTICIPACION") {
        const inp = document.getElementById("mqlFormulaInput");
        if (inp) inp.value = "DIVIDE(SUM(Ventas[Total]), CALCULATE(SUM(Ventas[Total]), ALL(Ventas)), 0) * 100";
        const sDt = document.getElementById("mqlTablaDesglose");
        if (sDt) { sDt.value = "Ventas"; poblarDimensionesMqlDesglose(); }
        const sDd = document.getElementById("mqlDimDesglose");
        if (sDd) sDd.value = "Cliente";
        await evaluarFormulaMqlPlayground();
    } else if (escenario === "MATRIZ_VENTAS") {
        const mTab = document.getElementById("matTabla");
        if (mTab) { mTab.value = "Ventas"; alCambiarTablaMatrizBi(); }
        const mF = document.getElementById("matFilas");
        const mC = document.getElementById("matColumnas");
        const mM = document.getElementById("matMedida");
        if (mF) mF.value = "Cliente";
        if (mC) mC.value = "Tipo";
        if (mM) mM.value = "Total";
        await ejecutarMatrizPivoteBi();
    }
}


// =========================================================================
// MIERP GEOTRACK MULTIMODAL — MAPA ARGENTINA + GLOBAL (v4.7)
// Camión Propio, Camión Tercero, Correo, Avión (AWB), Barco (B/L), Multimodal
// =========================================================================
const TRK_MODO_META = {
    CAMION_PROPIO: {
        emoji: "🚛", label: "Camión Propio", color: "#10b981",
        opDefault: "FLOTA_PROPIA", lblOp: "Unidad / Área Flota *",
        lblCod: "Remito / Hoja de Ruta Interna *", codPh: "Ej: RTO-FP-2027-015",
        lblVeh: "Patente & Modelo Camión", vehPh: "Ej: Iveco Daily #2 · AG-412-MN"
    },
    CAMION_TERCERO: {
        emoji: "🚚", label: "Camión Tercero", color: "#f59e0b",
        opDefault: "EXPRESO_LITORAL", lblOp: "Empresa de Transporte Contratada *",
        lblCod: "Carta de Porte / Guía Transporte *", codPh: "Ej: CP-TER-994102",
        lblVeh: "Patente Tractor / Semi", vehPh: "Ej: AF-889-KT (Semi 28t)"
    },
    CORREO: {
        emoji: "📦", label: "Correo / Courier", color: "#38bdf8",
        opDefault: "CORREO_ARGENTINO", lblOp: "Correo / Paquetería *",
        lblCod: "Código Tracking Correo *", codPh: "Ej: CA-AR-984512301 / AND-3600",
        lblVeh: "Sucursal / Pieza Postal", vehPh: "Ej: SUC-POSADAS-01 · Caja 1/1"
    },
    AVION: {
        emoji: "✈️", label: "Avión (AWB)", color: "#a855f7",
        opDefault: "AEROLINEAS_CARGO", lblOp: "Aerolínea / Agente Carga Aérea *",
        lblCod: "Guía Aérea (Air Waybill / AWB) *", codPh: "Ej: AWB-044-882102",
        lblVeh: "Nro. Vuelo / Matrícula", vehPh: "Ej: Vuelo AR-1305 / MIA-EZE-PSS"
    },
    BARCO: {
        emoji: "🚢", label: "Barco (B/L)", color: "#06b6d4",
        opDefault: "MSC_HIDROVIA", lblOp: "Naviera / Armador Hidrovía *",
        lblCod: "Bill of Lading (B/L) *", codPh: "Ej: BL-MSCU-741902",
        lblVeh: "Nro. Contenedor / Buque / Barcaza", vehPh: "Ej: MSCU-482910-7 (40ft HC)"
    },
    MULTIMODAL: {
        emoji: "🌐", label: "Multimodal", color: "#ec4899",
        opDefault: "OPERADOR_MULTIMODAL", lblOp: "Forwarder / Operador Multimodal *",
        lblCod: "Código Tracking / Master B-L *", codPh: "Ej: MUL-2027-77412",
        lblVeh: "Contenedor / Patente / Vuelo", vehPh: "Ej: Contenedor + Tramo Terrestre"
    }
};

function obtenerMetaModoTrk(modo) {
    return TRK_MODO_META[modo] || TRK_MODO_META.CORREO;
}

function esEnvioInternacionalGeo(e) {
    if (!e) return false;
    const coords = [
        [e.origenLat, e.origenLng],
        [e.destinoLat, e.destinoLng],
        [e.latitudActual, e.longitudActual]
    ];
    return coords.some(([la, lo]) => Number(la) > -20.5 || Number(lo) > -51.0 || Number(lo) < -74.5);
}

async function cargarVistaSeguimiento(forzar = false) {
    if (!modoBackendConectado || !empresaActual) return;
    const headers = headersTenant();
    actualizarChipsModoSeguimiento();
    try {
        const promesas = [
            fetch(`/api/seguimiento/envios?tipo=${encodeURIComponent(seguimientoFiltroTipo)}&modo=${encodeURIComponent(seguimientoFiltroModo)}`, { headers })
        ];
        if (forzar || seguimientoHubs.length === 0) {
            promesas.push(fetch("/api/seguimiento/hubs", { headers }));
        }
        const [rEnv, rHubs] = await Promise.all(promesas);
        if (rHubs && rHubs.ok) {
            seguimientoHubs = await rHubs.json();
            poblarSelectsHubsSeguimiento();
        }
        if (rEnv && rEnv.ok) {
            seguimientoLista = await rEnv.json();
            if (!seguimientoSeleccionado && seguimientoLista.length > 0) {
                seguimientoSeleccionado = seguimientoLista[0];
            } else if (seguimientoSeleccionado) {
                const act = seguimientoLista.find(e => e.id === seguimientoSeleccionado.id);
                seguimientoSeleccionado = act || (seguimientoLista.length > 0 ? seguimientoLista[0] : null);
            }
            if (seguimientoSeleccionado && esEnvioInternacionalGeo(seguimientoSeleccionado)) {
                trkMapaProyeccion = "GLOBAL";
            }
            actualizarBotonesProyeccionMapa();
            renderizarKpisSeguimiento();
            renderizarTablaSeguimientos();
            renderizarMapaGeoTrack();
            renderizarDetalleEnvio();
        }
    } catch (_) {}
}

function construirOpcionesHubsAgrupadasHtml() {
    const grupos = [
        ["TERRESTRE", "🚚 Ciudades & Hubs Terrestres / Correo"],
        ["AEROPUERTO", "✈️ Aeropuertos de Carga (Avión)"],
        ["PUERTO", "🚢 Puertos Fluviales Hidrovía & Marítimos (Barco)"]
    ];
    return grupos.map(([tipo, titulo]) => {
        const items = seguimientoHubs.filter(h => (h.tipoHub || "TERRESTRE") === tipo);
        if (items.length === 0) return "";
        return `<optgroup label="${escapeHtml(titulo)}">${items.map(h =>
            `<option value="${escapeHtml(h.nombre)}">${escapeHtml(h.nombre)}</option>`
        ).join("")}</optgroup>`;
    }).join("");
}

function poblarSelectsHubsSeguimiento() {
    const opts = construirOpcionesHubsAgrupadasHtml();
    const sOrig = document.getElementById("trkOrigenHub");
    const sDest = document.getElementById("trkDestinoHub");
    if (sOrig) {
        sOrig.innerHTML = opts;
        sOrig.value = "Posadas, Misiones";
    }
    if (sDest) {
        sDest.innerHTML = opts;
        sDest.value = "Buenos Aires (CABA)";
    }
    alCambiarModoTransporteForm();
}

function alCambiarModoTransporteForm() {
    const modo = document.getElementById("trkModoTransporte")?.value || "CORREO";
    const meta = obtenerMetaModoTrk(modo);
    const inpOp = document.getElementById("trkCorreoOp");
    const lblOp = document.getElementById("lblTrkOperador");
    const lblCod = document.getElementById("lblTrkCodigo");
    const inpCod = document.getElementById("trkCodigoCorreo");
    const lblVeh = document.getElementById("lblTrkVehiculo");
    const inpVeh = document.getElementById("trkVehiculo");
    if (lblOp) lblOp.textContent = meta.lblOp;
    if (lblCod) lblCod.textContent = meta.lblCod;
    if (inpCod) inpCod.placeholder = meta.codPh;
    if (lblVeh) lblVeh.textContent = meta.lblVeh;
    if (inpVeh) inpVeh.placeholder = meta.vehPh;
    if (inpOp) inpOp.value = meta.opDefault;
}

async function sugerirTransporteOptimo() {
    const tipo = document.getElementById("trkTipoOp")?.value || "VENTA";
    const peso = Number(document.getElementById("trkPesoKg")?.value || 25);
    const urgente = Boolean(document.getElementById("trkUrgenteChk")?.checked);
    const orig = document.getElementById("trkOrigenHub")?.value || "Posadas, Misiones";
    const dest = document.getElementById("trkDestinoHub")?.value || "Buenos Aires (CABA)";
    const box = document.getElementById("trkRecomendacionBox");
    try {
        const url = `/api/seguimiento/recomendar-transporte?tipoOperacion=${encodeURIComponent(tipo)}&pesoKg=${encodeURIComponent(peso)}&urgente=${urgente}&origenCiudad=${encodeURIComponent(orig)}&destinoCiudad=${encodeURIComponent(dest)}`;
        const resp = await fetch(url, { headers: headersTenant() });
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            if (box) box.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error recomendando transporte")}</span>`;
            return;
        }
        const sel = document.getElementById("trkModoTransporte");
        if (sel && d.modoRecomendado) {
            sel.value = d.modoRecomendado;
            alCambiarModoTransporteForm();
        }
        const meta = obtenerMetaModoTrk(d.modoRecomendado);
        if (box) {
            box.innerHTML = `<div class="cons-plan-item" style="border-left:3px solid ${meta.color};">
                <strong>${meta.emoji} Recomendación MiERP: ${escapeHtml(meta.label)}</strong>
                · Distancia estimada: <code>${escapeHtml(d.distanciaEstimadaKm)} km</code> ${d.esInternacional ? "(Ruta Internacional)" : "(Nacional)"}<br>
                <span class="text-muted">${escapeHtml(d.motivo)}</span>
            </div>`;
        }
    } catch (_) {}
}

function actualizarChipsModoSeguimiento() {
    document.querySelectorAll("[data-trk-modo]").forEach(btn => {
        const activo = btn.getAttribute("data-trk-modo") === seguimientoFiltroModo;
        btn.style.borderColor = activo ? "var(--accent)" : "";
        btn.style.background = activo ? "rgba(56,189,248,0.18)" : "";
        btn.style.color = activo ? "#f8fafc" : "";
    });
}

function filtrarModoSeguimiento(modo) {
    seguimientoFiltroModo = modo || "TODOS";
    actualizarChipsModoSeguimiento();
    if (modo === "AVION" || modo === "BARCO") {
        trkMapaProyeccion = "GLOBAL";
        actualizarBotonesProyeccionMapa();
    }
    cargarVistaSeguimiento(false);
}

function filtrarTipoSeguimiento(tipo) {
    seguimientoFiltroTipo = tipo;
    const bT = document.getElementById("trkFilTodos");
    const bV = document.getElementById("trkFilVenta");
    const bC = document.getElementById("trkFilCompra");
    if (bT) bT.classList.toggle("active", tipo === "TODOS");
    if (bV) bV.classList.toggle("active", tipo === "VENTA");
    if (bC) bC.classList.toggle("active", tipo === "COMPRA");
    cargarVistaSeguimiento(false);
}

async function buscarEnvioPorCodigo(event) {
    if (event) event.preventDefault();
    const q = document.getElementById("trkBuscarInput")?.value.trim() || "";
    if (!q) {
        await cargarVistaSeguimiento(false);
        return;
    }
    const headers = headersTenant();
    const rExact = await fetch(`/api/seguimiento/buscar?codigo=${encodeURIComponent(q)}`, { headers });
    if (rExact.ok) {
        const encontrado = await rExact.json();
        seguimientoSeleccionado = encontrado;
        if (!seguimientoLista.some(e => e.id === encontrado.id)) {
            seguimientoLista.unshift(encontrado);
        }
        centrarMapaEnvioActual();
        renderizarTablaSeguimientos();
        renderizarDetalleEnvio();
        return;
    }
    const rList = await fetch(`/api/seguimiento/envios?tipo=${encodeURIComponent(seguimientoFiltroTipo)}&modo=${encodeURIComponent(seguimientoFiltroModo)}&q=${encodeURIComponent(q)}`, { headers });
    if (rList.ok) {
        seguimientoLista = await rList.json();
        seguimientoSeleccionado = seguimientoLista.length > 0 ? seguimientoLista[0] : null;
        if (seguimientoSeleccionado && esEnvioInternacionalGeo(seguimientoSeleccionado)) {
            trkMapaProyeccion = "GLOBAL";
            actualizarBotonesProyeccionMapa();
        }
        renderizarKpisSeguimiento();
        renderizarTablaSeguimientos();
        renderizarMapaGeoTrack();
        renderizarDetalleEnvio();
    }
}

function seleccionarEnvioMapa(id) {
    const env = seguimientoLista.find(e => e.id === id);
    if (!env) return;
    seguimientoSeleccionado = env;
    trkMapaProyeccion = esEnvioInternacionalGeo(env) ? "GLOBAL" : "ARG";
    trkMapaZoom = 1.0;
    trkMapaCentro = trkMapaProyeccion === "GLOBAL" ? { lat: 6.0, lng: -18.0 } : { lat: -30.5, lng: -61.0 };
    actualizarBotonesProyeccionMapa();
    renderizarTablaSeguimientos();
    renderizarMapaGeoTrack();
    renderizarDetalleEnvio();
}

function actualizarBotonesProyeccionMapa() {
    const bA = document.getElementById("btnMapaArg");
    const bG = document.getElementById("btnMapaGlobal");
    if (bA) bA.classList.toggle("active", trkMapaProyeccion === "ARG");
    if (bG) bG.classList.toggle("active", trkMapaProyeccion === "GLOBAL");
}

function cambiarProyeccionMapa(proy) {
    trkMapaProyeccion = proy === "GLOBAL" ? "GLOBAL" : "ARG";
    trkMapaZoom = 1.0;
    trkMapaCentro = trkMapaProyeccion === "GLOBAL" ? { lat: 6.0, lng: -18.0 } : { lat: -30.5, lng: -61.0 };
    actualizarBotonesProyeccionMapa();
    renderizarMapaGeoTrack();
}

function renderizarKpisSeguimiento() {
    const tot = seguimientoLista.length;
    const trans = seguimientoLista.filter(e => e.estado !== "ENTREGADO").length;
    const comp = seguimientoLista.filter(e => e.tipoOperacion === "COMPRA" && e.estado !== "ENTREGADO").length;
    const ent = seguimientoLista.filter(e => e.estado === "ENTREGADO").length;

    const kT = document.getElementById("trkKpiTotal");
    const kTr = document.getElementById("trkKpiTransito");
    const kC = document.getElementById("trkKpiCompras");
    const kE = document.getElementById("trkKpiEntregados");
    if (kT) kT.textContent = String(tot);
    if (kTr) kTr.textContent = String(trans);
    if (kC) kC.textContent = String(comp);
    if (kE) kE.textContent = String(ent);
}

function renderizarTablaSeguimientos() {
    const tbody = document.getElementById("tablaSeguimientos");
    if (!tbody) return;
    if (seguimientoLista.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-muted">No se encontraron envíos para el criterio actual.</td></tr>`;
        return;
    }
    tbody.innerHTML = seguimientoLista.map(e => {
        const sel = seguimientoSeleccionado && seguimientoSeleccionado.id === e.id;
        const estCls = e.estado === "ENTREGADO" ? "pill-success" : (e.estado === "DEMORADO" ? "pill-danger" : "pill-warning");
        const tipoIcon = e.tipoOperacion === "COMPRA" ? "📥 COMPRA" : "📤 VENTA";
        const meta = obtenerMetaModoTrk(e.modoTransporte);
        const vehLinea = e.identificadorVehiculo ? `<br><small class="text-muted">${meta.emoji} ${escapeHtml(e.identificadorVehiculo)}</small>` : "";
        return `<tr style="${sel ? "background:rgba(56,189,248,0.12);" : ""}">
            <td>
                <strong><code>${escapeHtml(e.codigoInterno)}</code></strong><br>
                <span class="badge-version" style="border-color:${meta.color}; color:${meta.color};">${meta.emoji} ${escapeHtml(meta.label)}</span><br>
                <small class="text-accent">${escapeHtml(e.correoOperador)}: <code>${escapeHtml(e.codigoCorreo)}</code></small>
            </td>
            <td>
                <span class="badge-version">${tipoIcon}</span><br>
                <strong>${escapeHtml(e.contraparteNombre)}</strong>${vehLinea}<br>
                <small class="text-muted">${escapeHtml(e.descripcionCarga || e.referenciaOperacion || "")}${e.pesoKg ? ` · ${escapeHtml(e.pesoKg)} kg` : ""}</small>
            </td>
            <td>
                <strong>${escapeHtml(e.ubicacionActual)}</strong><br>
                <small class="text-muted">${escapeHtml(e.origenCiudad)} → ${escapeHtml(e.destinoCiudad)} (${escapeHtml(e.distanciaRestanteKm)} km)</small>
            </td>
            <td><span class="${estCls}">${escapeHtml(e.estado)}</span><br><small>${escapeHtml(e.progresoPct)}%</small></td>
            <td><button type="button" class="btn-outline-sm" style="width:auto; padding:0.25rem 0.6rem;" data-trk-select-id="${e.id}">📍 Mapa</button></td>
        </tr>`;
    }).join("");
}

function ajustarZoomMapa(factor) {
    trkMapaZoom = Math.max(0.85, Math.min(4.2, trkMapaZoom * factor));
    renderizarMapaGeoTrack();
}

function centrarMapaEnvioActual() {
    if (seguimientoSeleccionado) {
        if (esEnvioInternacionalGeo(seguimientoSeleccionado)) {
            trkMapaProyeccion = "GLOBAL";
            trkMapaCentro = {
                lat: (Number(seguimientoSeleccionado.origenLat) + Number(seguimientoSeleccionado.destinoLat)) / 2,
                lng: (Number(seguimientoSeleccionado.origenLng) + Number(seguimientoSeleccionado.destinoLng)) / 2
            };
            trkMapaZoom = 1.4;
        } else {
            trkMapaProyeccion = "ARG";
            trkMapaCentro = {
                lat: Number(seguimientoSeleccionado.latitudActual || -30.5),
                lng: Number(seguimientoSeleccionado.longitudActual || -61.0)
            };
            trkMapaZoom = 2.0;
        }
        actualizarBotonesProyeccionMapa();
    }
    renderizarMapaGeoTrack();
}

function resetearVistaMapa() {
    trkMapaZoom = 1.0;
    trkMapaCentro = trkMapaProyeccion === "GLOBAL" ? { lat: 6.0, lng: -18.0 } : { lat: -30.5, lng: -61.0 };
    renderizarMapaGeoTrack();
}

function proyectarGeoSvg(lat, lng, w, h) {
    if (trkMapaProyeccion === "GLOBAL") {
        const baseSpanLng = 250.0 / trkMapaZoom;
        const baseSpanLat = 130.0 / trkMapaZoom;
        const minLng = trkMapaCentro.lng - baseSpanLng / 2;
        const maxLat = trkMapaCentro.lat + baseSpanLat / 2;
        return {
            x: ((lng - minLng) / baseSpanLng) * w,
            y: ((maxLat - lat) / baseSpanLat) * h
        };
    }
    const baseSpanLng = 21.5 / trkMapaZoom;
    const baseSpanLat = 21.0 / trkMapaZoom;
    const minLng = trkMapaCentro.lng - baseSpanLng / 2;
    const maxLat = trkMapaCentro.lat + baseSpanLat / 2;
    return {
        x: ((lng - minLng) / baseSpanLng) * w,
        y: ((maxLat - lat) / baseSpanLat) * h
    };
}

function construirArcoVueloSvg(p1, p2) {
    const mx = (p1.x + p2.x) / 2;
    const my = (p1.y + p2.y) / 2;
    const dx = p2.x - p1.x;
    const dy = p2.y - p1.y;
    const dist = Math.hypot(dx, dy);
    const lift = Math.min(85, Math.max(20, dist * 0.24));
    const cx = mx - (dy / (dist || 1)) * lift * 0.35;
    const cy = my - lift;
    return `M ${p1.x.toFixed(1)} ${p1.y.toFixed(1)} Q ${cx.toFixed(1)} ${cy.toFixed(1)} ${p2.x.toFixed(1)} ${p2.y.toFixed(1)}`;
}

function renderizarMapaGeoTrack() {
    const cont = document.getElementById("trkMapaContainer");
    if (!cont) return;
    const w = 540, h = 420;
    const proj = (lat, lng) => proyectarGeoSvg(lat, lng, w, h);

    let gridSvg = "";
    let landSvg = "";
    let refsSvg = "";

    if (trkMapaProyeccion === "GLOBAL") {
        for (let la = -45; la <= 60; la += 15) {
            const p1 = proj(la, -120), p2 = proj(la, 140);
            gridSvg += `<line x1="0" y1="${p1.y.toFixed(1)}" x2="${w}" y2="${p2.y.toFixed(1)}" stroke="#1e3a5f" stroke-dasharray="3 4" stroke-width="0.6"></line>`;
            gridSvg += `<text x="5" y="${(p1.y - 3).toFixed(1)}" fill="#475569" font-size="8">${la}°</text>`;
        }
        for (let lo = -100; lo <= 120; lo += 40) {
            const p1 = proj(65, lo), p2 = proj(-55, lo);
            gridSvg += `<line x1="${p1.x.toFixed(1)}" y1="0" x2="${p2.x.toFixed(1)}" y2="${h}" stroke="#1e3a5f" stroke-dasharray="3 4" stroke-width="0.6"></line>`;
            gridSvg += `<text x="${(p1.x + 3).toFixed(1)}" y="${h - 6}" fill="#475569" font-size="8">${lo}°</text>`;
        }
        const continentes = [
            // América del Sur
            [[11, -74], [9, -62], [0, -50], [-6, -35], [-23, -43], [-35, -56], [-54, -68], [-46, -75], [-18, -71], [-5, -81], [8, -78]],
            // América del Norte / Centro
            [[50, -125], [58, -95], [48, -60], [30, -81], [25, -80], [21, -87], [9, -79], [16, -98], [32, -117]],
            // Europa
            [[36, -9], [43, -9], [49, 2], [54, 8], [60, 22], [55, 38], [45, 30], [38, 16], [41, 2]],
            // África
            [[35, -6], [32, 32], [11, 44], [-10, 40], [-34, 20], [-20, 13], [5, 9], [15, -17]],
            // Asia Oriental
            [[55, 40], [60, 105], [42, 132], [31, 122], [20, 108], [8, 78], [26, 56], [40, 42]]
        ];
        landSvg = continentes.map(poly => {
            const pts = poly.map(([la, lo]) => { const p = proj(la, lo); return `${p.x.toFixed(1)},${p.y.toFixed(1)}`; }).join(" ");
            return `<polygon points="${pts}" fill="#132a46" stroke="#2dd4bf" stroke-opacity="0.4" stroke-width="1.1"></polygon>`;
        }).join("");

        const refsG = [
            ["Posadas", -27.36, -55.89], ["Bs.As.", -34.60, -58.38], ["Santos", -23.96, -46.30],
            ["Miami (MIA)", 25.79, -80.28], ["Madrid (MAD)", 40.49, -3.56],
            ["Rotterdam", 51.92, 4.47], ["Shanghái", 31.23, 121.47]
        ];
        refsSvg = refsG.map(([nom, la, lo]) => {
            const p = proj(la, lo);
            return `<circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="2.2" fill="#64748b"></circle>
                <text x="${(p.x + 4).toFixed(1)}" y="${(p.y + 3).toFixed(1)}" fill="#64748b" font-size="8">${escapeHtml(nom)}</text>`;
        }).join("");
    } else {
        const argOutlineCoords = [
            [-22.0, -66.2], [-22.0, -62.6], [-24.0, -60.5], [-25.3, -57.7],
            [-27.4, -58.6], [-27.4, -55.9], [-25.6, -54.5], [-26.2, -53.7],
            [-27.8, -55.1], [-29.7, -57.1], [-30.2, -57.6], [-33.0, -58.2],
            [-34.6, -58.3], [-36.3, -56.7], [-38.0, -57.5], [-39.0, -62.0],
            [-41.0, -64.0], [-42.5, -64.3], [-42.5, -71.8], [-39.0, -71.4],
            [-35.0, -70.4], [-32.5, -70.1], [-29.0, -69.9], [-25.0, -68.5], [-22.0, -66.2]
        ];
        const polyPts = argOutlineCoords.map(([la, lo]) => {
            const p = proj(la, lo);
            return `${p.x.toFixed(1)},${p.y.toFixed(1)}`;
        }).join(" ");
        landSvg = `<polygon points="${polyPts}" fill="#132a46" stroke="#2dd4bf" stroke-opacity="0.45" stroke-width="1.4"></polygon>`;

        for (let la = -42; la <= -22; la += 4) {
            const p1 = proj(la, -75), p2 = proj(la, -50);
            gridSvg += `<line x1="0" y1="${p1.y.toFixed(1)}" x2="${w}" y2="${p2.y.toFixed(1)}" stroke="#1e3a5f" stroke-dasharray="3 4" stroke-width="0.7"></line>`;
            gridSvg += `<text x="6" y="${(p1.y - 3).toFixed(1)}" fill="#475569" font-size="8.5">${la}°</text>`;
        }
        for (let lo = -72; lo <= -54; lo += 4) {
            const p1 = proj(-20, lo), p2 = proj(-44, lo);
            gridSvg += `<line x1="${p1.x.toFixed(1)}" y1="0" x2="${p2.x.toFixed(1)}" y2="${h}" stroke="#1e3a5f" stroke-dasharray="3 4" stroke-width="0.7"></line>`;
            gridSvg += `<text x="${(p1.x + 3).toFixed(1)}" y="${h - 6}" fill="#475569" font-size="8.5">${lo}°</text>`;
        }

        const refs = [
            ["Posadas", -27.3671, -55.8961], ["Iguazú", -25.5991, -54.5735],
            ["Corrientes", -27.4692, -58.8306], ["Rosario", -32.9442, -60.6505],
            ["Buenos Aires", -34.6037, -58.3816], ["Córdoba", -31.4201, -64.1888],
            ["Mendoza", -32.8895, -68.8458], ["Salta", -24.7821, -65.4232],
            ["Neuquén", -38.9516, -68.0591]
        ];
        refsSvg = refs.map(([nom, la, lo]) => {
            const p = proj(la, lo);
            return `<circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="2" fill="#475569"></circle>
                <text x="${(p.x + 5).toFixed(1)}" y="${(p.y + 3).toFixed(1)}" fill="#64748b" font-size="8.5">${escapeHtml(nom)}</text>`;
        }).join("");
    }

    let routesSvg = "";
    let pinsSvg = "";

    seguimientoLista.forEach(e => {
        const esSel = seguimientoSeleccionado && seguimientoSeleccionado.id === e.id;
        const meta = obtenerMetaModoTrk(e.modoTransporte);
        const esAvion = e.modoTransporte === "AVION";
        const esBarco = e.modoTransporte === "BARCO";
        const pOrig = proj(e.origenLat, e.origenLng);
        const pCurr = proj(e.latitudActual, e.longitudActual);
        const pDest = proj(e.destinoLat, e.destinoLng);
        const evs = Array.isArray(e.eventos) ? e.eventos : [];

        if (esSel) {
            if (esAvion) {
                // Arcos aéreos curvos Bézier entre hitos y hacia destino
                if (evs.length >= 2) {
                    for (let i = 0; i < evs.length - 1; i++) {
                        const a = proj(evs[i].latitud, evs[i].longitud);
                        const b = proj(evs[i + 1].latitud, evs[i + 1].longitud);
                        routesSvg += `<path d="${construirArcoVueloSvg(a, b)}" fill="none" stroke="${meta.color}" stroke-width="2.6"></path>`;
                    }
                } else {
                    routesSvg += `<path d="${construirArcoVueloSvg(pOrig, pCurr)}" fill="none" stroke="${meta.color}" stroke-width="2.6"></path>`;
                }
                if (e.estado !== "ENTREGADO") {
                    routesSvg += `<path d="${construirArcoVueloSvg(pCurr, pDest)}" fill="none" stroke="${meta.color}" stroke-width="2" stroke-dasharray="6 4" opacity="0.85"></path>`;
                }
            } else {
                const pathRec = evs.length > 0
                    ? evs.map(ev => { const pt = proj(ev.latitud, ev.longitud); return `${pt.x.toFixed(1)},${pt.y.toFixed(1)}`; }).join(" ")
                    : `${pOrig.x.toFixed(1)},${pOrig.y.toFixed(1)} ${pCurr.x.toFixed(1)},${pCurr.y.toFixed(1)}`;
                routesSvg += `<polyline fill="none" stroke="${meta.color}" stroke-width="2.8" ${esBarco ? 'stroke-dasharray="8 3"' : ""} points="${pathRec}"></polyline>`;
                if (e.estado !== "ENTREGADO") {
                    routesSvg += `<line x1="${pCurr.x.toFixed(1)}" y1="${pCurr.y.toFixed(1)}" x2="${pDest.x.toFixed(1)}" y2="${pDest.y.toFixed(1)}" stroke="#f59e0b" stroke-width="2" stroke-dasharray="6 4"></line>`;
                }
            }
            routesSvg += `<circle cx="${pOrig.x.toFixed(1)}" cy="${pOrig.y.toFixed(1)}" r="5.5" fill="#10b981" stroke="#07111f" stroke-width="1.5" data-pbi-tip="${escapeHtml("Origen: " + e.origenCiudad)}"></circle>`;
            evs.forEach(ev => {
                const pt = proj(ev.latitud, ev.longitud);
                const tipEv = `${meta.emoji} ${ev.ubicacion} (${String(ev.fechaHora || "").replace("T", " ").slice(0, 16)}) — ${ev.descripcion}`;
                routesSvg += `<circle cx="${pt.x.toFixed(1)}" cy="${pt.y.toFixed(1)}" r="4" fill="${meta.color}" stroke="#f8fafc" stroke-width="1" data-pbi-tip="${escapeHtml(tipEv)}"></circle>`;
            });
            routesSvg += `<rect x="${(pDest.x - 5).toFixed(1)}" y="${(pDest.y - 5).toFixed(1)}" width="10" height="10" rx="2" fill="#a855f7" stroke="#f8fafc" stroke-width="1.5" data-pbi-tip="${escapeHtml("Destino: " + e.destinoCiudad)}"></rect>`;
        } else {
            if (esAvion) {
                routesSvg += `<path d="${construirArcoVueloSvg(pOrig, pDest)}" fill="none" stroke="${meta.color}" stroke-width="1.1" stroke-dasharray="3 3" opacity="0.45"></path>`;
            } else {
                routesSvg += `<line x1="${pOrig.x.toFixed(1)}" y1="${pOrig.y.toFixed(1)}" x2="${pDest.x.toFixed(1)}" y2="${pDest.y.toFixed(1)}" stroke="${meta.color}" stroke-width="1" stroke-dasharray="3 3" opacity="0.38"></line>`;
            }
        }

        const pinColor = meta.color;
        const tip = `${meta.emoji} ${meta.label} | ${e.codigoInterno} | ${e.correoOperador}: ${e.codigoCorreo} | ${e.identificadorVehiculo || ""} | ${e.contraparteNombre} | ${e.ubicacionActual} (${e.progresoPct}%)`;
        const radarPulse = esSel
            ? `<circle cx="${pCurr.x.toFixed(1)}" cy="${pCurr.y.toFixed(1)}" r="8" fill="none" stroke="${pinColor}" stroke-width="2" class="trk-radar-pulse"></circle>`
            : "";
        pinsSvg += `${radarPulse}
            <circle cx="${pCurr.x.toFixed(1)}" cy="${pCurr.y.toFixed(1)}" r="${esSel ? 7.5 : 5.5}" fill="${pinColor}" stroke="#f8fafc" stroke-width="2"
                data-trk-select-id="${e.id}" data-pbi-tip="${escapeHtml(tip)}" style="cursor:pointer;"></circle>
            <text x="${(pCurr.x + 9).toFixed(1)}" y="${(pCurr.y - 4).toFixed(1)}" fill="${esSel ? "#f8fafc" : "#94a3b8"}" font-size="${esSel ? "10" : "8.5"}" font-weight="${esSel ? "700" : "500"}" data-trk-select-id="${e.id}" style="cursor:pointer;">${meta.emoji} ${escapeHtml(e.codigoInterno)}</text>`;
    });

    const sub = document.getElementById("trkMapaSubtitulo");
    if (sub && seguimientoSeleccionado) {
        const ms = obtenerMetaModoTrk(seguimientoSeleccionado.modoTransporte);
        sub.textContent = `${ms.emoji} ${ms.label} · ${seguimientoSeleccionado.codigoInterno} (${seguimientoSeleccionado.codigoCorreo}) en ${seguimientoSeleccionado.ubicacionActual} · Lat ${Number(seguimientoSeleccionado.latitudActual).toFixed(3)}, Lng ${Number(seguimientoSeleccionado.longitudActual).toFixed(3)}`;
    }

    cont.innerHTML = `<svg id="trkMapaSvg" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${w} ${h}" style="width:100%; height:420px; display:block;">
        ${gridSvg}
        ${landSvg}
        ${refsSvg}
        ${routesSvg}
        ${pinsSvg}
    </svg>`;
}

function renderizarDetalleEnvio() {
    const box = document.getElementById("trkDetalleEnvioBox");
    if (!box) return;
    const e = seguimientoSeleccionado;
    if (!e) {
        box.innerHTML = `<div class="text-muted">Seleccioná un envío en el mapa o en la tabla para ver su detalle.</div>`;
        return;
    }

    const meta = obtenerMetaModoTrk(e.modoTransporte);
    const estCls = e.estado === "ENTREGADO" ? "pill-success" : (e.estado === "DEMORADO" ? "pill-danger" : "pill-warning");
    const osmUrl = `https://www.openstreetmap.org/?mlat=${encodeURIComponent(e.latitudActual)}&mlon=${encodeURIComponent(e.longitudActual)}#map=10/${encodeURIComponent(e.latitudActual)}/${encodeURIComponent(e.longitudActual)}`;
    const linkCorreoSeguro = (e.urlSeguimientoCorreo && (e.urlSeguimientoCorreo.startsWith("https://") || e.urlSeguimientoCorreo.startsWith("http://")))
        ? `<a href="${escapeHtml(e.urlSeguimientoCorreo)}" target="_blank" rel="noopener noreferrer" class="btn-outline-sm" style="width:auto; padding:0.3rem 0.6rem; text-decoration:none;">📦 Web Operador</a>`
        : "";
    const podHtml = e.firmaEntregaEd25519
        ? `<div class="cons-plan-item" style="margin-bottom:0.55rem;"><span class="pill-success">Entrega Certificada Ed25519 ✓</span> · Receptor: <strong>${escapeHtml(e.receptorNombreDni || "")}</strong><br><code class="hash-code">${escapeHtml(String(e.firmaEntregaEd25519).slice(0, 28))}…</code></div>`
        : "";

    const hubOpts = construirOpcionesHubsAgrupadasHtml();
    const timelineHtml = (e.eventos || []).slice().reverse().map(ev => `
        <div class="trk-timeline-item">
            <div style="display:flex; justify-content:space-between; gap:0.4rem;">
                <strong>📍 ${escapeHtml(ev.ubicacion)}</strong>
                <small class="text-muted">${escapeHtml(String(ev.fechaHora || "").replace("T", " ").slice(0, 16))}</small>
            </div>
            <div class="text-muted">${escapeHtml(ev.descripcion)}</div>
            <small style="color:var(--accent);">${escapeHtml(ev.estado)} · (${Number(ev.latitud).toFixed(3)}, ${Number(ev.longitud).toFixed(3)})</small>
        </div>
    `).join("");

    const fichaTransporteHtml = `<div class="cons-plan-item" style="margin-bottom:0.55rem; border-left:3px solid ${meta.color};">
        <strong>${meta.emoji} ${escapeHtml(meta.label)}</strong> · Operador: <strong>${escapeHtml(e.correoOperador)}</strong>
        ${e.identificadorVehiculo ? `<br>Unidad / Patente / Vuelo / Contenedor: <code>${escapeHtml(e.identificadorVehiculo)}</code>` : ""}
        ${e.choferOOperador ? `<br>Responsable / Chofer / Naviera: <strong>${escapeHtml(e.choferOOperador)}</strong>` : ""}
        ${e.descripcionCarga ? `<br>Carga: ${escapeHtml(e.descripcionCarga)}${e.pesoKg ? ` (<strong>${escapeHtml(e.pesoKg)} kg</strong>)` : ""}` : (e.pesoKg ? `<br>Peso carga: <strong>${escapeHtml(e.pesoKg)} kg</strong>` : "")}
    </div>`;

    const telemetriaHtml = (e.fuenteUltimaSenal || e.velocidadKmh != null || e.bateriaPct != null)
        ? `<div style="font-size:0.76rem; color:#34d399; margin-bottom:0.5rem;">
            📡 Última señal: <strong>${escapeHtml(e.fuenteUltimaSenal || "GPS")}</strong>
            ${e.velocidadKmh != null ? ` · 🏎️ ${escapeHtml(e.velocidadKmh)} km/h` : ""}
            ${e.bateriaPct != null ? ` · 🔋 ${escapeHtml(e.bateriaPct)}%` : ""}
            ${e.ultimaTelemetriaFecha ? ` · 🕒 ${escapeHtml(String(e.ultimaTelemetriaFecha).replace("T", " ").slice(0, 19))}` : ""}
           </div>`
        : "";

    const linkAppChofer = e.urlModoChofer
        ? `<a href="${escapeHtml(e.urlModoChofer)}" target="_blank" rel="noopener noreferrer" class="btn-primary" style="padding:0.3rem 0.6rem; font-size:0.76rem; text-decoration:none;">📱 Abrir App Chofer GPS</a>
           <button type="button" class="btn-outline-sm" style="width:auto; padding:0.3rem 0.6rem;" data-trk-copy-url="${escapeHtml(e.urlModoChofer)}">📲 Copiar Link Chofer</button>`
        : "";

    box.innerHTML = `
        <div style="display:flex; justify-content:space-between; align-items:flex-start; flex-wrap:wrap; gap:0.5rem; margin-bottom:0.55rem;">
            <div>
                <h4 style="margin:0;">${meta.emoji} ${e.tipoOperacion === "COMPRA" ? "📥 COMPRA" : "📤 VENTA"} · <code>${escapeHtml(e.codigoInterno)}</code></h4>
                <small class="text-accent">${escapeHtml(e.correoOperador)}: <strong><code>${escapeHtml(e.codigoCorreo)}</code></strong></small>
            </div>
            <span class="${estCls}">${escapeHtml(e.estado)}</span>
        </div>
        <div style="font-size:0.82rem; margin-bottom:0.45rem;">
            <strong>${escapeHtml(e.contraparteNombre)}</strong> ${e.referenciaOperacion ? `· <code>${escapeHtml(e.referenciaOperacion)}</code>` : ""}<br>
            <span class="text-muted">${escapeHtml(e.origenCiudad)} → <strong>${escapeHtml(e.ubicacionActual)}</strong> → ${escapeHtml(e.destinoCiudad)}</span>
        </div>
        ${fichaTransporteHtml}
        ${telemetriaHtml}
        <div class="mc-kpi-strip">
            <div class="mc-kpi-mini"><span>Avance Ruta</span><strong class="text-success">${escapeHtml(e.progresoPct)}%</strong></div>
            <div class="mc-kpi-mini"><span>Restan</span><strong class="text-accent">${escapeHtml(e.distanciaRestanteKm)} km</strong></div>
            <div class="mc-kpi-mini"><span>Total Ruta</span><strong>${escapeHtml(e.distanciaTotalKm)} km</strong></div>
            <div class="mc-kpi-mini"><span>ETA Entrega</span><strong>${escapeHtml(e.fechaEstimadaEntrega || "-")}</strong></div>
        </div>
        <div class="trk-progress-track"><div class="trk-progress-fill" style="width:${Number(e.progresoPct || 0)}%; background:linear-gradient(90deg, ${meta.color}, #10b981);"></div></div>
        <div class="btn-row" style="margin-bottom:0.65rem; flex-wrap:wrap;">
            ${linkAppChofer}
            <a href="${osmUrl}" target="_blank" rel="noopener noreferrer" class="btn-secondary" style="padding:0.3rem 0.6rem; font-size:0.76rem; text-decoration:none;">🌐 OpenStreetMap</a>
            <button type="button" class="btn-outline-sm" style="width:auto; padding:0.3rem 0.6rem;" data-trk-copy-url="${escapeHtml(e.urlPublicaSeguimiento || "")}">🔗 Link Público Cliente</button>
            <button type="button" class="btn-outline-sm" style="width:auto; padding:0.3rem 0.6rem;" onclick="sincronizarEnvioExterno(${e.id})">🔄 Sync API Externa</button>
            ${linkCorreoSeguro}
        </div>
        <div id="trkSyncExternoMsg" style="margin-bottom:0.5rem;"></div>
        ${podHtml}
        <strong style="font-size:0.8rem; color:var(--accent);">🕒 Recorrido &amp; Escaneos (${(e.eventos || []).length})</strong>
        <div class="trk-timeline">${timelineHtml}</div>
        <form onsubmit="registrarHitoUbicacionEnvio(event, ${e.id})" style="background:rgba(15,23,42,0.55); border:1px solid var(--border-color); border-radius:8px; padding:0.65rem;">
            <strong style="font-size:0.78rem; display:block; margin-bottom:0.45rem;">📍 Actualizar Ubicación / Registrar Escaneo (Terrestre / Aeropuerto / Puerto)</strong>
            <div class="form-grid" style="margin-bottom:0.45rem;">
                <div class="form-group">
                    <label>Hub / Aeropuerto / Puerto</label>
                    <select id="trkHitoHub">${hubOpts}</select>
                </div>
                <div class="form-group">
                    <label>Nuevo Estado</label>
                    <select id="trkHitoEstado">
                        <option value="EN_TRANSITO">EN_TRANSITO</option>
                        <option value="EN_DISTRIBUCION_ULTIMA_MILLA">EN_DISTRIBUCION_ULTIMA_MILLA</option>
                        <option value="DEMORADO">DEMORADO</option>
                        <option value="ENTREGADO">ENTREGADO (Firma Ed25519)</option>
                    </select>
                </div>
                <div class="form-group">
                    <label>Latitud GPS (Opcional)</label>
                    <input type="number" step="0.0001" id="trkHitoLat" placeholder="-27.3671">
                </div>
                <div class="form-group">
                    <label>Longitud GPS (Opcional)</label>
                    <input type="number" step="0.0001" id="trkHitoLng" placeholder="-55.8961">
                </div>
            </div>
            <div class="form-grid" style="margin-bottom:0.5rem;">
                <div class="form-group">
                    <label>Observación del Escaneo</label>
                    <input type="text" id="trkHitoDesc" placeholder="Ej: Despacho aduana / cruce peaje / arribo puerto">
                </div>
                <div class="form-group">
                    <label>Receptor y DNI (si se entrega)</label>
                    <input type="text" id="trkHitoReceptor" placeholder="Ej: Juan Pérez (DNI 34.123.456)">
                </div>
            </div>
            <div class="btn-row">
                <button type="submit" class="btn-primary" style="padding:0.35rem 0.7rem; font-size:0.78rem;">📍 Guardar Hito en Mapa</button>
                <button type="button" class="btn-outline-sm" style="width:auto; padding:0.35rem 0.65rem;" onclick="capturarGpsNavegadorHito()">📡 Usar mi GPS</button>
            </div>
        </form>
    `;
    const selHitoHub = document.getElementById("trkHitoHub");
    if (selHitoHub && e.destinoCiudad) {
        selHitoHub.value = e.destinoCiudad;
    }
}

function capturarGpsNavegadorHito() {
    if (!navigator.geolocation) {
        alert("Tu navegador no soporta geolocalización GPS.");
        return;
    }
    navigator.geolocation.getCurrentPosition(pos => {
        const iLat = document.getElementById("trkHitoLat");
        const iLng = document.getElementById("trkHitoLng");
        if (iLat) iLat.value = pos.coords.latitude.toFixed(5);
        if (iLng) iLng.value = pos.coords.longitude.toFixed(5);
    }, () => {
        alert("No se pudo obtener permiso GPS del navegador; podés elegir un hub o escribir las coordenadas.");
    });
}

async function crearNuevoSeguimiento(event) {
    event.preventDefault();
    const etaVal = document.getElementById("trkFechaEta")?.value;
    const pesoRaw = document.getElementById("trkPesoKg")?.value;
    const payload = {
        tipoOperacion: document.getElementById("trkTipoOp")?.value || "VENTA",
        modoTransporte: document.getElementById("trkModoTransporte")?.value || "CORREO",
        correoOperador: document.getElementById("trkCorreoOp")?.value.trim() || "CORREO_ARGENTINO",
        codigoCorreo: document.getElementById("trkCodigoCorreo")?.value.trim(),
        identificadorVehiculo: document.getElementById("trkVehiculo")?.value.trim() || null,
        choferOOperador: document.getElementById("trkChofer")?.value.trim() || null,
        descripcionCarga: document.getElementById("trkCargaDesc")?.value.trim() || null,
        pesoKg: pesoRaw ? Number(pesoRaw) : null,
        contraparteNombre: document.getElementById("trkContraparte")?.value.trim(),
        referenciaOperacion: document.getElementById("trkReferencia")?.value.trim() || null,
        origenCiudad: document.getElementById("trkOrigenHub")?.value || "Posadas, Misiones",
        destinoCiudad: document.getElementById("trkDestinoHub")?.value || "Buenos Aires (CABA)",
        urlSeguimientoCorreo: document.getElementById("trkUrlCorreo")?.value.trim() || null,
        fechaEstimadaEntrega: etaVal || null
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch("/api/seguimiento/envios", {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "Error registrando seguimiento.");
        return;
    }
    event.target.reset();
    poblarSelectsHubsSeguimiento();
    const recBox = document.getElementById("trkRecomendacionBox");
    if (recBox) recBox.innerHTML = "";
    seguimientoSeleccionado = d;
    const meta = obtenerMetaModoTrk(d.modoTransporte);
    alert(`${meta.emoji} Seguimiento ${meta.label} creado con éxito!\nID Interno MiERP: ${d.codigoInterno}\nCódigo Tracking/Guía: ${d.codigoCorreo}`);
    await cargarVistaSeguimiento(false);
    centrarMapaEnvioActual();
}

async function registrarHitoUbicacionEnvio(event, envioId) {
    event.preventDefault();
    const latRaw = document.getElementById("trkHitoLat")?.value;
    const lngRaw = document.getElementById("trkHitoLng")?.value;
    const payload = {
        ubicacion: document.getElementById("trkHitoHub")?.value || null,
        latitud: latRaw ? Number(latRaw) : null,
        longitud: lngRaw ? Number(lngRaw) : null,
        estado: document.getElementById("trkHitoEstado")?.value || "EN_TRANSITO",
        descripcion: document.getElementById("trkHitoDesc")?.value.trim() || null,
        receptorNombreDni: document.getElementById("trkHitoReceptor")?.value.trim() || null
    };
    const bodyStr = JSON.stringify(payload);
    const resp = await fetch(`/api/seguimiento/envios/${envioId}/hitos`, {
        method: "POST",
        headers: await headersSeguroConIntegridad(bodyStr),
        body: bodyStr
    });
    const d = await resp.json().catch(() => ({}));
    if (!resp.ok) {
        alert(d.message || "Error registrando hito GPS.");
        return;
    }
    seguimientoSeleccionado = d;
    await cargarVistaSeguimiento(false);
    centrarMapaEnvioActual();
}

function copiarEnlacePublicoSeguimiento(relUrl, btnEl) {
    if (!relUrl) return;
    const fullUrl = relUrl.startsWith("http") ? relUrl : (window.location.origin + relUrl);
    if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(fullUrl).then(() => {
            const prev = btnEl.textContent;
            btnEl.textContent = "✅ Link Copiado";
            setTimeout(() => { btnEl.textContent = prev; }, 1700);
        }).catch(() => {});
    }
}

function detenerAutoRefreshMapa() {
    if (trkAutoRefreshTimer) {
        clearInterval(trkAutoRefreshTimer);
        trkAutoRefreshTimer = null;
    }
    const btn = document.getElementById("btnMapaLive");
    if (btn) {
        btn.classList.remove("active");
        btn.textContent = "⚪ En Vivo 15s";
    }
}

function toggleAutoRefreshMapa() {
    const btn = document.getElementById("btnMapaLive");
    if (trkAutoRefreshTimer) {
        detenerAutoRefreshMapa();
        return;
    }
    if (btn) {
        btn.classList.add("active");
        btn.textContent = "🟢 En Vivo (15s)";
    }
    trkAutoRefreshTimer = setInterval(() => {
        const sec = document.getElementById("vista-seguimiento");
        if (sec && sec.classList.contains("active") && modoBackendConectado && empresaActual) {
            cargarVistaSeguimiento(false);
        }
    }, 15000);
}

async function mostrarConfigTelemetriaGeoTrack() {
    const box = document.getElementById("trkConfigTelemetriaBox");
    if (!box) return;
    if (box.innerHTML.trim() !== "") {
        box.innerHTML = "";
        return;
    }
    try {
        const resp = await fetch("/api/seguimiento/integracion-config", { headers: headersTenant() });
        const c = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            box.innerHTML = `<span class="pill-danger">${escapeHtml(c.message || "Error leyendo configuración")}</span>`;
            return;
        }
        const origin = window.location.origin;
        const traccarFull = origin + (c.urlTraccarOsmAndPlantilla || "");
        const webhookFull = origin + (c.urlWebhookOperador || "");
        box.innerHTML = `<div class="cons-plan-item" style="font-size:0.78rem; line-height:1.45;">
            <strong>📡 Integración Automática en Tiempo Real (Empresa #${escapeHtml(c.empresaId)})</strong><br>
            <div style="margin-top:0.35rem;"><strong>1) App Móvil Chofer (sin instalar nada):</strong> abrí <code>📱 Abrir App Chofer GPS</code> en cualquier envío y el celular transmite GPS cada 30s.</div>
            <div style="margin-top:0.35rem;"><strong>2) Rastreador Satelital / App Traccar Client / OsmAnd:</strong><br>
                <code style="word-break:break-all;">${escapeHtml(traccarFull)}</code>
            </div>
            <div style="margin-top:0.35rem;"><strong>3) Webhook Entrante (Correo Argentino / Andreani / 17TRACK / AfterShip / AIS):</strong><br>
                <code>POST ${escapeHtml(webhookFull)}</code><br>
                Header: <code>${escapeHtml(c.headerAutenticacion || "")}</code>
            </div>
            <div style="margin-top:0.35rem;" class="text-muted">${escapeHtml(c.notaApiExterna || "")}</div>
        </div>`;
    } catch (_) {}
}

async function sincronizarEnvioExterno(envioId) {
    const msg = document.getElementById("trkSyncExternoMsg");
    if (msg) msg.innerHTML = `<span class="text-accent">🔄 Consultando operador externo...</span>`;
    try {
        const resp = await fetch(`/api/seguimiento/envios/${envioId}/sincronizar-externo`, {
            method: "POST",
            headers: await headersSeguroConIntegridad("{}"),
            body: "{}"
        });
        const d = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            if (msg) msg.innerHTML = `<span class="pill-danger">${escapeHtml(d.message || "Error sincronizando")}</span>`;
            return;
        }
        if (d.sincronizado) {
            if (msg) msg.innerHTML = `<span class="pill-success">✅ Sincronizado con API externa: ${escapeHtml(d.ubicacionActual)} (${escapeHtml(d.estado)})</span>`;
            await cargarVistaSeguimiento(false);
        } else {
            if (msg) msg.innerHTML = `<div class="cons-plan-item" style="font-size:0.77rem;">ℹ️ ${escapeHtml(d.mensaje)}</div>`;
        }
    } catch (_) {
        if (msg) msg.innerHTML = `<span class="pill-danger">Error de red al sincronizar.</span>`;
    }
}
