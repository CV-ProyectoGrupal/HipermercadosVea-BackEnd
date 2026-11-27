package com.plaza_vea.plaza.vea.pagos_comprobantes.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.SlotEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.SlotEntregaRepository;
import com.plaza_vea.plaza.vea.pagos_comprobantes.dto.PagoSimuladoDto;
import com.plaza_vea.plaza.vea.pagos_comprobantes.entidad.IntentoPago;
import com.plaza_vea.plaza.vea.pagos_comprobantes.entidad.Pago;
import com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio.IntentoPagoRepository;
import com.plaza_vea.plaza.vea.pagos_comprobantes.repositorio.PagoRepository;
import com.plaza_vea.plaza.vea.pedido.entidad.EstadoPago;
import com.plaza_vea.plaza.vea.pedido.entidad.EstadoPedido;
import com.plaza_vea.plaza.vea.pedido.entidad.Pedido;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoEstadoHistorial;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoGrupoEntrega;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoEstadoHistorialRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoGrupoEntregaRepository;
import com.plaza_vea.plaza.vea.pedido.repositorio.PedidoRepository;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.MedioPago;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.MedioPagoRepository;
import com.plaza_vea.plaza.vea.stock.servicio.StockService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Pasarela de pago simulada.
 *
 * <p>Registra el pago y el intento de pago. Si se aprueba: el pedido pasa a
 * pagado, se consume el stock reservado y se anota el cambio de estado. Si se
 * rechaza: el pedido pasa a pago_rechazado, se libera el stock y el cupo del slot.
 *
 * <p>Un pedido que no este en pago_pendiente no puede pagarse otra vez.
 */
@Service
public class PagoService {

    private static final String PASARELA = "epago-simulada";

    private final PedidoRepository pedidoRepository;
    private final PedidoGrupoEntregaRepository grupoRepository;
    private final PedidoEstadoHistorialRepository historialRepository;
    private final PagoRepository pagoRepository;
    private final IntentoPagoRepository intentoPagoRepository;
    private final MedioPagoRepository medioPagoRepository;
    private final StockService stockService;
    private final SlotEntregaRepository slotRepository;

    public PagoService(PedidoRepository pedidoRepository,
                       PedidoGrupoEntregaRepository grupoRepository,
                       PedidoEstadoHistorialRepository historialRepository,
                       PagoRepository pagoRepository,
                       IntentoPagoRepository intentoPagoRepository,
                       MedioPagoRepository medioPagoRepository,
                       StockService stockService,
                       SlotEntregaRepository slotRepository) {
        this.pedidoRepository = pedidoRepository;
        this.grupoRepository = grupoRepository;
        this.historialRepository = historialRepository;
        this.pagoRepository = pagoRepository;
        this.intentoPagoRepository = intentoPagoRepository;
        this.medioPagoRepository = medioPagoRepository;
        this.stockService = stockService;
        this.slotRepository = slotRepository;
    }

    /**
     * Simula la pasarela para un pedido en pago_pendiente, identificado por su
     * numero (el identificador publico).
     *
     * @return el pedido con su nuevo estado.
     */
    @Transactional
    public PedidoDto simularPorNumero(String numero, PagoSimuladoDto simulacion) {
        Pedido pedido = pedidoRepository.findByNumero(numero)
                .orElseThrow(() -> new BusinessException(ErrorCode.PEDIDO_NO_ENCONTRADO));
        return simular(pedido.getId(), simulacion);
    }

