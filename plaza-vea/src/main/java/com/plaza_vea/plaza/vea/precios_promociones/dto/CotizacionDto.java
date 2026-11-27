package com.plaza_vea.plaza.vea.precios_promociones.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado de cotizar un carrito, con los descuentos separados por via.
 *
 * <p>Invariante que valida la base en un pedido:
 * {@code totalLinea = (precioUnitario - descuentoUnitario) * cantidad} y
 * {@code total = subtotal - descuentoTotal + envioTotal}.
 */
public record CotizacionDto(
        List<LineaCotizadaDto> lineas,
        BigDecimal subtotal,
        BigDecimal descuentoPromocion,
        BigDecimal descuentoCupon,
        BigDecimal descuentoMedioPago,
        BigDecimal descuentoTotal,
        BigDecimal envioTotal,
        BigDecimal total,
        String moneda,
        Long medioPagoId) {

    public record LineaCotizadaDto(
            Long lineaId,
            Long skuId,
            String codigo,
            String nombre,
            int cantidad,
            BigDecimal precioUnitario,
            BigDecimal descuentoPromocionUnitario,
            BigDecimal descuentoCuponUnitario,
            BigDecimal descuentoMedioPagoUnitario,
            BigDecimal descuentoUnitario,
            BigDecimal totalLinea,
            List<DescuentoDetalleDto> descuentos) {
    }

    /**
     * Detalle de descuentos de una linea. La suma de {@code monto} debe dar
     * exactamente {@code descuentoUnitario * cantidad}.
     */
    public record DescuentoDetalleDto(
            String tipo,
            Long referenciaId,
            String descripcion,
            BigDecimal monto) {

        public static final String TIPO_PROMOCION = "promocion";
        public static final String TIPO_CUPON = "cupon";
        public static final String TIPO_MEDIO_PAGO = "medio_pago";
    }
}
