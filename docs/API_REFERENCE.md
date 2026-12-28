# Referencia Completa de API REST — MiERP Enterprise v3.2

Catálogo verificado contra los **17 `@RestController`** (`84` endpoints) del repositorio. Documentación interactiva también disponible en `http://localhost:8080/swagger-ui.html`.

---

## Convenciones de Autenticación y Cabeceras

| Cabecera | Requerida en | Descripción |
| :--- | :--- | :--- |
| `Authorization: Bearer <jwt>` | Todo `/api/**` excepto rutas públicas | Token JWT HS256 emitido por `/api/auth/login` o `/api/empresas/onboarding`. |
| `X-Empresa-Id` | Opcional (validada contra el JWT) | Si se envía y no coincide con el `empresaId` del JWT, responde `403 TENANT_MISMATCH`. |
| `X-MiERP-Timestamp` | Escrituras protegidas (Anti-Replay) | Timestamp epoch en ms (tolerancia ±120 s). |
| `X-MiERP-Nonce` | Escrituras protegidas (Anti-Replay) | UUID v4 de un solo uso. Reutilizarlo devuelve `403 CONNECTION_REPLAY_BLOCKED`. |
| `X-MiERP-Body-Hash` | Escrituras protegidas (Anti-MITM) | Hex `SHA-256` exacto del body UTF-8. Mismatch devuelve `403 CONNECTION_TAMPERING_BLOCKED`. |

### Códigos de Respuesta Estándar
- `200 OK`: operación exitosa.
- `400 BAD_REQUEST`: validación fallida, parámetro/header faltante o CUIT inválido.
- `401 UNAUTHORIZED`: sin JWT (`AUTH_REQUIRED`), token inválido/expirado (`TOKEN_INVALIDO`) o robo de sesión (`SESSION_HIJACKING_BLOCKED`).
- `403 FORBIDDEN`: módulo deshabilitado o permiso RBAC denegado (`MODULO_NO_HABILITADO`), `TENANT_MISMATCH`, bloqueo WAF, MITM o Replay.
- `404 NOT_FOUND`: recurso inexistente (`RECURSO_NO_ENCONTRADO`).
- `409 CONFLICT`: regla de negocio (ej. violación Cuatro Ojos, stock insuficiente, duplicado en ventana anti-fraude).
- `423 LOCKED`: escritura bloqueada por `MODO_BUNKER_ACTIVO`.
- `429 TOO_MANY_REQUESTS`: límite de `180 req/min` por IP superado.

---

## 1. Empresas y Onboarding (`/api/empresas`)

| Método | Ruta | Acceso / Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/empresas/onboarding` | **Público** | Alta de empresa + validación CUIT Módulo 11 + autoconfiguración por `vertical`/`planComercial` + Casa Central + Depósito + usuario `ADMIN` + JWT inicial. |
| `GET` | `/api/empresas` | JWT | Devuelve únicamente la empresa del tenant autenticado. |
| `GET` | `/api/empresas/actual` | JWT | Alias directo del objeto `Empresa` del tenant autenticado. |

---

## 2. Autenticación, RBAC y 2FA TOTP (`/api/auth`)

| Método | Ruta | Acceso / Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | **Público** | Autentica con email + clave (+ `codigoTotp` si 2FA activo), emite JWT con Device Binding y devuelve `roles`, `esAdmin` y `modulosPermitidos`. |
| `POST` | `/api/auth/register` | `ADMIN` + `M03` | Alta de usuario dentro de la empresa autenticada (rol default `OPERADOR`). |
| `GET` | `/api/auth/me` | JWT | Perfil actual (`usuario`, `empresaId`, `roles`, `esAdmin`). |
| `POST` | `/api/auth/mfa/setup` | `M59` | Genera secreto Base32 y URI `otpauth://` para el usuario autenticado. |
| `POST` | `/api/auth/mfa/activar` | `M59` | Confirma código TOTP de 6 dígitos (`?codigoTotp=...`) y activa 2FA. |
| `GET` | `/api/auth/roles` | `M03` | Lista roles RBAC activos de la empresa. |
| `POST` | `/api/auth/roles` | `ADMIN` + `M03` | Crea un nuevo rol RBAC con su conjunto de módulos permitidos. |
| `GET` | `/api/auth/usuarios` | `M03` | Lista usuarios activos de la empresa. |

