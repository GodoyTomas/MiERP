# Guía Funcional de Módulos y Verticales 2027 — MiERP Enterprise

Esta guía describe cómo operar cada área de `MiERP` desde la interfaz web (`http://localhost:8080`) y cómo se adapta el sistema según el tipo de empresa.

---

## 1. Inicio de Sesión, Cambio de Empresa y Onboarding

1. **Modal de Login Zero-Trust:** al ingresar sin sesión activa (o al cerrar sesión), MiERP exige autenticación JWT real. Podés ingresar manualmente o utilizar los 4 accesos rápidos demo (`MetalNEA ADMIN`, `Posadas Tech PyME`, `Vendedor POS RBAC`, `CFO 2da Firma`).
2. **Cambio instantáneo entre empresas (`#tenantSelect`):** el selector de la barra lateral izquierda permite alternar entre **Comercial Posadas S.R.L.** y **Industrias Metalúrgicas del NEA S.A.** realizando un login JWT real contra el backend y limpiando por completo el estado en memoria de la empresa previa.
3. **Alta de Nueva Empresa (`+ Nueva Empresa`):** elegís Razón Social, CUIT (validado con Módulo 11 ARCA), Condición IVA, Tamaño, **Vertical de Negocio**, **Plan Comercial** y credenciales del administrador inicial. El sistema crea automáticamente la Casa Central, el Depósito Principal, los módulos exactos para esa vertical y te entrega la sesión JWT lista para operar.

---

## 2. Flujos Integrados por Área

### 🗺️ MiERP GeoTrack Multimodal — Seguimiento de Compras y Ventas en Mapa (`🗺️ Seguimiento & Mapa` — `M01`)
- **6 Modos de Transporte según Producto y Operación:** registrá y filtrá envíos en **🚛 Camión Propio de la Empresa** (patente/chofer/remito), **🚚 Camión Contratado (Tercero)** (transporte/carta de porte), **📦 Correo / Courier** (`Correo Argentino`, `Andreani`, `OCA`), **✈️ Avión** (guía aérea `AWB` + número de vuelo), **🚢 Barco / Hidrovía** (`B/L` + contenedor/barcaza) y **🌐 Multimodal**.
- **Recomendador Inteligente:** hacé clic en **`✨ Sugerir Transporte Óptimo según Carga y Ruta`** ingresando peso (kg), urgencia y origen/destino para que MiERP seleccione automáticamente el modo de transporte más rentable y rápido.
- **Mapa Interactivo Dual (`🇦🇷 Argentina` ↔ `🌎 Global`):** cambia automáticamente a proyección global para importaciones/exportaciones aéreas (con **arcos curvos de vuelo**) y marítimas/fluviales desde Miami, Madrid, Santos, Rotterdam o Shanghái hacia los puertos/aeropuertos de Argentina e Hidrovía Paraná.
- **Identificación Dual, Modo Chofer Móvil en Vivo, Telemetría GPS & Webhooks (`v4.8`):**
  - **📱 App Móvil Chofer (`/chofer.html`):** cada viaje genera un enlace HMAC exclusivo (`📱 Abrir App Chofer GPS` / `📲 Copiar Link Chofer`) que el chofer abre en su celular para transmitir GPS real cada 30 segundos (velocidad, batería y ubicación) y marcar entrega con firma **`Ed25519`**.
  - **🛰️ Rastreadores Satelitales (Traccar / OsmAnd) & Webhooks de Operadores:** desde **`📡 Conectar GPS Traccar / Webhooks`** obtenés la URL y clave `X-GeoTrack-Key` para recibir posiciones automáticas por patente o código de tracking, además del botón **`🟢 En Vivo 15s`** para refrescar el mapa en tiempo real.

### 🧠 Consultor Ciencias Empresariales, Radar Proactivo & MiERP Vision Studio & Motor MQL (`🧠 Consultor IA & MQL Studio` — `M01`)
- **Pestaña 1 — Radar Proactivo + Consultor de Informes Multi-Formato:** revisá en vivo vencimientos (CAE, OCs, proveedores, impuestos ARCA F.931/IVA), alertas de stock con inversión de reposición y novedades operativas; redactá informes con **7 marcos de Ciencias Empresariales** y descargalos en **`📄 PDF`**, **`📝 Word (.doc)`**, **`📊 Excel Multi-Hoja (.xls)`** o **`📽️ PowerPoint (.pps)`**.
- **Pestaña 2 — Laboratorio Manual MiERP Vision & Fórmulas MQL:** creá **relaciones personalizadas unidireccionales o bidireccionales** entre cualquier par de tablas, armá gráficos manuales y **Matrices Dinámicas 2D (Filas × Columnas)** en `< 15 ms`, y escribí medidas avanzadas con **35+ funciones MQL** (`VAR..RETURN`, `CALCULATE + ALL`, `FILTER`, `RELATED`, `SUMX`/`RANKX`, `MEDIAN`/`STDEV`, `TOTALYTD`, `PREVIOUSMONTH`, `MOM_GROWTH`, `CAGR`).

