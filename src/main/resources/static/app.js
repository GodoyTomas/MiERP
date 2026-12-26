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
    { titulo: "🧠 Evolución 360°, Predicción OLS, Pareto ABC & Gemelo Digital", tag: "M49", fn: () => mostrarVista("analitica") },
    { titulo: "🖥️ Abrir POS Táctil Offline-First", tag: "M10", fn: () => mostrarVista("pos") },
    { titulo: "🤖 Copiloto IA Agéntica, OCR & Cash-Flow", tag: "M52", fn: () => mostrarVista("ia") },
    { titulo: "🧾 Emitir Factura Electrónica ARCA", tag: "M09", fn: () => mostrarVista("ventas") },
    { titulo: "📦 Gestión de Inventario y SKU", tag: "M18", fn: () => mostrarVista("inventario") },
    { titulo: "🚚 Compras y Órdenes a Proveedores", tag: "M13", fn: () => mostrarVista("compras") },
    { titulo: "⚖️ Contabilidad, Bimoneda USD y Conciliación", tag: "M26", fn: () => mostrarVista("finanzas") },
    { titulo: "👥 RRHH, Liquidación con SAC y F.931", tag: "M35", fn: () => mostrarVista("rrhh") },
    { titulo: "🏭 Producción MRP & Fórmulas BOM", tag: "M40", fn: () => mostrarVista("produccion") },
    { titulo: "⚡ Workflows No-Code, Webhooks & Portales", tag: "M53", fn: () => mostrarVista("automatizacion") },
    { titulo: "🛡️ Seguridad JWT, 2FA TOTP & Ledger SHA-256", tag: "M58", fn: () => mostrarVista("seguridad") },
    { titulo: "🧩 Ver Matriz de los 66 Módulos", tag: "CORE", fn: () => mostrarVista("catalogo") },
    { titulo: "🚀 Alta de Nueva Empresa (Onboarding)", tag: "M02", fn: () => mostrarVista("onboarding") },
    { titulo: "📥 Descargar Libro IVA Ventas Digital (CSV)", tag: "M31", fn: () => descargarCsvEndpoint("/api/ventas/libro-iva-digital", "libro-iva-ventas-arca.csv") },
    { titulo: "📥 Descargar Libro de Sueldos F.931 (CSV)", tag: "M35", fn: () => descargarCsvEndpoint("/api/rrhh/libro-sueldos-f931", "libro-sueldos-f931.csv") },
    { titulo: "✅ Verificar Integridad Cadena Auditoría SHA-256", tag: "M58", fn: () => { mostrarVista("seguridad"); verificarCadenaAuditoria(); } }
];

let empresasDisponibles = [];
let empresaActual = null;
let modoBackendConectado = false;
let jwtToken = localStorage.getItem("mierp_jwt") || "";
let jwtEmail = localStorage.getItem("mierp_email") || "";
let jwtEmpresaId = Number(localStorage.getItem("mierp_jwt_empresa_id") || 0);
let cotizacionUsdVenta = 1160;

const TITULOS_VISTAS = {
    dashboard: ["Panel Central & Business Intelligence", "Indicadores ejecutivos en tiempo real, radar IA y proyecciones"],
    analitica: ["Inteligencia Ejecutiva & Evolución 360°", "Health Score, predicción por regresión lineal, Pareto ABC, OKRs y Gemelo Digital"],
    onboarding: ["Onboarding Inteligente de Empresa", "Autoconfiguración dinámica de los 66 módulos según perfil fiscal y operativo"],
    catalogo: ["Matriz de los 66 Submódulos", "Control de acceso en tiempo real mediante @RequiereModulo (Spring AOP)"],
    ia: ["IA Agéntica, OCR Fiscal & Cash-Flow", "Copiloto conectado a herramientas del ERP, escáner de facturas y simulador cambiario"],
    pos: ["Punto de Venta Táctil Offline-First", "Caja rápida bimoneda ARS/USD con sincronización automática de cola local"],
    ventas: ["Ventas & Facturación Electrónica ARCA", "Emisión de comprobantes con CAE, QR oficial RG 4892 y Libro IVA Digital"],
    inventario: ["Stock, Depósitos & Kardex", "Catálogo de productos, alertas inteligentes de stock crítico y trazabilidad"],
    compras: ["Compras, Proveedores & Recepción", "Órdenes de compra, calificación de proveedores e impacto automático en stock y deuda"],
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
let analiticaPanel360 = null;
let cuboPowerBi = null;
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
    if (empresaActual && empresaActual.id != null) {
        h["X-Empresa-Id"] = String(empresaActual.id);
    }
    if (jwtToken) {
        h["Authorization"] = "Bearer " + jwtToken;
    }
    if (conJson) {
        h["Content-Type"] = "application/json";
    }
    return h;
}