---

## 3. Bóveda Criptográfica `Ed25519`, Cuatro Ojos y Modo Búnker (`/api/boveda`)

| Método | Ruta | Acceso / Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/boveda/verificar-publico/{empresaId}/{selloId}` | **Público (QR)** | Verifica externamente firma `Ed25519`, Merkle y registro vivo en MySQL sin exponer datos privados. |
| `GET` | `/api/boveda/certificado-publico` | `M58` | Clave pública X.509 Base64, fingerprint, Merkle Root vigente y estado de Modo Búnker. |
| `GET` | `/api/boveda/sellos` | `M58` | Lista sellos criptográficos de la empresa. |
| `POST` | `/api/boveda/sellar-pendientes` | `M58` | Sella en bloque documentos pendientes con `Ed25519`. |
| `GET` | `/api/boveda/verificar-todo` | `M58` | Escáner forense completo vs MySQL vivo + cadena de auditoría SHA-256. |
| `POST` | `/api/boveda/modo-bunker` | `ADMIN` + `M59` | Activa/desactiva congelamiento de escrituras (`?activar=true|false`). |
| `GET` | `/api/boveda/procesos-criticos` | `M58` | Lista solicitudes bajo Regla Cuatro Ojos. |
| `POST` | `/api/boveda/procesos-criticos` | `M58` | Inicia una solicitud crítica vinculada al usuario JWT autenticado. |
| `POST` | `/api/boveda/procesos-criticos/{id}/decidir` | `M58` | Aprobación/rechazo con 2da firma `Ed25519` (`?aprobador=&passwordAprobador=&aprobar=true`). |

---

## 4. Auditoría SHA-256 y Escudo SOC (`/api/auditoria`, `/api/seguridad`)

| Método | Ruta | Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/auditoria/registros` | `M58` | Historial inmutable de operaciones auditadas (`@Auditable`). |
| `GET` | `/api/auditoria/verificar-integridad` | `M58` | Verifica matemáticamente todos los eslabones SHA-256 de la cadena. |
| `GET` | `/api/seguridad/estado-escudo` | `M58` | Telemetría SOC aislada por empresa (WAF, MITM, Replay, Fraude, Fuerza Bruta). |
| `GET` | `/api/seguridad/validar-cuit` | `M58` | Valida dígito verificador ARCA Módulo 11 (`?cuit=...`). |

---

## 5. Dashboard BI & Power BI Studio (`/api/dashboard`, `/api/analitica`)

| Método | Ruta | Módulo | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/resumen` | `M01` | KPIs ejecutivos, alertas críticas y proyección +12% (con caché reactiva 20s). |
| `GET` | `/api/analitica/panel-360` | `M49` | Health Score 360°, evolución OLS, Pareto ABC, Riesgo Clientes y OKRs. |
| `GET` | `/api/analitica/powerbi-studio` | `M49` | Cubo multidimensional filtrable (`?ejercicio=2026&tipoProducto=TODOS&condicionIva=TODOS`). |
| `POST` | `/api/analitica/gemelo-digital` | `M49` | Simulador What-If de precios, volumen, costos, gasto fijo e inflación. |
| `POST` | `/api/analitica/dynamic-pricing` | `M49` | **Dynamic Pricing IA:** sugiere precios por SKU ante variación USD y margen objetivo. |
| `POST` | `/api/analitica/evolucion/snapshot-mes` | `M49` | Captura/actualiza el snapshot real del mes en curso (`YearMonth.now()`). |
| `POST` | `/api/analitica/okrs` | `M49` | Crea objetivo estratégico OKR. |
| `POST` | `/api/analitica/okrs/{okrId}/progreso` | `M49` | Actualiza avance de OKR (`?valorActual=...`). |
| `GET` | `/api/analitica/reporte-ejecutivo-csv` | `M49` | Exporta evolución mensual ejecutiva en CSV. |

---

## 6. Copiloto IA, OCR Multimodal & Cash-Flow (`/api/ia`)

| Método | Ruta | Módulos | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/ia/consultar` | `M52` | Copiloto ejecutivo (Gemini LLM con `x-goog-api-key` + fallback determinístico local). |
| `POST` | `/api/ia/ejecutar-reposicion` | `M52` + `M13` | Acción agéntica: genera una Orden de Compra automática por faltantes críticos. |
| `GET` | `/api/ia/anomalias` | `M52` + `M54` | Detecta márgenes negativos, uso de crédito elevado y proveedores de baja calificación. |
| `POST` | `/api/ia/simular-cashflow` | `M52` + `M50` | Proyección de estrés cambiario y morosidad a 30/60/90 días. |
| `POST` | `/api/ia/ocr-factura` | `M52` + `M56` | Extracción fiscal de texto plano (soporta formatos AR `1.250.000,50` y `1.250.000`). |
| `POST` | `/api/ia/ocr-imagen` | `M52` + `M56` | **OCR Multimodal Gemini Vision** desde imagen PNG/JPEG/WebP en base64. |

