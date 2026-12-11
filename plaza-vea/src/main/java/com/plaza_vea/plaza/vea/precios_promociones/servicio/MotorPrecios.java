package com.plaza_vea.plaza.vea.precios_promociones.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoLinea;
import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.repositorio.CategoriaRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ColeccionSkuRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ProductoRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto.DescuentoDetalleDto;
import com.plaza_vea.plaza.vea.precios_promociones.dto.CotizacionDto.LineaCotizadaDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Cupon;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Promocion;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionAlcance;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionCondicion;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.ReglaDescuentoMedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.CuponRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionAlcanceRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionCondicionRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionRepository;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Motor de precios. Aplica, POR UNIDAD y en este orden, redondeando cada paso a
 * 2 decimales con HALF_UP:
 *
 * <ol>
 *   <li>(a) precio base vigente: tienda gana sobre general; si hay varios
 *       vigentes, el de vigencia mas reciente.</li>
 *   <li>(b) promocion automatica: mayor prioridad; en empate, mayor descuento.
 *       Las ligadas a un cupon NO se aplican solas. Pack y n_por_m se ignoran.</li>
 *   <li>(c) cupon: su promocion sobre el precio que quedo de (b).</li>
 *   <li>(d) medio de pago: porcentaje sobre lo que quedo de (b) y (c), con
 *       tope si la regla lo define.</li>
 * </ol>
 *
 * <p>Todos los totales salen de los valores unitarios ya redondeados, nunca al
 * reves. Verificado contra las pruebas de aceptacion A y B.
 */
@Service
@Transactional(readOnly = true)
public class MotorPrecios {

    private final PrecioBaseRepository precioBaseRepository;
    private final PromocionRepository promocionRepository;
    private final PromocionAlcanceRepository promocionAlcanceRepository;
    private final PromocionCondicionRepository promocionCondicionRepository;
    private final CuponRepository cuponRepository;
    private final MedioPagoRepository medioPagoRepository;
    private final ProductoRepository productoRepository;
    private final SkuRepository skuRepository;
    private final CategoriaRepository categoriaRepository;
    private final ColeccionSkuRepository coleccionSkuRepository;

    public MotorPrecios(PrecioBaseRepository precioBaseRepository,
                        PromocionRepository promocionRepository,
                        PromocionAlcanceRepository promocionAlcanceRepository,
                        PromocionCondicionRepository promocionCondicionRepository,
                        CuponRepository cuponRepository,
                        MedioPagoRepository medioPagoRepository,
                        ProductoRepository productoRepository,
                        SkuRepository skuRepository,
                        CategoriaRepository categoriaRepository,
                        ColeccionSkuRepository coleccionSkuRepository) {
        this.precioBaseRepository = precioBaseRepository;
        this.promocionRepository = promocionRepository;
        this.promocionAlcanceRepository = promocionAlcanceRepository;
        this.promocionCondicionRepository = promocionCondicionRepository;
        this.cuponRepository = cuponRepository;
        this.medioPagoRepository = medioPagoRepository;
        this.productoRepository = productoRepository;
        this.skuRepository = skuRepository;
        this.categoriaRepository = categoriaRepository;
        this.coleccionSkuRepository = coleccionSkuRepository;
    }

    // ------------------------------------------------------------------
    // Cotizacion
    // ------------------------------------------------------------------

    /**
     * Cotiza las lineas de un carrito.
     *
     * @param envioTotal costo de envio ya calculado por el servicio de entrega
     *                   (0 en recojo).
     * @param medioPagoId opcional; si se envia, aplica el descuento (d).
     */
    public CotizacionDto cotizar(Carrito carrito,
                                 List<CarritoLinea> lineas,
                                 List<Cupon> cupones,
                                 Long medioPagoId,
                                 BigDecimal envioTotal) {
        if (lineas.isEmpty()) {
            throw new BusinessException(ErrorCode.CARRITO_VACIO);
        }

        Instant ahora = Instant.now();
        Long negocioId = carrito.getNegocioId();

        List<Long> skuIds = lineas.stream().map(CarritoLinea::getSkuId).toList();
        Map<Long, Sku> skus = new HashMap<>();
        skuRepository.findAllById(skuIds).forEach(s -> skus.put(s.getId(), s));

        Map<Long, Producto> productos = productosPorSku(skuIds);

        // (a) precio base vigente por SKU.
        Map<Long, BigDecimal> precioBase = new HashMap<>();
        for (PrecioBase pb : precioBaseRepository.vigentes(
                skuIds, negocioId, carrito.getTiendaId(), ahora)) {
            precioBase.putIfAbsent(pb.getSkuId(), pb.getPrecio());
        }
        for (CarritoLinea linea : lineas) {
            if (!precioBase.containsKey(linea.getSkuId())) {
                throw new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO,
                        "sin precio vigente para el SKU " + linea.getSkuId());
            }
        }

