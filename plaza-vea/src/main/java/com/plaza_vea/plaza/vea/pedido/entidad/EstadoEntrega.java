package com.plaza_vea.plaza.vea.pedido.entidad;

/** Estados de entrega de un grupo, tal como el enum {@code estado_entrega}. */
public enum EstadoEntrega {
    pendiente,
    en_preparacion,
    listo_para_despacho,
    listo_para_recojo,
    en_camino,
    entregado,
    cancelado
}
