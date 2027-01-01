# Arquitectura y Seguridad Zero-Trust — MiERP Enterprise v4.8

Este documento detalla la arquitectura de software, las capas de defensa criptográfica y las optimizaciones de rendimiento implementadas en `MiERP`.

---

## 1. Arquitectura de Monolito Modular Multi-Tenant

`MiERP` adopta un **Monolito Modular Multi-Tenant** con aislamiento lógico estricto por `empresa_id`:

- **Contexto de ejecución (`TenantContext`):** almacena en `ThreadLocal` los datos verificados del JWT (`empresaId`, `usuarioActual`, `roles`, `modulosPermitidos`) y se limpia obligatoriamente en un bloque `finally` al finalizar cada petición HTTP.
- **Control de acceso dinámico por AOP (`ValidadorModuloAspect`):**
  1. Intercepta cualquier clase o método anotado con `@RequiereModulo(...)`.
  2. Obtiene el `empresaId` exclusivamente desde `TenantContext` (firmado en JWT) y valida coherencia con `X-Empresa-Id` si fue enviado.
  3. Verifica contra caché TTL (60s) que la empresa tenga habilitado el módulo en `empresa_modulos_activos`.
  4. Enforza **RBAC granular**: si el usuario no posee rol `ADMIN` / `SUPERADMIN`, valida que el módulo esté incluido en `Rol.modulosPermitidos`.
- **Comunicación desacoplada por eventos (`ApplicationEventPublisher`):**
  - `VentaConfirmadaEvent` → escuchado por `ActualizadorStockListener` (descuento/reposición de stock), `ContabilidadAutomaticaListener` (asiento contable de partida doble), `AutomatizacionService` (Autopilot Workflows + Outbox) y `BusinessIntelligenceService` (invalidación de caché).
  - `MercaderiaRecibidaEvent` → actualiza stock, costo de reposición, deuda proveedor, asiento contable, Outbox y caché de Dashboard.

---

## 2. Cadena de Filtros HTTP y Defensa en Profundidad

Cada petición HTTP atraviesa 4 capas antes de llegar a los servicios de negocio:

```mermaid
sequenceDiagram
    participant C as Navegador / Cliente
    participant WAF as SecurityShieldFilter (Order=HIGHEST)
    participant JWT as JwtTenantFilter
    participant AOP as ValidadorModuloAspect
    participant SVC as Servicio + Bóveda Ed25519

    C->>WAF: HTTP Request + Bearer JWT + Nonce/Timestamp/Body-Hash
    WAF->>WAF: Host Header · Path Traversal · Rate Limit · Modo Búnker · Anti-Replay · Anti-MITM · WAF URL/Unicode · Anti-Malware
    WAF->>JWT: CachedBodyHttpServletRequest
    JWT->>JWT: Validar HS256 + Exp + Device Fingerprint + Tenant Match
    JWT->>AOP: SecurityContext + TenantContext poblados
    AOP->>AOP: Validar @RequiereModulo (Empresa + Rol RBAC)
    AOP->>SVC: Ejecutar lógica + Validación FKs + Sello Ed25519 + Auditoría SHA-256
    SVC-->>C: Respuesta JSON/CSV + Cabeceras OWASP
```

---

## 3. Controles de Seguridad Zero-Trust Implementados

### 3.1 Autenticación, Sesiones y RBAC
- **`SecurityConfig`:** exige `.authenticated()` para todo `/api/**`, permitiendo únicamente rutas públicas explícitas (`/api/auth/login`, `/api/empresas/onboarding`, `/api/boveda/verificar-publico/**`, `/api/portal/publico/**`, `/api/seguimiento/publico/**`, `/api/seguimiento/chofer/**`, `/api/seguimiento/telemetria-gps` y `/api/seguimiento/webhook-operador/**` — todas verificadas en tiempo constante con HMAC-SHA256 con separación de dominios y bloqueo automático en Modo Búnker — más estáticos `/chofer.html`/`/chofer.js` y Swagger).
- **JWT HMAC-SHA256 (`JwtTokenService`):** implementa RFC 7519 sin dependencias externas; embebe `sub`, `uid`, `empresaId`, `roles`, `mods`, `mfa`, `fp` (Device Fingerprint) y expiración (`28800s`).
- **Anti-Session Hijacking (Device Binding):** cada JWT firmado incorpora la huella `SHA-256(User-Agent | IP)`. Reutilizar un token robado desde otro navegador/dispositivo responde `401 SESSION_HIJACKING_BLOCKED`.
- **2FA TOTP (`TotpMfaService`):** estándar RFC 6238 compatible con Google Authenticator / Authy. `/api/auth/mfa/setup` y `/api/auth/mfa/activar` operan únicamente sobre el usuario autenticado en el JWT y no exponen códigos de prueba por defecto (`mierp.security.mfa-expose-demo-code=false`).
- **Aislamiento de Tenant en API:** `GET /api/empresas` y `GET /api/empresas/actual` devuelven exclusivamente la empresa del JWT autenticado.

