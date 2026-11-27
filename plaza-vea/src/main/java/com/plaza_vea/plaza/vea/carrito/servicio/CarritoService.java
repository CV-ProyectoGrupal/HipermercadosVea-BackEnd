package com.plaza_vea.plaza.vea.carrito.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.carrito.dto.CarritoCreadoDto;
import com.plaza_vea.plaza.vea.carrito.dto.CarritoDto;
import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoCupon;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoLinea;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoCuponRepository;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoLineaRepository;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoRepository;
import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ProductoRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuModalidadRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.entrega.servicio.EnvioService;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Tienda;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.TiendaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.servicio.GeografiaService;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Cupon;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.CuponRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.MotorPrecios;
import com.plaza_vea.plaza.vea.stock.servicio.StockService;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Carrito: creacion resolviendo la tienda por cobertura, lineas con todas las
 * validaciones, reservas de stock, cupones y cotizacion.
 *
 * <p>Servicio transaccional: cada operacion que escribe es una transaccion.
 */
@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final CarritoLineaRepository carritoLineaRepository;
    private final CarritoCuponRepository carritoCuponRepository;
    private final GeografiaService geografiaService;
    private final TiendaRepository tiendaRepository;
    private final SkuRepository skuRepository;
    private final SkuModalidadRepository skuModalidadRepository;
    private final StockService stockService;
    private final MotorPrecios motorPrecios;
    private final EnvioService envioService;
    private final CuponRepository cuponRepository;
    private final ProductoRepository productoRepository;
    private final PrecioBaseRepository precioBaseRepository;

    public CarritoService(CarritoRepository carritoRepository,
                          CarritoLineaRepository carritoLineaRepository,
                          CarritoCuponRepository carritoCuponRepository,
                          GeografiaService geografiaService,
                          TiendaRepository tiendaRepository,
                          SkuRepository skuRepository,
                          SkuModalidadRepository skuModalidadRepository,
                          StockService stockService,
                          MotorPrecios motorPrecios,
                          EnvioService envioService,
                          CuponRepository cuponRepository,
                          ProductoRepository productoRepository,
                          PrecioBaseRepository precioBaseRepository) {
        this.carritoRepository = carritoRepository;
        this.carritoLineaRepository = carritoLineaRepository;
        this.carritoCuponRepository = carritoCuponRepository;
        this.geografiaService = geografiaService;
        this.tiendaRepository = tiendaRepository;
        this.skuRepository = skuRepository;
        this.skuModalidadRepository = skuModalidadRepository;
        this.stockService = stockService;
        this.motorPrecios = motorPrecios;
        this.envioService = envioService;
        this.cuponRepository = cuponRepository;
        this.productoRepository = productoRepository;
        this.precioBaseRepository = precioBaseRepository;
    }

    // ------------------------------------------------------------------
    // Crear
    // ------------------------------------------------------------------

    /**
     * Crea un carrito. La tienda se resuelve a partir de la cobertura; si no
     * hay cobertura para negocio + distrito + modalidad, se rechaza.
     */
    @Transactional
    public CarritoCreadoDto crear(Long negocioId, Long distritoId,
                                  ModalidadEntrega modalidad, Long clienteId) {
        // Valida distrito y que exista cobertura para esa combinacion exacta.
        Long tiendaId = geografiaService.resolverTienda(distritoId, negocioId, modalidad);
        Tienda tienda = tiendaRepository.findById(tiendaId).orElseThrow();

        Carrito carrito = new Carrito();
        if (clienteId != null) {
            carrito.setClienteId(clienteId);
        } else {
            carrito.setTokenAnonimo(UUID.randomUUID());
        }
        carrito.setNegocioId(negocioId);
        carrito.setZonaId(distritoId);
        carrito.setTiendaId(tiendaId);
        carrito.setModalidad(modalidad);
        carrito.setEstado(Carrito.ESTADO_ACTIVO);
        Carrito guardado = carritoRepository.save(carrito);

        return new CarritoCreadoDto(guardado.getId(), guardado.getTokenAnonimo(),
                negocioId, distritoId, tiendaId, tienda.getNombre(), modalidad,
                guardado.getEstado());
    }

    // ------------------------------------------------------------------
    // Lineas
    // ------------------------------------------------------------------

    /** Agrega o actualiza la cantidad de un SKU. Reserva stock con vencimiento. */
    @Transactional
    public CarritoDto agregarLinea(Long carritoId, Long skuId, int cantidad, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        validarSku(skuId);
        validarModalidad(skuId, carrito);
        validarLimiteExpress(carrito, cantidadParaAgregar(carrito, skuId, cantidad));

        stockService.reservarParaCarrito(
                carritoId, skuId, carrito.getTiendaId(), cantidad, carrito.getNegocioId());

        guardarLinea(carrito, skuId, cantidad);
        carritoRepository.save(actualizar(carrito));
        return ver(carritoId, token, clienteId);
    }

    /** Cambia la cantidad de una linea existente. */
    @Transactional
    public CarritoDto cambiarCantidad(Long carritoId, Long skuId, int cantidad, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        exigirLinea(carritoId, skuId);
        validarSku(skuId);
        validarModalidad(skuId, carrito);
        validarLimiteExpress(carrito, unidadesTotalesExcluyendo(carrito, skuId) + cantidad);

        stockService.reservarParaCarrito(carritoId, skuId, carrito.getTiendaId(),
                cantidad, carrito.getNegocioId());

        guardarLinea(carrito, skuId, cantidad);
        carritoRepository.save(actualizar(carrito));
        return ver(carritoId, token, clienteId);
    }

    /** Quita una linea y libera su reserva. */
    @Transactional
    public CarritoDto quitarLinea(Long carritoId, Long skuId, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        CarritoLinea linea = exigirLinea(carritoId, skuId);

        carritoLineaRepository.delete(linea);
        // Bajar la reserva a 0 libera exactamente esa cantidad.
        stockService.reservarParaCarrito(carritoId, skuId, carrito.getTiendaId(),
                0, carrito.getNegocioId());

        return ver(carritoId, token, clienteId);
    }

    // ------------------------------------------------------------------
    // Cupones
    // ------------------------------------------------------------------

    @Transactional
    public CarritoDto aplicarCupon(Long carritoId, String codigo, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        Cupon cupon = cuponRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUPON_NO_ENCONTRADO, codigo));

        List<CarritoLinea> lineas = lineasDe(carritoId);
        if (lineas.isEmpty()) {
            throw new BusinessException(ErrorCode.CARRITO_VACIO);
        }
        // Validacion temprana: el motor la repite al cotizar.
        BigDecimal subtotal = subtotalDe(carrito, lineas);
        validarCuponBasico(cupon, subtotal, carrito.getClienteId());

        if (carritoCuponRepository.findByCarritoId(carritoId).stream()
                .anyMatch(c -> c.getCuponId().equals(cupon.getId()))) {
            return ver(carritoId, token, clienteId); // ya estaba aplicado
        }
        carritoCuponRepository.save(new CarritoCupon(carritoId, cupon.getId()));
        return ver(carritoId, token, clienteId);
    }

    @Transactional
    public CarritoDto quitarCupon(Long carritoId, String codigo, UUID token, Long clienteId) {
        exigirActivo(carritoId, token, clienteId);
        Cupon cupon = cuponRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new BusinessException(ErrorCode.CUPON_NO_ENCONTRADO, codigo));
        carritoCuponRepository.findByCarritoId(carritoId).stream()
                .filter(c -> c.getCuponId().equals(cupon.getId()))
                .forEach(carritoCuponRepository::delete);
        return ver(carritoId, token, clienteId);
    }

    // ------------------------------------------------------------------
    // Cotizacion
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public CotizacionDto cotizar(Long carritoId, Long medioPagoId, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        List<CarritoLinea> lineas = lineasDe(carritoId);
        if (lineas.isEmpty()) {
            throw new BusinessException(ErrorCode.CARRITO_VACIO);
        }
        List<Cupon> cupones = cuponesDe(carritoId);
        BigDecimal envio = envioService.calcularEnvio(carrito, lineas);
        return motorPrecios.cotizar(carrito, lineas, cupones, medioPagoId, envio);
    }

    // ------------------------------------------------------------------
    // Lectura
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public CarritoDto ver(Long carritoId, UUID token, Long clienteId) {
        Carrito carrito = exigirActivo(carritoId, token, clienteId);
        List<CarritoLinea> lineas = lineasDe(carritoId);

        List<CarritoDto.LineaDto> lineasDto = new ArrayList<>();
        for (CarritoLinea linea : lineas) {
            Sku sku = skuRepository.findById(linea.getSkuId()).orElse(null);
            lineasDto.add(new CarritoDto.LineaDto(
                    linea.getId(), linea.getSkuId(),
                    sku == null ? null : sku.getCodigo(),
                    sku == null ? null : nombreDeProducto(sku),
                    linea.getCantidad(), linea.getVendedorId()));
        }

        List<String> cupones = cuponesDe(carritoId).stream()
                .map(Cupon::getCodigo)
                .toList();

        int unidades = lineasDto.stream().mapToInt(CarritoDto.LineaDto::cantidad).sum();

        return new CarritoDto(carrito.getId(), carrito.getTokenAnonimo(),
                carrito.getNegocioId(), carrito.getZonaId(), carrito.getTiendaId(),
                carrito.getModalidad(), carrito.getEstado(), lineasDto, cupones, unidades);
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------

    /**
     * Exige que el carrito exista, este activo y que quien lo pida sea su duenio.
     *
     * <p>Anonimo: debe enviar el token que recibio al crearlo.
     * Identificado: debe ser el mismo cliente. Sin cliente autenticado no se
     * accede a un carrito de usuario, aunque se conozca su id.
     */
    private Carrito exigirActivo(Long carritoId, UUID token, Long clienteId) {
        Carrito carrito = carritoRepository.findById(carritoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CARRITO_NO_ENCONTRADO));

        if (carrito.esAnonimo()) {
            if (token == null || !token.equals(carrito.getTokenAnonimo())) {
                throw new BusinessException(ErrorCode.ACCESO_DENEGADO,
                        "token de carrito anonimo invalido");
            }
        } else {
            if (clienteId == null) {
                throw new BusinessException(ErrorCode.NO_AUTENTICADO);
            }
            if (!clienteId.equals(carrito.getClienteId())) {
                throw new BusinessException(ErrorCode.ACCESO_DENEGADO,
                        "el carrito pertenece a otro cliente");
            }
        }
        if (!carrito.estaActivo()) {
            throw new BusinessException(ErrorCode.CARRITO_YA_CONVERTIDO);
        }
        return carrito;
    }

    private void validarSku(Long skuId) {
        Sku sku = skuRepository.findById(skuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NO_ENCONTRADO));
        if (!sku.isActivo()) {
            throw new BusinessException(ErrorCode.SKU_INACTIVO, sku.getCodigo());
        }
    }

    /**
     * Modalidad permitida para el SKU en el distrito del carrito: hay cobertura
     * y ademas el SKU no la tiene bloqueada.
     */
    private void validarModalidad(Long skuId, Carrito carrito) {
        // Sin cobertura -> SIN_COBERTURA_ZONA.
        List<ModalidadEntrega> cubiertas = geografiaService.modalidadesCubiertas(
                carrito.getZonaId(), carrito.getNegocioId());

        if (!cubiertas.contains(carrito.getModalidad())) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA,
                    "modalidad " + carrito.getModalidad());
        }

        // Con cobertura pero SKU que la bloquea -> MODALIDAD_NO_DISPONIBLE_SKU.
        boolean bloqueada = skuModalidadRepository.findBySkuIdAndModalidad(
                        skuId, carrito.getModalidad()).stream()
                .anyMatch(sm -> !sm.isPermitido());
        if (bloqueada) {
            throw new BusinessException(ErrorCode.MODALIDAD_NO_DISPONIBLE_SKU,
                    "SKU " + skuId + " y modalidad " + carrito.getModalidad());
        }
    }

    /**
     * Limite Express: unidades TOTALES del carrito no pueden superar el
     * parametro express_max_items.
     */
    private void validarLimiteExpress(Carrito carrito, int unidadesTotales) {
        if (carrito.getModalidad() != ModalidadEntrega.express) {
            return;
        }
        int limite = stockService.limiteExpressItems(carrito.getNegocioId());
        if (unidadesTotales > limite) {
            throw new BusinessException(ErrorCode.LIMITE_EXPRESS_EXCEDIDO,
                    "maximo " + limite + " unidades, intento " + unidadesTotales);
        }
    }

    private void validarCuponBasico(Cupon cupon, BigDecimal subtotal, Long clienteId) {
        Instant ahora = Instant.now();
        if (!cupon.estaVigenteEn(ahora)) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO);
        }
        if (cupon.getUsosMax() != null
                && cuponRepository.contarUsos(cupon.getId()) >= cupon.getUsosMax()) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO,
                    "supero los usos maximos");
        }
        if (clienteId != null && cupon.getUsosMaxPorCliente() > 0
                && cuponRepository.contarUsosDeCliente(cupon.getId(), clienteId)
                        >= cupon.getUsosMaxPorCliente()) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO,
                    "supero los usos permitidos para este cliente");
        }
        if (subtotal.compareTo(cupon.getMontoMinimo()) < 0) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO,
                    "el subtotal no alcanza el minimo de S/ "
                            + cupon.getMontoMinimo().toPlainString());
        }
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private void guardarLinea(Carrito carrito, Long skuId, int cantidad) {
        CarritoLinea linea = carritoLineaRepository
                .findByCarritoIdAndSkuId(carrito.getId(), skuId)
                .orElseGet(() -> {
                    CarritoLinea nueva = new CarritoLinea();
                    nueva.setCarritoId(carrito.getId());
                    nueva.setSkuId(skuId);
                    nueva.setVendedorId(vendedorDe(skuId));
                    return nueva;
                });
        linea.setCantidad(cantidad);
        carritoLineaRepository.save(linea);
    }

    private CarritoLinea exigirLinea(Long carritoId, Long skuId) {
        return carritoLineaRepository.findByCarritoIdAndSkuId(carritoId, skuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LINEA_NO_ENCONTRADA));
    }

    /** Unidades que quedarian al poner una linea a cierta cantidad. */
    private int cantidadParaAgregar(Carrito carrito, Long skuId, int cantidad) {
        return unidadesTotalesExcluyendo(carrito, skuId) + cantidad;
    }

    private int unidadesTotalesExcluyendo(Carrito carrito, Long skuId) {
        return lineasDe(carrito.getId()).stream()
                .filter(l -> !l.getSkuId().equals(skuId))
                .mapToInt(CarritoLinea::getCantidad)
                .sum();
    }

    private List<CarritoLinea> lineasDe(Long carritoId) {
        return carritoLineaRepository.findByCarritoIdOrderBySkuId(carritoId);
    }

    private List<Cupon> cuponesDe(Long carritoId) {
        List<Long> ids = carritoCuponRepository.findByCarritoId(carritoId).stream()
                .map(CarritoCupon::getCuponId)
                .toList();
        return ids.isEmpty() ? List.of() : cuponRepository.findAllById(ids);
    }

    /** Vendedor del SKU, via su producto. Lo usa la linea para agrupar el pedido. */
    private Long vendedorDe(Long skuId) {
        return skuRepository.findById(skuId)
                .flatMap(s -> productoRepository.findById(s.getProductoId()))
                .map(Producto::getVendedorId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NO_ENCONTRADO));
    }

    private Carrito actualizar(Carrito carrito) {
        carrito.setActualizadoEn(Instant.now());
        return carrito;
    }

    private String nombreDeProducto(Sku sku) {
        return productoRepository.findById(sku.getProductoId())
                .map(Producto::getNombre)
                .orElse(null);
    }

    /** Subtotal sin descuentos: precio vigente x cantidad de cada linea. */
    private BigDecimal subtotalDe(Carrito carrito, List<CarritoLinea> lineas) {
        if (lineas.isEmpty()) {
            return Dinero.cero();
        }
        List<Long> skuIds = lineas.stream().map(CarritoLinea::getSkuId).toList();
        Map<Long, BigDecimal> precios = new HashMap<>();
        for (PrecioBase pb : precioBaseRepository.vigentes(
                skuIds, carrito.getNegocioId(), carrito.getTiendaId(), Instant.now())) {
            precios.putIfAbsent(pb.getSkuId(), pb.getPrecio());
        }
        BigDecimal total = Dinero.cero();
        for (CarritoLinea linea : lineas) {
            BigDecimal precio = precios.get(linea.getSkuId());
            if (precio != null) {
                total = Dinero.sumar(total, Dinero.multiplicar(precio, linea.getCantidad()));
            }
        }
        return total;
    }
}
