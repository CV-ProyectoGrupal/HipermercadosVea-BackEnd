package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;
import com.plaza_vea.plaza.vea.carrito.repositorio.CarritoRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.stock.entidad.MovimientoStock;
import com.plaza_vea.plaza.vea.stock.entidad.ReservaStock;
import com.plaza_vea.plaza.vea.stock.repositorio.MovimientoStockRepository;
import com.plaza_vea.plaza.vea.stock.repositorio.ReservaStockRepository;
import com.plaza_vea.plaza.vea.stock.repositorio.StockRepository;
import com.plaza_vea.plaza.vea.stock.servicio.StockService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;
import com.plaza_vea.plaza.vea.transversal.env.EnvLoader;

/**
 * Prueba de las operaciones atomicas de stock contra la base real.
 *
 * <p>Todo va en una transaccion con rollback: al terminar, stock, reservas,
 * movimientos y los carritos de prueba quedan exactamente como estaban.
 */
@SpringBootTest
@Transactional
class StockAtomicoTest {

	static {
		EnvLoader.load();
	}

	/** SKU 4 (Caja China) en tienda 1: 4 disponibles, 0 reservados. */
	private static final Long SKU_CAJA_CHINA = 4L;
	private static final Long TIENDA_1 = 1L;

	/**
	 * Pedido existente usado solo como referencia de FK de reserva_stock.
	 * Todas las escrituras van en la transaccion del test y se revierten.
	 */
	private static final Long PEDIDO_EXISTENTE = 3L;

	@Autowired
	private StockService stockService;
	@Autowired
	private StockRepository stockRepository;
	@Autowired
	private CarritoRepository carritoRepository;
	@Autowired
	private ReservaStockRepository reservaStockRepository;
	@Autowired
	private MovimientoStockRepository movimientoStockRepository;

