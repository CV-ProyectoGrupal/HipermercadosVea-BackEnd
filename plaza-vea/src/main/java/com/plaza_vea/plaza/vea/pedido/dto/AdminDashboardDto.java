package com.plaza_vea.plaza.vea.pedido.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Resumen operativo para el panel admin. */
public record AdminDashboardDto(
        long totalPedidos,
        long pedidosHoy,
        BigDecimal ventasHoy,
        Map<String, Long> pedidosPorEstado,
        List<PedidoResumenDto> pedidosRecientes) {
}
