package com.plaza_vea.plaza.vea.pedido.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Detalle completo de un pedido: grupos, lineas, descuentos, pagos e historial. */
public record PedidoDetalleDto(
        Long id,
        String numero,
        String estado,
        Long clienteId,
        String clienteEmail,
        String clienteNombre,
        Long negocioId,
        BigDecimal subtotal,
        BigDecimal descuentoTotal,
        BigDecimal envioTotal,
        BigDecimal total,
        String moneda,
        Instant creadoEn,
        List<GrupoDto> grupos,
        List<PagoDto> pagos,
        List<HistorialDto> historial) {

    public record GrupoDto(
            Long id,
            Long vendedorId,
            String vendedor,
            Long tiendaId,
            String tienda,
            ModalidadEntrega modalidad,
            String estado,
            Long slotId,
            LocalDate fechaProgramada,
            LocalTime horaInicio,
            LocalTime horaFin,
            String direccionTexto,
            Long puntoRecojoId,
            BigDecimal costoEnvio,
            List<LineaDto> lineas) {
    }

    public record LineaDto(
            Long id,
            Long skuId,
            String codigo,
            String nombre,
            int cantidad,
            BigDecimal precioUnitario,
            BigDecimal descuentoUnitario,
            BigDecimal totalLinea,
            List<DescuentoDto> descuentos) {
    }

    /** Desglose por via: promocion, cupon o medio de pago. */
    public record DescuentoDto(
            Long promocionId,
            Long cuponId,
            Long medioPagoId,
            BigDecimal monto) {
    }

    public record PagoDto(
            Long id,
            Long medioPagoId,
            String medioPago,
            BigDecimal monto,
            String estado,
            String referenciaPasarela,
            Instant creadoEn,
            List<IntentoDto> intentos) {
    }

    public record IntentoDto(
            Long id,
            String pasarela,
            String estado,
            String codigoRespuesta,
            String mensaje,
            Instant creadoEn) {
    }

    public record HistorialDto(
            String estadoAnterior,
            String estadoNuevo,
            String comentario,
            Instant creadoEn) {
    }
}
