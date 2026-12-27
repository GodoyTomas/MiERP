package com.godoytomas.mierp.modules.sales;

import com.godoytomas.mierp.core.security.AntiFraudeService;
import com.godoytomas.mierp.core.security.BovedaCriptograficaService;
import com.godoytomas.mierp.core.tenant.CodigoModulo;
import com.godoytomas.mierp.core.tenant.Empresa;
import com.godoytomas.mierp.core.tenant.EmpresaRepository;
import com.godoytomas.mierp.core.tenant.RecursoNoEncontradoException;
import com.godoytomas.mierp.core.tenant.Sucursal;
import com.godoytomas.mierp.core.tenant.SucursalRepository;
import com.godoytomas.mierp.modules.inventory.Deposito;
import com.godoytomas.mierp.modules.inventory.DepositoRepository;
import com.godoytomas.mierp.modules.inventory.Producto;
import com.godoytomas.mierp.modules.inventory.ProductoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class FacturacionService {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private final ConcurrentHashMap<Long, Object> tenantInvoiceLocks = new ConcurrentHashMap<>();

    private final ComprobanteVentaRepository comprobanteRepository;
    private final ClienteRepository clienteRepository;
    private final EmpresaRepository empresaRepository;
    private final SucursalRepository sucursalRepository;
    private final DepositoRepository depositoRepository;
    private final ProductoRepository productoRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AntiFraudeService antiFraudeService;
    private final BovedaCriptograficaService bovedaService;

    public FacturacionService(ComprobanteVentaRepository comprobanteRepository,
                              ClienteRepository clienteRepository,
                              EmpresaRepository empresaRepository,
                              SucursalRepository sucursalRepository,
                              DepositoRepository depositoRepository,
                              ProductoRepository productoRepository,
                              ApplicationEventPublisher eventPublisher,
                              AntiFraudeService antiFraudeService,
                              BovedaCriptograficaService bovedaService) {
        this.comprobanteRepository = comprobanteRepository;
        this.clienteRepository = clienteRepository;
        this.empresaRepository = empresaRepository;
        this.sucursalRepository = sucursalRepository;
        this.depositoRepository = depositoRepository;
        this.productoRepository = productoRepository;
        this.eventPublisher = eventPublisher;
        this.antiFraudeService = antiFraudeService;
        this.bovedaService = bovedaService;
    }

    @Transactional
    public ComprobanteVenta emitirComprobante(Long empresaId, ComprobanteVenta comprobante, Long depositoId, boolean enCuentaCorriente) {
        Object lock = tenantInvoiceLocks.computeIfAbsent(empresaId, k -> new Object());
        synchronized (lock) {
            return emitirComprobanteInterno(empresaId, comprobante, depositoId, enCuentaCorriente);
        }
    }

    private ComprobanteVenta emitirComprobanteInterno(Long empresaId, ComprobanteVenta comprobante, Long depositoId, boolean enCuentaCorriente) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa no encontrada: " + empresaId));

        comprobante.setId(null); // Prevenir Mass Assignment / sobrescritura de facturas existentes
        comprobante.setEmpresa(empresa);

        Sucursal sucursal = resolverSucursal(empresa, comprobante.getSucursal());
        comprobante.setSucursal(sucursal);

        Cliente cliente = resolverCliente(empresa, comprobante.getCliente());
        comprobante.setCliente(cliente);

        Long depositoEfectivoId = resolverDepositoId(empresaId, depositoId);

        if (comprobante.getTipo() == null) {
            comprobante.setTipo(ComprobanteVenta.TipoComprobante.FACTURA_A);
        }
        if (comprobante.getPuntoVenta() == null) {
            comprobante.setPuntoVenta(sucursal.getPuntoVentaArca() != null ? sucursal.getPuntoVentaArca() : 1);
        }
        if (comprobante.getNumeroComprobante() == null) {
            Long maxNum = comprobanteRepository.findMaxNumeroComprobante(empresaId);
            comprobante.setNumeroComprobante((maxNum != null ? maxNum : 140L) + 1L);
        }
        if (comprobante.getFechaEmision() == null) {
            comprobante.setFechaEmision(LocalDateTime.now());
        }

        BigDecimal netoAcumulado = BigDecimal.ZERO;
        BigDecimal ivaAcumulado = BigDecimal.ZERO;

        List<DetalleComprobanteVenta> items = comprobante.getItems() != null
                ? comprobante.getItems()
                : new ArrayList<>();
        comprobante.setItems(items);

        if (!items.isEmpty()) {
            for (DetalleComprobanteVenta item : items) {
                item.setId(null);
                item.setComprobante(comprobante);

                Producto producto = resolverProducto(empresaId, item.getProducto());
                item.setProducto(producto);

                BigDecimal cantidad = item.getCantidad() != null ? item.getCantidad() : BigDecimal.ONE;
                if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("La cantidad del ítem '" + producto.getNombre() + "' debe ser mayor a cero.");
                }
                BigDecimal precioUnitario = item.getPrecioUnitario() != null
                        ? item.getPrecioUnitario()
                        : producto.getPrecioVentaBase();
                if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("El precio unitario no puede ser negativo.");
                }
                BigDecimal descuento = item.getPorcentajeDescuento() != null
                        ? item.getPorcentajeDescuento()
                        : BigDecimal.ZERO;
                if (descuento.compareTo(BigDecimal.ZERO) < 0 || descuento.compareTo(CIEN) > 0) {
                    throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0% y 100%.");
                }

                item.setCantidad(cantidad);
                item.setPrecioUnitario(precioUnitario);
                item.setPorcentajeDescuento(descuento);

                BigDecimal bruto = precioUnitario.multiply(cantidad);
                BigDecimal factorDescuento = BigDecimal.ONE.subtract(
                        descuento.divide(CIEN, 4, RoundingMode.HALF_UP)
                );
                BigDecimal netoLinea = bruto.multiply(factorDescuento).setScale(2, RoundingMode.HALF_UP);
                item.setSubtotalLinea(netoLinea);

                BigDecimal alicuotaIva = (comprobante.getTipo() == ComprobanteVenta.TipoComprobante.FACTURA_C)
                        ? BigDecimal.ZERO
                        : (producto.getAlicuotaIva() != null ? producto.getAlicuotaIva() : new BigDecimal("21.00"));
                BigDecimal ivaLinea = netoLinea.multiply(alicuotaIva)
                        .divide(CIEN, 2, RoundingMode.HALF_UP);

                netoAcumulado = netoAcumulado.add(netoLinea);
                ivaAcumulado = ivaAcumulado.add(ivaLinea);
            }
        } else {
            netoAcumulado = comprobante.getSubtotalNeto() != null
                    ? comprobante.getSubtotalNeto().setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            if (netoAcumulado.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El comprobante debe incluir ítems o un importe neto mayor a cero.");
            }
            BigDecimal alicuota = (comprobante.getTipo() == ComprobanteVenta.TipoComprobante.FACTURA_C)
                    ? BigDecimal.ZERO
                    : new BigDecimal("21.00");
            ivaAcumulado = netoAcumulado.multiply(alicuota)
                    .divide(CIEN, 2, RoundingMode.HALF_UP);
        }

        comprobante.setSubtotalNeto(netoAcumulado);
        comprobante.setTotalIva(ivaAcumulado);
        comprobante.setTotalFinal(netoAcumulado.add(ivaAcumulado));

        antiFraudeService.validarMontoOperacion(empresaId, "COMPROBANTE_" + comprobante.getTipo(), comprobante.getTotalFinal());
        antiFraudeService.verificarNoDuplicadoReciente(empresaId,
                "VENTA|" + comprobante.getTipo() + "|" + cliente.getId() + "|" + comprobante.getTotalFinal());

        if (enCuentaCorriente && empresa.getModulosActivos().contains(CodigoModulo.M08_CLIENTES_CTA_CTE)) {
            BigDecimal saldoActual = cliente.getSaldoCuentaCorriente() != null ? cliente.getSaldoCuentaCorriente() : BigDecimal.ZERO;
            if (comprobante.getTipo() == ComprobanteVenta.TipoComprobante.NOTA_CREDITO) {
                BigDecimal nuevoSaldo = saldoActual.subtract(comprobante.getTotalFinal());
                cliente.setSaldoCuentaCorriente(nuevoSaldo.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : nuevoSaldo);
            } else {
                BigDecimal limite = cliente.getLimiteCredito() != null ? cliente.getLimiteCredito() : BigDecimal.ZERO;
                BigDecimal nuevoSaldo = saldoActual.add(comprobante.getTotalFinal());
                if (limite.compareTo(BigDecimal.ZERO) > 0 && nuevoSaldo.compareTo(limite) > 0) {
                    throw new IllegalStateException("Operación rechazada: El cliente supera su límite de crédito autorizado.");
                }
                cliente.setSaldoCuentaCorriente(nuevoSaldo);
            }
            clienteRepository.save(cliente);
        }

        if (esComprobanteFiscal(comprobante.getTipo()) &&
                empresa.getModulosActivos().contains(CodigoModulo.M09_FACTURACION_ARCA)) {
            String caeGenerado = String.valueOf(ThreadLocalRandom.current().nextLong(70000000000000L, 79999999999999L));
            comprobante.setCaeArca(caeGenerado);
            comprobante.setVencimientoCaeArca(LocalDate.now().plusDays(10));
        }

        ComprobanteVenta guardado = comprobanteRepository.save(comprobante);
        bovedaService.sellarComprobanteVenta(guardado);
        eventPublisher.publishEvent(new VentaConfirmadaEvent(guardado, depositoEfectivoId));

        return guardado;
    }

    private Long resolverDepositoId(Long empresaId, Long depositoId) {
        if (depositoId != null) {
            Deposito dep = depositoRepository.findById(depositoId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Depósito no encontrado: " + depositoId));
            if (!dep.getEmpresa().getId().equals(empresaId)) {
                throw new IllegalArgumentException("El depósito indicado no pertenece a la empresa activa.");
            }
            return dep.getId();
        }
        return depositoRepository.findByEmpresaIdAndActivoTrue(empresaId).stream()
                .map(Deposito::getId)
                .findFirst()
                .orElse(null);
    }

    private Sucursal resolverSucursal(Empresa empresa, Sucursal sucursalReq) {
        if (sucursalReq != null && sucursalReq.getId() != null) {
            Sucursal encontrada = sucursalRepository.findById(sucursalReq.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Sucursal no encontrada: " + sucursalReq.getId()));
            if (!encontrada.getEmpresa().getId().equals(empresa.getId())) {
                throw new IllegalArgumentException("La sucursal indicada no pertenece a la empresa activa.");
            }
            return encontrada;
        }
        return sucursalRepository.findByEmpresaId(empresa.getId()).stream()
                .findFirst()
                .orElseGet(() -> sucursalRepository.save(Sucursal.builder()
                        .empresa(empresa)
                        .codigo("SUC-001")
                        .nombre("Casa Central")
                        .puntoVentaArca(1)
                        .esCasaMatriz(true)
                        .activa(true)
                        .build()));
    }

    private Cliente resolverCliente(Empresa empresa, Cliente clienteReq) {
        if (clienteReq != null && clienteReq.getId() != null) {
            Cliente encontrado = clienteRepository.findById(clienteReq.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + clienteReq.getId()));
            if (!encontrado.getEmpresa().getId().equals(empresa.getId())) {
                throw new IllegalArgumentException("El cliente indicado no pertenece a la empresa activa.");
            }
            return encontrado;
        }
        if (clienteReq != null && clienteReq.getRazonSocialNombre() != null && !clienteReq.getRazonSocialNombre().isBlank()) {
            String nombreBuscado = clienteReq.getRazonSocialNombre().trim();
            return clienteRepository.findByEmpresaIdAndActivoTrue(empresa.getId()).stream()
                    .filter(c -> c.getRazonSocialNombre().equalsIgnoreCase(nombreBuscado))
                    .findFirst()
                    .orElseGet(() -> clienteRepository.save(Cliente.builder()
                            .empresa(empresa)
                            .razonSocialNombre(nombreBuscado)
                            .documentoFiscal(clienteReq.getDocumentoFiscal() != null && !clienteReq.getDocumentoFiscal().isBlank()
                                    ? clienteReq.getDocumentoFiscal().trim()
                                    : "20-" + ThreadLocalRandom.current().nextInt(10000000, 99999999) + "-1")
                            .condicionIva(clienteReq.getCondicionIva() != null
                                    ? clienteReq.getCondicionIva()
                                    : Empresa.CondicionIva.RESPONSABLE_INSCRIPTO)
                            .limiteCredito(BigDecimal.ZERO)
                            .saldoCuentaCorriente(BigDecimal.ZERO)
                            .activo(true)
                            .build()));
        }
        return clienteRepository.findByEmpresaIdAndActivoTrue(empresa.getId()).stream()
                .findFirst()
                .orElseGet(() -> clienteRepository.save(Cliente.builder()
                        .empresa(empresa)
                        .razonSocialNombre("Consumidor Final")
                        .documentoFiscal("00-00000000-0")
                        .condicionIva(Empresa.CondicionIva.EXENTO)
                        .limiteCredito(BigDecimal.ZERO)
                        .saldoCuentaCorriente(BigDecimal.ZERO)
                        .activo(true)
                        .build()));
    }

    private Producto resolverProducto(Long empresaId, Producto productoReq) {
        if (productoReq == null || productoReq.getId() == null) {
            throw new IllegalArgumentException("Cada ítem del comprobante debe especificar un producto válido.");
        }
        Producto producto = productoRepository.findById(productoReq.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + productoReq.getId()));
        if (!producto.getEmpresa().getId().equals(empresaId)) {
            throw new IllegalArgumentException("El producto indicado no pertenece a la empresa activa.");
        }
        return producto;
    }

    private boolean esComprobanteFiscal(ComprobanteVenta.TipoComprobante tipo) {
        return tipo == ComprobanteVenta.TipoComprobante.FACTURA_A ||
                tipo == ComprobanteVenta.TipoComprobante.FACTURA_B ||
                tipo == ComprobanteVenta.TipoComprobante.FACTURA_C ||
                tipo == ComprobanteVenta.TipoComprobante.NOTA_CREDITO ||
                tipo == ComprobanteVenta.TipoComprobante.TICKET_POS;
    }
}
