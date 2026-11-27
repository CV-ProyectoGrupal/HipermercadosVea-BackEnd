package com.plaza_vea.plaza.vea.stock.servicio;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.stock.entidad.MovimientoStock;
import com.plaza_vea.plaza.vea.stock.entidad.ReservaStock;
import com.plaza_vea.plaza.vea.stock.entidad.Stock;
import com.plaza_vea.plaza.vea.stock.repositorio.MovimientoStockRepository;
import com.plaza_vea.plaza.vea.stock.repositorio.ReservaStockRepository;
import com.plaza_vea.plaza.vea.stock.repositorio.StockRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;
import com.plaza_vea.plaza.vea.transversal.parametro.ParametroRegla;
import com.plaza_vea.plaza.vea.transversal.parametro.ParametroReglaRepository;

/**
 * Stock: reservas, liberaciones y venta, siempre con actualizacion atomica y
 * condicional en la base, y dejando movimiento en cada cambio.
 *
 * <p>Servicio transaccional: cada operacion es una transaccion.
 */
@Service
public class StockService {

    private final StockRepository stockRepository;
    private final ReservaStockRepository reservaStockRepository;
    private final MovimientoStockRepository movimientoStockRepository;
    private final ParametroReglaRepository parametroReglaRepository;

    public StockService(StockRepository stockRepository,
                        ReservaStockRepository reservaStockRepository,
                        MovimientoStockRepository movimientoStockRepository,
                        ParametroReglaRepository parametroReglaRepository) {
        this.stockRepository = stockRepository;
        this.reservaStockRepository = reservaStockRepository;
        this.movimientoStockRepository = movimientoStockRepository;
        this.parametroReglaRepository = parametroReglaRepository;
    }

    /**
     * Reserva stock para un carrito. Si ya existe reserva activa para ese SKU,
     * se ajusta la diferencia (sube o baja) en vez de reservar dos veces.
     *
     * @throws BusinessException {@code STOCK_INSUFICIENTE} si no alcanza.
     */
    @Transactional
    public void reservarParaCarrito(Long carritoId, Long skuId, Long tiendaId,
                                    int cantidadDeseada, Long negocioId) {
        if (cantidadDeseada <= 0) {
            throw new BusinessException(ErrorCode.VALIDACION, "la cantidad debe ser mayor que cero");
        }

        ReservaStock existente = reservaStockRepository
                .findByCarritoIdAndSkuIdAndEstado(carritoId, skuId, ReservaStock.ESTADO_ACTIVA)
                .orElse(null);

        int actual = existente == null ? 0 : existente.getCantidad();
        int diferencia = cantidadDeseada - actual;

        if (diferencia > 0) {
            exigirReserva(skuId, tiendaId, diferencia);
        } else if (diferencia < 0) {
            liberarInternamente(skuId, tiendaId, -diferencia);
        }

        Instant expiraEn = Instant.now().plus(minutosDeReserva(), ChronoUnit.MINUTES);

        if (existente == null) {
            ReservaStock reserva = new ReservaStock();
            reserva.setSkuId(skuId);
            reserva.setTiendaId(tiendaId);
            reserva.setCantidad(cantidadDeseada);
            reserva.setCarritoId(carritoId);
            reserva.setExpiraEn(expiraEn);
            reserva.setEstado(ReservaStock.ESTADO_ACTIVA);
            reservaStockRepository.save(reserva);
        } else {
            existente.setCantidad(cantidadDeseada);
            existente.setExpiraEn(expiraEn);
            reservaStockRepository.save(existente);
        }

        if (diferencia != 0) {
            registrarMovimiento(skuId, tiendaId,
                    diferencia > 0 ? MovimientoStock.TIPO_RESERVA : MovimientoStock.TIPO_LIBERACION,
                    Math.abs(diferencia), "carrito", carritoId);
        }
    }

    /**
     * Libera toda la reserva activa de un carrito (carrito vaciado, pedido
     * rechazado o convertido). Devuelve el stock y deja el movimiento.
     */
    @Transactional
    public void liberarCarrito(Long carritoId) {
        List<ReservaStock> reservas = reservaStockRepository
                .findByCarritoIdAndEstado(carritoId, ReservaStock.ESTADO_ACTIVA);
        for (ReservaStock reserva : reservas) {
            liberarInternamente(reserva.getSkuId(), reserva.getTiendaId(), reserva.getCantidad());
            registrarMovimiento(reserva.getSkuId(), reserva.getTiendaId(),
                    MovimientoStock.TIPO_LIBERACION, reserva.getCantidad(), "carrito", carritoId);
            reserva.setEstado(ReservaStock.ESTADO_LIBERADA);
            reservaStockRepository.save(reserva);
        }
    }

    /**
     * Convierte las reservas activas de un carrito en confirmadas ligadas al
     * pedido. No toca el stock: la cantidad reservada sigue reservada.
     */
    @Transactional
    public void confirmarParaPedido(Long carritoId, Long pedidoId) {
        int confirmadas = reservaStockRepository.confirmarDeCarrito(
                carritoId, pedidoId, Instant.now().plus(30, ChronoUnit.DAYS));
        if (confirmadas == 0) {
            throw new BusinessException(ErrorCode.CARRITO_VACIO,
                    "el carrito no tiene reservas de stock activas");
        }
    }

