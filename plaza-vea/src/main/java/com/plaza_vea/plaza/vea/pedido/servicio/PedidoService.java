package com.plaza_vea.plaza.vea.pedido.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoCupon;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoLinea;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoCuponRepository;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoLineaRepository;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoRepository;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DireccionClienteRepository;
import com.plaza_vea.plaza.vea.entrega.servicio.EnvioService;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.PuntoRecojo;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.SlotEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Tienda;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.PuntoRecojoRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.SlotEntregaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.TiendaRepository;
import com.plaza_vea.plaza.vea.organizacion.entidad.Vendedor;
import com.plaza_vea.plaza.vea.organizacion.repositorio.VendedorRepository;
import com.plaza_vea.plaza.vea.pagos_comprobantes.entidad.IntentoPago;
import com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio.IntentoPagoRepository;
import com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio.PagoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;
import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ProductoRepository;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoDetalleDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoEntradaDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoResumenDto;
import com.plaza_vea.plaza.vea.pedido.entidad.EstadoPedido;
import com.plaza_vea.plaza.vea.pedido.entidad.Pedido;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoEstadoHistorial;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoGrupoEntrega;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoLinea;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoLineaDescuento;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoEstadoHistorialRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoGrupoEntregaRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoLineaDescuentoRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoLineaRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Cupon;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.CuponRepository;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.MotorPrecios;
import com.plaza_vea.plaza.vea.stock.servicio.StockService;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Checkout: convierte un carrito en pedido, congelando todo.
 *
 * <p>Reglas:
 * <ul>
 *   <li>Requiere cliente identificado; un carrito anonimo se asocia a el.</li>
 *   <li>Un grupo de entrega por vendedor distinto.</li>
 *   <li>Slot obligatorio en programado y recojo; no aplica a express.</li>
 *   <li>Reserva de slot atomica respetando la capacidad.</li>
 *   <li>Las reservas de stock pasan a confirmadas ligadas al pedido.</li>
 * </ul>
 */
@Service
public class PedidoService {