---

## 7. Ventas & ARCA (`/api/ventas`), Compras (`/api/compras`) e Inventario (`/api/inventario`)

| Método | Ruta | Módulos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` / `POST` | `/api/ventas/clientes` | `M06` | Padrón y alta de clientes. |
| `GET` | `/api/ventas/comprobantes` | `M06` | Listado de comprobantes emitidos con ítems y CAE. |
| `POST` | `/api/ventas/facturar` | `M06` | Emite comprobante (`?depositoId=&cuentaCorriente=false`), calcula IVA, CAE, sella `Ed25519` y descuenta stock. |
| `POST` | `/api/ventas/comprobantes/{id}/nota-credito` | `M06` + `M09` | Emite Nota de Crédito con reversión contable, acreditación Cta. Cte. y reposición de stock. |
| `GET` | `/api/ventas/comprobantes/{id}/qr-arca` | `M06` + `M09` | Genera payload Base64 y URL oficial QR RG 4892. |
| `GET` | `/api/ventas/libro-iva-digital` | `M06` + `M31` | Descarga CSV Libro IVA Ventas (sanitizado contra CSV Injection). |
| `GET` / `POST` | `/api/compras/proveedores` | `M13` + `M14` | Padrón y alta de proveedores. |
| `GET` / `POST` | `/api/compras/ordenes` | `M13` | Listado y emisión de Órdenes de Compra con validación de FKs del tenant. |
| `POST` | `/api/compras/reposicion-automatica` | `M13` | Reposición automática disponible para toda empresa (incluye PyMEs sin `M52`). |
| `POST` | `/api/compras/ordenes/{id}/recibir` | `M13` + `M17` | Recepción conforme: suma stock, actualiza costo, suma deuda, contabiliza y sella `Ed25519`. |
| `GET` / `POST` | `/api/inventario/productos` | `M18` | Catálogo y alta de SKU (inicializa stock en depósito principal). |
| `POST` | `/api/inventario/productos/{id}/precio` | `M18` | Actualización de precio unitario (usado por Dynamic Pricing IA). |
| `GET` | `/api/inventario/existencias` | `M18` | Existencias actuales por producto y depósito. |
| `GET` | `/api/inventario/depositos` | `M18` | Depósitos activos de la empresa. |
| `GET` | `/api/inventario/kardex` | `M18` | Últimos 50 movimientos de stock (compras, ventas, NC, producción). |
| `GET` | `/api/inventario/alertas-stock-bajo` | `M18` + `M54` | Productos por debajo del stock mínimo. |

---

## 8. Finanzas (`/api/finanzas`), RRHH (`/api/rrhh`) y Producción (`/api/produccion`)

| Método | Ruta | Módulos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/finanzas/plan-cuentas` | `M26` | Plan de cuentas contable ordenado por código. |
| `GET` / `POST` | `/api/finanzas/libro-diario` / `/asientos` | `M26` | Libro Diario y alta de asientos manuales validando partida doble y cuentas del tenant. |
| `GET` | `/api/finanzas/libro-diario/export-csv` | `M26` | Exportación CSV del Libro Diario. |
| `GET` / `POST` | `/api/finanzas/tesoreria/movimientos` | `M27` | Flujo de fondos con control anti-duplicado de referencia externa. |
| `POST` | `/api/finanzas/tesoreria/conciliar` | `M28` | Conciliación bancaria estricta (exige mismo signo y coincidencia de importe). |
| `GET` / `POST` | `/api/finanzas/cotizaciones` | `M27` | Gestión de cotizaciones USD (`BNA_OFICIAL`, `MEP`, `CCL`). |
| `GET` | `/api/finanzas/cotizaciones/convertir` | `M27` | Conversor de moneda (`?monto=&moneda=USD&tipoCambio=BNA_OFICIAL`). |
| `GET` / `POST` | `/api/rrhh/empleados` | `M34` | Padrón y alta de legajos. |
| `POST` | `/api/rrhh/liquidar/{empleadoId}` | `M34` + `M35` | Liquidación mensual (`?periodo=YYYY-MM&incluirSac=false`) + sello `Ed25519`. |
| `GET` | `/api/rrhh/liquidaciones` | `M34` + `M35` | Listado de recibos emitidos (filtrable por `?periodo=`). |
| `GET` / `POST` | `/api/rrhh/asistencias` | `M34` + `M36` | Control de asistencias y horas extras. |
| `GET` | `/api/rrhh/libro-sueldos-f931` | `M34` + `M35` | Exportación CSV Libro de Sueldos Digital F.931. |
| `GET` | `/api/produccion/ordenes` | `M40` | Órdenes de fabricación de la empresa. |
| `GET` | `/api/produccion/formulas` | `M40` | Fórmulas/recetas BOM activas. |
| `GET` | `/api/produccion/mrp-sugerencias` | `M40` + `M41` | **Explosión MRP Real:** capacidad fabricable hoy y sugerencias de compra de insumos. |
| `POST` | `/api/produccion/ordenes` | `M40` + `M41` | Lanza orden de producción cargando BOM y costos reales desde BD. |
| `POST` | `/api/produccion/ordenes/{id}/control-calidad` | `M40` + `M44` | Cierra Calidad, descuenta insumos BOM, ingresa terminados al stock y sella `Ed25519`. |