    /**
     * Consume todas las reservas confirmadas de un pedido: baja la cantidad
     * reservada y registra el movimiento de venta. El disponible no se toca
     * porque ya bajo al reservar.
     */
    @Transactional
    public void consumirReservasDelPedido(Long pedidoId) {
        for (ReservaStock reserva : reservaStockRepository.findByPedidoId(pedidoId)) {
            if (!ReservaStock.ESTADO_CONFIRMADA.equals(reserva.getEstado())) {
                continue;
            }
            consumirVenta(reserva.getSkuId(), reserva.getTiendaId(),
                    reserva.getCantidad(), pedidoId);
            // Queda agotada: no debe volver a consumirse ni a liberarse.
            reserva.setEstado(ReservaStock.ESTADO_LIBERADA);
            reservaStockRepository.save(reserva);
        }
    }

    /**
     * Consume la reserva para vender: baja la cantidad reservada y registra la
     * venta. El disponible no se toca porque ya bajo al reservar.
     */
    @Transactional
    public void consumirVenta(Long skuId, Long tiendaId, int cantidad, Long pedidoId) {
        int afectadas = stockRepository.consumirReserva(skuId, tiendaId, cantidad);
        if (afectadas == 0) {
            throw new BusinessException(ErrorCode.STOCK_INSUFICIENTE,
                    "sin reserva que consumir para el SKU " + skuId);
        }
        registrarMovimiento(skuId, tiendaId, MovimientoStock.TIPO_VENTA, cantidad, "pedido", pedidoId);
    }

    /** Devuelve stock al cancelar un pedido: libera la reserva confirmada. */
    @Transactional
    public void liberarPedido(Long pedidoId) {
        for (ReservaStock reserva : reservaStockRepository.findByPedidoId(pedidoId)) {
            if (!ReservaStock.ESTADO_CONFIRMADA.equals(reserva.getEstado())) {
                continue;
            }
            liberarInternamente(reserva.getSkuId(), reserva.getTiendaId(), reserva.getCantidad());
            registrarMovimiento(reserva.getSkuId(), reserva.getTiendaId(),
                    MovimientoStock.TIPO_LIBERACION, reserva.getCantidad(), "pedido", pedidoId);
            reserva.setEstado(ReservaStock.ESTADO_LIBERADA);
            reservaStockRepository.save(reserva);
        }
    }

    /**
     * Libera las reservas activas ya vencidas: devuelve el stock, marca la
     * reserva como vencida y registra el movimiento. Invocado por el scheduler.
     *
     * @return cantidad de reservas liberadas.
     */
    @Transactional
    public int liberarVencidas() {
        List<ReservaStock> vencidas = reservaStockRepository.vencidasActivas(Instant.now());
        for (ReservaStock reserva : vencidas) {
            liberarInternamente(reserva.getSkuId(), reserva.getTiendaId(), reserva.getCantidad());
            registrarMovimiento(reserva.getSkuId(), reserva.getTiendaId(),
                    MovimientoStock.TIPO_LIBERACION, reserva.getCantidad(),
                    "reserva_vencida", reserva.getId());
            reservaStockRepository.marcarVencida(reserva.getId());
        }
        return vencidas.size();
    }

    /** Stock libre en una tienda (disponible menos reservado). */
    @Transactional(readOnly = true)
    public int libreEn(Long skuId, Long tiendaId) {
        return stockRepository.libreEn(skuId, tiendaId);
    }

    @Transactional(readOnly = true)
    public int minutosDeReserva() {
        return parametroReglaRepository.buscar(ParametroRegla.RESERVA_STOCK_MINUTOS, null)
                .map(p -> Integer.parseInt(p.getValor().trim()))
                .orElse(15);
    }

    @Transactional(readOnly = true)
    public int limiteExpressItems(Long negocioId) {
        return parametroReglaRepository.buscar(ParametroRegla.EXPRESS_MAX_ITEMS, negocioId)
                .map(p -> Integer.parseInt(p.getValor().trim()))
                .orElse(10);
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    /** Reserva condicionada; si no alcanza, lanza STOCK_INSUFICIENTE. */
    private void exigirReserva(Long skuId, Long tiendaId, int cantidad) {
        int afectadas = stockRepository.reservar(skuId, tiendaId, cantidad);
        if (afectadas == 0) {
            int libre = stockRepository.libreEn(skuId, tiendaId);
            throw new BusinessException(ErrorCode.STOCK_INSUFICIENTE,
                    "disponible " + libre + ", solicitado " + cantidad);
        }
    }

    private void liberarInternamente(Long skuId, Long tiendaId, int cantidad) {
        if (cantidad <= 0) {
            return;
        }
        // 0 filas significa que no habia reserva suficiente: no es un error
        // bloqueante, pero tampoco debe dejar negativos.
        stockRepository.liberar(skuId, tiendaId, cantidad);
    }

    private void registrarMovimiento(Long skuId, Long tiendaId, String tipo,
                                     int cantidad, String referenciaTipo, Long referenciaId) {
        MovimientoStock movimiento = new MovimientoStock();
        movimiento.setSkuId(skuId);
        movimiento.setTiendaId(tiendaId);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setReferenciaTipo(referenciaTipo);
        movimiento.setReferenciaId(referenciaId);
        movimientoStockRepository.save(movimiento);
    }

    /** Stock actual de un SKU en una tienda, para validaciones. */
    @Transactional(readOnly = true)
    public Stock obtener(Long skuId, Long tiendaId) {
        return stockRepository.findBySkuIdAndTiendaId(skuId, tiendaId).orElse(null);
    }
}
