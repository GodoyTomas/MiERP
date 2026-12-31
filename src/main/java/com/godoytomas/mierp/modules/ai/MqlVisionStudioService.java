package com.godoytomas.mierp.modules.ai;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MiERP Vision Studio — Motor Relacional & Lenguaje Analítico MQL (MiERP Query Language) v4.5:
 * - Arquitectura 100% propia de MiERP (Tomás Godoy), cero dependencias externas, cero eval/ScriptEngine.
 * - Protección Anti-DoS en expresiones: profundidad máxima de recursión (MAX_DEPTH=12),
 *   presupuesto máximo de operaciones (MAX_OPS=50.000), tope de variables VAR (10) y tope de relaciones por empresa (20).
 * - Relaciones personalizadas N:1 / 1:N / 1:1 Unidireccionales y Bidireccionales con enriquecimiento RELATED.
 * - Matriz Dinámica 2D (Filas × Columnas × Medida o MQL) y 35+ funciones analíticas en RAM (< 15 ms).
 */
@Service
public class MqlVisionStudioService {

    private static final int MAX_RECURSION_DEPTH = 12;
    private static final int MAX_EVAL_OPERATIONS = 50_000;
    private static final int MAX_VARS_PER_FORMULA = 10;
    private static final int MAX_CUSTOM_RELATIONS_PER_TENANT = 20;

    private static final String[] PALETA = {
            "#38bdf8", "#10b981", "#f59e0b", "#8b5cf6", "#ef4444", "#06b6d4", "#ec4899", "#84cc16"
    };

    private static final Pattern VAR_DECL_PATTERN = Pattern.compile("(?is)\\bVAR\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*=");

    private final TenantBiSnapshotService snapshotService;
    private final ConcurrentHashMap<Long, List<RelacionPersonalizada>> relacionesPorEmpresa = new ConcurrentHashMap<>();

    public MqlVisionStudioService(TenantBiSnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    // =========================================================================
    // 1. MODELO RELACIONAL ESTRELLA + RELACIONES CUSTOM + 14 PLANTILLAS MQL
    // =========================================================================
    public Map<String, Object> obtenerModeloRelacional(Long empresaId, boolean refrescar) {
        TenantBiSnapshotService.TenantSnapshot snap = snapshotService.obtenerSnapshot(empresaId, refrescar);
        Map<String, List<Map<String, Object>>> tablas = obtenerTablasEnriquecidas(empresaId, snap);

        List<Map<String, Object>> schemaTablas = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : tablas.entrySet()) {
            String nombre = entry.getKey();
            List<Map<String, Object>> rows = entry.getValue();
            List<String> dimensiones = new ArrayList<>();
            List<String> metricas = new ArrayList<>();

            if (!rows.isEmpty()) {
                for (Map.Entry<String, Object> col : rows.get(0).entrySet()) {
                    String k = col.getKey();
                    Object v = col.getValue();
                    if (v instanceof Number && !"Id".equalsIgnoreCase(k)) {
                        metricas.add(k);
                    } else {
                        dimensiones.add(k);
                    }
                }
            }
            Map<String, Object> tInfo = new LinkedHashMap<>();
            tInfo.put("nombre", nombre);
            tInfo.put("registros", rows.size());
            tInfo.put("dimensiones", dimensiones);
            tInfo.put("metricas", metricas);
            schemaTablas.add(tInfo);
        }

        List<Map<String, Object>> relaciones = new ArrayList<>();
        relaciones.add(relMap("sys-1", "Ventas", "Cliente", "Clientes", "Nombre", "N:1", "UNIDIRECCIONAL", "RELATED(Clientes[CondicionIva]), RELATED(Clientes[Saldo])", true));
        relaciones.add(relMap("sys-2", "Stock", "Producto", "Productos", "Nombre", "N:1", "UNIDIRECCIONAL", "RELATED(Productos[Costo]), RELATED(Productos[Precio]), RELATED(Productos[Tipo])", true));
        relaciones.add(relMap("sys-3", "Compras", "Proveedor", "Proveedores", "Nombre", "N:1", "UNIDIRECCIONAL", "RELATED(Proveedores[Calificacion]), RELATED(Proveedores[PlazoDias])", true));
        relaciones.add(relMap("sys-4", "Proyectos", "Cliente", "Clientes", "Nombre", "N:1", "UNIDIRECCIONAL", "Cliente, Presupuesto, CostoReal, MargenArs", true));
        relaciones.add(relMap("sys-5", "Ventas", "Periodo", "Evolucion", "Periodo", "N:1", "UNIDIRECCIONAL", "Cruce temporal por Período YYYY-MM", true));

        for (RelacionPersonalizada rc : relacionesPorEmpresa.getOrDefault(empresaId, List.of())) {
            relaciones.add(relMap(rc.id(), rc.tablaOrigen(), rc.columnaOrigen(), rc.tablaDestino(), rc.columnaDestino(),
                    rc.cardinalidad(), rc.direccion(),
                    "RELATED(" + rc.tablaDestino() + "[*])" + ("BIDIRECCIONAL".equals(rc.direccion()) ? " ⇄ RELATED(" + rc.tablaOrigen() + "[*])" : ""),
                    false));
        }

        List<Map<String, String>> plantillasMql = List.of(
                tpl("VAR + RETURN: Margen Neto Comercial (%)",
                        "VAR v = SUM(Ventas[Neto]) VAR c = SUM(Compras[Total]) RETURN DIVIDE(v - c, v, 0) * 100",
                        "PORCENTAJE", "Ventas", "Cliente"),
                tpl("% Participación sobre Total (CALCULATE + ALL)",
                        "DIVIDE(SUM(Ventas[Total]), CALCULATE(SUM(Ventas[Total]), ALL(Ventas)), 0) * 100",
                        "PORCENTAJE", "Ventas", "Cliente"),
                tpl("Capital Inmovilizado en Stock (SUMX + RELATED)",
                        "SUMX(Stock, Stock[Disponible] * RELATED(Productos[Costo]))",
                        "ARS", "Stock", "Deposito"),
                tpl("Potencial de Venta en Stock (SUMX + RELATED)",
                        "SUMX(Stock, Stock[Disponible] * RELATED(Productos[Precio]))",
                        "ARS", "Stock", "Productos.Tipo"),
                tpl("SKUs en Alerta Crítica (COUNTROWS + FILTER)",
                        "COUNTROWS(FILTER(Stock, Stock[Disponible] <= Stock[StockMinimo]))",
                        "UNIDADES", "Stock", "Deposito"),
                tpl("Deuda Clientes en Riesgo > 50% Crédito (SUMX + FILTER)",
                        "SUMX(FILTER(Clientes, Clientes[UsoCreditoPct] >= 50), Clientes[Saldo])",
                        "ARS", "Clientes", "Nombre"),
                tpl("Facturación Solo Facturas A (CALCULATE)",
                        "CALCULATE(SUM(Ventas[Total]), Ventas[Tipo] = \"FACTURA_A\")",
                        "ARS", "Ventas", "Cliente"),
                tpl("Crecimiento MoM Ventas Último Mes (%)",
                        "MOM_GROWTH(Evolucion[Ventas])",
                        "PORCENTAJE", "Evolucion", "Periodo"),
                tpl("Crecimiento Compuesto CAGR Mensual (%)",
                        "CAGR(Evolucion[Ventas])",
                        "PORCENTAJE", "Evolucion", "Anio"),
                tpl("Ventas Mes Anterior (PREVIOUSMONTH)",
                        "PREVIOUSMONTH(Evolucion[Ventas])",
                        "ARS", "Evolucion", "Anio"),
                tpl("Mediana de Margen de Productos (MEDIAN)",
                        "MEDIAN(Productos[MargenPct])",
                        "PORCENTAJE", "Productos", "Tipo"),
                tpl("Desvío Estándar Ventas Mensuales (STDEV)",
                        "STDEV(Evolucion[Ventas])",
                        "ARS", "Evolucion", "Anio"),
                tpl("Clasificación Riesgo Liquidez (IF + DIVIDE)",
                        "IF(DIVIDE(SUM(Clientes[Saldo]), SUM(Proveedores[Deuda]), 2) >= 1, 100, 50)",
                        "PORCENTAJE", "Clientes", "CondicionIva"),
                tpl("Margen Real Proyectos (SUM - SUMX)",
                        "SUM(Proyectos[Presupuesto]) - SUMX(Proyectos, Proyectos[Horas] * Proyectos[CostoHora])",
                        "ARS", "Proyectos", "Proyecto")
        );

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("empresa", snap.dashboard().getRazonSocialEmpresa());
        out.put("tablas", schemaTablas);
        out.put("relaciones", relaciones);
        out.put("plantillasMql", plantillasMql);
        out.put("funcionesMqlSoportadas", List.of(
                "VAR ... RETURN", "SUM", "AVERAGE", "COUNT", "COUNTA", "COUNTROWS", "DISTINCTCOUNT",
                "MAX", "MIN", "MEDIAN", "PERCENTILE", "STDEV", "VARP",
                "SUMX", "AVERAGEX", "MINX", "MAXX", "COUNTX", "RANKX",
                "CALCULATE", "ALL", "FILTER", "RELATED",
                "IF", "AND", "OR", "NOT", "SWITCH", "COALESCE", "BLANK",
                "DIVIDE", "ABS", "ROUND", "SQRT", "POWER", "LOG", "MOD",
                "TOTALYTD", "PREVIOUSMONTH", "MOM_GROWTH", "CAGR"
        ));
        out.put("ratiosEmpresariales", snap.ratiosEmpresariales());
        return out;
    }

