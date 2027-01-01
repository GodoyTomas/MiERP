package com.godoytomas.mierp.modules.tracking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.security.SecurityThreatMonitorService;
import com.godoytomas.mierp.core.security.TenantContext;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Servicio MiERP GeoTrack Multimodal (v4.7):
 * - Soporta Camión Propio, Camión Contratado (Terceros), Correo/Paquetería, Avión (AWB), Barco (B/L Contenedor) y Multimodal.
 * - Recomendador inteligente de transporte según tipo de producto, peso, urgencia y distancia.
 * - Catálogo de 28 hubs terrestres, aeropuertos y puertos fluviales/marítimos (Argentina, Hidrovía y rutas internacionales).
 * - Cálculo Haversine real (km), firma Ed25519 en entrega y enlace público HMAC-SHA256.
 */
@Service
public class SeguimientoEnvioService {

    private static final List<HubGeografico> HUBS_MULTIMODALES = List.of(
            // Terrestres / Correo / Regionales Argentina
            new HubGeografico("Posadas, Misiones", -27.3671, -55.8961, "TERRESTRE"),
            new HubGeografico("Oberá, Misiones", -27.4871, -55.1199, "TERRESTRE"),
            new HubGeografico("Puerto Iguazú, Misiones", -25.5991, -54.5735, "TERRESTRE"),
            new HubGeografico("Eldorado, Misiones", -26.4084, -54.6246, "TERRESTRE"),
            new HubGeografico("Corrientes, Corrientes", -27.4692, -58.8306, "TERRESTRE"),
            new HubGeografico("Resistencia, Chaco", -27.4514, -58.9867, "TERRESTRE"),
            new HubGeografico("Formosa, Formosa", -26.1849, -58.1731, "TERRESTRE"),
            new HubGeografico("Santa Fe, Santa Fe", -31.6333, -60.7000, "TERRESTRE"),
            new HubGeografico("Rosario, Santa Fe", -32.9442, -60.6505, "TERRESTRE"),
            new HubGeografico("Buenos Aires (CABA)", -34.6037, -58.3816, "TERRESTRE"),
            new HubGeografico("Córdoba, Córdoba", -31.4201, -64.1888, "TERRESTRE"),
            new HubGeografico("Mendoza, Mendoza", -32.8895, -68.8458, "TERRESTRE"),
            new HubGeografico("San Miguel de Tucumán", -26.8083, -65.2176, "TERRESTRE"),
            new HubGeografico("Salta, Salta", -24.7821, -65.4232, "TERRESTRE"),
            new HubGeografico("Mar del Plata, Buenos Aires", -38.0055, -57.5426, "TERRESTRE"),
            new HubGeografico("Neuquén, Neuquén", -38.9516, -68.0591, "TERRESTRE"),
            // Aeropuertos de Carga (Avión)
            new HubGeografico("Aeropuerto Posadas (PSS)", -27.3858, -55.9707, "AEROPUERTO"),
            new HubGeografico("Aeropuerto Ezeiza (EZE), Bs.As.", -34.8222, -58.5358, "AEROPUERTO"),
            new HubGeografico("Aeropuerto Guarulhos (GRU), Brasil", -23.4356, -46.4731, "AEROPUERTO"),
            new HubGeografico("Aeropuerto Miami (MIA), EE.UU.", 25.7959, -80.2870, "AEROPUERTO"),
            new HubGeografico("Aeropuerto Madrid (MAD), España", 40.4983, -3.5676, "AEROPUERTO"),
            // Puertos Fluviales y Marítimos (Barco / Barcaza Hidrovía)
            new HubGeografico("Puerto Posadas (Hidrovía)", -27.3480, -55.8810, "PUERTO"),
            new HubGeografico("Puerto Rosario (Hidrovía)", -32.9587, -60.6250, "PUERTO"),
            new HubGeografico("Puerto Buenos Aires (TRP)", -34.5880, -58.3680, "PUERTO"),
            new HubGeografico("Puerto Montevideo, Uruguay", -34.9011, -56.2120, "PUERTO"),
            new HubGeografico("Puerto Santos, Brasil", -23.9608, -46.3040, "PUERTO"),
            new HubGeografico("Puerto Rotterdam, Países Bajos", 51.9244, 4.4777, "PUERTO"),
            new HubGeografico("Puerto Shanghái, China", 31.2304, 121.4737, "PUERTO")
    );

    private final SeguimientoEnvioRepository envioRepository;
    private final EmpresaRepository empresaRepository;
    private final BovedaCriptograficaService bovedaService;
    private final SecurityThreatMonitorService threatMonitorService;
    private final AntiFraudeService antiFraudeService;
    private final ObjectMapper objectMapper;
    private final String hmacSecret;
    private final String externalApiUrl;
    private final String externalApiKey;

    public SeguimientoEnvioService(SeguimientoEnvioRepository envioRepository,
                                   EmpresaRepository empresaRepository,
                                   BovedaCriptograficaService bovedaService,
                                   SecurityThreatMonitorService threatMonitorService,
                                   AntiFraudeService antiFraudeService,
                                   ObjectMapper objectMapper,
                                   @Value("${mierp.security.jwt-secret:MiERP-Enterprise-2026-SuperSecret-HMAC-SHA256-Key-ChangeInProd}") String hmacSecret,
                                   @Value("${mierp.tracking.external-api-url:}") String externalApiUrl,
                                   @Value("${mierp.tracking.external-api-key:}") String externalApiKey) {
        this.envioRepository = envioRepository;
        this.empresaRepository = empresaRepository;
        this.bovedaService = bovedaService;
        this.threatMonitorService = threatMonitorService;
        this.antiFraudeService = antiFraudeService;
        this.objectMapper = objectMapper;
        this.hmacSecret = hmacSecret;
        this.externalApiUrl = externalApiUrl != null ? externalApiUrl.trim() : "";
        this.externalApiKey = externalApiKey != null ? externalApiKey.trim() : "";
    }

    public List<HubGeografico> listarHubsGeograficos() {
        return HUBS_MULTIMODALES;
    }