	@Test
	void reservarBajaDisponibleYSubeReservado() {
		Carrito carrito = nuevoCarrito();
		int libreAntes = stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1);

		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 2, 2L);

		assertEquals(libreAntes - 2, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1),
				"reservar debe bajar el stock libre");
	}

	@Test
	void reservarMasDeLoDisponibleFallaConStockInsuficiente() {
		Carrito carrito = nuevoCarrito();
		int libre = stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1);

		BusinessException ex = assertThrows(BusinessException.class,
				() -> stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA,
						TIENDA_1, libre + 1, 2L));

		assertEquals(ErrorCode.STOCK_INSUFICIENTE, ex.getErrorCode());
		assertEquals(libre, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1),
				"un intento fallido no debe alterar el stock");
	}

	@Test
	void reservarDejaMovimientoYReservaActiva() {
		Carrito carrito = nuevoCarrito();

		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 1, 2L);

		List<ReservaStock> reservas = reservaStockRepository
				.findByCarritoIdAndEstado(carrito.getId(), ReservaStock.ESTADO_ACTIVA);
		assertEquals(1, reservas.size());
		assertEquals(1, reservas.get(0).getCantidad());

		long movimientos = movimientoStockRepository.findAll().stream()
				.filter(m -> "carrito".equals(m.getReferenciaTipo())
						&& carrito.getId().equals(m.getReferenciaId()))
				.filter(m -> MovimientoStock.TIPO_RESERVA.equals(m.getTipo()))
				.count();
		assertEquals(1, movimientos, "cada reserva debe dejar su movimiento");
	}

	@Test
	void cambiarCantidadAjustaLaDiferencia() {
		Carrito carrito = nuevoCarrito();
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 1, 2L);
		int libreConUno = stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1);

		// Subir a 3 debe reservar 2 mas.
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 3, 2L);
		assertEquals(libreConUno - 2, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1));

		// Bajar a 1 debe liberar 2.
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 1, 2L);
		assertEquals(libreConUno, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1));

		List<ReservaStock> reservas = reservaStockRepository
				.findByCarritoIdAndEstado(carrito.getId(), ReservaStock.ESTADO_ACTIVA);
		assertEquals(1, reservas.size(), "debe quedar una sola reserva actualizada");
		assertEquals(1, reservas.get(0).getCantidad());
	}

	@Test
	void liberarCarritoDevuelveElStock() {
		Carrito carrito = nuevoCarrito();
		int libreAntes = stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1);
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 2, 2L);

		stockService.liberarCarrito(carrito.getId());

		assertEquals(libreAntes, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1),
				"liberar debe devolver exactamente lo reservado");
		assertTrue(reservaStockRepository
				.findByCarritoIdAndEstado(carrito.getId(), ReservaStock.ESTADO_ACTIVA).isEmpty());
	}

	/**
	 * La venta consume lo reservado: primero reserva el carrito, luego la
	 * confirma el pedido (como en el checkout) y recien ahi se consume.
	 */
	@Test
	void consumirVentaBajaSoloLoReservado() {
		Carrito carrito = nuevoCarrito();
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 2, 2L);
		Long pedidoId = PEDIDO_EXISTENTE;
		stockService.confirmarParaPedido(carrito.getId(), pedidoId);

		var stockAntes = stockRepository.findBySkuIdAndTiendaId(SKU_CAJA_CHINA, TIENDA_1).orElseThrow();
		int disponibleAntes = stockAntes.getCantidadDisponible();
		int reservadoAntes = stockAntes.getCantidadReservada();

		stockService.consumirVenta(SKU_CAJA_CHINA, TIENDA_1, 2, pedidoId);

		var despues = stockRepository.findBySkuIdAndTiendaId(SKU_CAJA_CHINA, TIENDA_1).orElseThrow();
		assertEquals(disponibleAntes, despues.getCantidadDisponible(),
				"la venta no toca el disponible: ya bajo al reservar");
		assertEquals(reservadoAntes - 2, despues.getCantidadReservada());
	}

	/** Confirmar las reservas del carrito las liga al pedido sin tocar stock. */
	@Test
	void confirmarParaPedidoLigaReservasAlPedido() {
		Carrito carrito = nuevoCarrito();
		stockService.reservarParaCarrito(carrito.getId(), SKU_CAJA_CHINA, TIENDA_1, 2, 2L);
		int libreConReserva = stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1);

		// Guardo el id de MI reserva antes de confirmar: el pedido de prueba ya
		// tiene reservas ajenas y no puedo contar por pedido.
		long reservaId = reservaStockRepository
				.findByCarritoIdAndEstado(carrito.getId(), ReservaStock.ESTADO_ACTIVA)
				.get(0).getId();

		stockService.confirmarParaPedido(carrito.getId(), PEDIDO_EXISTENTE);

		assertEquals(libreConReserva, stockRepository.libreEn(SKU_CAJA_CHINA, TIENDA_1),
				"confirmar no mueve stock: sigue reservado hasta el pago");
		assertTrue(reservaStockRepository
				.findByCarritoIdAndEstado(carrito.getId(), ReservaStock.ESTADO_ACTIVA).isEmpty(),
				"al confirmar ya no quedan reservas activas del carrito");

		ReservaStock confirmada = reservaStockRepository.findById(reservaId).orElseThrow();
		assertEquals(ReservaStock.ESTADO_CONFIRMADA, confirmada.getEstado());
		assertEquals(PEDIDO_EXISTENTE, confirmada.getPedidoId());
		assertNull(confirmada.getCarritoId(), "la reserva se desliga del carrito");
	}

	/**
	 * Carrito de prueba anonimo (con token, como exige el CHECK carrito_check).
	 * La transaccion lo revierte al final.
	 */
	private Carrito nuevoCarrito() {
		Carrito carrito = new Carrito();
		carrito.setTokenAnonimo(java.util.UUID.randomUUID());
		carrito.setNegocioId(2L);
		carrito.setZonaId(6L);
		carrito.setTiendaId(TIENDA_1);
		carrito.setModalidad(ModalidadEntrega.recojo);
		carrito.setEstado(Carrito.ESTADO_ACTIVO);
		return carritoRepository.save(carrito);
	}
}
