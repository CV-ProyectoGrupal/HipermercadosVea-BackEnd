package com.plaza_vea.plaza.vea.pedido.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoEstadoHistorial;
import com.plaza_vea.plaza.vea.pedido.entidad.PedidoGrupoEntrega;

/** Estado actual, entregas e historial del pedido del cliente autenticado. */
public record PedidoSeguimientoDto(
        Long id,
        String numero,
        String estado,
        Instant creadoEn,
        List<GrupoDto> grupos,
        List<HistorialDto> historial) {

    public record GrupoDto(
            Long id,
            Long pedidoId,
            Long vendedorId,
            Long tiendaId,
            ModalidadEntrega modalidad,
            String estado,
            Long zonaId,
            String direccionTexto,
            BigDecimal latitud,
            BigDecimal longitud,
            Long puntoRecojoId,
            Long slotId,
            LocalDate fechaProgramada,
            LocalTime horaInicio,
            LocalTime horaFin,
            BigDecimal costoEnvio,
            String codigoRecojo) {

        public static GrupoDto de(PedidoGrupoEntrega grupo) {
            return de(grupo, null);
        }

        public static GrupoDto de(PedidoGrupoEntrega grupo, String codigoRecojo) {
            return new GrupoDto(grupo.getId(), grupo.getPedidoId(), grupo.getVendedorId(),
                    grupo.getTiendaId(), grupo.getModalidad(), grupo.getEstado().name(),
                    grupo.getZonaId(), grupo.getDireccionTexto(), grupo.getLatitud(), grupo.getLongitud(),
                    grupo.getPuntoRecojoId(), grupo.getSlotId(), grupo.getFechaProgramada(),
                    grupo.getHoraInicio(), grupo.getHoraFin(), grupo.getCostoEnvio(),
                    codigoRecojo);
        }
    }

    public record HistorialDto(
            Long id,
            Long pedidoId,
            Long grupoId,
            String estadoAnterior,
            String estadoNuevo,
            String comentario,
            Instant creadoEn) {

        public static HistorialDto de(PedidoEstadoHistorial cambio) {
            return new HistorialDto(cambio.getId(), cambio.getPedidoId(), cambio.getGrupoId(),
                    cambio.getEstadoAnterior(), cambio.getEstadoNuevo(), cambio.getComentario(),
                    cambio.getCreadoEn());
        }
    }
}