    /**
     * Recomendador inteligente de modo de transporte según carga, peso, urgencia y ruta.
     */
    public Map<String, Object> recomendarTransporte(String tipoOperacion, Double pesoKg, boolean urgente,
                                                    String origenCiudad, String destinoCiudad) {
        HubGeografico orig = resolverCoordenadas(origenCiudad, null, null, "Posadas, Misiones");
        HubGeografico dest = resolverCoordenadas(destinoCiudad, null, null, "Buenos Aires (CABA)");
        double distKm = round1(haversineKm(orig.lat(), orig.lng(), dest.lat(), dest.lng()));
        double peso = pesoKg != null && pesoKg > 0 ? pesoKg : 25.0;
        boolean internacional = esInternacional(orig) || esInternacional(dest) || distKm > 2500.0;

        SeguimientoEnvio.ModoTransporte recomendado;
        String motivo;
        String prefijoDoc;

        if (internacional) {
            if (urgente || peso <= 450.0) {
                recomendado = SeguimientoEnvio.ModoTransporte.AVION;
                motivo = "Ruta internacional (" + distKm + " km) con prioridad/peso moderado (" + peso + " kg): el flete aéreo (AWB) minimiza lead time y capital inmovilizado.";
                prefijoDoc = "AWB-";
            } else {
                recomendado = SeguimientoEnvio.ModoTransporte.BARCO;
                motivo = "Carga internacional pesada (" + peso + " kg, " + distKm + " km): el transporte marítimo/fluvial en contenedor (B/L) reduce hasta 70% el costo logístico.";
                prefijoDoc = "BL-";
            }
        } else if (peso <= 35.0) {
            recomendado = SeguimientoEnvio.ModoTransporte.CORREO;
            motivo = "Paquetería liviana (" + peso + " kg): el correo/courier ofrece mejor capilaridad y trazabilidad puerta a puerta.";
            prefijoDoc = "CA-AR-";
        } else if (peso >= 8000.0 && ("PUERTO".equals(orig.tipoHub()) || "PUERTO".equals(dest.tipoHub()))) {
            recomendado = SeguimientoEnvio.ModoTransporte.BARCO;
            motivo = "Carga masiva (" + peso + " kg) conectando puertos de la Hidrovía: barcaza fluvial optimiza el flete por tonelada.";
            prefijoDoc = "BL-HIDRO-";
        } else if (urgente && distKm >= 800.0 && peso <= 800.0) {
            recomendado = SeguimientoEnvio.ModoTransporte.AVION;
            motivo = "Envío urgente de larga distancia (" + distKm + " km): carga aérea doméstica garantiza entrega en 24 hs.";
            prefijoDoc = "AWB-AR-";
        } else if (distKm <= 550.0 && peso <= 6000.0) {
            recomendado = SeguimientoEnvio.ModoTransporte.CAMION_PROPIO;
            motivo = "Ruta regional (" + distKm + " km, " + peso + " kg): usar camión propio de la empresa reduce costo variable y da control total de horarios.";
            prefijoDoc = "RTO-FP-";
        } else {
            recomendado = SeguimientoEnvio.ModoTransporte.CAMION_TERCERO;
            motivo = "Larga distancia nacional (" + distKm + " km, " + peso + " kg): conviene camión contratado/tercero con carta de porte para evitar retorno vacío de flota propia.";
            prefijoDoc = "CP-TER-";
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("modoRecomendado", recomendado.name());
        out.put("distanciaEstimadaKm", distKm);
        out.put("esInternacional", internacional);
        out.put("prefijoCodigoSugerido", prefijoDoc);
        out.put("motivo", motivo);
        return out;
    }

    public List<Map<String, Object>> listarEnvios(Long empresaId, String tipoFiltro, String modoFiltro, String busqueda) {
        List<SeguimientoEnvio> todos = envioRepository.findByEmpresaIdOrderByFechaUltimaActualizacionDesc(empresaId);
        String q = busqueda != null ? busqueda.trim().toLowerCase(Locale.ROOT) : "";
        String tipoNorm = tipoFiltro != null ? tipoFiltro.trim().toUpperCase(Locale.ROOT) : "TODOS";
        String modoNorm = modoFiltro != null ? modoFiltro.trim().toUpperCase(Locale.ROOT) : "TODOS";

        return todos.stream()
                .filter(e -> "TODOS".equals(tipoNorm) || e.getTipoOperacion().name().equals(tipoNorm))
                .filter(e -> "TODOS".equals(modoNorm)
                        || (e.getModoTransporte() != null && e.getModoTransporte().name().equals(modoNorm)))
                .filter(e -> q.isEmpty()
                        || containsIgnoreCase(e.getCodigoInterno(), q)
                        || containsIgnoreCase(e.getCodigoCorreo(), q)
                        || containsIgnoreCase(e.getReferenciaOperacion(), q)
                        || containsIgnoreCase(e.getContraparteNombre(), q)
                        || containsIgnoreCase(e.getUbicacionActual(), q)
                        || containsIgnoreCase(e.getCorreoOperador(), q)
                        || containsIgnoreCase(e.getIdentificadorVehiculo(), q)
                        || containsIgnoreCase(e.getChoferOOperador(), q)
                        || containsIgnoreCase(e.getDescripcionCarga(), q))
                .map(this::mapearEnvioConEnlace)
                .toList();
    }

    public Map<String, Object> buscarPorCodigo(Long empresaId, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Ingresá un código de correo/AWB/B-L o código interno MiERP.");
        }
        String clean = codigo.trim();
        SeguimientoEnvio envio = envioRepository.findByEmpresaIdAndCodigoInternoIgnoreCase(empresaId, clean)
                .or(() -> envioRepository.findByEmpresaIdAndCodigoCorreoIgnoreCase(empresaId, clean))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró ningún envío con código interno o de correo/guía: " + clean));
        return mapearEnvioConEnlace(envio);
    }