        BigDecimal subtotal = subtotalDe(lineas, precioBase);

        // (b) promocion automatica por SKU.
        Map<Long, DescuentoUnitario> promociones =
                promocionesAutomaticas(lineas, productos, negocioId,
                        carrito.getModalidad(), precioBase, subtotal, ahora);

        // (c) cupon, sobre el precio que quedo de (b).
        Map<Long, DescuentoUnitario> cuponesPorSku = new LinkedHashMap<>();
        for (Cupon cupon : cupones) {
            validarCupon(cupon, subtotal, carrito.getClienteId(), ahora);
            cuponesPorSku.putAll(cuponPorSku(lineas, productos, cupon,
                    carrito.getModalidad(), precioBase, promociones, subtotal, ahora));
        }

        // (d) medio de pago, sobre lo que quedo de (b) y (c), con tope.
        Map<Long, BigDecimal> pagoPorSku = new LinkedHashMap<>();
        if (medioPagoId != null) {
            pagoPorSku = descuentoMedioPago(lineas, precioBase, promociones,
                    cuponesPorSku, medioPagoId, negocioId, ahora);
        }

        // (e/f) lineas y totales derivados de los unitarios redondeados.
        List<LineaCotizadaDto> lineasDto = new ArrayList<>();
        BigDecimal sumaPromo = Dinero.cero();
        BigDecimal sumaCupon = Dinero.cero();
        BigDecimal sumaPago = Dinero.cero();

        for (CarritoLinea linea : lineas) {
            Long skuId = linea.getSkuId();
            Sku sku = skus.get(skuId);
            BigDecimal precio = precioBase.get(skuId);
            int cantidad = linea.getCantidad();

            BigDecimal promoUnit = promociones.getOrDefault(skuId, DescuentoUnitario.CERO).monto();
            BigDecimal cuponUnit = cuponesPorSku.getOrDefault(skuId, DescuentoUnitario.CERO).monto();
            BigDecimal pagoUnit = pagoPorSku.getOrDefault(skuId, Dinero.cero());

            BigDecimal descuentoUnitario = Dinero.redondear(promoUnit.add(cuponUnit).add(pagoUnit));
            if (descuentoUnitario.compareTo(precio) > 0) {
                descuentoUnitario = precio;
            }

            BigDecimal totalLinea = Dinero.multiplicar(
                    Dinero.restar(precio, descuentoUnitario), cantidad);

            List<DescuentoDetalleDto> detalles = new ArrayList<>();
            if (promoUnit.signum() > 0) {
                detalles.add(new DescuentoDetalleDto(DescuentoDetalleDto.TIPO_PROMOCION,
                        promociones.get(skuId).origenId(),
                        promociones.get(skuId).descripcion(),
                        Dinero.multiplicar(promoUnit, cantidad)));
            }
            if (cuponUnit.signum() > 0) {
                detalles.add(new DescuentoDetalleDto(DescuentoDetalleDto.TIPO_CUPON,
                        cuponesPorSku.get(skuId).origenId(),
                        cuponesPorSku.get(skuId).descripcion(),
                        Dinero.multiplicar(cuponUnit, cantidad)));
            }
            if (pagoUnit.signum() > 0) {
                detalles.add(new DescuentoDetalleDto(DescuentoDetalleDto.TIPO_MEDIO_PAGO,
                        medioPagoId, "Descuento por medio de pago",
                        Dinero.multiplicar(pagoUnit, cantidad)));
            }

            lineasDto.add(new LineaCotizadaDto(
                    linea.getId(), skuId,
                    sku == null ? null : sku.getCodigo(),
                    sku == null ? null : nombreDe(sku.getProductoId()),
                    cantidad, precio,
                    promoUnit, cuponUnit, pagoUnit,
                    descuentoUnitario, totalLinea, detalles));

            sumaPromo = Dinero.sumar(sumaPromo, Dinero.multiplicar(promoUnit, cantidad));
            sumaCupon = Dinero.sumar(sumaCupon, Dinero.multiplicar(cuponUnit, cantidad));
            sumaPago = Dinero.sumar(sumaPago, Dinero.multiplicar(pagoUnit, cantidad));
        }