    public Map<String, Object> crearRelacionPersonalizada(Long empresaId, RelacionRequest req) {
        if (req == null || req.tablaOrigen() == null || req.columnaOrigen() == null
                || req.tablaDestino() == null || req.columnaDestino() == null) {
            throw new IllegalArgumentException("Debés indicar tabla y columna de origen y destino para crear la relación.");
        }
        List<RelacionPersonalizada> existentes = relacionesPorEmpresa.computeIfAbsent(empresaId, k -> Collections.synchronizedList(new ArrayList<>()));
        if (existentes.size() >= MAX_CUSTOM_RELATIONS_PER_TENANT) {
            throw new IllegalStateException("Límite alcanzado: máximo " + MAX_CUSTOM_RELATIONS_PER_TENANT + " relaciones personalizadas por empresa.");
        }
        TenantBiSnapshotService.TenantSnapshot snap = snapshotService.obtenerSnapshot(empresaId, false);
        String tOrig = resolverNombreTabla(req.tablaOrigen(), snap.tablasRelacionales().keySet());
        String tDest = resolverNombreTabla(req.tablaDestino(), snap.tablasRelacionales().keySet());
        if (tOrig.equalsIgnoreCase(tDest)) {
            throw new IllegalArgumentException("La tabla de origen y destino deben ser distintas.");
        }
        String card = (req.cardinalidad() != null && !req.cardinalidad().isBlank()) ? req.cardinalidad().trim().toUpperCase(Locale.ROOT) : "N:1";
        String dir = "BIDIRECCIONAL".equalsIgnoreCase(req.direccion()) ? "BIDIRECCIONAL" : "UNIDIRECCIONAL";

        RelacionPersonalizada nueva = new RelacionPersonalizada(
                "rel-" + UUID.randomUUID().toString().substring(0, 8),
                tOrig, req.columnaOrigen().trim(), tDest, req.columnaDestino().trim(), card, dir
        );
        existentes.add(nueva);
        return obtenerModeloRelacional(empresaId, false);
    }

    public Map<String, Object> eliminarRelacionPersonalizada(Long empresaId, String relacionId) {
        List<RelacionPersonalizada> list = relacionesPorEmpresa.get(empresaId);
        if (list != null) {
            list.removeIf(r -> r.id().equals(relacionId));
        }
        return obtenerModeloRelacional(empresaId, false);
    }