    /**
     * Simula la pasarela para un pedido en pago_pendiente.
     *
     * @return el pedido con su nuevo estado.
     */
    @Transactional
    public PedidoDto simular(Long pedidoId, PagoSimuladoDto simulacion) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PEDIDO_NO_ENCONTRADO));

        if (pedido.getEstado() != EstadoPedido.pago_pendiente) {
            throw new BusinessException(ErrorCode.PEDIDO_ESTADO_INVALIDO,
                    "estado actual: " + pedido.getEstado());
        }

        boolean aprobado = Boolean.TRUE.equals(simulacion.aprobado());

        Pago pago = pagoRepository.findByPedidoId(pedidoId).orElseGet(() -> {
            Pago nuevo = new Pago();
            nuevo.setPedidoId(pedidoId);
            nuevo.setMedioPagoId(medioPagoPorDefecto());
            nuevo.setMonto(pedido.getTotal());
            nuevo.setEstado(EstadoPago.pendiente);
            return pagoRepository.save(nuevo);
        });

        IntentoPago intento = new IntentoPago();
        intento.setPagoId(pago.getId());
        intento.setPasarela(PASARELA);
        intento.setEstado(aprobado ? IntentoPago.APROBADO : IntentoPago.RECHAZADO);
        intento.setCodigoRespuesta(aprobado ? "00" : "51");
        intento.setMensaje(simulacion.mensaje() == null
                ? (aprobado ? "Pago aprobado" : "Pago rechazado por la pasarela")
                : simulacion.mensaje());
        intentoPagoRepository.save(intento);

        EstadoPedido nuevoEstado;
        String comentario;
        if (aprobado) {
            pago.setEstado(EstadoPago.aprobado);
            pago.setReferenciaPasarela("EPAGO-" + System.currentTimeMillis());
            // Consume el stock reservado: baja la cantidad reservada y registra
            // la venta en el historial de movimientos.
            consumirStockDelPedido(pedido);
            nuevoEstado = EstadoPedido.pagado;
            comentario = "Pago aprobado por " + PASARELA;
        } else {
            pago.setEstado(EstadoPago.rechazado);
            // Libera el stock reservado y el cupo del slot.
            stockService.liberarPedido(pedidoId);
            liberarSlotsDelPedido(pedidoId);
            nuevoEstado = EstadoPedido.pago_rechazado;
            comentario = "Pago rechazado por " + PASARELA;
        }
        pago.setActualizadoEn(Instant.now());
        pagoRepository.save(pago);

        // Cambio de estado condicionado: solo si sigue en pago_pendiente.
        if (pedidoRepository.cambiarEstado(pedidoId, EstadoPedido.pago_pendiente,
                nuevoEstado) == 0) {
            throw new BusinessException(ErrorCode.PEDIDO_ESTADO_INVALIDO,
                    "el pedido cambio de estado durante el pago");
        }

        historialRepository.save(historial(pedidoId, EstadoPedido.pago_pendiente.name(),
                nuevoEstado.name(), comentario));

        Pedido actualizado = pedidoRepository.findById(pedidoId).orElseThrow();
        return new PedidoDto(actualizado.getId(), actualizado.getNumero(),
                actualizado.getEstado().name(), actualizado.getTotal(),
                pago.getEstado().name(), intento.getEstado());
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    /** Baja la cantidad reservada de cada linea y registra el movimiento de venta. */
    private void consumirStockDelPedido(Pedido pedido) {
        stockService.consumirReservasDelPedido(pedido.getId());
    }

    /** Devuelve los cupos de los slots que uso el pedido. */
    private void liberarSlotsDelPedido(Long pedidoId) {
        for (PedidoGrupoEntrega grupo : grupoRepository.findByPedidoId(pedidoId)) {
            if (grupo.getSlotId() != null) {
                slotRepository.liberarCupo(grupo.getSlotId());
            }
        }
    }

    private PedidoEstadoHistorial historial(Long pedidoId, String anterior,
                                            String nuevo, String comentario) {
        PedidoEstadoHistorial fila = new PedidoEstadoHistorial();
        fila.setPedidoId(pedidoId);
        fila.setEstadoAnterior(anterior);
        fila.setEstadoNuevo(nuevo);
        fila.setComentario(comentario);
        return fila;
    }

    private Long medioPagoPorDefecto() {
        List<MedioPago> medios = medioPagoRepository.findAll();
        return medios.isEmpty() ? 1L : medios.get(0).getId();
    }

    /** Respuesta de la simulacion. */
    public record PedidoDto(Long id, String numero, String estado, BigDecimal total,
                            String estadoPago, String intento) {
    }
}