        BigDecimal descuentoTotal = Dinero.redondear(sumaPromo.add(sumaCupon).add(sumaPago));
        BigDecimal envio = Dinero.redondearOtroCero(envioTotal);
        // total = subtotal - descuento + envio (CHECK de la base)
        BigDecimal total = Dinero.redondear(subtotal.subtract(descuentoTotal).add(envio));

        return new CotizacionDto(lineasDto, subtotal, sumaPromo, sumaCupon, sumaPago,
                descuentoTotal, envio, total, "PEN", medioPagoId);
    }

    // ------------------------------------------------------------------
    // (b) Promociones automaticas
    // ------------------------------------------------------------------

    /**
     * Promocion por SKU: candidatas vigentes que NO esten ligadas a un cupon,
     * cuyo alcance llegue al SKU y cuyas condiciones se cumplan. Si varias
     * alcanzan al mismo SKU gana la de mayor prioridad; en empate, la de mayor
     * descuento.
     */
    private Map<Long, DescuentoUnitario> promocionesAutomaticas(List<CarritoLinea> lineas,
                                                                Map<Long, Producto> productos,
                                                                Long negocioId,
                                                                ModalidadEntrega modalidad,
                                                                Map<Long, BigDecimal> precioBase,
                                                                BigDecimal subtotal,
                                                                Instant ahora) {
        Map<Long, DescuentoUnitario> mejorPorSku = new LinkedHashMap<>();

        for (Promocion promo : promocionRepository.automaticas(ahora, negocioId)) {
            if (!promo.esDeTipoSoportado()) {
                continue; // pack y n_por_m: fuera de alcance por ahora
            }
            List<PromocionAlcance> alcances =
                    promocionAlcanceRepository.findByPromocionId(promo.getId());
            if (alcances.isEmpty()) {
                continue;
            }
            if (!condicionesCumplen(
                    promocionCondicionRepository.findByPromocionId(promo.getId()),
                    lineas, modalidad, subtotal)) {
                continue;
            }

            // Unidades alcanzadas en todo el carrito (necesario para monto fijo).
            int unidades = 0;
            Set<Long> skusAlcanzados = new HashSet<>();
            for (CarritoLinea linea : lineas) {
                if (alcanza(alcances, linea.getSkuId(), productos.get(linea.getSkuId()))) {
                    skusAlcanzados.add(linea.getSkuId());
                    unidades += linea.getCantidad();
                }
            }
            if (skusAlcanzados.isEmpty()) {
                continue;
            }

            for (Long skuId : skusAlcanzados) {
                BigDecimal unitario = valorUnitario(promo, precioBase.get(skuId), unidades);
                DescuentoUnitario candidata =
                        new DescuentoUnitario(unitario, promo.getId(), promo.getNombre());
                DescuentoUnitario actual = mejorPorSku.get(skuId);
                if (actual == null || gana(promo, candidata, actual)) {
                    mejorPorSku.put(skuId, candidata);
                }
            }
        }
        return mejorPorSku;
    }

    /** Mayor prioridad gana; en empate, el de mayor descuento unitario. */
    private boolean gana(Promocion promo, DescuentoUnitario candidata, DescuentoUnitario actual) {
        int prioridadActual = promocionRepository.findById(actual.origenId())
                .map(Promocion::getPrioridad).orElse(0);
        if (promo.getPrioridad() != prioridadActual) {
            return promo.getPrioridad() > prioridadActual;
        }
        return candidata.monto().compareTo(actual.monto()) > 0;
    }

    // ------------------------------------------------------------------
    // (c) Cupon
    // ------------------------------------------------------------------

    private Map<Long, DescuentoUnitario> cuponPorSku(List<CarritoLinea> lineas,
                                                     Map<Long, Producto> productos,
                                                     Cupon cupon,
                                                     ModalidadEntrega modalidad,
                                                     Map<Long, BigDecimal> precioBase,
                                                     Map<Long, DescuentoUnitario> promociones,
                                                     BigDecimal subtotal,
                                                     Instant ahora) {
        Promocion promo = promocionRepository.findById(cupon.getPromocionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CUPON_INVALIDO,
                        "el cupon " + cupon.getCodigo() + " no tiene promocion"));
        if (!promo.esDeTipoSoportado() || !promo.estaVigenteEn(ahora)) {
            return Map.of(); // pack / n_por_m o promocion caida: se ignora
        }

        List<PromocionAlcance> alcances = promocionAlcanceRepository.findByPromocionId(promo.getId());
        if (!condicionesCumplen(
                promocionCondicionRepository.findByPromocionId(promo.getId()),
                lineas, modalidad, subtotal)) {
            return Map.of();
        }

        int unidades = 0;
        Set<Long> skusAlcanzados = new HashSet<>();
        for (CarritoLinea linea : lineas) {
            if (alcanza(alcances, linea.getSkuId(), productos.get(linea.getSkuId()))) {
                skusAlcanzados.add(linea.getSkuId());
                unidades += linea.getCantidad();
            }
        }
        if (skusAlcanzados.isEmpty()) {
            return Map.of();
        }

        Map<Long, DescuentoUnitario> resultado = new LinkedHashMap<>();
        for (Long skuId : skusAlcanzados) {
            // Se aplica sobre el precio que quedo de (b).
            BigDecimal precio = precioBase.get(skuId);
            BigDecimal yaDescontado = promociones.getOrDefault(skuId, DescuentoUnitario.CERO).monto();
            BigDecimal base = Dinero.redondear(Dinero.restar(precio, yaDescontado));

            BigDecimal unitario = Promocion.TIPO_DESCUENTO_PORCENTAJE.equals(promo.getTipo())
                    ? Dinero.porcentaje(base, promo.getValor())
                    : repartir(promo.getValor(), unidades);

            if (unitario.compareTo(base) > 0) {
                unitario = base;
            }
            resultado.put(skuId,
                    new DescuentoUnitario(unitario, promo.getId(), promo.getNombre()));
        }
        return resultado;
    }

    private void validarCupon(Cupon cupon, BigDecimal subtotal, Long clienteId, Instant ahora) {
        if (cupon == null || !cupon.estaVigenteEn(ahora)) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO);
        }
        if (cupon.getUsosMax() != null
                && cuponRepository.contarUsos(cupon.getId()) >= cupon.getUsosMax()) {
            throw new BusinessException(ErrorCode.CUPON_INVALIDO,
                    "supero los usos maximos del cupon " + cupon.getCodigo());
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
    // (d) Medio de pago
    // ------------------------------------------------------------------

    private Map<Long, BigDecimal> descuentoMedioPago(List<CarritoLinea> lineas,
                                                     Map<Long, BigDecimal> precioBase,
                                                     Map<Long, DescuentoUnitario> promociones,
                                                     Map<Long, DescuentoUnitario> cupones,
                                                     Long medioPagoId,
                                                     Long negocioId,
                                                     Instant ahora) {
        MedioPago medioPago = medioPagoRepository.findByIdAndActivoTrue(medioPagoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDACION,
                        "medio de pago inexistente o inactivo"));

        List<ReglaDescuentoMedioPago> reglas =
                medioPagoRepository.reglaVigente(medioPago.getId(), negocioId, ahora);
        if (reglas.isEmpty()) {
            return Map.of();
        }
        ReglaDescuentoMedioPago regla = reglas.get(0);

        Map<Long, BigDecimal> unitarios = new LinkedHashMap<>();
        for (CarritoLinea linea : lineas) {
            Long skuId = linea.getSkuId();
            BigDecimal precio = precioBase.get(skuId);
            BigDecimal base = Dinero.restar(precio,
                    promociones.getOrDefault(skuId, DescuentoUnitario.CERO).monto());
            base = Dinero.restar(base, cupones.getOrDefault(skuId, DescuentoUnitario.CERO).monto());
            base = Dinero.redondear(base);
            unitarios.put(skuId, base.signum() <= 0
                    ? Dinero.cero()
                    : Dinero.porcentaje(base, regla.getPorcentaje()));
        }

        if (regla.getTopeMonto() != null) {
            aplicarTope(unitarios, lineas, regla.getTopeMonto());
        }
        return unitarios;
    }

    /**
     * Si el total descontado por medio de pago supera el tope, se recorta de la
     * linea con mayor descuento hasta caber. El recorte se hace por unidad y se
     * redondea, de modo que el detalle sigue sumando exacto por linea.
     */
    private void aplicarTope(Map<Long, BigDecimal> unitarios,
                             List<CarritoLinea> lineas,
                             BigDecimal tope) {
        Map<Long, Integer> cantidadPorSku = new HashMap<>();
        lineas.forEach(l -> cantidadPorSku.put(l.getSkuId(), l.getCantidad()));

        BigDecimal total = totalDe(unitarios, cantidadPorSku);
        if (total.compareTo(tope) <= 0) {
            return;
        }

        // Recorta primero la linea con mayor descuento total.
        while (total.compareTo(tope) > 0) {
            Long objetivo = null;
            BigDecimal mayorTotal = Dinero.cero();
            for (var e : unitarios.entrySet()) {
                int cant = cantidadPorSku.getOrDefault(e.getKey(), 1);
                BigDecimal totalLinea = Dinero.multiplicar(e.getValue(), cant);
                if (totalLinea.compareTo(mayorTotal) > 0) {
                    mayorTotal = totalLinea;
                    objetivo = e.getKey();
                }
            }
            if (objetivo == null) {
                break;
            }
            int cant = cantidadPorSku.getOrDefault(objetivo, 1);
            BigDecimal excedente = Dinero.restar(total, tope);
            // Rebaja por unidad: el excedente repartido entre las unidades de
            // esa linea, redondeado hacia arriba para no pasarse del tope.
            BigDecimal rebajaUnit = Dinero.redondear(excedente.divide(
                    new BigDecimal(cant), 2, RoundingMode.CEILING));
            BigDecimal actual = unitarios.get(objetivo);
            BigDecimal nueva = Dinero.restar(actual, rebajaUnit);
            if (nueva.signum() < 0) {
                nueva = Dinero.cero();
            }
            BigDecimal antes = unitarios.put(objetivo, nueva);
            total = Dinero.restar(total,
                    Dinero.multiplicar(Dinero.restar(antes, nueva), cant));
        }
    }

    private BigDecimal totalDe(Map<Long, BigDecimal> unitarios, Map<Long, Integer> cantidades) {
        BigDecimal total = Dinero.cero();
        for (var e : unitarios.entrySet()) {
            total = Dinero.sumar(total,
                    Dinero.multiplicar(e.getValue(), cantidades.getOrDefault(e.getKey(), 1)));
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Descuento de monto fijo repartido en partes iguales por unidad. */
    private BigDecimal repartir(BigDecimal montoTotal, int unidadesAlcanzadas) {
        if (unidadesAlcanzadas <= 0) {
            return Dinero.cero();
        }
        return Dinero.redondear(montoTotal.divide(
                new BigDecimal(unidadesAlcanzadas), 2, RoundingMode.HALF_UP));
    }

    // Compartido con el listado de ofertas; el checkout conserva sus reglas de aplicabilidad.
    BigDecimal valorUnitario(Promocion promo, BigDecimal precio, int unidades) {
        if (Promocion.TIPO_DESCUENTO_PORCENTAJE.equals(promo.getTipo())) {
            return precio == null ? Dinero.cero() : Dinero.porcentaje(precio, promo.getValor());
        }
        return repartir(promo.getValor(), unidades);
    }

    private boolean alcanza(List<PromocionAlcance> alcances, Long skuId, Producto producto) {
        if (producto == null) {
            return false;
        }
        List<Long> categorias = categoriaRepository.idsRama(producto.getCategoriaId());
        List<Long> colecciones = coleccionSkuRepository.findBySkuIdIn(List.of(skuId)).stream()
                .map(c -> c.getColeccionId())
                .distinct()
                .toList();

        for (PromocionAlcance a : alcances) {
            if (a.getSkuId() != null && a.getSkuId().equals(skuId)) {
                return true;
            }
            if (a.getCategoriaId() != null && categorias.contains(a.getCategoriaId())) {
                return true;
            }
            if (a.getMarcaId() != null && a.getMarcaId().equals(producto.getMarcaId())) {
                return true;
            }
            if (a.getColeccionId() != null && colecciones.contains(a.getColeccionId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Condiciones que exige la especificacion para (b): monto minimo del
     * carrito, cantidad minima y modalidad.
     *
     * <p>Las condiciones de medio_pago y primera_compra NO se satisfacen aqui:
     * no forman parte de las tres listadas y no se puede evaluar el medio de
     * pago dentro de la seleccion de promocion automatica. Se reporta como
     * supuesto.
     */
    private boolean condicionesCumplen(List<PromocionCondicion> condiciones,
                                       List<CarritoLinea> lineas,
                                       ModalidadEntrega modalidad,
                                       BigDecimal subtotal) {
        for (PromocionCondicion c : condiciones) {
            switch (c.getTipo()) {
                case PromocionCondicion.MONTO_MINIMO -> {
                    if (c.getValorNumerico() != null
                            && subtotal.compareTo(c.getValorNumerico()) < 0) {
                        return false;
                    }
                }
                case PromocionCondicion.CANTIDAD_MINIMA -> {
                    if (c.getValorNumerico() != null
                            && unidadesTotales(lineas) < c.getValorNumerico().intValue()) {
                        return false;
                    }
                }
                case PromocionCondicion.MODALIDAD -> {
                    if (c.getModalidad() != null && c.getModalidad() != modalidad) {
                        return false;
                    }
                }
                default -> {
                    return false; // medio_pago, primera_compra: no aplican solas
                }
            }
        }
        return true;
    }

    private int unidadesTotales(List<CarritoLinea> lineas) {
        return lineas.stream().mapToInt(CarritoLinea::getCantidad).sum();
    }

    private BigDecimal subtotalDe(List<CarritoLinea> lineas, Map<Long, BigDecimal> precioBase) {
        BigDecimal total = Dinero.cero();
        for (CarritoLinea linea : lineas) {
            BigDecimal precio = precioBase.get(linea.getSkuId());
            if (precio != null) {
                total = Dinero.sumar(total, Dinero.multiplicar(precio, linea.getCantidad()));
            }
        }
        return total;
    }

    private Map<Long, Producto> productosPorSku(List<Long> skuIds) {
        Map<Long, Long> productoDeSku = new HashMap<>();
        for (Sku sku : skuRepository.findAllById(skuIds)) {
            productoDeSku.put(sku.getId(), sku.getProductoId());
        }
        Map<Long, Producto> porProducto = new HashMap<>();
        for (Long productoId : productoDeSku.values()) {
            productoRepository.findById(productoId).ifPresent(p -> porProducto.put(p.getId(), p));
        }
        Map<Long, Producto> porSku = new HashMap<>();
        for (var e : productoDeSku.entrySet()) {
            Producto p = porProducto.get(e.getValue());
            if (p != null) {
                porSku.put(e.getKey(), p);
            }
        }
        return porSku;
    }

    private String nombreDe(Long productoId) {
        return productoRepository.findById(productoId)
                .map(Producto::getNombre).orElse(null);
    }

    /** Descuento reducido a valor por unidad, con su origen para el detalle. */
    private record DescuentoUnitario(BigDecimal monto, Long origenId, String descripcion) {
        static final DescuentoUnitario CERO =
                new DescuentoUnitario(Dinero.cero(), null, null);
    }
}