    @Transactional
    public Map<String, Object> crearSeguimiento(Long empresaId, CrearEnvioRequest req) {
        if (req == null) throw new IllegalArgumentException("Datos de envío obligatorios.");
        if (req.codigoCorreo() == null || req.codigoCorreo().isBlank()) {
            throw new IllegalArgumentException("El código de seguimiento (correo, carta de porte, AWB, B/L o remito) es obligatorio.");
        }
        if (req.contraparteNombre() == null || req.contraparteNombre().isBlank()) {
            throw new IllegalArgumentException("Indicá el cliente (Venta) o proveedor (Compra).");
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        SeguimientoEnvio.TipoOperacion tipo = "COMPRA".equalsIgnoreCase(req.tipoOperacion())
                ? SeguimientoEnvio.TipoOperacion.COMPRA : SeguimientoEnvio.TipoOperacion.VENTA;
        SeguimientoEnvio.ModoTransporte modo = resolverModo(req.modoTransporte(), req.correoOperador());

        HubGeografico orig = resolverCoordenadas(req.origenCiudad(), req.origenLat(), req.origenLng(), "Posadas, Misiones");
        HubGeografico dest = resolverCoordenadas(req.destinoCiudad(), req.destinoLat(), req.destinoLng(), "Buenos Aires (CABA)");

        double distTotal = round1(haversineKm(orig.lat(), orig.lng(), dest.lat(), dest.lng()));
        String codigoInterno = generarCodigoInternoUnico(tipo, modo);
        String operador = (req.correoOperador() != null && !req.correoOperador().isBlank())
                ? req.correoOperador().trim().toUpperCase(Locale.ROOT)
                : operadorDefaultPorModo(modo);
        String urlSegura = sanitizarUrlExterna(req.urlSeguimientoCorreo());

        SeguimientoEnvio.EstadoEnvio estadoIni = resolverEstado(req.estadoInicial(), SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO);
        int progresoIni = estadoIni == SeguimientoEnvio.EstadoEnvio.PREPARANDO ? 10
                : (estadoIni == SeguimientoEnvio.EstadoEnvio.ENTREGADO ? 100 : 20);

        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        SeguimientoEnvio envio = SeguimientoEnvio.builder()
                .id(null)
                .empresa(empresa)
                .codigoInterno(codigoInterno)
                .codigoCorreo(trunc(req.codigoCorreo().trim().toUpperCase(Locale.ROOT), 80))
                .tipoOperacion(tipo)
                .modoTransporte(modo)
                .operacionId(req.operacionId())
                .referenciaOperacion(trunc(req.referenciaOperacion() != null ? req.referenciaOperacion().trim() : "", 80))
                .contraparteNombre(trunc(req.contraparteNombre().trim(), 140))
                .correoOperador(trunc(operador, 40))
                .identificadorVehiculo(trunc(req.identificadorVehiculo() != null ? req.identificadorVehiculo().trim() : "", 80))
                .choferOOperador(trunc(req.choferOOperador() != null ? req.choferOOperador().trim() : "", 120))
                .descripcionCarga(trunc(req.descripcionCarga() != null ? req.descripcionCarga().trim() : "", 180))
                .pesoKg(req.pesoKg() != null && Double.isFinite(req.pesoKg()) && req.pesoKg() >= 0 ? req.pesoKg() : null)
                .volumenM3(req.volumenM3() != null && Double.isFinite(req.volumenM3()) && req.volumenM3() >= 0 ? req.volumenM3() : null)
                .urlSeguimientoCorreo(urlSegura)
                .origenCiudad(orig.nombre())
                .origenLat(orig.lat())
                .origenLng(orig.lng())
                .destinoCiudad(dest.nombre())
                .destinoLat(dest.lat())
                .destinoLng(dest.lng())
                .ubicacionActual(orig.nombre())
                .latitudActual(orig.lat())
                .longitudActual(orig.lng())
                .distanciaTotalKm(distTotal)
                .distanciaRestanteKm(estadoIni == SeguimientoEnvio.EstadoEnvio.ENTREGADO ? 0.0 : distTotal)
                .progresoPct(progresoIni)
                .estado(estadoIni)
                .fechaEstimadaEntrega(req.fechaEstimadaEntrega() != null ? req.fechaEstimadaEntrega() : LocalDate.now().plusDays(4))
                .fechaCreacion(ahora)
                .fechaUltimaActualizacion(ahora)
                .build();

        String vehInfo = (envio.getIdentificadorVehiculo() != null && !envio.getIdentificadorVehiculo().isBlank())
                ? " · Vehículo/Unidad: " + envio.getIdentificadorVehiculo() : "";
        EventoSeguimientoEnvio hitoInicial = EventoSeguimientoEnvio.builder()
                .seguimiento(envio)
                .ubicacion(orig.nombre())
                .latitud(orig.lat())
                .longitud(orig.lng())
                .estado(estadoIni)
                .descripcion("Envío " + modo.name() + " registrado (" + codigoInterno + ") · " + operador + " [" + envio.getCodigoCorreo() + "]" + vehInfo + ".")
                .usuarioRegistro(TenantContext.getUsuarioActual())
                .fechaHora(ahora)
                .build();
        envio.getEventos().add(hitoInicial);

        SeguimientoEnvio guardado = envioRepository.save(envio);
        return mapearEnvioConEnlace(guardado);
    }

    @Transactional
    public Map<String, Object> registrarHitoUbicacion(Long empresaId, Long envioId, RegistrarHitoRequest req) {
        if (req == null) throw new IllegalArgumentException("Datos de ubicación obligatorios.");

        SeguimientoEnvio envio = envioRepository.findById(envioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguimiento no encontrado: #" + envioId));
        if (!envio.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El envío no pertenece a la empresa activa.");
        }

        SeguimientoEnvio.EstadoEnvio nuevoEstado = resolverEstado(req.estado(), SeguimientoEnvio.EstadoEnvio.EN_TRANSITO);
        HubGeografico pos;
        if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO
                && (req.latitud() == null || req.longitud() == null)
                && (req.ubicacion() == null || req.ubicacion().isBlank())) {
            pos = new HubGeografico(envio.getDestinoCiudad(), envio.getDestinoLat(), envio.getDestinoLng(), "TERRESTRE");
        } else {
            pos = resolverCoordenadas(req.ubicacion(), req.latitud(), req.longitud(), envio.getUbicacionActual());
        }

        double distRestante = nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO
                ? 0.0
                : round1(haversineKm(pos.lat(), pos.lng(), envio.getDestinoLat(), envio.getDestinoLng()));

        int progreso;
        if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO) {
            progreso = 100;
        } else if (envio.getDistanciaTotalKm() > 1.0) {
            double ratio = Math.max(0.0, Math.min(0.95, 1.0 - (distRestante / envio.getDistanciaTotalKm())));
            progreso = Math.max(envio.getProgresoPct(), (int) Math.round(15 + ratio * 80));
        } else {
            progreso = nuevoEstado == SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA ? 85 : 55;
        }

        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        envio.setUbicacionActual(pos.nombre());
        envio.setLatitudActual(pos.lat());
        envio.setLongitudActual(pos.lng());
        envio.setDistanciaRestanteKm(distRestante);
        envio.setProgresoPct(progreso);
        envio.setEstado(nuevoEstado);
        envio.setFuenteUltimaSenal("OPERADOR_MANUAL");
        envio.setUltimaTelemetriaFecha(ahora);
        envio.setFechaUltimaActualizacion(ahora);

        if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO) {
            String rec = (req.receptorNombreDni() != null && !req.receptorNombreDni().isBlank())
                    ? trunc(req.receptorNombreDni().trim(), 120) : "Receptor verificado en destino";
            envio.setReceptorNombreDni(rec);
            String payload = empresaId + "|TRACK_POD|" + envio.getCodigoInterno() + "|" + envio.getCodigoCorreo()
                    + "|" + rec + "|" + ahora;
            envio.setFirmaEntregaEd25519(bovedaService.firmarEd25519(payload));
        }

        String desc = (req.descripcion() != null && !req.descripcion().isBlank())
                ? trunc(req.descripcion().trim(), 320)
                : "Actualización de ubicación en " + pos.nombre() + " (" + nuevoEstado + ").";

        envio.getEventos().add(EventoSeguimientoEnvio.builder()
                .seguimiento(envio)
                .ubicacion(pos.nombre())
                .latitud(pos.lat())
                .longitud(pos.lng())
                .estado(nuevoEstado)
                .descripcion(desc)
                .usuarioRegistro(TenantContext.getUsuarioActual())
                .fechaHora(ahora)
                .build());