    // =========================================================================
    // 2. CONSTRUCTOR MANUAL DE CONSULTAS, FILTROS & GRÁFICOS MIERP VISION
    // =========================================================================
    public Map<String, Object> ejecutarConsultaManual(Long empresaId, ManualVisionQueryRequest req) {
        long t0 = System.nanoTime();
        if (req == null || req.tabla() == null || req.tabla().isBlank()) {
            throw new IllegalArgumentException("Debés seleccionar una tabla de registros para armar el análisis.");
        }

        TenantBiSnapshotService.TenantSnapshot snap = snapshotService.obtenerSnapshot(empresaId, false);
        Map<String, List<Map<String, Object>>> allTables = obtenerTablasEnriquecidas(empresaId, snap);
        String tablaNorm = resolverNombreTabla(req.tabla(), allTables.keySet());
        List<Map<String, Object>> filasOrig = allTables.getOrDefault(tablaNorm, List.of());

        List<Map<String, Object>> filtradas = new ArrayList<>();
        String qSearch = req.busquedaTexto() != null ? req.busquedaTexto().trim().toLowerCase(Locale.ROOT) : "";
        for (Map<String, Object> row : filasOrig) {
            if (!cumpleFiltro(row, req.filtroCampo(), req.filtroOperador(), req.filtroValor())) continue;
            if (!qSearch.isEmpty() && !coincideBusqueda(row, qSearch)) continue;
            filtradas.add(row);
        }

        String dimX = (req.dimensionX() != null && !req.dimensionX().isBlank())
                ? req.dimensionX().trim() : primeraColumnaTexto(filtradas);
        String medY = (req.medidaY() != null && !req.medidaY().isBlank())
                ? req.medidaY().trim() : primeraColumnaNumerica(filtradas);
        String medSec = (req.medidaSecundaria() != null && !req.medidaSecundaria().isBlank())
                ? req.medidaSecundaria().trim() : null;
        String agg = (req.agregacion() != null && !req.agregacion().isBlank())
                ? req.agregacion().trim().toUpperCase(Locale.ROOT) : "SUM";
        String mqlCustom = (req.formulaMql() != null && !req.formulaMql().isBlank()) ? req.formulaMql().trim() : null;

        Map<String, List<Map<String, Object>>> grupos = new LinkedHashMap<>();
        for (Map<String, Object> row : filtradas) {
            Object rawKey = obtenerValorCampo(row, dimX);
            String label = rawKey != null && !String.valueOf(rawKey).isBlank() ? String.valueOf(rawKey) : "(Sin definir)";
            grupos.computeIfAbsent(label, k -> new ArrayList<>()).add(row);
        }

        Map<String, List<Map<String, Object>>> ctxFiltradoGlobal = new LinkedHashMap<>(allTables);
        ctxFiltradoGlobal.put(tablaNorm, filtradas);

        double kpiGlobal = mqlCustom != null
                ? evaluarMqlInterno(mqlCustom, ctxFiltradoGlobal, allTables)
                : agregarColumna(filtradas, medY, agg);

        List<Map<String, Object>> series = new ArrayList<>();
        int colorIdx = 0;
        for (Map.Entry<String, List<Map<String, Object>>> g : grupos.entrySet()) {
            double val1;
            if (mqlCustom != null) {
                Map<String, List<Map<String, Object>>> ctxGrupo = new LinkedHashMap<>(ctxFiltradoGlobal);
                ctxGrupo.put(tablaNorm, g.getValue());
                val1 = evaluarMqlInterno(mqlCustom, ctxGrupo, allTables);
            } else {
                val1 = agregarColumna(g.getValue(), medY, agg);
            }

            Map<String, Object> pt = new LinkedHashMap<>();
            pt.put("etiqueta", acortar(g.getKey(), 24));
            pt.put("etiquetaCompleta", g.getKey());
            pt.put("valor", round2(val1));
            pt.put("registrosGrupo", g.getValue().size());

            if (medSec != null) {
                double val2 = agregarColumna(g.getValue(), medSec, agg);
                pt.put("valorSecundario", round2(val2));
                pt.put("detalle", g.getKey() + " (" + g.getValue().size() + " reg.) | "
                        + medY + ": " + round2(val1) + " | " + medSec + ": " + round2(val2));
            } else {
                pt.put("detalle", g.getKey() + " (" + g.getValue().size() + " reg.) | "
                        + (mqlCustom != null ? "MQL" : agg + "(" + medY + ")") + ": " + round2(val1));
            }
            pt.put("color", PALETA[colorIdx++ % PALETA.length]);
            series.add(pt);
        }

        String orden = req.orden() != null ? req.orden().trim().toUpperCase(Locale.ROOT) : "DESC";
        if ("ASC".equals(orden)) {
            series.sort(Comparator.comparingDouble(m -> ((Number) m.get("valor")).doubleValue()));
        } else if ("LABEL_ASC".equals(orden)) {
            series.sort(Comparator.comparing(m -> String.valueOf(m.get("etiquetaCompleta"))));
        } else {
            series.sort((a, b) -> Double.compare(((Number) b.get("valor")).doubleValue(), ((Number) a.get("valor")).doubleValue()));
        }
        int limite = req.limite() != null && req.limite() > 0 ? Math.min(30, req.limite()) : 10;
        if (series.size() > limite) {
            series = new ArrayList<>(series.subList(0, limite));
        }

        String formato = inferirFormato(mqlCustom != null ? mqlCustom : medY);
        String tipoGraf = (req.tipoGrafico() != null && !req.tipoGrafico().isBlank())
                ? req.tipoGrafico().trim().toUpperCase(Locale.ROOT)
                : (medSec != null ? "COMPARATIVO_DOBLE" : "BARRAS_VERTICALES");

        String titulo = (req.tituloPersonalizado() != null && !req.tituloPersonalizado().isBlank())
                ? req.tituloPersonalizado().trim()
                : (mqlCustom != null
                ? "MQL por " + dimX + " (" + tablaNorm + ")"
                : agg + "(" + medY + ") por " + dimX + " — " + tablaNorm);

        Map<String, Object> grafico = new LinkedHashMap<>();
        grafico.put("id", "manual-vision-1");
        grafico.put("dataset", tablaNorm);
        grafico.put("titulo", titulo);
        grafico.put("tipo", tipoGraf);
        grafico.put("formatoValor", formato);
        grafico.put("etiquetaPrimaria", mqlCustom != null ? "Medida MQL" : agg + "(" + medY + ")");
        grafico.put("etiquetaSecundaria", medSec != null ? agg + "(" + medSec + ")" : null);
        grafico.put("insightClave", filtradas.size() + " registro(s) filtrados de " + filasOrig.size()
                + " en " + tablaNorm + " | Medida Global: " + round2(kpiGlobal));
        grafico.put("series", series);

        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("tabla", tablaNorm);
        out.put("dimensionX", dimX);
        out.put("medidaY", mqlCustom != null ? mqlCustom : medY);
        out.put("agregacion", mqlCustom != null ? "MQL" : agg);
        out.put("kpiGlobal", round2(kpiGlobal));
        out.put("formatoValor", formato);
        out.put("totalRegistrosOriginal", filasOrig.size());
        out.put("totalRegistrosFiltrados", filtradas.size());
        out.put("tiempoMs", elapsedMs);
        out.put("grafico", grafico);
        out.put("filasMuestra", filtradas.size() > 50 ? filtradas.subList(0, 50) : filtradas);
        return out;
    }