### 3.2 Integridad de Documentos y Registros (`BovedaCriptograficaService`)
- **Firma Digital Asimétrica `Ed25519` (RFC 8032):** derivada con HKDF-HMAC-SHA256 desde la semilla dedicada `mierp.security.vault-ed25519-secret` (independiente de `JWT_SECRET`).
- **Sellado automático de 5 documentos legales:** `COMPROBANTE_VENTA`, `ASIENTO_CONTABLE`, `LIQUIDACION_SUELDO`, `ORDEN_COMPRA` (al recibirse) y `ORDEN_PRODUCCION` (al finalizar Calidad).
- **Rolling Merkle Root:** cada sello encadena `SHA-256(merkleAnterior | huellaDocumento)` de forma serializada por tenant (`tenantVaultLocks`).
- **Escáner Forense vs MySQL Vivo (`GET /api/boveda/verificar-todo`):** precarga las 5 tablas en bloque (sin N+1), recalcula la huella canónica de cada registro vivo en MySQL y verifica firma `Ed25519` + cadena Merkle + cadena de auditoría SHA-256. Detecta alteraciones o borrados directos en BD (`TAMPERING_DETECTED`).
- **Verificador Público QR `Ed25519` (`GET /api/boveda/verificar-publico/{empresaId}/{selloId}`):** permite a terceros externos comprobar la autenticidad criptográfica de un documento sin requerir login ni exponer datos privados del ERP.
- **Bloqueos JPA de inmutabilidad:** `@PreRemove` en `ComprobanteVenta`, `AsientoContable`, `SelloCriptografico` y `@PreUpdate` / `@PreRemove` en `RegistroAuditoria`.

### 3.3 Protección de Procesos Críticos
- **Regla "Cuatro Ojos" (`AprobacionProcesoCritico`):**
  - El solicitante se toma obligatoriamente del JWT autenticado (`TenantContext.getUsuarioActual()`).
  - Bloquea auto-aprobación (`HTTP 409`, alerta SOC `FOUR_EYES_VIOLATION`), aprobadores vacíos (`HTTP 400`) y el usuario genérico `SISTEMA` (`HTTP 409`).
  - Cuando se firma desde la misma consola en nombre de un segundo oficial, verifica su existencia activa en la empresa y su contraseña real contra BCrypt (`UsuarioRepository`).
  - Cada decisión aprobada o rechazada se sella con firma `Ed25519`.
- **Modo Búnker (`POST /api/boveda/modo-bunker?activar=true|false`):** reservado a rol `ADMIN`. Congela todas las mutaciones (`POST/PUT/PATCH/DELETE` → `HTTP 423 MODO_BUNKER_ACTIVO`) para la empresa afectada manteniendo consultas de lectura para análisis forense.