        SeguimientoEnvio actualizado = envioRepository.save(envio);
        return mapearEnvioConEnlace(actualizado);
    }

    public Map<String, Object> consultarPublicoVerificado(String codigoInterno, String token) {
        if (codigoInterno == null || codigoInterno.isBlank() || token == null || token.isBlank()) {
            throw new IllegalArgumentException("Código de seguimiento y token HMAC obligatorios.");
        }
        SeguimientoEnvio envio = envioRepository.findByCodigoInternoIgnoreCase(codigoInterno.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Código de seguimiento no encontrado."));

        String esperado = generarTokenPublico(envio.getEmpresa().getId(), envio.getCodigoInterno());
        boolean valido = MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                token.trim().getBytes(StandardCharsets.UTF_8)
        );
        if (!valido) {
            throw new SecurityException("Token de seguimiento público inválido o adulterado.");
        }

        Map<String, Object> pub = new LinkedHashMap<>();
        pub.put("verificadoHmac", true);
        pub.put("empresaEmisora", envio.getEmpresa().getRazonSocial());
        pub.put("codigoInterno", envio.getCodigoInterno());
        pub.put("codigoCorreo", envio.getCodigoCorreo());
        pub.put("correoOperador", envio.getCorreoOperador());
        pub.put("modoTransporte", envio.getModoTransporte() != null ? envio.getModoTransporte().name() : "CORREO");
        pub.put("identificadorVehiculo", envio.getIdentificadorVehiculo());
        pub.put("tipoOperacion", envio.getTipoOperacion().name());
        pub.put("estado", envio.getEstado().name());
        pub.put("progresoPct", envio.getProgresoPct());
        pub.put("origenCiudad", envio.getOrigenCiudad());
        pub.put("destinoCiudad", envio.getDestinoCiudad());
        pub.put("ubicacionActual", envio.getUbicacionActual());
        pub.put("latitudActual", envio.getLatitudActual());
        pub.put("longitudActual", envio.getLongitudActual());
        pub.put("distanciaRestanteKm", envio.getDistanciaRestanteKm());
        pub.put("fechaEstimadaEntrega", envio.getFechaEstimadaEntrega());
        pub.put("firmaEntregaEd25519", envio.getFirmaEntregaEd25519());
        pub.put("eventos", envio.getEventos());
        return pub;
    }

    // =========================================================================
    // MODO CHOFER MÓVIL EN VIVO, TELEMETRÍA GPS (TRACCAR/OSMAND) Y WEBHOOKS (v4.8)
    // =========================================================================
    public Map<String, Object> obtenerConfigIntegracionTelemetria(Long empresaId) {
        String claveEmpresa = generarClaveTelemetriaTenant(empresaId);
        boolean apiExternaActiva = !externalApiUrl.isBlank() && !externalApiKey.isBlank();

        Map<String, Object> cfg = new LinkedHashMap<>();
        cfg.put("empresaId", empresaId);
        cfg.put("claveIntegracionHmac", claveEmpresa);
        cfg.put("urlTelemetriaGpsJson", "/api/seguimiento/telemetria-gps");
        cfg.put("urlTraccarOsmAndPlantilla",
                "/api/seguimiento/telemetria-gps?empresaId=" + empresaId
                        + "&token=" + claveEmpresa
                        + "&id={PATENTE_O_CODIGO}&lat={lat}&lon={lon}&speed={speed}&batt={batt}");
        cfg.put("urlWebhookOperador", "/api/seguimiento/webhook-operador/" + empresaId);
        cfg.put("headerAutenticacion", "X-GeoTrack-Key: " + claveEmpresa);
        cfg.put("apiExternaConfigurada", apiExternaActiva);
        cfg.put("apiExternaHost", apiExternaActiva ? extraerHostSeguro(externalApiUrl) : null);
        cfg.put("notaApiExterna", apiExternaActiva
                ? "Conector API externa activo (listo para sincronizar correos/AWB/AIS)."
                : "Para consultar automáticamente correos/aviones/barcos vía API paga (ej. 17TRACK, AfterShip, Correo Argentino, AIS), configurá mierp.tracking.external-api-url y mierp.tracking.external-api-key en application-secret.properties o enviá eventos al Webhook.");
        return cfg;
    }

    public Map<String, Object> consultarViajeChofer(String codigoInterno, String tokenChofer) {
        SeguimientoEnvio envio = validarYRecuperarEnvioChofer(codigoInterno, tokenChofer);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("autorizadoChofer", true);
        out.put("empresa", envio.getEmpresa().getRazonSocial());
        out.put("codigoInterno", envio.getCodigoInterno());
        out.put("codigoCorreo", envio.getCodigoCorreo());
        out.put("modoTransporte", envio.getModoTransporte() != null ? envio.getModoTransporte().name() : "CORREO");
        out.put("tipoOperacion", envio.getTipoOperacion().name());
        out.put("contraparteNombre", envio.getContraparteNombre());
        out.put("identificadorVehiculo", envio.getIdentificadorVehiculo());
        out.put("choferOOperador", envio.getChoferOOperador());
        out.put("descripcionCarga", envio.getDescripcionCarga());
        out.put("pesoKg", envio.getPesoKg());
        out.put("origenCiudad", envio.getOrigenCiudad());
        out.put("destinoCiudad", envio.getDestinoCiudad());
        out.put("ubicacionActual", envio.getUbicacionActual());
        out.put("latitudActual", envio.getLatitudActual());
        out.put("longitudActual", envio.getLongitudActual());
        out.put("distanciaTotalKm", envio.getDistanciaTotalKm());
        out.put("distanciaRestanteKm", envio.getDistanciaRestanteKm());
        out.put("progresoPct", envio.getProgresoPct());
        out.put("estado", envio.getEstado().name());
        out.put("velocidadKmh", envio.getVelocidadKmh());
        out.put("bateriaPct", envio.getBateriaPct());
        out.put("fuenteUltimaSenal", envio.getFuenteUltimaSenal());
        out.put("ultimaTelemetriaFecha", envio.getUltimaTelemetriaFecha());
        out.put("firmaEntregaEd25519", envio.getFirmaEntregaEd25519());
        return out;
    }

    @Transactional
    public Map<String, Object> recibirPingChofer(String codigoInterno, String tokenChofer, TelemetriaGpsRequest req) {
        if (req == null) throw new IllegalArgumentException("Datos GPS obligatorios.");
        SeguimientoEnvio envio = validarYRecuperarEnvioChofer(codigoInterno, tokenChofer);
        verificarModoBunkerActivo(envio.getEmpresa().getId());

        SeguimientoEnvio actualizado = aplicarActualizacionTelemetria(
                envio,
                req.lat(), req.lng(),
                req.velocidadKmh(), req.bateriaPct(), req.precisionGpsM(),
                req.ubicacion(), req.estado(), req.descripcion(), req.receptorNombreDni(),
                "CHOFER_MOVIL_GPS",
                envio.getChoferOOperador() != null && !envio.getChoferOOperador().isBlank()
                        ? "CHOFER:" + envio.getChoferOOperador() : "APP_CHOFER"
        );
        return construirRespuestaTelemetria(actualizado, "CHOFER_MOVIL_GPS");
    }

    @Transactional
    public Map<String, Object> recibirTelemetriaGps(Long empresaIdOpt, String idDispositivoOCodigo,
                                                    Double lat, Double lng, Double speedKmh, Integer battPct,
                                                    Double accuracyM, String ubicacion, String estado,
                                                    String descripcion, String tokenOClave) {
        if (idDispositivoOCodigo == null || idDispositivoOCodigo.isBlank()) {
            throw new IllegalArgumentException("Indicá el código interno, código de seguimiento o patente/vehículo (parámetro id).");
        }
        if (tokenOClave == null || tokenOClave.isBlank()) {
            throw new SecurityException("Token de chofer o clave X-GeoTrack-Key obligatoria para telemetría GPS.");
        }
        if (lat == null || lng == null) {
            throw new IllegalArgumentException("Latitud y longitud GPS son obligatorias.");
        }
        validarCoord(lat, lng);

        String idClean = idDispositivoOCodigo.trim();
        SeguimientoEnvio envio = null;

        // Opción 1: Autenticación con clave de empresa (Traccar / OsmAnd / rastreador satelital de flota)
        if (empresaIdOpt != null) {
            if (verificarClaveTelemetriaTenant(empresaIdOpt, tokenOClave)) {
                envio = envioRepository.findByEmpresaIdAndCodigoInternoIgnoreCase(empresaIdOpt, idClean)
                        .or(() -> envioRepository.findByEmpresaIdAndCodigoCorreoIgnoreCase(empresaIdOpt, idClean))
                        .or(() -> envioRepository.findFirstByEmpresaIdAndIdentificadorVehiculoContainingIgnoreCaseOrderByFechaUltimaActualizacionDesc(empresaIdOpt, idClean))
                        .orElseThrow(() -> new RecursoNoEncontradoException(
                                "No existe envío activo para id/patente '" + idClean + "' en empresa #" + empresaIdOpt));
            }
        }

        // Opción 2: Autenticación con token firmado individual del envío (tokenChofer)
        if (envio == null) {
            Optional<SeguimientoEnvio> cand = envioRepository.findByCodigoInternoIgnoreCase(idClean);
            if (cand.isPresent() && verificarTokenChofer(cand.get().getEmpresa().getId(), cand.get().getCodigoInterno(), tokenOClave)) {
                envio = cand.get();
            }
        }

        if (envio == null) {
            throw new SecurityException("Clave de telemetría GPS o token de chofer inválido.");
        }

        verificarModoBunkerActivo(envio.getEmpresa().getId());
        SeguimientoEnvio actualizado = aplicarActualizacionTelemetria(
                envio, lat, lng, speedKmh, battPct, accuracyM,
                ubicacion, estado, descripcion, null,
                "TELEMETRIA_GPS", "TRACKER:" + trunc(idClean, 40)
        );
        return construirRespuestaTelemetria(actualizado, "TELEMETRIA_GPS");
    }

    @Transactional
    public Map<String, Object> recibirWebhookOperadorExterno(Long empresaId, String claveHeader, String claveQuery,
                                                             WebhookOperadorRequest req) {
        if (req == null) throw new IllegalArgumentException("Payload de webhook obligatorio.");
        String clave = (claveHeader != null && !claveHeader.isBlank()) ? claveHeader.trim()
                : (claveQuery != null ? claveQuery.trim() : "");
        if (!verificarClaveTelemetriaTenant(empresaId, clave)) {
            throw new SecurityException("Clave HMAC de webhook de operador inválida (X-GeoTrack-Key).");
        }
        verificarModoBunkerActivo(empresaId);

        String codBusq = req.codigoCorreo() != null && !req.codigoCorreo().isBlank()
                ? req.codigoCorreo().trim()
                : (req.codigoInterno() != null ? req.codigoInterno().trim() : "");
        if (codBusq.isBlank()) {
            throw new IllegalArgumentException("El webhook debe incluir codigoCorreo (o codigoInterno).");
        }

        SeguimientoEnvio envio = envioRepository.findByEmpresaIdAndCodigoCorreoIgnoreCase(empresaId, codBusq)
                .or(() -> envioRepository.findByEmpresaIdAndCodigoInternoIgnoreCase(empresaId, codBusq))
                .orElseThrow(() -> new RecursoNoEncontradoException("Envío no encontrado para tracking: " + codBusq));

        String estadoNorm = normalizarEstadoExterno(req.estado());
        Double lat = req.lat();
        Double lng = req.lng();
        String ubic = req.ubicacion();
        if ((lat == null || lng == null) && ubic != null && !ubic.isBlank()) {
            HubGeografico hub = resolverCoordenadas(ubic, null, null, envio.getUbicacionActual());
            lat = hub.lat();
            lng = hub.lng();
            ubic = hub.nombre();
        } else if (lat == null || lng == null) {
            lat = "ENTREGADO".equals(estadoNorm) ? envio.getDestinoLat() : envio.getLatitudActual();
            lng = "ENTREGADO".equals(estadoNorm) ? envio.getDestinoLng() : envio.getLongitudActual();
            if (ubic == null || ubic.isBlank()) {
                ubic = "ENTREGADO".equals(estadoNorm) ? envio.getDestinoCiudad() : envio.getUbicacionActual();
            }
        }

        String operador = req.operador() != null && !req.operador().isBlank()
                ? req.operador().trim().toUpperCase(Locale.ROOT) : envio.getCorreoOperador();
        String desc = req.descripcion() != null && !req.descripcion().isBlank()
                ? "[" + operador + " Webhook] " + req.descripcion().trim()
                : "Actualización automática recibida desde webhook de " + operador + ".";

        SeguimientoEnvio actualizado = aplicarActualizacionTelemetria(
                envio, lat, lng, null, null, null,
                ubic, estadoNorm, desc, req.receptorNombreDni(),
                "WEBHOOK_OPERADOR", "WEBHOOK:" + trunc(operador, 40)
        );
        return construirRespuestaTelemetria(actualizado, "WEBHOOK_OPERADOR");
    }

    @Transactional
    public Map<String, Object> sincronizarConApiExterna(Long empresaId, Long envioId) {
        SeguimientoEnvio envio = envioRepository.findById(envioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguimiento no encontrado: #" + envioId));
        if (!envio.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El envío no pertenece a la empresa activa.");
        }

        if (externalApiUrl.isBlank() || externalApiKey.isBlank()) {
            Map<String, Object> cfg = obtenerConfigIntegracionTelemetria(empresaId);
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("sincronizado", false);
            out.put("configurado", false);
            out.put("mensaje", "No hay API Key paga de proveedor externo configurada todavía. Podés actualizar en vivo usando el Modo Chofer Móvil, Traccar/OsmAnd GPS o enviando eventos al Webhook de tu empresa.");
            out.put("urlModoChofer", "/chofer.html?codigo=" + envio.getCodigoInterno() + "&token=" + generarTokenChofer(empresaId, envio.getCodigoInterno()));
            out.put("urlWebhookEmpresa", cfg.get("urlWebhookOperador"));
            out.put("headerAutenticacion", cfg.get("headerAutenticacion"));
            return out;
        }

        antiFraudeService.validarUrlWebhookSegura(empresaId, externalApiUrl);
        String sep = externalApiUrl.contains("?") ? "&" : "?";
        String fullUrl = externalApiUrl + sep
                + "tracking=" + URLEncoder.encode(envio.getCodigoCorreo(), StandardCharsets.UTF_8)
                + "&carrier=" + URLEncoder.encode(envio.getCorreoOperador(), StandardCharsets.UTF_8);

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(6))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();
            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create(fullUrl))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + externalApiKey)
                    .header("X-API-Key", externalApiKey)
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(httpReq, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                throw new IllegalStateException("El proveedor externo respondió HTTP " + resp.statusCode());
            }

            JsonNode root = objectMapper.readTree(resp.body());
            String ubic = root.path("ubicacion").asText(root.path("location").asText(""));
            String est = normalizarEstadoExterno(root.path("estado").asText(root.path("status").asText("EN_TRANSITO")));
            String desc = root.path("descripcion").asText(root.path("message").asText("Sincronizado automáticamente con API externa."));
            Double lat = root.has("lat") && root.get("lat").isNumber() ? root.get("lat").asDouble() : null;
            Double lng = root.has("lng") && root.get("lng").isNumber() ? root.get("lng").asDouble()
                    : (root.has("lon") && root.get("lon").isNumber() ? root.get("lon").asDouble() : null);

            if (lat == null || lng == null) {
                HubGeografico h = resolverCoordenadas(ubic, null, null, envio.getUbicacionActual());
                lat = h.lat();
                lng = h.lng();
                if (ubic.isBlank()) ubic = h.nombre();
            }

            SeguimientoEnvio act = aplicarActualizacionTelemetria(
                    envio, lat, lng, null, null, null,
                    ubic, est, desc, null, "API_EXTERNA", "SYNC_API"
            );
            Map<String, Object> out = construirRespuestaTelemetria(act, "API_EXTERNA");
            out.put("sincronizado", true);
            out.put("configurado", true);
            return out;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo sincronizar con la API externa: " + ex.getMessage());
        }
    }

    private SeguimientoEnvio aplicarActualizacionTelemetria(SeguimientoEnvio envio,
                                                            Double lat, Double lng,
                                                            Double speedKmh, Integer battPct, Double accuracyM,
                                                            String ubicacionRaw, String estadoRaw,
                                                            String descripcionRaw, String receptorRaw,
                                                            String fuente, String actor) {
        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        SeguimientoEnvio.EstadoEnvio nuevoEstado = estadoRaw != null && !estadoRaw.isBlank()
                ? resolverEstado(estadoRaw, envio.getEstado())
                : (envio.getEstado() == SeguimientoEnvio.EstadoEnvio.PREPARANDO || envio.getEstado() == SeguimientoEnvio.EstadoEnvio.DESPACHADO_CORREO
                ? SeguimientoEnvio.EstadoEnvio.EN_TRANSITO : envio.getEstado());

        double latFinal = lat != null ? lat : (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO ? envio.getDestinoLat() : envio.getLatitudActual());
        double lngFinal = lng != null ? lng : (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO ? envio.getDestinoLng() : envio.getLongitudActual());
        validarCoord(latFinal, lngFinal);

        String ubicFinal;
        if (ubicacionRaw != null && !ubicacionRaw.isBlank()) {
            ubicFinal = trunc(ubicacionRaw.trim(), 140);
        } else if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO) {
            ubicFinal = envio.getDestinoCiudad();
        } else {
            ubicFinal = resolverEtiquetaCercana(latFinal, lngFinal);
        }

        double distRestante = nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO
                ? 0.0
                : round1(haversineKm(latFinal, lngFinal, envio.getDestinoLat(), envio.getDestinoLng()));

        int progreso;
        if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO) {
            progreso = 100;
        } else if (envio.getDistanciaTotalKm() > 1.0) {
            double ratio = Math.max(0.0, Math.min(0.96, 1.0 - (distRestante / envio.getDistanciaTotalKm())));
            progreso = Math.max(10, (int) Math.round(15 + ratio * 80));
        } else {
            progreso = nuevoEstado == SeguimientoEnvio.EstadoEnvio.EN_DISTRIBUCION_ULTIMA_MILLA ? 85 : 55;
        }

        boolean cambioEstado = envio.getEstado() != nuevoEstado;
        boolean tieneNota = descripcionRaw != null && !descripcionRaw.isBlank();
        EventoSeguimientoEnvio ultimoEv = envio.getEventos().isEmpty() ? null : envio.getEventos().get(envio.getEventos().size() - 1);
        double distDesdeUltimo = ultimoEv == null ? 999.0 : haversineKm(ultimoEv.getLatitud(), ultimoEv.getLongitud(), latFinal, lngFinal);
        boolean pasoTiempo = ultimoEv == null || ultimoEv.getFechaHora() == null
                || ChronoUnit.MINUTES.between(ultimoEv.getFechaHora(), ahora) >= 10;

        envio.setUbicacionActual(ubicFinal);
        envio.setLatitudActual(latFinal);
        envio.setLongitudActual(lngFinal);
        envio.setDistanciaRestanteKm(distRestante);
        envio.setProgresoPct(progreso);
        envio.setEstado(nuevoEstado);
        envio.setFuenteUltimaSenal(trunc(fuente, 40));
        envio.setUltimaTelemetriaFecha(ahora);
        envio.setFechaUltimaActualizacion(ahora);
        if (speedKmh != null && Double.isFinite(speedKmh) && speedKmh >= 0 && speedKmh <= 1200) {
            envio.setVelocidadKmh(round1(speedKmh));
        }
        if (battPct != null && battPct >= 0 && battPct <= 100) {
            envio.setBateriaPct(battPct);
        }
        if (accuracyM != null && Double.isFinite(accuracyM) && accuracyM >= 0) {
            envio.setPrecisionGpsM(round1(accuracyM));
        }

        if (nuevoEstado == SeguimientoEnvio.EstadoEnvio.ENTREGADO) {
            String rec = (receptorRaw != null && !receptorRaw.isBlank())
                    ? trunc(receptorRaw.trim(), 120) : "Receptor verificado en destino";
            envio.setReceptorNombreDni(rec);
            String payload = envio.getEmpresa().getId() + "|TRACK_POD|" + envio.getCodigoInterno() + "|"
                    + envio.getCodigoCorreo() + "|" + rec + "|" + ahora;
            envio.setFirmaEntregaEd25519(bovedaService.firmarEd25519(payload));
        }

        // Registrar hito en timeline si cambió estado, se movió >= 2 km, pasaron >= 10 min o trae nota explícita
        if (cambioEstado || distDesdeUltimo >= 2.0 || pasoTiempo || tieneNota) {
            String speedInfo = envio.getVelocidadKmh() != null ? " · " + envio.getVelocidadKmh() + " km/h" : "";
            String desc = tieneNota
                    ? trunc(descripcionRaw.trim(), 320)
                    : "Posición GPS en vivo (" + fuente + ") en " + ubicFinal + speedInfo + ".";
            envio.getEventos().add(EventoSeguimientoEnvio.builder()
                    .seguimiento(envio)
                    .ubicacion(ubicFinal)
                    .latitud(latFinal)
                    .longitud(lngFinal)
                    .estado(nuevoEstado)
                    .descripcion(desc)
                    .usuarioRegistro(trunc(actor, 100))
                    .fechaHora(ahora)
                    .build());
        }

        return envioRepository.save(envio);
    }

    private Map<String, Object> construirRespuestaTelemetria(SeguimientoEnvio e, String fuente) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("ok", true);
        r.put("fuente", fuente);
        r.put("codigoInterno", e.getCodigoInterno());
        r.put("estado", e.getEstado().name());
        r.put("ubicacionActual", e.getUbicacionActual());
        r.put("latitudActual", e.getLatitudActual());
        r.put("longitudActual", e.getLongitudActual());
        r.put("distanciaRestanteKm", e.getDistanciaRestanteKm());
        r.put("progresoPct", e.getProgresoPct());
        r.put("velocidadKmh", e.getVelocidadKmh());
        r.put("bateriaPct", e.getBateriaPct());
        r.put("ultimaTelemetriaFecha", e.getUltimaTelemetriaFecha());
        r.put("firmaEntregaEd25519", e.getFirmaEntregaEd25519());
        return r;
    }

    private SeguimientoEnvio validarYRecuperarEnvioChofer(String codigoInterno, String tokenChofer) {
        if (codigoInterno == null || codigoInterno.isBlank() || tokenChofer == null || tokenChofer.isBlank()) {
            throw new SecurityException("Código de viaje y token firmado de chofer obligatorios.");
        }
        SeguimientoEnvio envio = envioRepository.findByCodigoInternoIgnoreCase(codigoInterno.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Viaje no encontrado: " + codigoInterno));
        if (!verificarTokenChofer(envio.getEmpresa().getId(), envio.getCodigoInterno(), tokenChofer)) {
            throw new SecurityException("Token de chofer inválido o adulterado.");
        }
        return envio;
    }

    private void verificarModoBunkerActivo(Long empresaId) {
        if (threatMonitorService.estaEnModoBunker(empresaId)) {
            throw new SecurityException("MODO BÚNKER ACTIVO: actualizaciones de telemetría temporalmente congeladas.");
        }
    }

    private String resolverEtiquetaCercana(double lat, double lng) {
        HubGeografico masCercano = null;
        double minKm = Double.MAX_VALUE;
        for (HubGeografico h : HUBS_MULTIMODALES) {
            double d = haversineKm(lat, lng, h.lat(), h.lng());
            if (d < minKm) {
                minKm = d;
                masCercano = h;
            }
        }
        if (masCercano != null && minKm <= 22.0) {
            return minKm <= 5.0 ? masCercano.nombre() + " (GPS)" : "Cerca de " + masCercano.nombre() + " (" + round1(minKm) + " km)";
        }
        return "En ruta GPS (" + round2(lat) + ", " + round2(lng) + ")";
    }

    private String normalizarEstadoExterno(String raw) {
        if (raw == null || raw.isBlank()) return "EN_TRANSITO";
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if (u.contains("OUT_FOR") || u.contains("LAST_MILE") || u.contains("REPARTO") || u.contains("DISTRIB")) {
            return "EN_DISTRIBUCION_ULTIMA_MILLA";
        }
        if (u.contains("DELIVER") || u.contains("ENTREG")) return "ENTREGADO";
        if (u.contains("DELAY") || u.contains("EXCEP") || u.contains("DEMOR") || u.contains("HOLD")) return "DEMORADO";
        if (u.contains("PICKUP") || u.contains("DESPACH") || u.contains("DISPATCH")) return "DESPACHADO_CORREO";
        if (u.contains("PREP") || u.contains("INFO_REC")) return "PREPARANDO";
        return "EN_TRANSITO";
    }

    private String extraerHostSeguro(String url) {
        try {
            return URI.create(url).getHost();
        } catch (Exception ex) {
            return "configurado";
        }
    }

    // =========================================================================
    // HELPERS GEOGRÁFICOS, MODALES Y CRIPTOGRÁFICOS
    // =========================================================================
    private Map<String, Object> mapearEnvioConEnlace(SeguimientoEnvio e) {
        String tokenPub = generarTokenPublico(e.getEmpresa().getId(), e.getCodigoInterno());
        String tokenChofer = generarTokenChofer(e.getEmpresa().getId(), e.getCodigoInterno());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("codigoInterno", e.getCodigoInterno());
        m.put("codigoCorreo", e.getCodigoCorreo());
        m.put("tipoOperacion", e.getTipoOperacion().name());
        m.put("modoTransporte", e.getModoTransporte() != null ? e.getModoTransporte().name() : "CORREO");
        m.put("operacionId", e.getOperacionId());
        m.put("referenciaOperacion", e.getReferenciaOperacion());
        m.put("contraparteNombre", e.getContraparteNombre());
        m.put("correoOperador", e.getCorreoOperador());
        m.put("identificadorVehiculo", e.getIdentificadorVehiculo());
        m.put("choferOOperador", e.getChoferOOperador());
        m.put("descripcionCarga", e.getDescripcionCarga());
        m.put("pesoKg", e.getPesoKg());
        m.put("volumenM3", e.getVolumenM3());
        m.put("velocidadKmh", e.getVelocidadKmh());
        m.put("bateriaPct", e.getBateriaPct());
        m.put("precisionGpsM", e.getPrecisionGpsM());
        m.put("fuenteUltimaSenal", e.getFuenteUltimaSenal());
        m.put("ultimaTelemetriaFecha", e.getUltimaTelemetriaFecha());
        m.put("urlSeguimientoCorreo", e.getUrlSeguimientoCorreo());
        m.put("origenCiudad", e.getOrigenCiudad());
        m.put("origenLat", e.getOrigenLat());
        m.put("origenLng", e.getOrigenLng());
        m.put("destinoCiudad", e.getDestinoCiudad());
        m.put("destinoLat", e.getDestinoLat());
        m.put("destinoLng", e.getDestinoLng());
        m.put("ubicacionActual", e.getUbicacionActual());
        m.put("latitudActual", e.getLatitudActual());
        m.put("longitudActual", e.getLongitudActual());
        m.put("distanciaTotalKm", e.getDistanciaTotalKm());
        m.put("distanciaRestanteKm", e.getDistanciaRestanteKm());
        m.put("progresoPct", e.getProgresoPct());
        m.put("estado", e.getEstado().name());
        m.put("fechaEstimadaEntrega", e.getFechaEstimadaEntrega());
        m.put("receptorNombreDni", e.getReceptorNombreDni());
        m.put("firmaEntregaEd25519", e.getFirmaEntregaEd25519());
        m.put("fechaCreacion", e.getFechaCreacion());
        m.put("fechaUltimaActualizacion", e.getFechaUltimaActualizacion());
        m.put("urlPublicaSeguimiento", "/api/seguimiento/publico/" + e.getCodigoInterno() + "?token=" + tokenPub);
        m.put("urlModoChofer", "/chofer.html?codigo=" + e.getCodigoInterno() + "&token=" + tokenChofer);
        m.put("eventos", e.getEventos());
        return m;
    }

    private String generarCodigoInternoUnico(SeguimientoEnvio.TipoOperacion tipo, SeguimientoEnvio.ModoTransporte modo) {
        String opPref = tipo == SeguimientoEnvio.TipoOperacion.COMPRA ? "CMP" : "VTA";
        String modPref = switch (modo) {
            case CAMION_PROPIO -> "FLP";
            case CAMION_TERCERO -> "TER";
            case AVION -> "AIR";
            case BARCO -> "MAR";
            case MULTIMODAL -> "MUL";
            default -> "COR";
        };
        int anio = LocalDate.now().getYear();
        String base = "MTRK-" + opPref + "-" + modPref + "-" + anio + "-";
        for (int i = 0; i < 10; i++) {
            String cand = base + String.format("%04d", ThreadLocalRandom.current().nextInt(1000, 9999));
            if (envioRepository.findByCodigoInternoIgnoreCase(cand).isEmpty()) return cand;
        }
        return base + (System.currentTimeMillis() % 100000);
    }

    private SeguimientoEnvio.ModoTransporte resolverModo(String rawModo, String rawOperador) {
        if (rawModo != null && !rawModo.isBlank()) {
            try {
                return SeguimientoEnvio.ModoTransporte.valueOf(rawModo.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {}
        }
        if (rawOperador != null && rawOperador.toUpperCase(Locale.ROOT).contains("FLOTA")) {
            return SeguimientoEnvio.ModoTransporte.CAMION_PROPIO;
        }
        return SeguimientoEnvio.ModoTransporte.CORREO;
    }

    private String operadorDefaultPorModo(SeguimientoEnvio.ModoTransporte modo) {
        return switch (modo) {
            case CAMION_PROPIO -> "FLOTA_PROPIA";
            case CAMION_TERCERO -> "TRANSPORTE_TERCERIZADO";
            case AVION -> "CARGA_AEREA";
            case BARCO -> "NAVIERA_HIDROVIA";
            case MULTIMODAL -> "LOGISTICA_MULTIMODAL";
            default -> "CORREO_ARGENTINO";
        };
    }

    private boolean esInternacional(HubGeografico h) {
        return h.lat() > -20.0 || h.lng() > -50.0 || h.lng() < -75.0;
    }

    private HubGeografico resolverCoordenadas(String ciudadRaw, Double lat, Double lng, String fallbackCiudad) {
        if (lat != null && lng != null) {
            validarCoord(lat, lng);
            String nom = (ciudadRaw != null && !ciudadRaw.isBlank()) ? trunc(ciudadRaw.trim(), 100) : "Coordenada GPS (" + round2(lat) + ", " + round2(lng) + ")";
            return new HubGeografico(nom, lat, lng, "TERRESTRE");
        }
        String buscar = (ciudadRaw != null && !ciudadRaw.isBlank()) ? ciudadRaw.trim().toLowerCase(Locale.ROOT) : fallbackCiudad.toLowerCase(Locale.ROOT);
        for (HubGeografico h : HUBS_MULTIMODALES) {
            if (h.nombre().toLowerCase(Locale.ROOT).equals(buscar)) return h;
        }
        for (HubGeografico h : HUBS_MULTIMODALES) {
            if (h.nombre().toLowerCase(Locale.ROOT).contains(buscar) || buscar.contains(h.nombre().split(",")[0].trim().toLowerCase(Locale.ROOT))) {
                return h;
            }
        }
        HubGeografico def = HUBS_MULTIMODALES.get(0);
        return new HubGeografico(ciudadRaw != null && !ciudadRaw.isBlank() ? trunc(ciudadRaw.trim(), 100) : def.nombre(), def.lat(), def.lng(), "TERRESTRE");
    }

    private void validarCoord(double lat, double lng) {
        if (!Double.isFinite(lat) || !Double.isFinite(lng) || lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) {
            throw new IllegalArgumentException("Coordenadas geográficas fuera de rango válido (lat [-90..90], lng [-180..180]).");
        }
    }

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }

    public String generarTokenPublico(Long empresaId, String codigoInterno) {
        return firmarHmacHex("MIERP-GEOTRACK-V1|" + empresaId + "|" + codigoInterno.toUpperCase(Locale.ROOT), 32);
    }

    public String generarTokenChofer(Long empresaId, String codigoInterno) {
        return firmarHmacHex("MIERP-GEOTRACK-CHOFER-V1|" + empresaId + "|" + codigoInterno.toUpperCase(Locale.ROOT), 32);
    }

    public String generarClaveTelemetriaTenant(Long empresaId) {
        return firmarHmacHex("MIERP-GEOTRACK-TENANT-KEY-V1|" + empresaId, 36);
    }

    private boolean verificarTokenChofer(Long empresaId, String codigoInterno, String token) {
        if (token == null || token.isBlank()) return false;
        String esperado = generarTokenChofer(empresaId, codigoInterno);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8), token.trim().getBytes(StandardCharsets.UTF_8));
    }

    private boolean verificarClaveTelemetriaTenant(Long empresaId, String clave) {
        if (empresaId == null || clave == null || clave.isBlank()) return false;
        String esperado = generarClaveTelemetriaTenant(empresaId);
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8), clave.trim().getBytes(StandardCharsets.UTF_8));
    }

    private String firmarHmacHex(String msg, int len) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sig = mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(sig).substring(0, len);
        } catch (Exception ex) {
            throw new IllegalStateException("Error generando firma HMAC de seguimiento.", ex);
        }
    }

    private String sanitizarUrlExterna(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String t = raw.trim();
        if (t.contains("\r") || t.contains("\n") || t.contains("\"") || t.contains("'") || t.contains("<") || t.contains(">")) {
            throw new IllegalArgumentException("La URL de seguimiento contiene caracteres no permitidos.");
        }
        try {
            java.net.URI uri = java.net.URI.create(t);
            String scheme = uri.getScheme();
            if ((!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) || uri.getHost() == null || uri.getHost().isBlank()) {
                throw new IllegalArgumentException("La URL de seguimiento externo debe ser una dirección http(s) válida.");
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("La URL de seguimiento externo debe comenzar con https:// o http:// y tener formato válido.");
        }
        return trunc(t, 260);
    }

    private SeguimientoEnvio.EstadoEnvio resolverEstado(String raw, SeguimientoEnvio.EstadoEnvio def) {
        if (raw == null || raw.isBlank()) return def;
        try {
            return SeguimientoEnvio.EstadoEnvio.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return def;
        }
    }

    private boolean containsIgnoreCase(String field, String qLower) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(qLower);
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private String trunc(String s, int max) { return s.length() > max ? s.substring(0, max) : s; }

    public record HubGeografico(String nombre, double lat, double lng, String tipoHub) {}

    public record CrearEnvioRequest(
            String tipoOperacion,
            String modoTransporte,
            Long operacionId,
            String referenciaOperacion,
            String contraparteNombre,
            String correoOperador,
            String codigoCorreo,
            String identificadorVehiculo,
            String choferOOperador,
            String descripcionCarga,
            Double pesoKg,
            Double volumenM3,
            String urlSeguimientoCorreo,
            String origenCiudad,
            Double origenLat,
            Double origenLng,
            String destinoCiudad,
            Double destinoLat,
            Double destinoLng,
            String estadoInicial,
            LocalDate fechaEstimadaEntrega
    ) {}

    public record RegistrarHitoRequest(
            String ubicacion,
            Double latitud,
            Double longitud,
            String estado,
            String descripcion,
            String receptorNombreDni
    ) {}

    public record TelemetriaGpsRequest(
            Long empresaId,
            String id,
            Double lat,
            Double lng,
            Double velocidadKmh,
            Integer bateriaPct,
            Double precisionGpsM,
            String ubicacion,
            String estado,
            String descripcion,
            String receptorNombreDni
    ) {}

    public record WebhookOperadorRequest(
            String codigoCorreo,
            String codigoInterno,
            String operador,
            String estado,
            String ubicacion,
            Double lat,
            Double lng,
            String descripcion,
            String receptorNombreDni
    ) {}
}
