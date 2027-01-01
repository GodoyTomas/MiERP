# 🏢 MiERP Enterprise v4.8 — Plataforma ERP Multi-Tenant Zero-Trust, Decision OS, MiERP Vision Studio, GeoTrack Live GPS & Informes Multi-Formato

![Java](https://img.shields.io/badge/Java-17%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0%20Cloud-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Zero-Trust](https://img.shields.io/badge/Seguridad-Zero--Trust%20Ed25519%20%2B%20WAF-0ea5e9?style=for-the-badge)
![AI](https://img.shields.io/badge/IA-Gemini%20Vision%20%2B%20Ag%C3%A9ntica-8b5cf6?style=for-the-badge)
![License](https://img.shields.io/badge/Licencia-Todos%20los%20Derechos%20Reservados-red?style=for-the-badge)

**MiERP Enterprise** es una plataforma **ERP Multi-Tenant** construida en **Java 17 + Spring Boot 3.2.5 + MySQL** (sin dependencias criptográficas ni de frontend externas) que combina **operación contable/fiscal argentina (ARCA)**, **seguridad criptográfica Zero-Trust (`Ed25519` + `Merkle Root` + `JWT/RBAC` + `WAF`)**, **MiERP Vision Studio multidimensional**, **Copiloto IA con Gemini Vision Multimodal** y un **Hub Multi-Vertical 2027** adaptable a cada industria.

---

## ✨ Capacidades Principales

| Pilar | Qué incluye |
| :--- | :--- |
| **🗺️ MiERP GeoTrack Multimodal & Telemetría GPS en Vivo (v4.8)** | Rastreo geográfico en tiempo real de **Compras y Ventas** en **6 modos de transporte**: **Camión Propio**, **Camión Contratado (Tercero)**, **Correo/Courier**, **Avión (AWB)**, **Barco/Hidrovía (B/L Contenedor)** y **Multimodal**, con **ID interno MiERP** (`MTRK-VTA-FLP-...`, `MTRK-CMP-AIR-...`, `MTRK-CMP-MAR-...`). Incluye **📱 App Móvil Chofer (`/chofer.html`)** con transmisión GPS automática cada 30s y firma `Ed25519` al entregar, **🛰️ Receptor Telemetría GPS** compatible con **Traccar Client / OsmAnd / rastreadores satelitales**, **📦 Webhook Universal de Operadores Externos** + conector API externa opcional, **Auto-Refresh 15s**, **Recomendador Inteligente**, **28 hubs multimodales** y **Mapa SVG Dual (🇦🇷 Argentina ↔ 🌎 Global)** con arcos aéreos Bézier. |
| **🧠 Consultor Ciencias Empresariales & MiERP Vision Studio & Motor MQL (v4.4)** | **Consultor Senior PhD/MBA** con **Radar Proactivo de Vencimientos (CAE, OCs, Proveedores, ARCA F.931/IVA), Stock Crítico y Novedades**, **7 marcos de Ciencias Empresariales** (Diagnóstico 360°, Financiero DuPont/Liquidez/DSO/DPO, FODA+Porter+BCG, Comercial Pareto, Operaciones/Break-Even, RRHH Productividad y Board Memo) y **descarga directa de informes en `PDF`, Word (`.doc`), Excel Multi-Hoja (`.xls`) y PowerPoint (`.pps`)**. Incluye **Laboratorio Manual MiERP Vision + Motor MQL de 35+ funciones** (`VAR..RETURN`, `CALCULATE`, `ALL`, `FILTER`, `RELATED`, `SUMX`/`RANKX`, `SWITCH`, `MEDIAN`/`STDEV`, `TOTALYTD`, `PREVIOUSMONTH`, `MOM_GROWTH`, `CAGR`), **Relaciones Personalizadas `N:1`/`1:N`/Bidireccionales**, **Matriz Dinámica 2D** y caché RAM (`< 15 ms`). |
| **🧭 Decision Intelligence OS (v4.0)** | Motor de toma de decisiones para **Jefes y Empleados**: **Morning Pulse Dual** (top decisiones en `$` para directores + cola táctica *Next Best Action* con guiones de cobranza/venta para operadores), **Deal Advisor en Tiempo Real** (margen neto post-descuento + costo financiero por plazo + escalamiento en 1 clic a Cuatro Ojos), **Simulador Monte Carlo (500 escenarios)** con P10/P50/P90 y plan de contingencia, **Sala de Directorio Multi-Agente IA (CFO vs. CCO vs. COO)** y **Diario de Decisiones `Ed25519`** con Post-Mortem ROI automático. |
| **🔐 Seguridad Zero-Trust v3** | Autenticación JWT HMAC-SHA256 obligatoria, RBAC real por módulo (`@RequiereModulo` + `Rol.modulosPermitidos`), 2FA TOTP (RFC 6238), Device Binding (anti-session hijacking), **Bóveda Criptográfica `Ed25519` HKDF + Rolling Merkle Root**, **Verificador Público QR sin login**, Regla **Cuatro Ojos** con 2da credencial real, **Modo Búnker** (lockdown `423`), WAF normalizado (URL/Unicode), Anti-MITM (Web Crypto SHA-256), Anti-Replay Nonce y Anti-SSRF IPv4/IPv6. |
| **📊 MiERP Vision Studio & Evolución 360°** | Análisis multidimensional con slicers interactivos por **Ejercicios (YoY 2025/2026)**, **Clientes**, **Productos** y **Materia Prima/BOM**; Radar de Salud 360°, regresión lineal OLS a 3 meses, Pareto ABC, Scoring de Riesgo de Clientes, OKRs, Gemelo Digital "What-If" y **Dynamic Pricing IA anti-inflación**. |
| **🤖 IA Agéntica & Gemini Vision** | Copiloto ejecutivo conectado a datos reales del ERP (Gemini LLM con fallback local determinístico), **OCR Multimodal de fotos/escaneos de facturas** con Gemini Vision, Simulador de Cash-Flow 30/60/90 días y Radar de Anomalías. |
| **🚀 Hub Multi-Vertical 2027** | Onboarding inteligente por **`VerticalEmpresa`** (`COMERCIO_RETAIL`, `INDUSTRIA_MANUFACTURA`, `SERVICIOS_AGENCIA`, `DISTRIBUCION_LOGISTICA`, `AGRO_BIOINDUSTRIA`, `CONSTRUCCION_OBRAS`, `SALUD_FARMACIA`, `HOLDING_MULTIEMPRESA`) y **`PlanComercial`**. Incluye Proyectos & Abonos Recurrentes, Apertura y Arqueo Ciego de Caja POS 3.0, Explosión MRP Real con descuento automático de BOM, y Hojas de Ruta con **Prueba de Entrega (PoD) firmada `Ed25519`**. |
| **⚖️ Operación ERP Argentina** | Facturación electrónica ARCA con CAE y QR RG 4892, Notas de Crédito con reversión contable y reposición de stock, Libro IVA Ventas Digital CSV, Contabilidad Partida Doble automática, Bimoneda ARS/USD (BNA/MEP/CCL), Conciliación Bancaria estricta por signo y monto, RRHH con asistencias/extras/SAC/F.931, Autopilot Workflows ejecutables, Outbox Transaccional y Portales B2B con token HMAC. |
| **⚡ Optimizado para Cloud DB (`pool=2`)** | `@EntityGraph` sin N+1, caché reactiva en Dashboard y MiERP Vision Studio (`< 16 ms` en hits), webhooks HTTP fuera de `@Transactional`, compresión GZIP y fast-path de arranque en `DataSeeder`. |

---

## 🏗️ Arquitectura General

```mermaid
flowchart TB
    UI["Frontend SPA (index.html + app.js)<br/>Web Crypto SHA-256 · Nonce · SVG MiERP Vision · POS Offline"] --> WAF["SecurityShieldFilter<br/>WAF · Rate Limit · Anti-MITM · Anti-Replay · Modo Búnker"]
    WAF --> JWT["JwtTenantFilter<br/>JWT HS256 · Device Binding · Tenant Isolation"]
    JWT --> AOP["ValidadorModuloAspect (Spring AOP)<br/>@RequiereModulo + RBAC Rol.modulosPermitidos"]
    AOP --> CTRL["20 @RestController (136 Endpoints REST)"]
    CTRL --> MODS["13 Módulos de Negocio + Event Bus<br/>GeoTrack GPS · Decision OS · Vision Studio/MQL · Sales · Purchases · Inventory · Finance · HR · Mfg · BI · Analytics · AI · Automation · Verticals"]
    MODS --> VAULT["Bóveda Criptográfica Zero-Trust<br/>Ed25519 HKDF · Merkle Root · Auditoría SHA-256 · Cuatro Ojos"]
    MODS --> DB[("MySQL 8.0 Cloud (HikariCP pool=2)")]
    VAULT --> DB
```

---

## ⚙️ Instalación y Ejecución Local

### Requisitos
- **Java 17 LTS** (JDK 17+)
- **MySQL 8.0** (local o cloud como Filess.io)
- Maven Wrapper incluido (`.\mvnw.cmd` en Windows / `./mvnw` en Linux/macOS)

### 1. Configurar credenciales locales (archivo ignorado por Git)
Crear `src/main/resources/application-secret.properties`:

```properties
# Base de datos MySQL
DB_HOST=tu_host_mysql
DB_PORT=3307
DB_NAME=mierp_db
DB_USER=tu_usuario
DB_PASS=tu_password

# Secretos criptográficos (recomendado >= 32 caracteres aleatorios en producción)
JWT_SECRET=tu-clave-hmac-sha256-super-segura-minimo-32-bytes
VAULT_ED25519_SECRET=tu-semilla-dedicada-ed25519-independiente-del-jwt

# Copiloto IA, Consultor MiERP Vision & Gemini Vision (Pool Multi-Key con rotación y failover automático)
GEMINI_API_KEY=tu_api_key_gemini_1
GEMINI_API_KEY_2=tu_api_key_gemini_2
GEMINI_API_KEY_3=tu_api_key_gemini_3

# (Opcional) Conector API externa de tracking (17TRACK, AfterShip, Correo, AIS, AWB)
# mierp.tracking.external-api-url=https://api.tu-proveedor-tracking.com/v1/track
# mierp.tracking.external-api-key=tu_api_key_tracking
```

### 2. Compilar y ejecutar
```powershell
# Compilar y validar sin errores
.\mvnw.cmd clean compile

# Iniciar servidor en http://localhost:8080
.\mvnw.cmd spring-boot:run
```

- **Aplicación Web (SPA):** `http://localhost:8080`
- **Swagger UI / OpenAPI 3:** `http://localhost:8080/swagger-ui.html`

---

## 🔑 Cuentas Demo Sembradas (`DataSeeder`)

En el primer arranque, `DataSeeder` inicializa dos empresas completas con registros de ejemplo en todos los módulos (contraseña demo unificada: **`MiERP2026!`**):

| Empresa (Tenant) | Vertical / Plan | Módulos | Usuario | Rol RBAC | Uso sugerido |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **Industrias Metalúrgicas del NEA S.A.** (`CUIT 30-68991234-9`) | `INDUSTRIA_MANUFACTURA` · `ENTERPRISE_AI` | 65 | `admin@metalnea.com.ar` | `ADMIN` | Acceso completo (MiERP Vision, IA, MRP, Bóveda, Búnker) |
| **Industrias Metalúrgicas del NEA S.A.** | `INDUSTRIA_MANUFACTURA` | 65 | `ventas@metalnea.com.ar` | `VENDEDOR_POS` | Probar bloqueo RBAC (`403` en Contabilidad/Búnker) |
| **Industrias Metalúrgicas del NEA S.A.** | `INDUSTRIA_MANUFACTURA` | 65 | `cfo@metalnea.com.ar` | `CONTADOR` | 2da Firma real en Regla **Cuatro Ojos** |
| **Comercial Posadas S.R.L.** (`CUIT 30-71548921-4`) | `COMERCIO_RETAIL` · `PRO` | 36 | `admin@posadastech.com.ar` | `ADMIN` | Operación PyME Retail (POS, Stock, Compras, USD, Bancos) |
| **Comercial Posadas S.R.L.** | `COMERCIO_RETAIL` | 36 | `ventas@posadastech.com.ar` | `VENDEDOR_POS` | Caja POS y Ventas restringidas por rol |
| **Comercial Posadas S.R.L.** | `COMERCIO_RETAIL` | 36 | `cfo@posadastech.com.ar` | `CONTADOR` | 2da Firma real en Regla **Cuatro Ojos** |

> Desde la barra lateral izquierda (`#tenantSelect`) podés alternar con 1 clic entre **MetalNEA** y **Posadas Tech** (realizando autenticación JWT real y recarga aislada) o crear tu propia empresa desde **+ Nueva Empresa (Onboarding)**.

---

## 📚 Documentación Detallada

La documentación técnica completa del proyecto está organizada en la carpeta [`docs/`](./docs):

1. **[Arquitectura y Seguridad Zero-Trust (`docs/ARQUITECTURA_Y_SEGURIDAD.md`)](./docs/ARQUITECTURA_Y_SEGURIDAD.md):** diseño multi-tenant, AOP + RBAC, criptografía `Ed25519` HKDF, Rolling Merkle Root, cadena de auditoría, WAF, Anti-MITM, Anti-Replay, Cuatro Ojos, Modo Búnker y tuning de rendimiento para Filess.io.
2. **[Referencia Completa de API REST (`docs/API_REFERENCE.md`)](./docs/API_REFERENCE.md):** catálogo verificado de los **20 controladores y 136 endpoints**, cabeceras de seguridad, códigos de error estándar y módulos requeridos.
3. **[Guía Funcional de Módulos y Verticales 2027 (`docs/GUIA_MODULOS_Y_VERTICALES.md`)](./docs/GUIA_MODULOS_Y_VERTICALES.md):** mapa completo de módulos operativos, flujos de negocio integrados por eventos, MiERP Vision Studio, Copiloto IA / Gemini Vision, Dynamic Pricing, MRP Real y Hub Multi-Vertical.

---

## 📁 Estructura del Proyecto (`139` archivos Java)

```text
MiERP/
├── docs/                                # Documentación técnica y funcional
│   ├── ARQUITECTURA_Y_SEGURIDAD.md
│   ├── API_REFERENCE.md
│   └── GUIA_MODULOS_Y_VERTICALES.md
├── src/main/java/com/godoytomas/mierp/
│   ├── core/
│   │   ├── audit/                       # Auditoría inmutable encadenada SHA-256 (@Auditable)
│   │   ├── security/                    # JWT, RBAC, 2FA TOTP, WAF, Anti-Fraude, Bóveda Ed25519, Cuatro Ojos
│   │   └── tenant/                      # Multi-tenant, VerticalEmpresa, ConfiguradorModulos, AOP, DataSeeder
│   ├── modules/
│   │   ├── ai/                          # Copiloto IA (Gemini + local), OCR Texto & Gemini Vision, Cash-Flow
│   │   ├── analytics/                   # MiERP Vision Studio, Salud 360°, OLS, Pareto ABC, OKRs, Dynamic Pricing
│   │   ├── automation/                  # Autopilot Workflows, Webhooks HMAC, Outbox Transaccional, E-Commerce
│   │   ├── bi/                          # Dashboard ejecutivo con caché reactiva
│   │   ├── finance/                     # Partida doble automática, Bimoneda USD, Conciliación Bancaria estricta
│   │   ├── hr/                          # Legajos, Asistencias, Liquidación con SAC y Libro F.931 CSV
│   │   ├── inventory/                   # Productos, Multi-Depósito, Stock, Kardex y Listeners de eventos
│   │   ├── manufacturing/               # Fórmulas BOM, Explosión MRP real, Órdenes, Calidad y Lotes
│   │   ├── portal/                      # Portales B2B Clientes/Proveedores con token HMAC firmado
│   │   ├── purchases/                   # Proveedores, Órdenes de Compra, Recepción y Reposición automática
│   │   ├── sales/                       # Clientes, Cta. Cte., Facturación ARCA, NC, QR RG 4892, IVA Digital
│   │   └── verticals/                   # Hub 2027: Proyectos/Abonos, Caja POS 3.0, Logística PoD Ed25519
│   └── MierpApplication.java
└── src/main/resources/
    ├── application.properties           # Configuración base (sin secretos)
    └── static/                          # SPA Enterprise (index.html, app.js, styles.css)
```

---

## ⚖️ Licencia y Derechos de Autor

**Copyright (c) 2026 Tomás Godoy. Todos los derechos reservados (All Rights Reserved).**

Este software, su arquitectura y su código fuente son propiedad exclusiva de **Tomás Godoy**. El código se publica únicamente con fines de demostración técnica y portafolio profesional. Queda prohibida su reproducción, distribución, modificación o uso comercial sin autorización expresa y por escrito del autor. Ver [LICENSE](./LICENSE).