### 🧭 Decision Intelligence OS (`🧭 Decision OS (Jefes & Equipo)` — `M01`)
Diseñado para impactar el día a día tanto de **directores/jefes** como de **empleados operativos**:
- **Morning Pulse Dual:** alterná entre **👔 Modo Jefe** (decisiones ordenadas por `$` en juego: Cuatro Ojos retenidos, liquidez recuperable, riesgo de quiebre de stock) y **⚡ Modo Empleado** (cola táctica *Next Best Action*: a quién cobrar primero con guión cordial listo para copiar a WhatsApp, qué SKU de mayor margen impulsar hoy y qué OC/OP/ruta desbloquear).
- **Deal Advisor en Tiempo Real:** antes de cerrar una venta con descuento o plazo en cuenta corriente, el vendedor valida el margen neto real (descontando el 4% mensual de costo financiero) y el límite de crédito del cliente. Si da **Verde**, cierra autónomamente; si da **Amarillo**, recibe la contraoferta exacta; si da **Rojo**, escala a **Cuatro Ojos** en 1 clic.
- **Simulador Monte Carlo (500 Escenarios):** ajustá horizonte (3–18 meses), volatilidad de ventas, shock inflación/USD y morosidad para visualizar en SVG la distribución de 500 futuros posibles, percentil pesimista P10 (VaR), Runway y plan de contingencia automático.
- **Sala de Directorio Multi-Agente IA:** planteá cualquier dilema estratégico y recibí el debate estructurado entre **CFO**, **CCO** y **COO** anclado a tus números reales en MySQL, con puntaje de viabilidad ponderado y próximos pasos.
- **Diario de Decisiones `Ed25519` & Post-Mortem ROI:** registrá cada decisión con su hipótesis y meta en `$`; el sistema sella el baseline actual con `Ed25519` y te permite ejecutar el **Post-Mortem** automático semanas después para medir el impacto real alcanzado.

### 📊 Dashboard & MiERP Vision Studio (`M01`, `M49`)
- **Dashboard Central:** muestra facturación neta (descontando Notas de Crédito y excluyendo presupuestos), proyección a 30 días, cuentas por cobrar, deuda a proveedores y alertas de stock crítico.
- **MiERP Vision Studio & Evolución 360°:**
  - **Slicers dinámicos:** filtrá por *Ejercicio Fiscal (2025/2026)*, *Categoría de Artículo* y *Condición IVA*.
  - **5 páginas analíticas:** Ejercicios & P&L YoY, Clientes, Productos, Materia Prima/BOM y Salud 360° (Radar de 5 dimensiones, regresión OLS a 3 meses, Gemelo Digital What-If, Pareto ABC, Scoring de Riesgo y OKRs).
  - **⚡ Dynamic Pricing IA:** simulá una suba proyectada del USD/costos y un margen objetivo; el motor detecta SKUs con riesgo de pérdida o erosión y permite aplicar el precio sugerido en 1 clic.

### 🤖 Copiloto IA Agéntica, Gemini Vision & Cash-Flow (`M50`, `M52`, `M56`)
- **Chat Ejecutivo:** responde consultas sobre ventas, morosidad, stock y anomalías usando Gemini LLM (si `GEMINI_API_KEY` está configurada) o el motor analítico local.
- **OCR de Facturas (Texto + Foto/Imagen Gemini Vision):** pegá texto de una factura o subí directamente una imagen (`PNG`/`JPEG`/`WebP`) para extraer CUIT, CAE de 14 dígitos, Neto, IVA y Total con validación matemática automática.
- **Simulador de Cash-Flow:** proyecta superávit o déficit a 30, 60 o 90 días variando tipo de cambio y tasa de morosidad.