    // =========================================================================
    // 3. MATRIZ DINÁMICA 2D (MIERP VISION MATRIX — FILAS × COLUMNAS)
    // =========================================================================
    public Map<String, Object> ejecutarMatrizPivote(Long empresaId, MatrizPivoteRequest req) {
        long t0 = System.nanoTime();
        if (req == null || req.tabla() == null || req.ejeFilas() == null || req.ejeColumnas() == null) {
            throw new IllegalArgumentException("Indicá tabla, eje de filas y eje de columnas para armar la Matriz Dinámica MiERP Vision.");
        }
        TenantBiSnapshotService.TenantSnapshot snap = snapshotService.obtenerSnapshot(empresaId, false);
        Map<String, List<Map<String, Object>>> allTables = obtenerTablasEnriquecidas(empresaId, snap);
        String tablaNorm = resolverNombreTabla(req.tabla(), allTables.keySet());
        List<Map<String, Object>> rows = allTables.getOrDefault(tablaNorm, List.of());

        String med = (req.medida() != null && !req.medida().isBlank()) ? req.medida().trim() : primeraColumnaNumerica(rows);
        String agg = (req.agregacion() != null && !req.agregacion().isBlank()) ? req.agregacion().trim().toUpperCase(Locale.ROOT) : "SUM";
        String mql = (req.formulaMql() != null && !req.formulaMql().isBlank()) ? req.formulaMql().trim() : null;

        Set<String> rowKeys = new LinkedHashSet<>();
        Set<String> colKeys = new LinkedHashSet<>();
        Map<String, Map<String, List<Map<String, Object>>>> buckets = new LinkedHashMap<>();

        for (Map<String, Object> r : rows) {
            String rk = strVal(obtenerValorCampo(r, req.ejeFilas()), "(Sin fila)");
            String ck = strVal(obtenerValorCampo(r, req.ejeColumnas()), "(Sin col.)");
            rowKeys.add(rk);
            colKeys.add(ck);
            buckets.computeIfAbsent(rk, k -> new LinkedHashMap<>())
                    .computeIfAbsent(ck, k -> new ArrayList<>())
                    .add(r);
        }

        List<String> columnasOrden = new ArrayList<>(colKeys);
        Collections.sort(columnasOrden);
        List<Map<String, Object>> filasMatriz = new ArrayList<>();
        Map<String, Double> totalesColumna = new LinkedHashMap<>();
        for (String ck : columnasOrden) totalesColumna.put(ck, 0.0);
        double granTotal = 0.0;

        for (String rk : rowKeys) {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("fila", rk);
            Map<String, Double> celdas = new LinkedHashMap<>();
            double totalFila = 0.0;

            for (String ck : columnasOrden) {
                List<Map<String, Object>> cellRows = buckets.getOrDefault(rk, Map.of()).getOrDefault(ck, List.of());
                double val = 0.0;
                if (!cellRows.isEmpty()) {
                    if (mql != null) {
                        Map<String, List<Map<String, Object>>> ctxCell = new LinkedHashMap<>(allTables);
                        ctxCell.put(tablaNorm, cellRows);
                        val = evaluarMqlInterno(mql, ctxCell, allTables);
                    } else {
                        val = agregarColumna(cellRows, med, agg);
                    }
                }
                double v2 = round2(val);
                celdas.put(ck, v2);
                totalFila += v2;
                totalesColumna.merge(ck, v2, Double::sum);
            }
            granTotal += totalFila;
            fila.put("celdas", celdas);
            fila.put("totalFila", round2(totalFila));
            filasMatriz.add(fila);
        }

        for (String ck : columnasOrden) {
            totalesColumna.put(ck, round2(totalesColumna.get(ck)));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("tabla", tablaNorm);
        out.put("ejeFilas", req.ejeFilas());
        out.put("ejeColumnas", req.ejeColumnas());
        out.put("medida", mql != null ? mql : agg + "(" + med + ")");
        out.put("formatoValor", inferirFormato(mql != null ? mql : med));
        out.put("columnas", columnasOrden);
        out.put("filas", filasMatriz);
        out.put("totalesColumna", totalesColumna);
        out.put("granTotal", round2(granTotal));
        out.put("tiempoMs", (System.nanoTime() - t0) / 1_000_000L);
        return out;
    }

    // =========================================================================
    // 4. EVALUADOR DIRECTO DE FÓRMULAS MQL (CON PROTECCIÓN ANTI-DoS)
    // =========================================================================
    public Map<String, Object> evaluarFormulaMql(Long empresaId, MqlEvalRequest req) {
        long t0 = System.nanoTime();
        if (req == null || req.formula() == null || req.formula().isBlank()) {
            throw new IllegalArgumentException("Ingresá una fórmula MQL válida (ej: SUM(Ventas[Total])).");
        }
        String formula = req.formula().trim();
        if (formula.length() > 700) {
            throw new IllegalArgumentException("La fórmula MQL excede los 700 caracteres permitidos.");
        }

        TenantBiSnapshotService.TenantSnapshot snap = snapshotService.obtenerSnapshot(empresaId, false);
        Map<String, List<Map<String, Object>>> allTables = obtenerTablasEnriquecidas(empresaId, snap);
        double valorGlobal = evaluarMqlInterno(formula, allTables, allTables);
        String formato = (req.formato() != null && !req.formato().isBlank())
                ? req.formato().trim().toUpperCase(Locale.ROOT)
                : inferirFormato(formula);

        Map<String, Object> graficoDesglose = null;
        if (req.tablaDesglose() != null && !req.tablaDesglose().isBlank()
                && req.dimensionDesglose() != null && !req.dimensionDesglose().isBlank()) {
            ManualVisionQueryRequest q = new ManualVisionQueryRequest(
                    req.tablaDesglose(), req.dimensionDesglose(), null, null, "MQL",
                    formula, null, null, null, null, "DESC", 12,
                    req.tipoGrafico() != null ? req.tipoGrafico() : "BARRAS_HORIZONTALES",
                    "Medida MQL por " + req.dimensionDesglose()
            );
            Map<String, Object> manualRes = ejecutarConsultaManual(empresaId, q);
            @SuppressWarnings("unchecked")
            Map<String, Object> g = (Map<String, Object>) manualRes.get("grafico");
            if (g != null) {
                g.put("formatoValor", formato);
                graficoDesglose = g;
            }
        }

        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("formula", formula);
        out.put("resultado", round2(valorGlobal));
        out.put("formatoValor", formato);
        out.put("tiempoMs", elapsedMs);
        out.put("grafico", graficoDesglose);
        return out;
    }

    // =========================================================================
    // ENRIQUECIMIENTO DINÁMICO DE TABLAS CON RELACIONES PERSONALIZADAS (JOIN RAM)
    // =========================================================================
    private Map<String, List<Map<String, Object>>> obtenerTablasEnriquecidas(Long empresaId, TenantBiSnapshotService.TenantSnapshot snap) {
        List<RelacionPersonalizada> customs = relacionesPorEmpresa.get(empresaId);
        if (customs == null || customs.isEmpty()) {
            return snap.tablasRelacionales();
        }
        Map<String, List<Map<String, Object>>> copia = new LinkedHashMap<>();
        for (Map.Entry<String, List<Map<String, Object>>> e : snap.tablasRelacionales().entrySet()) {
            List<Map<String, Object>> clonedRows = new ArrayList<>(e.getValue().size());
            for (Map<String, Object> r : e.getValue()) {
                clonedRows.add(new LinkedHashMap<>(r));
            }
            copia.put(e.getKey(), clonedRows);
        }

        for (RelacionPersonalizada rel : customs) {
            aplicarJoinRelacion(copia, rel.tablaOrigen(), rel.columnaOrigen(), rel.tablaDestino(), rel.columnaDestino());
            if ("BIDIRECCIONAL".equals(rel.direccion())) {
                aplicarJoinRelacion(copia, rel.tablaDestino(), rel.columnaDestino(), rel.tablaOrigen(), rel.columnaOrigen());
            }
        }
        return copia;
    }

    private void aplicarJoinRelacion(Map<String, List<Map<String, Object>>> tablas,
                                     String tOrig, String colOrig, String tDest, String colDest) {
        List<Map<String, Object>> origRows = tablas.get(tOrig);
        List<Map<String, Object>> destRows = tablas.get(tDest);
        if (origRows == null || destRows == null) return;

        Map<String, Map<String, Object>> indexDest = new LinkedHashMap<>();
        for (Map<String, Object> dr : destRows) {
            Object k = obtenerValorCampo(dr, colDest);
            if (k != null) {
                indexDest.putIfAbsent(String.valueOf(k).trim().toLowerCase(Locale.ROOT), dr);
            }
        }

        Map<String, Object> schemaPlantilla = destRows.isEmpty() ? Map.of() : destRows.get(0);
        for (Map<String, Object> orow : origRows) {
            Object k = obtenerValorCampo(orow, colOrig);
            Map<String, Object> match = k != null ? indexDest.get(String.valueOf(k).trim().toLowerCase(Locale.ROOT)) : null;
            Map<String, Object> fuente = match != null ? match : schemaPlantilla;
            for (Map.Entry<String, Object> col : fuente.entrySet()) {
                if (!col.getKey().contains(".")) {
                    Object valor = match != null
                            ? col.getValue()
                            : (col.getValue() instanceof Number ? 0.0 : "");
                    orow.putIfAbsent(tDest + "." + col.getKey(), valor);
                }
            }
        }
    }

    // =========================================================================
    // MOTOR MQL SEGURO (ANTI-STACKOVERFLOW + PRESUPUESTO DE OPERACIONES)
    // =========================================================================
    private double evaluarMqlInterno(String expr,
                                     Map<String, List<Map<String, Object>>> ctx,
                                     Map<String, List<Map<String, Object>>> unfilteredCtx) {
        return evaluarConVariables(expr, ctx, unfilteredCtx, null, Map.of(), 0, new AtomicInteger(0));
    }

    private double evaluarConVariables(String rawExpr,
                                       Map<String, List<Map<String, Object>>> ctx,
                                       Map<String, List<Map<String, Object>>> unfilteredCtx,
                                       Map<String, Object> currentRow,
                                       Map<String, Double> varsPadre,
                                       int depth,
                                       AtomicInteger opCounter) {
        if (depth > MAX_RECURSION_DEPTH) {
            throw new IllegalArgumentException("Seguridad MQL: la fórmula supera la profundidad máxima de anidamiento (" + MAX_RECURSION_DEPTH + ").");
        }
        if (opCounter.incrementAndGet() > MAX_EVAL_OPERATIONS) {
            throw new IllegalArgumentException("Seguridad MQL: la fórmula excede el presupuesto máximo de operaciones permitidas.");
        }

        String trimmed = rawExpr.trim();
        Map<String, Double> vars = new LinkedHashMap<>(varsPadre);

        if (trimmed.toUpperCase(Locale.ROOT).startsWith("VAR ")) {
            int retIdx = buscarPalabraClaveTopLevel(trimmed, "RETURN");
            if (retIdx < 0) {
                throw new IllegalArgumentException("Bloque VAR requiere una cláusula RETURN al final.");
            }
            String declPart = trimmed.substring(0, retIdx).trim();
            String returnExpr = trimmed.substring(retIdx + "RETURN".length()).trim();

            Matcher m = VAR_DECL_PATTERN.matcher(declPart);
            List<int[]> matches = new ArrayList<>();
            List<String> names = new ArrayList<>();
            while (m.find()) {
                matches.add(new int[]{m.start(), m.end()});
                names.add(m.group(1));
                if (names.size() > MAX_VARS_PER_FORMULA) {
                    throw new IllegalArgumentException("Seguridad MQL: máximo " + MAX_VARS_PER_FORMULA + " variables VAR por fórmula.");
                }
            }
            for (int i = 0; i < matches.size(); i++) {
                int exprStart = matches.get(i)[1];
                int exprEnd = (i + 1 < matches.size()) ? matches.get(i + 1)[0] : declPart.length();
                String varExpr = declPart.substring(exprStart, exprEnd).trim();
                double val = new MqlParser(varExpr, ctx, unfilteredCtx, currentRow, vars, depth + 1, opCounter).parseExpression();
                vars.put(names.get(i).toLowerCase(Locale.ROOT), val);
            }
            trimmed = returnExpr;
        }

        double res = new MqlParser(trimmed, ctx, unfilteredCtx, currentRow, vars, depth + 1, opCounter).parseExpression();
        if (Double.isNaN(res) || Double.isInfinite(res)) return 0.0;
        return res;
    }

    private final class MqlParser {
        private final String s;
        private final Map<String, List<Map<String, Object>>> ctx;
        private final Map<String, List<Map<String, Object>>> unfilteredCtx;
        private final Map<String, Object> currentRow;
        private final Map<String, Double> vars;
        private final int depth;
        private final AtomicInteger opCounter;
        private int pos = 0;
        private int parenDepth = 0;

        MqlParser(String s,
                  Map<String, List<Map<String, Object>>> ctx,
                  Map<String, List<Map<String, Object>>> unfilteredCtx,
                  Map<String, Object> currentRow,
                  Map<String, Double> vars,
                  int depth,
                  AtomicInteger opCounter) {
            this.s = s;
            this.ctx = ctx;
            this.unfilteredCtx = unfilteredCtx;
            this.currentRow = currentRow;
            this.vars = vars;
            this.depth = depth;
            this.opCounter = opCounter;
        }

        private void tick() {
            if (opCounter.incrementAndGet() > MAX_EVAL_OPERATIONS) {
                throw new IllegalArgumentException("Seguridad MQL: presupuesto máximo de operaciones excedido.");
            }
        }

        double parseExpression() {
            tick();
            double left = parseTerm();
            while (true) {
                skipWs();
                if (peek('+')) { pos++; left += parseTerm(); }
                else if (peek('-')) { pos++; left -= parseTerm(); }
                else break;
            }
            return left;
        }

        private double parseTerm() {
            double left = parseFactor();
            while (true) {
                skipWs();
                if (peek('*')) { pos++; left *= parseFactor(); }
                else if (peek('/')) {
                    pos++;
                    double right = parseFactor();
                    left = (Math.abs(right) < 1e-12) ? 0.0 : left / right;
                } else break;
            }
            return left;
        }

        private double parseFactor() {
            tick();
            skipWs();
            if (peek('-')) { pos++; return -parseFactor(); }
            if (peek('+')) { pos++; return parseFactor(); }
            if (peek('(')) {
                if (++parenDepth > MAX_RECURSION_DEPTH) {
                    throw new IllegalArgumentException("Seguridad MQL: demasiados paréntesis anidados (máximo " + MAX_RECURSION_DEPTH + ").");
                }
                pos++;
                double v = parseExpression();
                skipWs();
                expect(')');
                parenDepth--;
                return v;
            }
            if (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                return parseNumber();
            }

            String ident = parseIdentifier();
            skipWs();

            if (peek('[')) {
                String col = parseBracketContent();
                if (currentRow != null) {
                    return toDouble(obtenerValorCampo(currentRow, ident + "." + col, col));
                }
                throw new IllegalArgumentException("Columna " + ident + "[" + col + "] requiere función de agregación o iterador (ej. SUM/SUMX).");
            }

            if (peek('(')) {
                String argsRaw = parseBalancedParens();
                return evalFunction(ident.toUpperCase(Locale.ROOT), argsRaw);
            }

            String low = ident.toLowerCase(Locale.ROOT);
            if (vars.containsKey(low)) return vars.get(low);
            if ("true".equals(low)) return 1.0;
            if ("false".equals(low)) return 0.0;

            throw new IllegalArgumentException("Identificador o función MQL no reconocida: '" + ident + "'");
        }

        private double evalFunction(String fn, String argsRaw) {
            tick();
            List<String> args = splitTopLevelArgs(argsRaw);
            return switch (fn) {
                case "SUM", "AVERAGE", "AVG", "COUNT", "COUNTA", "MAX", "MIN", "DISTINCTCOUNT", "MEDIAN", "STDEV", "VARP" -> {
                    if (args.size() != 1) throw new IllegalArgumentException(fn + " requiere 1 argumento: Tabla[Columna].");
                    TableCol tc = parseTableCol(args.get(0));
                    yield agregarColumna(obtenerTabla(tc.tabla), tc.col, fn);
                }
                case "PERCENTILE" -> {
                    if (args.size() != 2) throw new IllegalArgumentException("PERCENTILE requiere (Tabla[Columna], k) con k entre 0 y 1.");
                    TableCol tc = parseTableCol(args.get(0));
                    double k = Math.max(0.0, Math.min(1.0, evalSub(args.get(1))));
                    yield calcularPercentil(obtenerTabla(tc.tabla), tc.col, k);
                }
                case "COUNTROWS" -> {
                    if (args.size() != 1) throw new IllegalArgumentException("COUNTROWS requiere una Tabla o FILTER(Tabla, Condicion).");
                    yield (double) resolverTablaExpresion(args.get(0)).size();
                }
                case "RELATED" -> {
                    if (args.size() != 1 || currentRow == null) {
                        throw new IllegalArgumentException("RELATED(Tabla[Columna]) debe usarse dentro de un iterador (SUMX/AVERAGEX/MINX/MAXX/COUNTX/FILTER).");
                    }
                    TableCol tc = parseTableCol(args.get(0));
                    yield toDouble(obtenerValorCampo(currentRow, tc.tabla + "." + tc.col, tc.col));
                }
                case "SUMX", "AVERAGEX", "MINX", "MAXX", "COUNTX" -> {
                    if (args.size() != 2) throw new IllegalArgumentException(fn + " requiere (Tabla o FILTER(...), ExpresionFila).");
                    List<Map<String, Object>> rows = resolverTablaExpresion(args.get(0));
                    if (rows.isEmpty()) yield 0.0;
                    double sum = 0.0, min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY;
                    int cnt = 0;
                    for (Map<String, Object> r : rows) {
                        double v = evaluarConVariables(args.get(1), ctx, unfilteredCtx, r, vars, depth + 1, opCounter);
                        sum += v;
                        if (v < min) min = v;
                        if (v > max) max = v;
                        if (Math.abs(v) > 1e-12) cnt++;
                    }
                    yield switch (fn) {
                        case "AVERAGEX" -> sum / rows.size();
                        case "MINX" -> min;
                        case "MAXX" -> max;
                        case "COUNTX" -> (double) cnt;
                        default -> sum;
                    };
                }
                case "RANKX" -> {
                    if (args.size() < 2) throw new IllegalArgumentException("RANKX requiere (Tabla, Expresion).");
                    List<Map<String, Object>> allRows = resolverTablaExpresion(args.get(0));
                    double actual = evalSub(args.get(1));
                    int rank = 1;
                    for (Map<String, Object> r : allRows) {
                        double v = evaluarConVariables(args.get(1), ctx, unfilteredCtx, r, vars, depth + 1, opCounter);
                        if (v > actual + 1e-9) rank++;
                    }
                    yield (double) rank;
                }
                case "CALCULATE" -> {
                    if (args.size() < 2) throw new IllegalArgumentException("CALCULATE requiere (Expresion, Filtro_o_ALL, ...).");
                    Map<String, List<Map<String, Object>>> filteredCtx = new LinkedHashMap<>(ctx);
                    for (int i = 1; i < args.size(); i++) {
                        String arg = args.get(i).trim();
                        if (arg.toUpperCase(Locale.ROOT).startsWith("ALL(") && arg.endsWith(")")) {
                            String tablaAll = arg.substring(4, arg.length() - 1).trim();
                            String tablaReal = resolverNombreTabla(tablaAll, unfilteredCtx.keySet());
                            filteredCtx.put(tablaReal, unfilteredCtx.getOrDefault(tablaReal, List.of()));
                        } else {
                            aplicarFiltroMql(filteredCtx, arg);
                        }
                    }
                    yield evaluarConVariables(args.get(0), filteredCtx, unfilteredCtx, currentRow, vars, depth + 1, opCounter);
                }
                case "DIVIDE" -> {
                    if (args.size() < 2 || args.size() > 3) throw new IllegalArgumentException("DIVIDE requiere (Numerador, Denominador [, Alternativo]).");
                    double num = evalSub(args.get(0));
                    double den = evalSub(args.get(1));
                    double alt = args.size() == 3 ? evalSub(args.get(2)) : 0.0;
                    yield Math.abs(den) < 1e-12 ? alt : (num / den);
                }
                case "IF" -> {
                    if (args.size() != 3) throw new IllegalArgumentException("IF requiere (Condicion, SiVerdadero, SiFalso).");
                    yield evalSub(evaluarCondicion(args.get(0)) ? args.get(1) : args.get(2));
                }
                case "AND" -> {
                    if (args.size() < 2) throw new IllegalArgumentException("AND requiere al menos 2 condiciones.");
                    boolean ok = true;
                    for (String a : args) ok = ok && evaluarCondicion(a);
                    yield ok ? 1.0 : 0.0;
                }
                case "OR" -> {
                    if (args.size() < 2) throw new IllegalArgumentException("OR requiere al menos 2 condiciones.");
                    boolean ok = false;
                    for (String a : args) ok = ok || evaluarCondicion(a);
                    yield ok ? 1.0 : 0.0;
                }
                case "NOT" -> {
                    if (args.size() != 1) throw new IllegalArgumentException("NOT requiere 1 condición.");
                    yield evaluarCondicion(args.get(0)) ? 0.0 : 1.0;
                }
                case "SWITCH" -> {
                    if (args.size() < 4) throw new IllegalArgumentException("SWITCH requiere (Expr, Val1, Res1, ..., Default).");
                    double target = evalSub(args.get(0));
                    for (int i = 1; i + 1 < args.size(); i += 2) {
                        if (Math.abs(target - evalSub(args.get(i))) <= 1e-9) {
                            yield evalSub(args.get(i + 1));
                        }
                    }
                    yield (args.size() % 2 == 0) ? evalSub(args.get(args.size() - 1)) : 0.0;
                }
                case "COALESCE" -> {
                    double chosen = 0.0;
                    for (String a : args) {
                        double v = evalSub(a);
                        if (Math.abs(v) > 1e-12) { chosen = v; break; }
                    }
                    yield chosen;
                }
                case "BLANK" -> 0.0;
                case "ABS" -> Math.abs(evalSub(args.get(0)));
                case "SQRT" -> Math.sqrt(Math.max(0.0, evalSub(args.get(0))));
                case "POWER" -> Math.pow(evalSub(args.get(0)), args.size() > 1 ? evalSub(args.get(1)) : 2.0);
                case "LOG" -> {
                    double x = evalSub(args.get(0));
                    yield x > 0 ? Math.log10(x) : 0.0;
                }
                case "MOD" -> {
                    double a = evalSub(args.get(0)), b = args.size() > 1 ? evalSub(args.get(1)) : 1.0;
                    yield Math.abs(b) < 1e-12 ? 0.0 : (a % b);
                }
                case "ROUND" -> {
                    double v = evalSub(args.get(0));
                    int decs = args.size() == 2 ? (int) Math.max(0, Math.min(6, evalSub(args.get(1)))) : 2;
                    yield BigDecimal.valueOf(v).setScale(decs, RoundingMode.HALF_UP).doubleValue();
                }
                case "TOTALYTD" -> {
                    TableCol tc = parseTableCol(args.get(0));
                    List<Map<String, Object>> rows = obtenerTabla(tc.tabla);
                    String anioMax = rows.stream()
                            .map(r -> strVal(obtenerValorCampo(r, "Anio", "Periodo"), ""))
                            .filter(s -> s.length() >= 4)
                            .map(s -> s.substring(0, 4))
                            .max(String::compareTo).orElse("2026");
                    yield rows.stream()
                            .filter(r -> strVal(obtenerValorCampo(r, "Anio", "Periodo"), "").startsWith(anioMax))
                            .mapToDouble(r -> toDouble(obtenerValorCampo(r, tc.col)))
                            .sum();
                }
                case "PREVIOUSMONTH" -> {
                    TableCol tc = parseTableCol(args.get(0));
                    List<Map<String, Object>> rows = obtenerTabla(tc.tabla);
                    if (rows.size() < 2) yield 0.0;
                    yield toDouble(obtenerValorCampo(rows.get(rows.size() - 2), tc.col));
                }
                case "MOM_GROWTH" -> {
                    TableCol tc = parseTableCol(args.get(0));
                    List<Map<String, Object>> rows = obtenerTabla(tc.tabla);
                    if (rows.size() < 2) yield 0.0;
                    double curr = toDouble(obtenerValorCampo(rows.get(rows.size() - 1), tc.col));
                    double prev = toDouble(obtenerValorCampo(rows.get(rows.size() - 2), tc.col));
                    yield Math.abs(prev) < 1e-9 ? 0.0 : ((curr - prev) / prev) * 100.0;
                }
                case "CAGR" -> {
                    TableCol tc = parseTableCol(args.get(0));
                    List<Map<String, Object>> rows = obtenerTabla(tc.tabla);
                    if (rows.size() < 2) yield 0.0;
                    double first = toDouble(obtenerValorCampo(rows.get(0), tc.col));
                    double last = toDouble(obtenerValorCampo(rows.get(rows.size() - 1), tc.col));
                    if (first <= 0 || last <= 0) yield 0.0;
                    yield (Math.pow(last / first, 1.0 / (rows.size() - 1)) - 1.0) * 100.0;
                }
                default -> throw new IllegalArgumentException("Función MQL no soportada: '" + fn + "'.");
            };
        }

        private List<Map<String, Object>> resolverTablaExpresion(String raw) {
            tick();
            String t = raw.trim();
            String up = t.toUpperCase(Locale.ROOT);
            if (up.startsWith("FILTER(") && t.endsWith(")")) {
                List<String> fArgs = splitTopLevelArgs(t.substring(7, t.length() - 1));
                if (fArgs.size() != 2) throw new IllegalArgumentException("FILTER requiere (Tabla, Condicion).");
                List<Map<String, Object>> base = resolverTablaExpresion(fArgs.get(0));
                String cond = fArgs.get(1).trim();
                List<Map<String, Object>> res = new ArrayList<>();
                for (Map<String, Object> r : base) {
                    if (evaluarCondicionFila(r, cond)) res.add(r);
                }
                return res;
            }
            if (up.startsWith("ALL(") && t.endsWith(")")) {
                String tName = resolverNombreTabla(t.substring(4, t.length() - 1), unfilteredCtx.keySet());
                return unfilteredCtx.getOrDefault(tName, List.of());
            }
            return obtenerTabla(t);
        }

        private boolean evaluarCondicionFila(Map<String, Object> row, String cond) {
            for (String op : List.of(">=", "<=", "!=", "<>", ">", "<", "=")) {
                int idx = findTopLevelOp(cond, op);
                if (idx > 0) {
                    String lhs = cond.substring(0, idx).trim();
                    String rhs = cond.substring(idx + op.length()).trim();
                    boolean rhsEsString = (rhs.startsWith("\"") && rhs.endsWith("\"")) || (rhs.startsWith("'") && rhs.endsWith("'"));
                    if (rhsEsString) {
                        TableCol tc = parseTableCol(lhs);
                        String val = rhs.substring(1, rhs.length() - 1);
                        return cumpleFiltro(row, tc.col, "<>".equals(op) ? "!=" : op, val);
                    }
                    double l = evaluarConVariables(lhs, ctx, unfilteredCtx, row, vars, depth + 1, opCounter);
                    double r = evaluarConVariables(rhs, ctx, unfilteredCtx, row, vars, depth + 1, opCounter);
                    return compararNumeros(l, r, op);
                }
            }
            return evaluarConVariables(cond, ctx, unfilteredCtx, row, vars, depth + 1, opCounter) != 0.0;
        }

        private boolean evaluarCondicion(String condStr) {
            for (String op : List.of(">=", "<=", "!=", "<>", ">", "<", "=")) {
                int idx = findTopLevelOp(condStr, op);
                if (idx > 0) {
                    double l = evalSub(condStr.substring(0, idx));
                    double r = evalSub(condStr.substring(idx + op.length()));
                    return compararNumeros(l, r, op);
                }
            }
            return evalSub(condStr) != 0.0;
        }

        private boolean compararNumeros(double l, double r, String op) {
            return switch (op) {
                case ">=" -> l >= r;
                case "<=" -> l <= r;
                case "!=", "<>" -> Math.abs(l - r) > 1e-9;
                case ">" -> l > r;
                case "<" -> l < r;
                default -> Math.abs(l - r) <= 1e-9;
            };
        }

        private double evalSub(String sub) {
            return evaluarConVariables(sub, ctx, unfilteredCtx, currentRow, vars, depth + 1, opCounter);
        }

        private void aplicarFiltroMql(Map<String, List<Map<String, Object>>> targetCtx, String filterExpr) {
            for (String op : List.of(">=", "<=", "!=", "<>", ">", "<", "=")) {
                int idx = findTopLevelOp(filterExpr, op);
                if (idx > 0) {
                    String lhs = filterExpr.substring(0, idx).trim();
                    String rhs = filterExpr.substring(idx + op.length()).trim();
                    TableCol tc = parseTableCol(lhs);
                    String tablaReal = resolverNombreTabla(tc.tabla, targetCtx.keySet());
                    String valClean = rhs.replaceAll("^\"|\"$", "").replaceAll("^'|'$", "");
                    String opNorm = "<>".equals(op) ? "!=" : op;
                    List<Map<String, Object>> baseRows = targetCtx.getOrDefault(tablaReal, List.of());
                    List<Map<String, Object>> kept = baseRows.stream()
                            .filter(r -> cumpleFiltro(r, tc.col, opNorm, valClean))
                            .toList();
                    targetCtx.put(tablaReal, kept);
                    return;
                }
            }
            throw new IllegalArgumentException("Filtro inválido en CALCULATE: '" + filterExpr + "'");
        }

        private List<Map<String, Object>> obtenerTabla(String rawName) {
            String real = resolverNombreTabla(rawName, ctx.keySet());
            return ctx.getOrDefault(real, List.of());
        }

        private TableCol parseTableCol(String raw) {
            String t = raw.trim();
            int b1 = t.indexOf('[');
            int b2 = t.lastIndexOf(']');
            if (b1 <= 0 || b2 <= b1) {
                throw new IllegalArgumentException("Formato esperado Tabla[Columna], recibido: '" + raw + "'");
            }
            return new TableCol(t.substring(0, b1).trim(), t.substring(b1 + 1, b2).trim());
        }

        private double parseNumber() {
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
            return Double.parseDouble(s.substring(start, pos));
        }

        private String parseIdentifier() {
            int start = pos;
            while (pos < s.length() && (Character.isLetterOrDigit(s.charAt(pos)) || s.charAt(pos) == '_' || s.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("Expresión MQL incompleta en posición " + pos);
            }
            return s.substring(start, pos);
        }

        private String parseBracketContent() {
            expect('[');
            int start = pos;
            while (pos < s.length() && s.charAt(pos) != ']') pos++;
            String content = s.substring(start, pos).trim();
            expect(']');
            return content;
        }

        private String parseBalancedParens() {
            expect('(');
            int start = pos;
            int depthLocal = 1;
            boolean inStr = false;
            while (pos < s.length() && depthLocal > 0) {
                char c = s.charAt(pos);
                if (c == '"' || c == '\'') inStr = !inStr;
                else if (!inStr) {
                    if (c == '(') depthLocal++;
                    else if (c == ')') depthLocal--;
                }
                pos++;
            }
            if (depthLocal != 0) throw new IllegalArgumentException("Paréntesis sin cerrar en fórmula MQL.");
            return s.substring(start, pos - 1);
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        private boolean peek(char c) {
            return pos < s.length() && s.charAt(pos) == c;
        }

        private void expect(char c) {
            if (pos >= s.length() || s.charAt(pos) != c) {
                throw new IllegalArgumentException("Se esperaba '" + c + "' en posición " + pos);
            }
            pos++;
        }
    }

    // =========================================================================
    // HELPERS ESTADÍSTICOS Y DE PARSEO
    // =========================================================================
    private int buscarPalabraClaveTopLevel(String s, String kw) {
        String up = s.toUpperCase(Locale.ROOT);
        int depth = 0;
        boolean inStr = false;
        for (int i = 0; i <= up.length() - kw.length(); i++) {
            char c = up.charAt(i);
            if (c == '"' || c == '\'') inStr = !inStr;
            else if (!inStr) {
                if (c == '(' || c == '[') depth++;
                else if (c == ')' || c == ']') depth--;
                else if (depth == 0 && up.startsWith(kw, i)) {
                    boolean leftOk = (i == 0) || !Character.isLetterOrDigit(up.charAt(i - 1));
                    boolean rightOk = (i + kw.length() == up.length()) || !Character.isLetterOrDigit(up.charAt(i + kw.length()));
                    if (leftOk && rightOk) return i;
                }
            }
        }
        return -1;
    }

    private List<String> splitTopLevelArgs(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.isBlank()) return out;
        int depth = 0;
        boolean inStr = false;
        int start = 0;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '"' || c == '\'') inStr = !inStr;
            else if (!inStr) {
                if (c == '(' || c == '[') depth++;
                else if (c == ')' || c == ']') depth--;
                else if (c == ',' && depth == 0) {
                    out.add(raw.substring(start, i).trim());
                    start = i + 1;
                }
            }
        }
        out.add(raw.substring(start).trim());
        return out;
    }