    private static final DateTimeFormatter SUFIJO_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final PedidoRepository pedidoRepository;
    private final PedidoGrupoEntregaRepository grupoRepository;
    private final PedidoLineaRepository lineaRepository;
    private final PedidoLineaDescuentoRepository descuentoRepository;
    private final PedidoEstadoHistorialRepository historialRepository;
    private final CarritoRepository carritoRepository;
    private final CarritoLineaRepository carritoLineaRepository;
    private final CarritoCuponRepository carritoCuponRepository;
    private final ClienteRepository clienteRepository;
    private final DireccionClienteRepository direccionRepository;
    private final PuntoRecojoRepository puntoRecojoRepository;
    private final SlotEntregaRepository slotRepository;
    private final SkuRepository skuRepository;
    private final VendedorRepository vendedorRepository;
    private final CuponRepository cuponRepository;
    private final MotorPrecios motorPrecios;
    private final EnvioService envioService;
    private final StockService stockService;
    private final TiendaRepository tiendaRepository;
    private final ProductoRepository productoRepository;
    private final PagoRepository pagoRepository;
    private final IntentoPagoRepository intentoPagoRepository;
    private final MedioPagoRepository medioPagoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         PedidoGrupoEntregaRepository grupoRepository,
                         PedidoLineaRepository lineaRepository,
                         PedidoLineaDescuentoRepository descuentoRepository,
                         PedidoEstadoHistorialRepository historialRepository,
                         CarritoRepository carritoRepository,
                         CarritoLineaRepository carritoLineaRepository,
                         CarritoCuponRepository carritoCuponRepository,
                         ClienteRepository clienteRepository,
                         DireccionClienteRepository direccionRepository,
                         PuntoRecojoRepository puntoRecojoRepository,
                         SlotEntregaRepository slotRepository,
                         SkuRepository skuRepository,
                         VendedorRepository vendedorRepository,
                         CuponRepository cuponRepository,
                         MotorPrecios motorPrecios,
                         EnvioService envioService,
                         StockService stockService,
                         TiendaRepository tiendaRepository,
                         ProductoRepository productoRepository,
                         PagoRepository pagoRepository,
                         IntentoPagoRepository intentoPagoRepository,
                         MedioPagoRepository medioPagoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.grupoRepository = grupoRepository;
        this.lineaRepository = lineaRepository;
        this.descuentoRepository = descuentoRepository;
        this.historialRepository = historialRepository;
        this.carritoRepository = carritoRepository;
        this.carritoLineaRepository = carritoLineaRepository;
        this.carritoCuponRepository = carritoCuponRepository;
        this.clienteRepository = clienteRepository;
        this.direccionRepository = direccionRepository;
        this.puntoRecojoRepository = puntoRecojoRepository;
        this.slotRepository = slotRepository;
        this.skuRepository = skuRepository;
        this.vendedorRepository = vendedorRepository;
        this.cuponRepository = cuponRepository;
        this.motorPrecios = motorPrecios;
        this.envioService = envioService;
        this.stockService = stockService;
        this.tiendaRepository = tiendaRepository;
        this.productoRepository = productoRepository;
        this.pagoRepository = pagoRepository;
        this.intentoPagoRepository = intentoPagoRepository;
        this.medioPagoRepository = medioPagoRepository;
    }

    // ------------------------------------------------------------------
    // Crear pedido
    // ------------------------------------------------------------------

    @Transactional
    public PedidoResumenDto crear(PedidoEntradaDto entrada, Long clienteId) {
        if (clienteId == null) {
            throw new BusinessException(ErrorCode.CLIENTE_REQUERIDO);
        }
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CLIENTE_REQUERIDO));

        Carrito carrito = carritoRepository.findById(entrada.carritoId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CARRITO_NO_ENCONTRADO));
        if (!carrito.estaActivo()) {
            throw new BusinessException(ErrorCode.CARRITO_YA_CONVERTIDO);
        }
        // Un carrito anonimo se asocia al cliente identificado.
        carrito.setClienteId(clienteId);

        List<CarritoLinea> lineas = carritoLineaRepository
                .findByCarritoIdOrderBySkuId(carrito.getId());
        if (lineas.isEmpty()) {
            throw new BusinessException(ErrorCode.CARRITO_VACIO);
        }

        ModalidadEntrega modalidad = carrito.getModalidad();
        Long direccionId = null;
        Long puntoRecojoId = null;
        SlotEntrega slot = null;

        if (modalidad == ModalidadEntrega.recojo) {
            puntoRecojoId = exigirPuntoRecojo(entrada, carrito.getTiendaId());
        } else {
            direccionId = exigirDireccion(entrada, clienteId);
        }

        if (modalidad != ModalidadEntrega.express) {
            slot = exigirSlot(entrada.slotId(), carrito.getTiendaId(), modalidad);
        }

        // Cotizacion con el envio ya calculado por grupo.
        List<Cupon> cupones = cuponesDe(carrito.getId());
        BigDecimal envioTotal = envioService.calcularEnvio(carrito, lineas);
        CotizacionDto cotizacion = motorPrecios.cotizar(
                carrito, lineas, cupones, entrada.medioPagoId(), envioTotal);

        // Reserva de slot atomica, solo si aplica.
        if (slot != null) {
            if (slotRepository.ocuparCupo(slot.getId()) == 0) {
                throw new BusinessException(ErrorCode.SLOT_SIN_CUPO);
            }
        }

        Pedido pedido = guardarPedido(carrito, cliente, cotizacion, entrada.medioPagoId());

        // Un grupo por vendedor distinto.
        Map<Long, List<CarritoLinea>> porVendedor = new LinkedHashMap<>();
        lineas.forEach(l -> porVendedor.computeIfAbsent(l.getVendedorId(), k -> new ArrayList<>()).add(l));

        Map<Long, BigDecimal> envioPorVendedor = envioService.envioPorVendedor(carrito, lineas);

        for (var grupo : porVendedor.entrySet()) {
            PedidoGrupoEntrega entidadGrupo = guardarGrupo(pedido, carrito, grupo.getKey(),
                    envioPorVendedor.getOrDefault(grupo.getKey(), Dinero.cero()),
                    slot, direccionId, puntoRecojoId);
            guardarLineas(entidadGrupo, grupo.getValue(), cotizacion);
        }

        // Historial: estado inicial pago_pendiente.
        registrarHistorial(pedido.getId(), null, EstadoPedido.pago_pendiente.name(),
                "Pedido creado desde el carrito " + carrito.getId());

        // Reservas de stock -> confirmadas ligadas al pedido.
        stockService.confirmarParaPedido(carrito.getId(), pedido.getId());

        // Carrito convertido.
        carrito.setEstado(Carrito.ESTADO_CONVERTIDO);
        carrito.setTokenAnonimo(null);
        carrito.setActualizadoEn(Instant.now());
        carritoRepository.save(carrito);

        return resumen(pedido);
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /**
     * Mis pedidos, paginados. Un cliente solo ve los suyos: el filtro va en la
     * query, no en el codigo.
     */
    @Transactional(readOnly = true)
    public Page<PedidoResumenDto> listarDelCliente(Long clienteId, Pageable pageable) {
        if (clienteId == null) {
            throw new BusinessException(ErrorCode.CLIENTE_REQUERIDO);
        }
        return pedidoRepository.findByClienteIdOrderByCreadoEnDesc(clienteId, pageable)
                .map(this::resumen);
    }

    /** Detalle por numero. Un cliente solo ve los suyos. */
    @Transactional(readOnly = true)
    public PedidoDetalleDto detalle(String numero, Long clienteId) {
        Pedido pedido = pedidoRepository.findByNumero(numero)
                .orElseThrow(() -> new BusinessException(ErrorCode.PEDIDO_NO_ENCONTRADO));
        exigirClientePropio(clienteId, pedido.getClienteId());
        return detalleCompleto(pedido);
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private void exigirClientePropio(Long solicitante, Long duenio) {
        if (solicitante == null) {
            throw new BusinessException(ErrorCode.CLIENTE_REQUERIDO);
        }
        if (duenio != null && !duenio.equals(solicitante)) {
            throw new BusinessException(ErrorCode.ACCESO_DENEGADO,
                    "el pedido pertenece a otro cliente");
        }
    }

    private Pedido guardarPedido(Carrito carrito, Cliente cliente,
                                 CotizacionDto cotizacion, Long medioPagoId) {
        Pedido pedido = new Pedido();
        pedido.setNumero(siguienteNumero());
        pedido.setClienteId(cliente.getId());
        pedido.setNegocioId(carrito.getNegocioId());
        pedido.setEmpresaId(empresaDeTienda(carrito.getTiendaId()));
        pedido.setCarritoId(carrito.getId());
        pedido.setEstado(EstadoPedido.pago_pendiente);
        pedido.setSubtotal(cotizacion.subtotal());
        pedido.setDescuentoTotal(cotizacion.descuentoTotal());
        pedido.setEnvioTotal(cotizacion.envioTotal());
        pedido.setTotal(cotizacion.total());
        pedido.setMoneda(cotizacion.moneda());
        pedido.setClienteEmail(cliente.getEmail());
        pedido.setClienteNombre(cliente.nombreCompleto());
        pedido.setClienteDocumento(cliente.getNumeroDocumento());
        pedido.setClienteTelefono(cliente.getTelefono());
        return pedidoRepository.save(pedido);
    }

    private PedidoGrupoEntrega guardarGrupo(Pedido pedido, Carrito carrito, Long vendedorId,
                                            BigDecimal costoEnvio, SlotEntrega slot,
                                            Long direccionId, Long puntoRecojoId) {
        PedidoGrupoEntrega grupo = new PedidoGrupoEntrega();
        grupo.setPedidoId(pedido.getId());
        grupo.setVendedorId(vendedorId);
        grupo.setTiendaId(carrito.getTiendaId());
        grupo.setModalidad(carrito.getModalidad());
        grupo.setZonaId(carrito.getZonaId());
        grupo.setCostoEnvio(Dinero.redondearOtroCero(costoEnvio));

        if (carrito.getModalidad() == ModalidadEntrega.recojo) {
            PuntoRecojo punto = puntoRecojoRepository.findById(puntoRecojoId).orElseThrow();
            grupo.setPuntoRecojoId(punto.getId());
            grupo.setDireccionTexto(punto.getDireccion());
        } else {
            DireccionCliente direccion = direccionRepository
                    .findByIdAndClienteIdAndActivaTrue(direccionId, pedido.getClienteId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.DIRECCION_REQUERIDA));
            grupo.setDireccionTexto(direccion.getDireccion());
            grupo.setLatitud(direccion.getLatitud());
            grupo.setLongitud(direccion.getLongitud());
        }

        if (slot != null) {
            grupo.setSlotId(slot.getId());
            grupo.setFechaProgramada(slot.getFecha());
            grupo.setHoraInicio(slot.getHoraInicio());
            grupo.setHoraFin(slot.getHoraFin());
        }
        return grupoRepository.save(grupo);
    }

    private void guardarLineas(PedidoGrupoEntrega grupo, List<CarritoLinea> lineas,
                               CotizacionDto cotizacion) {
        Map<Long, CotizacionDto.LineaCotizadaDto> porSku = new HashMap<>();
        cotizacion.lineas().forEach(l -> porSku.put(l.skuId(), l));

        for (CarritoLinea linea : lineas) {
            Sku sku = skuRepository.findById(linea.getSkuId()).orElseThrow();
            CotizacionDto.LineaCotizadaDto calculada = porSku.get(linea.getSkuId());
            if (calculada == null) {
                throw new BusinessException(ErrorCode.ERROR_INTERNO, "linea sin cotizar");
            }

            PedidoLinea entidad = new PedidoLinea();
            entidad.setGrupoId(grupo.getId());
            entidad.setSkuId(sku.getId());
            entidad.setCodigoSnapshot(sku.getCodigo());
            entidad.setNombreSnapshot(nombreDeProducto(sku));
            entidad.setCantidad(linea.getCantidad());
            entidad.setPrecioUnitario(calculada.precioUnitario());
            entidad.setDescuentoUnitario(calculada.descuentoUnitario());
            entidad.setTotalLinea(calculada.totalLinea());
            PedidoLinea guardada = lineaRepository.save(entidad);

            guardarDescuentos(guardada, calculada);
        }
    }

    /**
     * Detalle de descuentos por linea: suma exactamente
     * {@code descuentoUnitario * cantidad}, separando cada via.
     */
    private void guardarDescuentos(PedidoLinea linea, CotizacionDto.LineaCotizadaDto calculada) {
        for (CotizacionDto.DescuentoDetalleDto detalle : calculada.descuentos()) {
            if (detalle.monto().signum() <= 0) {
                continue;
            }
            PedidoLineaDescuento descuento = new PedidoLineaDescuento();
            descuento.setPedidoLineaId(linea.getId());
            switch (detalle.tipo()) {
                case CotizacionDto.DescuentoDetalleDto.TIPO_PROMOCION ->
                        descuento.setPromocionId(detalle.referenciaId());
                case CotizacionDto.DescuentoDetalleDto.TIPO_CUPON ->
                        descuento.setCuponId(detalle.referenciaId());
                default -> descuento.setMedioPagoId(detalle.referenciaId());
            }
            descuento.setMonto(detalle.monto());
            descuentoRepository.save(descuento);
        }
    }

    private void registrarHistorial(Long pedidoId, String anterior, String nuevo, String comentario) {
        PedidoEstadoHistorial fila = new PedidoEstadoHistorial();
        fila.setPedidoId(pedidoId);
        fila.setEstadoAnterior(anterior);
        fila.setEstadoNuevo(nuevo);
        fila.setComentario(comentario);
        historialRepository.save(fila);
    }

    // ------------------------------------------------------------------
    // Validaciones de entrada
    // ------------------------------------------------------------------

    private Long exigirPuntoRecojo(PedidoEntradaDto entrada, Long tiendaId) {
        if (entrada.puntoRecojoId() == null) {
            throw new BusinessException(ErrorCode.PUNTO_RECOJO_REQUERIDO);
        }
        PuntoRecojo punto = puntoRecojoRepository.findById(entrada.puntoRecojoId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PUNTO_RECOJO_REQUERIDO));
        if (!punto.isActivo() || !punto.getTiendaId().equals(tiendaId)) {
            throw new BusinessException(ErrorCode.PUNTO_RECOJO_REQUERIDO,
                    "el punto de recojo no pertenece a la tienda del carrito");
        }
        return punto.getId();
    }

    private Long exigirDireccion(PedidoEntradaDto entrada, Long clienteId) {
        if (entrada.direccionId() == null) {
            throw new BusinessException(ErrorCode.DIRECCION_REQUERIDA);
        }
        DireccionCliente direccion = direccionRepository
                .findByIdAndClienteIdAndActivaTrue(entrada.direccionId(), clienteId)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIRECCION_REQUERIDA));
        return direccion.getId();
    }

    private SlotEntrega exigirSlot(Long slotId, Long tiendaId, ModalidadEntrega modalidad) {
        if (slotId == null) {
            throw new BusinessException(ErrorCode.SLOT_REQUERIDO,
                    "modalidad " + modalidad);
        }
        SlotEntrega slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SLOT_NO_ENCONTRADO));
        if (!slot.getTiendaId().equals(tiendaId) || slot.getModalidad() != modalidad) {
            throw new BusinessException(ErrorCode.SLOT_NO_ENCONTRADO,
                    "el slot no corresponde a la tienda o modalidad del carrito");
        }
        if (!slot.isActivo()) {
            throw new BusinessException(ErrorCode.SLOT_NO_ENCONTRADO, "slot inactivo");
        }
        return slot;
    }

    // ------------------------------------------------------------------
    // Numero de pedido
    // ------------------------------------------------------------------

    /**
     * Numero unico y legible: PV + fecha + sufijo (PV-20261127-0842).
     * Si choca con uno existente, reintenta.
     */
    private String siguienteNumero() {
        String fecha = LocalDate.now().format(SUFIJO_FECHA);
        for (int intento = 0; intento < 20; intento++) {
            int sufijo = ThreadLocalRandom.current().nextInt(1000, 10000);
            String numero = "PV-" + fecha + "-" + sufijo;
            if (pedidoRepository.findByNumero(numero).isEmpty()) {
                return numero;
            }
        }
        throw new BusinessException(ErrorCode.ERROR_INTERNO,
                "no se pudo asignar un numero de pedido unico");
    }

    private Long empresaDeTienda(Long tiendaId) {
        return tiendaRepository.findById(tiendaId)
                .map(t -> t.getEmpresaId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO, "tienda"));
    }

    private String nombreDeProducto(Sku sku) {
        return skuRepository.findById(sku.getId())
                .map(s -> productoRepository.findById(s.getProductoId())
                        .map(p -> p.getNombre()).orElse(s.getCodigo()))
                .orElse(sku.getCodigo());
    }

    private List<Cupon> cuponesDe(Long carritoId) {
        List<Long> ids = carritoCuponRepository.findByCarritoId(carritoId).stream()
                .map(CarritoCupon::getCuponId)
                .toList();
        return ids.isEmpty() ? List.of() : cuponRepository.findAllById(ids);
    }

    private PedidoResumenDto resumen(Pedido pedido) {
        int lineas = lineaRepository.findByGrupoIdIn(
                        grupoRepository.findByPedidoId(pedido.getId()).stream()
                                .map(PedidoGrupoEntrega::getId).toList())
                .size();
        return new PedidoResumenDto(pedido.getId(), pedido.getNumero(),
                pedido.getEstado().name(), pedido.getSubtotal(), pedido.getDescuentoTotal(),
                pedido.getEnvioTotal(), pedido.getTotal(), pedido.getMoneda(),
                pedido.getCreadoEn(), lineas);
    }

    private PedidoDetalleDto detalleCompleto(Pedido pedido) {
        List<PedidoGrupoEntrega> grupos = grupoRepository.findByPedidoId(pedido.getId());
        List<Long> grupoIds = grupos.stream().map(PedidoGrupoEntrega::getId).toList();
        List<PedidoLinea> lineas = lineaRepository.findByGrupoIdIn(grupoIds);
        List<PedidoLineaDescuento> descuentos = descuentoRepository
                .findByPedidoLineaIdIn(lineas.stream().map(PedidoLinea::getId).toList());

        Map<Long, List<PedidoLinea>> lineasPorGrupo = new HashMap<>();
        lineas.forEach(l -> lineasPorGrupo.computeIfAbsent(l.getGrupoId(), k -> new ArrayList<>()).add(l));

        Map<Long, List<PedidoLineaDescuento>> descPorLinea = new HashMap<>();
        descuentos.forEach(d -> descPorLinea.computeIfAbsent(d.getPedidoLineaId(),
                k -> new ArrayList<>()).add(d));

        List<PedidoDetalleDto.GrupoDto> gruposDto = new ArrayList<>();
        for (PedidoGrupoEntrega g : grupos) {
            List<PedidoDetalleDto.LineaDto> lineasDto = new ArrayList<>();
            for (PedidoLinea l : lineasPorGrupo.getOrDefault(g.getId(), List.of())) {
                List<PedidoDetalleDto.DescuentoDto> dts = descPorLinea
                        .getOrDefault(l.getId(), List.of()).stream()
                        .map(d -> new PedidoDetalleDto.DescuentoDto(
                                d.getPromocionId(), d.getCuponId(), d.getMedioPagoId(),
                                d.getMonto()))
                        .toList();
                lineasDto.add(new PedidoDetalleDto.LineaDto(
                        l.getId(), l.getSkuId(), l.getCodigoSnapshot(), l.getNombreSnapshot(),
                        l.getCantidad(), l.getPrecioUnitario(), l.getDescuentoUnitario(),
                        l.getTotalLinea(), dts));
            }
            gruposDto.add(new PedidoDetalleDto.GrupoDto(
                    g.getId(), g.getVendedorId(), nombreDeVendedor(g.getVendedorId()),
                    g.getTiendaId(), nombreDeTienda(g.getTiendaId()),
                    g.getModalidad(), g.getEstado().name(),
                    g.getSlotId(), g.getFechaProgramada(), g.getHoraInicio(), g.getHoraFin(),
                    g.getDireccionTexto(), g.getPuntoRecojoId(), g.getCostoEnvio(),
                    lineasDto));
        }

        List<PedidoDetalleDto.HistorialDto> historial = historialRepository
                .findByPedidoIdOrderByCreadoEnAsc(pedido.getId()).stream()
                .map(h -> new PedidoDetalleDto.HistorialDto(
                        h.getEstadoAnterior(), h.getEstadoNuevo(),
                        h.getComentario(), h.getCreadoEn()))
                .toList();

        return new PedidoDetalleDto(
                pedido.getId(), pedido.getNumero(), pedido.getEstado().name(),
                pedido.getClienteId(), pedido.getClienteEmail(), pedido.getClienteNombre(),
                pedido.getNegocioId(), pedido.getSubtotal(), pedido.getDescuentoTotal(),
                pedido.getEnvioTotal(), pedido.getTotal(), pedido.getMoneda(),
                pedido.getCreadoEn(), gruposDto, pagosDe(pedido.getId()), historial);
    }

    private List<PedidoDetalleDto.PagoDto> pagosDe(Long pedidoId) {
        return pagoRepository.findByPedidoId(pedidoId).stream()
                .map(p -> new PedidoDetalleDto.PagoDto(
                        p.getId(),
                        p.getMedioPagoId(),
                        nombreDeMedioPago(p.getMedioPagoId()),
                        p.getMonto(),
                        p.getEstado().name(),
                        p.getReferenciaPasarela(),
                        p.getCreadoEn(),
                        intentoPagoRepository.findByPagoIdOrderByCreadoEnAsc(p.getId()).stream()
                                .map(i -> new PedidoDetalleDto.IntentoDto(
                                        i.getId(), i.getPasarela(), i.getEstado(),
                                        i.getCodigoRespuesta(), i.getMensaje(), i.getCreadoEn()))
                                .toList()))
                .toList();
    }

    private String nombreDeMedioPago(Long medioPagoId) {
        return medioPagoRepository.findById(medioPagoId)
                .map(m -> m.getNombre()).orElse(null);
    }

    private String nombreDeVendedor(Long vendedorId) {
        return vendedorRepository.findById(vendedorId).map(Vendedor::getNombre).orElse(null);
    }

    private String nombreDeTienda(Long tiendaId) {
        return tiendaRepository.findById(tiendaId).map(t -> t.getNombre()).orElse(null);
    }

    // ------------------------------------------------------------------
    // Admin
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<PedidoResumenDto> listarTodos(String estado, Pageable pageable) {
        Page<Pedido> page;
        if (estado != null && !estado.isBlank()) {
            EstadoPedido estadoPedido = parseEstado(estado);
            page = pedidoRepository.findByEstadoOrderByCreadoEnDesc(estadoPedido, pageable);
        } else {
            page = pedidoRepository.findAllByOrderByCreadoEnDesc(pageable);
        }
        return page.map(this::resumen);
    }

    @Transactional(readOnly = true)
    public PedidoDetalleDto detalleAdmin(String numero) {
        Pedido pedido = pedidoRepository.findByNumero(numero)
                .orElseThrow(() -> new BusinessException(ErrorCode.PEDIDO_NO_ENCONTRADO));
        return detalleCompleto(pedido);
    }

    @Transactional
    public PedidoDetalleDto cambiarEstado(String numero, String nuevoEstado, String comentario, Long actorClienteId) {
        Pedido pedido = pedidoRepository.findByNumero(numero)
                .orElseThrow(() -> new BusinessException(ErrorCode.PEDIDO_NO_ENCONTRADO));
        EstadoPedido destino = parseEstado(nuevoEstado);
        EstadoPedido origen = pedido.getEstado();
        if (origen == destino) {
            return detalleCompleto(pedido);
        }
        validarTransicion(origen, destino);

        int actualizados = pedidoRepository.cambiarEstado(pedido.getId(), origen, destino);
        if (actualizados == 0) {
            throw new BusinessException(ErrorCode.CONFLICTO_CONCURRENCIA,
                    "el pedido cambió de estado, recarga e intenta de nuevo");
        }
        pedido.setEstado(destino);
        String nota = (comentario == null || comentario.isBlank())
                ? "Estado actualizado por administrador"
                : comentario.trim();
        if (actorClienteId != null) {
            nota = nota + " (actor clienteId=" + actorClienteId + ")";
        }
        registrarHistorial(pedido.getId(), origen.name(), destino.name(), nota);
        return detalleCompleto(pedido);
    }

    @Transactional(readOnly = true)
    public com.plaza_vea.plaza.vea.pedido.dto.AdminDashboardDto resumenDashboard() {
        Instant inicioDia = LocalDate.now().atStartOfDay().atZone(java.time.ZoneId.systemDefault()).toInstant();
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoPedido e : EstadoPedido.values()) {
            porEstado.put(e.name(), pedidoRepository.countByEstado(e));
        }
        long total = pedidoRepository.count();
        long hoy = pedidoRepository.countByCreadoEnAfter(inicioDia);
        BigDecimal ventasHoy = pedidoRepository.sumTotalByEstadoInAndCreadoEnAfter(
                List.of(EstadoPedido.pagado, EstadoPedido.en_preparacion, EstadoPedido.listo_para_despacho,
                        EstadoPedido.listo_para_recojo, EstadoPedido.en_camino, EstadoPedido.entregado),
                inicioDia);
        List<PedidoResumenDto> recientes = pedidoRepository.findAllByOrderByCreadoEnDesc(
                        org.springframework.data.domain.PageRequest.of(0, 8))
                .map(this::resumen)
                .getContent();
        return new com.plaza_vea.plaza.vea.pedido.dto.AdminDashboardDto(total, hoy,
                ventasHoy == null ? Dinero.cero() : Dinero.redondear(ventasHoy), porEstado, recientes);
    }

    private EstadoPedido parseEstado(String estado) {
        try {
            return EstadoPedido.valueOf(estado.trim().toLowerCase());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.VALIDACION, "estado de pedido inválido: " + estado);
        }
    }

    private void validarTransicion(EstadoPedido origen, EstadoPedido destino) {
        // Transiciones operativas permitidas (matriz simple y explícita).
        boolean ok = switch (origen) {
            case creado, pago_pendiente -> destino == EstadoPedido.pagado
                    || destino == EstadoPedido.cancelado
                    || destino == EstadoPedido.pago_rechazado;
            case pagado -> destino == EstadoPedido.en_preparacion || destino == EstadoPedido.cancelado;
            case en_preparacion -> destino == EstadoPedido.listo_para_despacho
                    || destino == EstadoPedido.listo_para_recojo
                    || destino == EstadoPedido.cancelado;
            case listo_para_despacho -> destino == EstadoPedido.en_camino || destino == EstadoPedido.cancelado;
            case listo_para_recojo -> destino == EstadoPedido.entregado || destino == EstadoPedido.cancelado;
            case en_camino -> destino == EstadoPedido.entregado || destino == EstadoPedido.devuelto;
            case entregado -> destino == EstadoPedido.devuelto;
            case pago_rechazado -> destino == EstadoPedido.pago_pendiente || destino == EstadoPedido.cancelado;
            case cancelado, devuelto -> false;
        };
        if (!ok) {
            throw new BusinessException(ErrorCode.TRANSICION_NO_PERMITIDA,
                    "no se puede pasar de " + origen + " a " + destino);
        }
    }
}