### 3.4 Blindaje de Conexiones, Perímetro WAF y Anti-Fraude
- **Anti-MITM (Integridad en Tránsito):** el frontend calcula `SHA-256` del body JSON vía Web Crypto (`X-MiERP-Body-Hash`). Si un proxy/MITM altera el contenido en tránsito, el filtro bloquea con `403 CONNECTION_TAMPERING_BLOCKED`.
- **Anti-Replay:** `X-MiERP-Timestamp` (ventana ±120s) + `X-MiERP-Nonce` de un solo uso (bloqueo `403 CONNECTION_REPLAY_BLOCKED`).
- **WAF Normalizado + Anti-OOM:** decodifica URL y escapes `\uXXXX` antes de evaluar firmas de SQLi, XSS, Path Traversal y Malware; rechaza binarios PE (`MZ`) / ELF; lee el stream de forma estrictamente acotada para ser inmune a ataques `Transfer-Encoding: chunked` OOM.
- **Anti-Mass-Assignment y Validación de FKs:** todos los endpoints `POST` de alta fuerzan `setId(null)` y verifican pertenencia a `empresaId` de todas las claves foráneas (`sucursal`, `deposito`, `producto`, `proveedor`, `cliente`, `formula`, `cuenta`, `empleado`).
- **Anti-SSRF IPv4/IPv6 (`AntiFraudeService`):** bloquea `localhost`, `[::1]`, `0.0.0.0`, `127/8`, `10/8`, `172.16/12`, `192.168/16`, `169.254/16`, `fc00::/7`, `fe80::/10` y resolución DNS privada en Webhooks; `HttpClient` usa `Redirect.NEVER`.
- **Anti-XSS Frontend, Anti-CSV Injection y Seguridad GeoTrack:** delegación DOM segura con `data-*` y `textContent` en tooltips (sin `onclick`/`onmousemove` inline con interpolación); neutralización de celdas CSV/XLS iniciadas en `=`, `+`, `-`, `@`, `\t`; mapa geográfico 100% nativo SVG bajo `Content-Security-Policy` estricta (`script-src 'self'`, `connect-src 'self'`), `Permissions-Policy: geolocation=(self)` para captura GPS opcional y validación estricta `URI` de enlaces externos.
- **Anti-DoS en Motor MQL y Protección de Pool Multi-Key IA:** límites estrictos de profundidad de recursión (`<= 40`), iteraciones/operaciones por fórmula (`<= 15.000`) y tamaño de expresión en `MqlVisionStudioService`, más protección anti-prompt-injection y aislamiento total de claves Gemini en `application-secret.properties` (nunca expuestas en logs ni respuestas REST).
- **SOC Aislado por Tenant (`SecurityThreatMonitorService`):** estructuras concurrentes acotadas con eviction anti-memory-leak y eventos filtrados estrictamente por `empresaId`.

---

## 4. Optimización de Rendimiento para MySQL Cloud (Filess.io `pool=2`)

1. **HikariCP afinado (`application.properties`):** `maximum-pool-size=2`, `minimum-idle=1`, `keepalive-time=60000`, `default_batch_fetch_size=25`, `jdbc.batch_size=25` y compresión HTTP GZIP.
2. **Cero retención de conexiones en llamadas externas:** `AutomatizacionService.procesarOutboxPendiente` ejecuta las peticiones HTTP de webhooks **fuera** de `@Transactional`.
3. **Eliminación de N+1:** `@EntityGraph` y `JOIN FETCH` en repositorios clave (`ComprobanteVenta`, `ExistenciaStock`, `FormulaMaterialBOM`, `OrdenCompra`, `OrdenProduccion`, `MovimientoStock`, `RegistroAsistencia`) y precarga en bloque en `BovedaCriptograficaService`.
4. **Cachés en memoria sin overhead transaccional:**
   - `ValidadorModuloAspect`: TTL 60s por tenant.
   - `BusinessIntelligenceService` (Dashboard): TTL 20s con invalidación automática por eventos (`< 1 ms` en cache hit).
   - `AnaliticaEstrategicaService` (Panel 360° y MiERP Vision Studio): TTL 30s por `(empresaId, ejercicio, tipoProducto, condicionIva)` (`~16 ms` en cache hit).
   - `MqlVisionStudioService` (Snapshot relacional RAM): TTL 30s por tenant (`< 15 ms` en consultas manuales, MQL y matrices pivote 2D).
5. **Fast-Path de `DataSeeder`:** en arranques sucesivos con la BD ya sembrada y clave `Ed25519` vigente, omite las ~40 consultas idempotentes de siembra.
6. **Lazy Loading por pestaña + Cache-Busting en Frontend:** cada vista consulta al backend solo al abrirse; `index.html` versiona `app.js?v=4.8` y `styles.css?v=4.6`, y `chofer.html` versiona `chofer.js?v=4.8`.
