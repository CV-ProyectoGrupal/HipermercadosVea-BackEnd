package com.plaza_vea.plaza.vea.pedido.entidad;

/** Estados del pedido, tal como el enum {@code estado_pedido}. */
public enum EstadoPedido {
    creado,
    pago_pendiente,
    pagado,
    en_preparacion,
    listo_para_despacho,
    listo_para_recojo,
    en_camino,
    entregado,
    cancelado,
    pago_rechazado,
    devuelto
}