function tieneModulo(codigo) {
    return Boolean(empresaActual && Array.isArray(empresaActual.modulosActivos) && empresaActual.modulosActivos.includes(codigo));
}

window.addEventListener("DOMContentLoaded", () => {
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

function actualizarBadgeJwt() {
    const el = document.getElementById("jwtUserBadge");
    if (el) {
        el.textContent = jwtToken ? `JWT Activo: ${jwtEmail}` : "Sesión: Header X-Empresa-Id";
    }
}

async function inicializarAplicacion() {
    actualizarBadgeJwt();
    try {
        const resp = await fetch("/api/empresas");
        if (!resp.ok) throw new Error("API sin conexión a BD");
        empresasDisponibles = await resp.json();
        modoBackendConectado = true;
    } catch (e) {
        modoBackendConectado = false;
        const statusEl = document.getElementById("apiStatusIndicator");
        statusEl.textContent = "● Modo Demo Interactivo (Sin BD Remota)";
        statusEl.className = "status-pill demo";
    }

    if (empresasDisponibles.length === 0) {
        empresasDisponibles = [
            crearEmpresaSimulada(1, "Comercial Posadas S.R.L.", "30-71548921-4", "RESPONSABLE_INSCRIPTO", "PYME", true, true, false, true, false, false),
            crearEmpresaSimulada(2, "Industrias Metalúrgicas del NEA S.A.", "30-68991234-9", "RESPONSABLE_INSCRIPTO", "GRAN_EMPRESA", true, true, true, true, true, true)
        ];
        cargarRespaldosDemo();
    }

    empresaActual = empresasDisponibles[0];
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
    select.innerHTML = "";
    empresasDisponibles.forEach(emp => {
        const opt = document.createElement("option");
        opt.value = emp.id;
        opt.textContent = `${emp.razonSocial} (${emp.tamano})`;
        if (empresaActual && emp.id === empresaActual.id) opt.selected = true;
        select.appendChild(opt);
    });
}

async function cambiarEmpresaActiva() {
    const idSeleccionado = Number(document.getElementById("tenantSelect").value);
    empresaActual = empresasDisponibles.find(e => e.id === idSeleccionado);
    posCarrito = [];
    vistasCargadas.clear();
    // Evitar conflicto de JWT de otra empresa al cambiar de Tenant en el selector
    if (jwtToken && jwtEmpresaId && empresaActual && jwtEmpresaId !== empresaActual.id) {
        cerrarSesionJwt(true);
    }
    await actualizarInterfazSegunTenant();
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
    document.getElementById("badgeModulosCount").textContent = `${modulosSet.size}/66`;

    document.querySelectorAll(".nav-item[data-mod]").forEach(link => {
        const modReq = link.getAttribute("data-mod");
        if (modulosSet.has(modReq)) {
            link.classList.remove("locked");
            link.title = "Módulo Habilitado";
        } else {
            link.classList.add("locked");
            link.title = `Bloqueado por @RequiereModulo(${modReq}) para esta empresa`;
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
        if (tieneModulo("M35_LIQUIDACION_SUELDOS")) {
            try { const r = await fetch("/api/rrhh/liquidaciones", { headers }); if (r.ok) recibosLista = (await r.json()).map(mapearLiquidacionBackend); } catch (_) {}
        }
    } else if (vista === "produccion") {
        if (tieneModulo("M40_GESTION_PRODUCCION")) {
            try {
                const r = await fetch("/api/produccion/ordenes", { headers });
                if (r.ok) produccionLista = (await r.json()).map(op => ({
                    id: op.id,
                    numeroOrden: op.numeroOrden || `OP-${op.id}`, formula: op.formula ? op.formula.nombreFormula : "Fórmula BOM",
                    planificado: Number(op.cantidadPlanificada || 0), aprobado: Number(op.cantidadAprobadaCalidad || 0),
                    rechazado: Number(op.cantidadRechazadaCalidad || 0), costo: Number(op.costoTotalFabricacion || 0), estado: op.estado || "EN_PROCESO"
                }));
            } catch (_) {}
        }
    } else if (vista === "automatizacion") {
        if (tieneModulo("M53_AUTOMATIZACION_PROCESOS")) {
            try { const r = await fetch("/api/automatizacion/workflows", { headers }); if (r.ok) workflowsLista = await r.json(); } catch (_) {}
        }
    } else if (vista === "analitica") {
        if (tieneModulo("M49_INDICADORES_KPI")) {
            await recargarCuboPowerBi();
        }
    } else if (vista === "seguridad") {
        if (tieneModulo("M58_AUDITORIA_SISTEMA")) {
            try { const r = await fetch("/api/auditoria/registros", { headers }); if (r.ok) auditoriaLista = await r.json(); } catch (_) {}
            await cargarEstadoEscudoSeguridad();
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
        ? visibles.map((p, idx) => `
            <div class="pos-product-tile" onclick="agregarAlCarritoPos('${escapeHtml(p.sku)}')">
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
        posCarrito.push({ sku: prod.sku, nombre: prod.nombre, precioNeto: Number(prod.precioVentaBase || 0), iva: Number(prod.alicuotaIva || 21), cantidad: 1 });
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

    const payload = { tipo, subtotalNeto: neto, cliente: { razonSocialNombre: cliente }, concepto };

    if (modoBackendConectado && navigator.onLine) {
        try {
            const resp = await fetch("/api/ventas/facturar", {
                method: "POST",
                headers: headersTenant(true),
                body: JSON.stringify({ tipo, subtotalNeto: neto, cliente: { razonSocialNombre: cliente } })
            });
            if (resp.ok) {
                const guardado = mapearComprobanteBackend(await resp.json());
                guardado.concepto = concepto;
                ventasLista.unshift(guardado);
                posCarrito = [];
                renderizarCarritoPos();
                await Promise.all([cargarDatosDashboard(), cargarDatosOperativosDesdeBackend()]);
                renderizarTablasOperativas();
                alert(`✅ Comprobante ${guardado.tipo} ${guardado.numero} autorizado (CAE: ${guardado.cae})`);
                return;
            }
        } catch (_) {}
    }

    // Cola Offline-First en localStorage
    const cola = JSON.parse(localStorage.getItem("mierp_pos_offline_queue") || "[]");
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
    const cola = JSON.parse(localStorage.getItem("mierp_pos_offline_queue") || "[]");
    badge.className = cola.length > 0 ? "pill-warning" : "pill-success";
    badge.textContent = `${navigator.onLine ? "● Online" : "● Offline"} (${cola.length} en cola offline)`;
}

async function sincronizarColaPosOffline() {
    const cola = JSON.parse(localStorage.getItem("mierp_pos_offline_queue") || "[]");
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
        tienePuntoDeVenta: document.getElementById("chkPos").checked,
        manejaStock: document.getElementById("chkStock").checked,
        realizaManufactura: document.getElementById("chkManufactura").checked,
        tieneEmpleados: document.getElementById("chkEmpleados").checked,
        tieneFlotaPropia: document.getElementById("chkFlota").checked,
        requiereContabilidadFormal: document.getElementById("chkContabilidad").checked
    };

    if (modoBackendConectado) {
        try {
            const resp = await fetch("/api/empresas/onboarding", {
                method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload)
            });
            if (resp.ok) {
                const creada = await resp.json();
                empresasDisponibles.push(creada);
                empresaActual = creada;
                event.target.reset();
                renderizarSelectorEmpresas();
                await actualizarInterfazSegunTenant();
                mostrarVista("catalogo");
                return;
            }
            const err = await resp.json().catch(() => ({}));
            alert(`No se pudo registrar la empresa: ${err.message || resp.statusText}`);
            return;
        } catch (e) {}
    }

    const simulada = crearEmpresaSimulada(
        empresasDisponibles.length + 1, payload.razonSocial, payload.cuit, payload.condicionIva, payload.tamano,
        payload.tienePuntoDeVenta, payload.manejaStock, payload.realizaManufactura, payload.tieneEmpleados,
        payload.tieneFlotaPropia, payload.requiereContabilidadFormal
    );
    empresasDisponibles.push(simulada);
    empresaActual = simulada;
    event.target.reset();
    renderizarSelectorEmpresas();
    await actualizarInterfazSegunTenant();
    mostrarVista("catalogo");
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
            const resp = await fetch("/api/inventario/productos", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify(nuevo)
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
            const resp = await fetch("/api/ventas/facturar", {
                method: "POST", headers: headersTenant(true),
                body: JSON.stringify({ tipo, subtotalNeto: neto, cliente: { razonSocialNombre: cliente } })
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
    const nombreCompleto = document.getElementById("rrhhNombre").value.trim() || "Gómez Laura";
    const cargo = document.getElementById("rrhhCargo").value.trim() || "Administración General";
    const basico = Number(document.getElementById("rrhhBasico").value) || 950000;
    const incluirSac = Boolean(document.getElementById("rrhhIncluirSac")?.checked);
    const periodo = new Date().toISOString().slice(0, 7);

    if (modoBackendConectado) {
        try {
            const partes = nombreCompleto.split(/\s+/);
            const respEmp = await fetch("/api/rrhh/empleados", {
                method: "POST", headers: headersTenant(true),
                body: JSON.stringify({ apellido: partes[0] || "Empleado", nombre: partes.slice(1).join(" ") || "Nuevo", puestoCargo: cargo, sueldoBasicoBruto: basico })
            });
            if (!respEmp.ok) {
                const err = await respEmp.json().catch(() => ({}));
                alert(`Error al registrar empleado: ${err.message || respEmp.statusText}`);
                return;
            }
            const empleado = await respEmp.json();
            const respLiq = await fetch(`/api/rrhh/liquidar/${empleado.id}?periodo=${encodeURIComponent(periodo)}&incluirSac=${incluirSac}`, {
                method: "POST", headers: headersTenant()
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
            const resp = await fetch("/api/finanzas/cotizaciones", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify(payload)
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
            const resp = await fetch("/api/finanzas/tesoreria/conciliar", {
                method: "POST", headers: headersTenant(true), body: JSON.stringify(lineas)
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
            const resp = await fetch("/api/auth/login", {
                method: "POST",
                headers: headersTenant(true),
                body: JSON.stringify({ email, password, codigoTotp: codigoTotp || null })
            });
            const data = await resp.json().catch(() => ({}));
            if (!resp.ok) {
                document.getElementById("authMfaBox").innerHTML = `<span class="pill-danger">${escapeHtml(data.message || "Error de autenticación")}</span>`;
                return;
            }
            jwtToken = data.token;
            jwtEmail = data.email;
            jwtEmpresaId = Number(data.empresaId || empresaActual.id);
            localStorage.setItem("mierp_jwt", jwtToken);
            localStorage.setItem("mierp_email", jwtEmail);
            localStorage.setItem("mierp_jwt_empresa_id", String(jwtEmpresaId));
            actualizarBadgeJwt();
            document.getElementById("authMfaBox").innerHTML = `<span class="pill-success">JWT HMAC-SHA256 activo para ${escapeHtml(data.email)}</span><div class="hash-code" style="margin-top:0.4rem;">Bearer ${escapeHtml(jwtToken.slice(0, 58))}...</div>`;
            await cargarDatosOperativosDesdeBackend();
            renderizarTablasOperativas();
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
    localStorage.removeItem("mierp_jwt");
    localStorage.removeItem("mierp_email");
    localStorage.removeItem("mierp_jwt_empresa_id");
    actualizarBadgeJwt();
    if (!silencioso) {
        document.getElementById("authMfaBox").innerHTML = `<span class="pill-warning">Sesión JWT cerrada.</span>`;
    }
}

async function configurarMfa2FA() {
    const email = document.getElementById("authEmail").value.trim();
    if (modoBackendConectado) {
        try {
            const resp = await fetch(`/api/auth/mfa/setup?email=${encodeURIComponent(email)}`, {
                method: "POST", headers: headersTenant()
            });
            const data = await resp.json().catch(() => ({}));
            if (!resp.ok) {
                document.getElementById("authMfaBox").innerHTML = `<span class="pill-warning">${escapeHtml(data.message || "Error configurando 2FA")}</span>`;
                return;
            }
            document.getElementById("authMfaBox").innerHTML = `
                <div class="card" style="background:var(--bg-panel); padding:0.9rem; margin-bottom:0;">
                    <strong>Secreto TOTP Base32:</strong> <code>${escapeHtml(data.secretBase32)}</code><br>
                    <strong>Código actual de prueba:</strong> <strong class="text-accent">${escapeHtml(data.codigoPruebaActual)}</strong><br>
                    <small class="text-muted">URI: ${escapeHtml(data.otpAuthUri)}</small><br>
                    <button class="btn-primary" style="margin-top:0.6rem;" onclick="activarMfaConfirmado('${escapeHtml(email)}', '${escapeHtml(data.codigoPruebaActual)}')">✅ Confirmar y Activar 2FA</button>
                </div>
            `;
            return;
        } catch (_) {}
    }
    document.getElementById("authMfaBox").innerHTML = `<span class="pill-success">2FA TOTP (RFC 6238) listo para Google Authenticator (Modo Demo).</span>`;
}

async function activarMfaConfirmado(email, codigo) {
    const resp = await fetch(`/api/auth/mfa/activar?email=${encodeURIComponent(email)}&codigoTotp=${encodeURIComponent(codigo)}`, {
        method: "POST", headers: headersTenant()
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
            <div class="kpi-card"><span class="kpi-label">Ataques WAF Bloqueados</span><h3 class="text-accent">${d.ataquesWafBloqueados}</h3><small class="kpi-sub">SQLi / XSS / Malware / SSRF</small></div>
            <div class="kpi-card"><span class="kpi-label">Fraudes / Replays Bloqueados</span><h3 class="text-warning">${d.alertasFraudeBloqueadas}</h3><small class="kpi-sub">Doble cobro / Montos anómalos</small></div>
            <div class="kpi-card"><span class="kpi-label">Fuerza Bruta / Rate Limit</span><h3>${d.bloqueosFuerzaBruta + d.bloqueosRateLimit}</h3><small class="kpi-sub">Bloqueos activos: ${d.cuentasBloqueadasActualmente}</small></div>
        `;
        const evs = d.eventosRecientes || [];
        tbody.innerHTML = evs.length
            ? evs.slice(0, 8).map(e => `<tr><td>${escapeHtml(String(e.fechaHora || "").replace("T", " ").slice(0, 19))}</td><td><span class="${e.severidad === "CRITICA" ? "pill-danger" : "pill-warning"}">${escapeHtml(e.severidad)}</span></td><td><code>${escapeHtml(e.tipo)}</code></td><td>${escapeHtml(e.origen)}</td><td>${escapeHtml(e.detalle)}</td></tr>`).join("")
            : `<tr><td colspan="5" class="text-success">Sin ataques ni intentos de fraude detectados. Todos los escudos operativos.</td></tr>`;
    } catch (_) {}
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
// POWER BI STUDIO MULTIDIMENSIONAL (Slicers, Ejercicios, Clientes, Productos, Materia Prima)
// =========================================================================
function mostrarTooltipPbi(evt, htmlContent) {
    const tip = document.getElementById("pbiTooltip");
    if (!tip) return;
    tip.innerHTML = htmlContent;
    tip.style.display = "block";
    tip.style.left = Math.min(window.innerWidth - 275, evt.clientX + 14) + "px";
    tip.style.top = Math.min(window.innerHeight - 120, evt.clientY + 14) + "px";
}

function ocultarTooltipPbi() {
    const tip = document.getElementById("pbiTooltip");
    if (tip) tip.style.display = "none";
}

function cambiarPaginaPowerBi(pagina) {
    document.querySelectorAll(".pbi-page").forEach(p => p.classList.remove("active"));
    const target = document.getElementById(`pbi-page-${pagina}`);
    if (target) target.classList.add("active");
    document.querySelectorAll(".pbi-tab-btn").forEach(b => b.classList.remove("active"));
    const btn = document.querySelector(`.pbi-tab-btn[data-pbi-page="${pagina}"]`);
    if (btn) btn.classList.add("active");
}

function limpiarSlicersPowerBi() {
    document.getElementById("pbiSlicerEjercicio").value = "TODOS";
    document.getElementById("pbiSlicerTipoProd").value = "TODOS";
    document.getElementById("pbiSlicerIva").value = "TODOS";
    recargarCuboPowerBi();
}

async function recargarCuboPowerBi() {
    if (!modoBackendConectado || !empresaActual) return;
    const ej = document.getElementById("pbiSlicerEjercicio")?.value || "2026";
    const tp = document.getElementById("pbiSlicerTipoProd")?.value || "TODOS";
    const iva = document.getElementById("pbiSlicerIva")?.value || "TODOS";

    try {
        const url = `/api/analitica/powerbi-studio?ejercicio=${encodeURIComponent(ej)}&tipoProducto=${encodeURIComponent(tp)}&condicionIva=${encodeURIComponent(iva)}`;
        const r = await fetch(url, { headers: headersTenant() });
        if (!r.ok) return;
        cuboPowerBi = await r.json();
        analiticaPanel360 = cuboPowerBi.panel360;
        renderizarCuboPowerBi();
        renderizarPanelAnalitica360();
    } catch (_) {}
}

function renderizarCuboPowerBi() {
    if (!cuboPowerBi) return;
    const fmt = n => "$" + Number(n || 0).toLocaleString("es-AR", { maximumFractionDigits: 0 });
    const k = cuboPowerBi.kpisEjecutivos || {};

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
    const ej = cuboPowerBi.porEjercicios || {};
    renderizarPbiComboMensual(ej.mensual || []);
    renderizarPbiYoY(ej.anual || []);

    document.getElementById("tablaPbiAnual").innerHTML = (ej.anual || []).map(a =>
        `<tr><td><strong>${escapeHtml(a.ejercicio)}</strong></td><td>${a.meses}</td><td>${fmt(a.ventas)}</td><td class="text-success"><strong>${fmt(a.utilidad)}</strong></td><td class="text-accent">${a.margenPct}%</td><td><span class="${Number(a.variacionYoYPct) >= 0 ? "pill-success" : "pill-warning"}">${Number(a.variacionYoYPct) >= 0 ? "+" : ""}${a.variacionYoYPct}%</span></td></tr>`
    ).join("") || `<tr><td colspan="6" class="text-muted">Sin datos anuales.</td></tr>`;

    document.getElementById("tablaPbiTrimestral").innerHTML = (ej.trimestral || []).map(t =>
        `<tr><td><code>${escapeHtml(t.trimestre)}</code></td><td><strong>${fmt(t.ventas)}</strong></td><td class="text-warning">${fmt(t.costos)}</td><td class="text-success"><strong>${fmt(t.utilidad)}</strong></td><td class="text-accent">${t.margenPct}%</td></tr>`
    ).join("") || `<tr><td colspan="5" class="text-muted">Sin trimestres para el filtro.</td></tr>`;

    // Página 2: Clientes
    const cli = cuboPowerBi.porClientes || {};
    renderizarHorizontalBarsSvg("pbiClientesBarSvg", (cli.ranking || []).map(c => ({
        label: c.nombre, val: Number(c.totalFacturado || 0), color: c.tier === "RIESGO_ALTO" ? "#ef4444" : (c.tier === "VIP" ? "#f59e0b" : "#3b82f6"),
        tip: `<strong>${escapeHtml(c.nombre)}</strong><br>Facturado: ${fmt(c.totalFacturado)} (${c.participacionPct}%)<br>Cta.Cte.: ${fmt(c.saldoCtaCte)} (${c.utilizacionCreditoPct}% uso)`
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
    const pr = cuboPowerBi.porProductos || {};
    renderizarDonutSvg("pbiInvDonutSvg", pr.composicionInventario || [], ["#38bdf8", "#a855f7", "#10b981", "#f59e0b"]);
    renderizarHorizontalBarsSvg("pbiProductosMargenSvg", (pr.detalle || []).map(p => ({
        label: p.nombre, val: Number(p.margenBrutoPct || 0), color: Number(p.margenBrutoPct) >= 35 ? "#10b981" : (Number(p.margenBrutoPct) >= 20 ? "#38bdf8" : "#f59e0b"),
        tip: `<strong>${escapeHtml(p.nombre)}</strong><br>Margen Bruto: ${p.margenBrutoPct}%<br>Ganancia Unit.: ${fmt(p.gananciaUnitaria)}<br>Stock: ${p.stockDisponible} ${p.unidadMedida}`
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
    const mp = cuboPowerBi.porMateriaPrima || {};
    document.getElementById("mpKpiCapital").textContent = fmt(mp.totalCapital);
    document.getElementById("mpKpiCriticos").textContent = String(mp.criticas ?? 0);
    document.getElementById("mpKpiImpactoUsd").textContent = "+" + fmt(mp.impactoUsd15Total);
    document.getElementById("mpKpiBoms").textContent = String(k.formulasBomActivas ?? 0);

    renderizarHorizontalBarsSvg("pbiMpBarSvg", (mp.detalle || []).map(m => ({
        label: m.nombre, val: Number(m.capitalInmovilizado || 0),
        color: m.estadoAbastecimiento === "CRITICO" ? "#ef4444" : (m.estadoAbastecimiento === "ATENCION" ? "#f59e0b" : "#a855f7"),
        tip: `<strong>${escapeHtml(m.nombre)}</strong><br>Capital Inmovilizado: ${fmt(m.capitalInmovilizado)}<br>Cobertura: ${m.coberturaDias} días (${m.estadoAbastecimiento})<br>Impacto USD +15%: +${fmt(m.impactoDolarMas15)}`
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

        const tip = `<strong>${escapeHtml(m.periodo)}</strong><br>Ventas: ${fmt(m.ventas)}<br>Costos: ${fmt(m.costos)}<br>Utilidad: ${fmt(m.utilidad)} (${m.margenPct}%)`;
        const tipAttr = escapeHtml(tip);
        bars += `
            <rect class="pbi-hover-el" x="${(cx - barW - 1).toFixed(1)}" y="${yV.toFixed(1)}" width="${barW.toFixed(1)}" height="${Math.max(2, vH).toFixed(1)}" rx="3" fill="#3b82f6"
                  onmousemove="mostrarTooltipPbi(event, '${tipAttr}')" onmouseleave="ocultarTooltipPbi()"/>
            <rect class="pbi-hover-el" x="${(cx + 1).toFixed(1)}" y="${yC.toFixed(1)}" width="${barW.toFixed(1)}" height="${Math.max(2, cH).toFixed(1)}" rx="3" fill="#f59e0b"
                  onmousemove="mostrarTooltipPbi(event, '${tipAttr}')" onmouseleave="ocultarTooltipPbi()"/>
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
        const tip = escapeHtml(`<strong>Ejercicio ${a.ejercicio}</strong><br>Ventas: ${fmt(a.ventas)}<br>Utilidad: ${fmt(a.utilidad)} (${a.margenPct}%)`);
        return `
            <rect class="pbi-hover-el" x="${cx - 32}" y="${h - padB - hV}" width="28" height="${Math.max(4, hV)}" rx="4" fill="#38bdf8" onmousemove="mostrarTooltipPbi(event, '${tip}')" onmouseleave="ocultarTooltipPbi()"/>
            <rect class="pbi-hover-el" x="${cx + 4}" y="${h - padB - hU}" width="28" height="${Math.max(4, hU)}" rx="4" fill="#10b981" onmousemove="mostrarTooltipPbi(event, '${tip}')" onmouseleave="ocultarTooltipPbi()"/>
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
            <rect class="pbi-hover-el" x="${labelW}" y="${y + 4}" width="${bw.toFixed(1)}" height="18" rx="5" fill="${it.color}"
                  onmousemove="mostrarTooltipPbi(event, '${tipAttr}')" onmouseleave="ocultarTooltipPbi()"/>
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
        const tip = escapeHtml(`<strong>${s.label}</strong><br>${fmt(s.valor)} (${(pct * 100).toFixed(1)}%)`);
        const seg = `<circle class="pbi-hover-el" cx="105" cy="95" r="${r}" fill="none" stroke="${col}" stroke-width="26"
            stroke-dasharray="${dash.toFixed(1)} ${(circ - dash).toFixed(1)}" stroke-dashoffset="${(-offset).toFixed(1)}"
            transform="rotate(-90 105 95)" onmousemove="mostrarTooltipPbi(event, '${tip}')" onmouseleave="ocultarTooltipPbi()"/>`;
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