---

## 9. Automatización (`/api/automatizacion`), Portales B2B (`/api/portal`) y Hub Verticales (`/api/verticales`)

| Método | Ruta | Acceso / Módulos | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` / `POST` | `/api/automatizacion/workflows` | `M53` | Reglas Autopilot No-Code con ejecución real de acciones. |
| `GET` / `POST` | `/api/automatizacion/webhooks` | `M61` | Suscripciones HMAC-SHA256 con validación Anti-SSRF. |
| `GET` / `POST` | `/api/automatizacion/outbox` / `/outbox/procesar` | `M61` | Cola Outbox transaccional (envíos HTTP fuera de transacción JDBC). |
| `POST` | `/api/automatizacion/ecommerce/sync` | `M66` | Sincronización omnicanal de catálogo (`?canal=MERCADOLIBRE|TIENDANUBE`). |
| `GET` | `/api/portal/clientes/{doc}/resumen` | `M62` | Preview interno + enlace público firmado con token HMAC. |
| `GET` | `/api/portal/proveedores/{cuit}/resumen` | `M63` | Preview interno + enlace público firmado con token HMAC. |
| `GET` | `/api/portal/publico/cliente/{empId}/{doc}` | **Público (`?token=`)** | Acceso externo para clientes validado por token HMAC-SHA256. |
| `GET` | `/api/portal/publico/proveedor/{empId}/{cuit}` | **Público (`?token=`)** | Acceso externo para proveedores validado por token HMAC-SHA256. |
| `GET` | `/api/verticales/perfil-futurista` | `M01` | Perfil de vertical activa, plan comercial y capacidades habilitadas. |
| `GET` / `POST` | `/api/verticales/proyectos` | `M01` | Proyectos y abonos recurrentes con cálculo de margen en tiempo real. |
| `POST` | `/api/verticales/proyectos/{id}/imputar-horas` | `M01` | Imputación de horas trabajadas y % de avance. |
| `GET` | `/api/verticales/caja-pos` | `M01` | Historial de turnos de Caja POS 3.0. |
| `POST` | `/api/verticales/caja-pos/abrir` | `M01` | Apertura de turno de Caja POS (`?saldoApertura=`). |
| `POST` | `/api/verticales/caja-pos/{id}/cerrar` | `M01` | Cierre y arqueo ciego de caja (`?arqueoDeclarado=`) con cálculo de diferencia. |
| `GET` / `POST` | `/api/verticales/entregas` | `M01` | Hojas de ruta de distribución y despacho. |
| `POST` | `/api/verticales/entregas/{id}/firmar-pod` | `M01` | Firma criptográfica `Ed25519` de Prueba de Entrega (`?receptorDniNombre=`). |