### 🖥️ POS Offline-First, Ventas ARCA, Stock & Compras (`M06`–`M18`)
- **POS Táctil Bimoneda (ARS/USD):** busca por SKU o código de barras, envía los ítems reales al backend (descontando stock automáticamente en el depósito principal) y guarda ventas en cola local únicamente ante pérdida real de red.
- **Ventas & Notas de Crédito:** emisión de comprobantes con CAE ARCA, impresión de factura PDF con QR oficial RG 4892, exportación del Libro IVA Ventas Digital (CSV) y emisión de Notas de Crédito que revierten el asiento contable, acreditan cuenta corriente y reponen stock.
- **Stock & Compras:** alta de productos con stock inicial automático, padrón y alta de proveedores (`M14`), reposición automática disponible incluso en PyMEs (`/api/compras/reposicion-automatica`), y recepción conforme que actualiza costo de reposición, stock, deuda y Libro Diario.

### ⚖️ Finanzas, RRHH & Manufactura 4.0 (`M26`–`M46`)
- **Finanzas:** las PyMEs acceden libremente a Cotizaciones USD (BNA/MEP/CCL), Tesorería y Conciliación Bancaria (que exige coincidencia de signo e importe exacto); las empresas con contabilidad formal suman el Libro Diario automático en partida doble y su exportación CSV.
- **RRHH:** seleccioná un empleado del padrón real (sin duplicar legajos), liquidá haberes con antigüedad, presentismo por asistencia real, horas extras, SAC opcional y retenciones de ley (17%), imprimí el Recibo PDF y exportá el Libro de Sueldos F.931 (CSV).
- **Producción (MRP/BOM):** lanzá órdenes de producción eligiendo fórmula BOM y cantidad, ejecutá **⚙️ Explosión MRP Real** para conocer la capacidad fabricable hoy y faltantes de insumos, y cerrá Control de Calidad (descuenta materias primas, ingresa terminados al stock con trazabilidad de lote y sella la orden con `Ed25519`).

### ⚡ Autopilot Workflows, Webhooks & Portales B2B (`M53`, `M61`–`M66`)
- **Autopilot Workflows:** al dispararse un umbral en ventas o compras, las reglas ejecutan acciones reales: generan solicitudes en Cuatro Ojos, encolan Webhooks firmados HMAC-SHA256 o registran alertas ejecutivas.
- **Portales B2B:** previsualizá el resumen de clientes/proveedores y obtené su enlace externo protegido por token HMAC firmado.

### 🛡️ Seguridad Zero-Trust (`M03`, `M58`, `M59`)
- **Bóveda `Ed25519`:** auditá todos los documentos contra MySQL vivo, verificá certificados mediante el botón **🌐 QR Público** (sin login), ejecutá simulaciones en vivo de ataques **MITM**, **Replay** y **WAF**, y activá/desactivá el **Modo Búnker** (solo `ADMIN`).
- **Control Cuatro Ojos:** probá el bloqueo automático de auto-aprobación (`🚫 Auto-Aprobar` → `409`) o aprobá con la credencial real del segundo oficial (`✅ 2da Firma` → `cfo@...` / `MiERP2026!`).
- **2FA TOTP & Ledger SHA-256:** activá 2FA para tu usuario autenticado y verificá la integridad completa de la cadena de auditoría.

---

## 3. Hub Multi-Vertical 2027 (`🚀 Hub Verticales 2027`)

| Vertical | Herramientas Operativas Activas |
| :--- | :--- |
| **Comercio / Retail (`COMERCIO_RETAIL`)** | Caja POS 3.0 con apertura de turno, desglose Efectivo vs. Digital y arqueo ciego antifraude; Dynamic Pricing IA; POS Offline-First; Reposición automática. |
| **Industria (`INDUSTRIA_MANUFACTURA`)** | Explosión MRP Real contra stock de insumos; descuento automático de recetas BOM y alta de terminados; trazabilidad de lote y sellado `Ed25519`. |
| **Servicios / Agencias (`SERVICIOS_AGENCIA`)** | Proyectos cerrados y Abonos Recurrentes con cláusula `IPC`/`USD_MEP`, imputación de horas y semáforo de rentabilidad neta en tiempo real. |
| **Distribución (`DISTRIBUCION_LOGISTICA`)** | Despacho de Hojas de Ruta por zona/chofer/vehículo y **Prueba de Entrega (PoD)** con DNI del receptor firmada criptográficamente con `Ed25519`. |
| **Agro / Construcción / Salud / Holding** | Autoconfiguración de trazabilidad de lotes (`M21`), presupuestos/costos/rentabilidad (`M32`/`M33`), BI comparativo y proyectos de certificación de obra. |
