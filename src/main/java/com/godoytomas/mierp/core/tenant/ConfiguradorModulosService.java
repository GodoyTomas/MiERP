package com.godoytomas.mierp.core.tenant;

import org.springframework.stereotype.Service;
import java.util.EnumSet;
import java.util.Set;
import static com.godoytomas.mierp.core.tenant.CodigoModulo.*;

@Service
public class ConfiguradorModulosService {

    /**
     * Evalúa la vertical, el plan comercial, el tamaño y las características operativas
     * para activar automáticamente la suite exacta de módulos reales (sin M64 cosmético).
     */
    public void autoconfigurarModulos(Empresa empresa) {
        if (empresa.getVertical() == null) {
            empresa.setVertical(empresa.isRealizaManufactura()
                    ? Empresa.VerticalEmpresa.INDUSTRIA_MANUFACTURA
                    : Empresa.VerticalEmpresa.COMERCIO_RETAIL);
        }
        if (empresa.getPlanComercial() == null) {
            empresa.setPlanComercial(empresa.getTamano() == Empresa.TamanoEmpresa.GRAN_EMPRESA
                    ? Empresa.PlanComercial.ENTERPRISE_AI
                    : Empresa.PlanComercial.PRO);
        }

        // 1. Módulos Base (Siempre activos para cualquier empresa)
        Set<CodigoModulo> modulos = EnumSet.of(
                M01_DASHBOARD_PRINCIPAL, M02_EMPRESAS_SUCURSALES, M03_USUARIOS_PERMISOS,
                M04_CONFIGURACION_GENERAL, M05_GESTION_DOCUMENTAL,
                M06_VENTAS, M08_CLIENTES_CTA_CTE, M09_FACTURACION_ARCA, M12_PRECIOS_PROMOCIONES,
                M13_COMPRAS, M14_PROVEEDORES, M15_PROVEEDORES_CTA_CTE,
                M27_TESORERIA, M28_CAJA_BANCOS, M29_GESTION_PAGOS, M30_GESTION_COBRANZAS, M31_IMPUESTOS,
                M48_REPORTES_DINAMICOS, M49_INDICADORES_KPI, M57_CENTRO_NOTIFICACIONES, M58_AUDITORIA_SISTEMA,
                M59_SEGURIDAD_AVANZADA
        );

        // 2. Activación inteligente según Vertical de Empresa
        switch (empresa.getVertical()) {
            case COMERCIO_RETAIL -> {
                empresa.setTienePuntoDeVenta(true);
                empresa.setManejaStock(true);
                modulos.addAll(EnumSet.of(M10_PUNTO_DE_VENTA_POS, M23_CODIGOS_BARRA_QR, M66_ECOMMERCE));
            }
            case INDUSTRIA_MANUFACTURA -> {
                empresa.setManejaStock(true);
                empresa.setRealizaManufactura(true);
                empresa.setRequiereContabilidadFormal(true);
            }
            case SERVICIOS_AGENCIA -> {
                modulos.addAll(EnumSet.of(M07_CRM, M32_PRESUPUESTOS_FINANCIEROS, M33_COSTOS_RENTABILIDAD, M52_ASISTENTE_IA));
            }
            case DISTRIBUCION_LOGISTICA -> {
                empresa.setManejaStock(true);
                empresa.setTieneFlotaPropia(true);
                modulos.addAll(EnumSet.of(M11_VENDEDORES_COMISIONES, M24_LOGISTICA_DISTRIBUCION, M25_GESTION_FLOTA));
            }
            case AGRO_BIOINDUSTRIA, SALUD_FARMACIA -> {
                empresa.setManejaStock(true);
                modulos.addAll(EnumSet.of(M21_TRAZABILIDAD_LOTES, M33_COSTOS_RENTABILIDAD));
            }
            case CONSTRUCCION_OBRAS -> {
                empresa.setManejaStock(true);
                empresa.setRequiereContabilidadFormal(true);
                modulos.addAll(EnumSet.of(M32_PRESUPUESTOS_FINANCIEROS, M33_COSTOS_RENTABILIDAD));
            }
            case HOLDING_MULTIEMPRESA -> {
                empresa.setRequiereContabilidadFormal(true);
                modulos.addAll(EnumSet.of(M26_CONTABILIDAD_GENERAL, M47_BUSINESS_INTELLIGENCE, M51_ANALISIS_COMPARATIVO, M61_API_INTEGRACIONES));
            }
        }

        // 3. Atención al público / mostrador
        if (empresa.isTienePuntoDeVenta()) {
            modulos.add(M10_PUNTO_DE_VENTA_POS);
            modulos.add(M23_CODIGOS_BARRA_QR);
        }

        // 4. Mercadería física / depósitos
        if (empresa.isManejaStock()) {
            modulos.addAll(EnumSet.of(
                    M17_CONTROL_RECEPCION, M18_INVENTARIO_STOCK, M19_GESTION_DEPOSITOS,
                    M20_TRANSFERENCIAS_STOCK, M22_AJUSTES_INVENTARIO, M54_ALERTAS_INTELIGENTES
            ));
        }

        // 5. Industria o fábrica
        if (empresa.isRealizaManufactura()) {
            modulos.addAll(EnumSet.of(
                    M21_TRAZABILIDAD_LOTES, M40_GESTION_PRODUCCION, M41_PLANIFICACION_MRP,
                    M42_LISTAS_MATERIALES_BOM, M43_CONTROL_PROCESOS, M44_CONTROL_CALIDAD,
                    M45_MANTENIMIENTO, M46_COSTOS_FABRICACION
            ));
        }

        // 6. Personal a cargo
        if (empresa.isTieneEmpleados()) {
            modulos.addAll(EnumSet.of(
                    M11_VENDEDORES_COMISIONES, M34_GESTION_EMPLEADOS, M35_LIQUIDACION_SUELDOS,
                    M36_CONTROL_ASISTENCIA, M37_VACACIONES_LICENCIAS
            ));
        }

        // 7. Flota propia
        if (empresa.isTieneFlotaPropia()) {
            modulos.add(M24_LOGISTICA_DISTRIBUCION);
            modulos.add(M25_GESTION_FLOTA);
        }

        // 8. Contabilidad formal, BI avanzado e IA (Mediana, Gran Empresa o Plan PRO/ENTERPRISE_AI)
        if (empresa.isRequiereContabilidadFormal()
                || empresa.getTamano() == Empresa.TamanoEmpresa.MEDIANA
                || empresa.getTamano() == Empresa.TamanoEmpresa.GRAN_EMPRESA
                || empresa.getPlanComercial() == Empresa.PlanComercial.ENTERPRISE_AI) {
            modulos.addAll(EnumSet.of(
                    M07_CRM, M16_COMPARADOR_PRESUPUESTOS, M26_CONTABILIDAD_GENERAL,
                    M32_PRESUPUESTOS_FINANCIEROS, M33_COSTOS_RENTABILIDAD,
                    M38_EVALUACION_DESEMPENO, M39_RECLUTAMIENTO,
                    M47_BUSINESS_INTELLIGENCE, M50_PRONOSTICOS, M51_ANALISIS_COMPARATIVO,
                    M52_ASISTENTE_IA, M53_AUTOMATIZACION_PROCESOS, M55_PREDICCION_DEMANDA,
                    M56_RECONOCIMIENTO_DOCUMENTAL_OCR
            ));
        }

        // 9. Suite Corporativa de Integraciones y Portales B2B (sin M64 cosmético)
        if (empresa.getTamano() == Empresa.TamanoEmpresa.GRAN_EMPRESA
                || empresa.getPlanComercial() == Empresa.PlanComercial.ENTERPRISE_AI) {
            modulos.addAll(EnumSet.of(
                    M60_COPIAS_SEGURIDAD, M61_API_INTEGRACIONES, M62_PORTAL_CLIENTES,
                    M63_PORTAL_PROVEEDORES, M65_INTEGRACION_BANCARIA, M66_ECOMMERCE
            ));
        }

        empresa.setModulosActivos(modulos);
    }
}
