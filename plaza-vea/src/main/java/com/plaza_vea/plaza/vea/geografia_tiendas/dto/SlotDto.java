package com.plaza_vea.plaza.vea.geografia_tiendas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.SlotEntrega;

/** Ventana de entrega con cupo disponible. */
public record SlotDto(
        Long id,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        int capacidad,
        int ocupados,
        int cuposDisponibles) {

    public static SlotDto desde(SlotEntrega s) {
        return new SlotDto(s.getId(), s.getFecha(), s.getHoraInicio(), s.getHoraFin(),
                s.getCapacidad(), s.getOcupados(), s.getCuposDisponibles());
    }
}