    private int findTopLevelOp(String s, String op) {
        int depth = 0;
        boolean inStr = false;
        for (int i = 0; i <= s.length() - op.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') inStr = !inStr;
            else if (!inStr) {
                if (c == '(' || c == '[') depth++;
                else if (c == ')' || c == ']') depth--;
                else if (depth == 0 && s.startsWith(op, i)) return i;
            }
        }
        return -1;
    }

    private double agregarColumna(List<Map<String, Object>> rows, String col, String agg) {
        if (rows == null || rows.isEmpty()) return 0.0;
        if ("COUNT".equals(agg)) return rows.size();
        if ("COUNTA".equals(agg)) {
            return rows.stream().filter(r -> {
                Object v = obtenerValorCampo(r, col);
                return v != null && !String.valueOf(v).isBlank();
            }).count();
        }
        if ("DISTINCTCOUNT".equals(agg)) {
            Set<String> uniq = new HashSet<>();
            for (Map<String, Object> r : rows) {
                Object v = obtenerValorCampo(r, col);
                if (v != null) uniq.add(String.valueOf(v));
            }
            return uniq.size();
        }
        double[] vals = new double[rows.size()];
        double sum = 0.0, max = Double.NEGATIVE_INFINITY, min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < rows.size(); i++) {
            double v = toDouble(obtenerValorCampo(rows.get(i), col));
            vals[i] = v;
            sum += v;
            if (v > max) max = v;
            if (v < min) min = v;
        }
        double mean = sum / vals.length;
        return switch (agg) {
            case "AVG", "AVERAGE" -> mean;
            case "MAX" -> max;
            case "MIN" -> min;
            case "MEDIAN" -> percentilArray(vals, 0.5);
            case "VARP" -> {
                double sq = 0.0;
                for (double v : vals) sq += (v - mean) * (v - mean);
                yield sq / vals.length;
            }
            case "STDEV" -> {
                double sq = 0.0;
                for (double v : vals) sq += (v - mean) * (v - mean);
                yield Math.sqrt(sq / Math.max(1, vals.length - 1));
            }
            default -> sum;
        };
    }

    private double calcularPercentil(List<Map<String, Object>> rows, String col, double k) {
        if (rows == null || rows.isEmpty()) return 0.0;
        double[] vals = new double[rows.size()];
        for (int i = 0; i < rows.size(); i++) vals[i] = toDouble(obtenerValorCampo(rows.get(i), col));
        return percentilArray(vals, k);
    }

    private double percentilArray(double[] vals, double k) {
        if (vals.length == 0) return 0.0;
        double[] sorted = vals.clone();
        Arrays.sort(sorted);
        double idx = k * (sorted.length - 1);
        int lo = (int) Math.floor(idx);
        int hi = (int) Math.ceil(idx);
        if (lo == hi) return sorted[lo];
        return sorted[lo] + (idx - lo) * (sorted[hi] - sorted[lo]);
    }

    private boolean cumpleFiltro(Map<String, Object> row, String campo, String op, String valor) {
        if (campo == null || campo.isBlank() || valor == null || valor.isBlank()) return true;
        Object raw = obtenerValorCampo(row, campo);
        String strVal = raw != null ? String.valueOf(raw) : "";
        String opNorm = op != null ? op.trim().toUpperCase(Locale.ROOT) : "=";
        if ("CONTIENE".equals(opNorm)) {
            return strVal.toLowerCase(Locale.ROOT).contains(valor.trim().toLowerCase(Locale.ROOT));
        }
        Double numRow = tryParseDouble(raw);
        Double numCmp = tryParseDouble(valor);
        if (numRow != null && numCmp != null) {
            return switch (opNorm) {
                case ">" -> numRow > numCmp;
                case "<" -> numRow < numCmp;
                case ">=" -> numRow >= numCmp;
                case "<=" -> numRow <= numCmp;
                case "!=" -> Math.abs(numRow - numCmp) > 1e-9;
                default -> Math.abs(numRow - numCmp) <= 1e-9;
            };
        }
        return "!=".equals(opNorm) ? !strVal.equalsIgnoreCase(valor.trim()) : strVal.equalsIgnoreCase(valor.trim());
    }

    private boolean coincideBusqueda(Map<String, Object> row, String qLower) {
        for (Object v : row.values()) {
            if (v != null && String.valueOf(v).toLowerCase(Locale.ROOT).contains(qLower)) return true;
        }
        return false;
    }

    private Object obtenerValorCampo(Map<String, Object> row, String... keys) {
        for (String k : keys) {
            if (k == null) continue;
            if (row.containsKey(k)) return row.get(k);
            for (Map.Entry<String, Object> e : row.entrySet()) {
                if (e.getKey().equalsIgnoreCase(k)) return e.getValue();
            }
        }
        return null;
    }

    private String resolverNombreTabla(String raw, Set<String> disponibles) {
        String clean = raw.trim();
        for (String d : disponibles) {
            if (d.equalsIgnoreCase(clean)) return d;
        }
        throw new IllegalArgumentException("Tabla desconocida: '" + raw + "'. Tablas válidas: " + disponibles);
    }

    private String primeraColumnaTexto(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) return "Nombre";
        for (Map.Entry<String, Object> e : rows.get(0).entrySet()) {
            if (e.getValue() instanceof String) return e.getKey();
        }
        return rows.get(0).keySet().iterator().next();
    }

    private String primeraColumnaNumerica(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) return "Total";
        for (Map.Entry<String, Object> e : rows.get(0).entrySet()) {
            if (e.getValue() instanceof Number && !"Id".equalsIgnoreCase(e.getKey())) return e.getKey();
        }
        return "Id";
    }

    private String inferirFormato(String ref) {
        if (ref == null) return "ARS";
        String low = ref.toLowerCase(Locale.ROOT);
        if (low.contains("pct") || low.contains("porcent") || low.contains("margen") || low.contains("* 100")
                || low.contains("mom_growth") || low.contains("cagr")) {
            return "PORCENTAJE";
        }
        if (low.contains("disponible") || low.contains("stockminimo") || low.contains("horas")
                || low.contains("dias") || low.contains("count(") || low.contains("countrows(") || low.contains("rankx(")) {
            return "UNIDADES";
        }
        return "ARS";
    }

    private Map<String, Object> relMap(String id, String desde, String colDesde, String hacia, String colHacia,
                                       String card, String dir, String campos, boolean sistema) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("desde", desde);
        m.put("columnaOrigen", colDesde);
        m.put("hacia", hacia);
        m.put("columnaDestino", colHacia);
        m.put("cardinalidad", card);
        m.put("direccion", dir);
        m.put("camposRelacionados", campos);
        m.put("esSistema", sistema);
        return m;
    }

    private Map<String, String> tpl(String nombre, String formula, String formato, String tablaBase, String dim) {
        return Map.of("nombre", nombre, "formula", formula, "formato", formato, "tablaBase", tablaBase, "dimensionSugerida", dim);
    }

    private String strVal(Object v, String def) {
        return (v != null && !String.valueOf(v).isBlank()) ? String.valueOf(v) : def;
    }

    private double toDouble(Object v) {
        if (v instanceof Number n) return n.doubleValue();
        Double d = tryParseDouble(v);
        return d != null ? d : 0.0;
    }

    private Double tryParseDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v).trim().replace(",", "."));
        } catch (Exception ex) {
            return null;
        }
    }

    private double round2(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return 0.0;
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private String acortar(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    private record TableCol(String tabla, String col) {}

    private record RelacionPersonalizada(
            String id, String tablaOrigen, String columnaOrigen,
            String tablaDestino, String columnaDestino, String cardinalidad, String direccion
    ) {}

    public record RelacionRequest(
            String tablaOrigen, String columnaOrigen,
            String tablaDestino, String columnaDestino,
            String cardinalidad, String direccion
    ) {}

    public record MatrizPivoteRequest(
            String tabla, String ejeFilas, String ejeColumnas,
            String medida, String agregacion, String formulaMql
    ) {}

    public record ManualVisionQueryRequest(
            String tabla, String dimensionX, String medidaY, String medidaSecundaria,
            String agregacion, String formulaMql, String filtroCampo, String filtroOperador,
            String filtroValor, String busquedaTexto, String orden, Integer limite,
            String tipoGrafico, String tituloPersonalizado
    ) {}

    public record MqlEvalRequest(
            String formula, String formato, String tablaDesglose, String dimensionDesglose, String tipoGrafico
    ) {}
}
