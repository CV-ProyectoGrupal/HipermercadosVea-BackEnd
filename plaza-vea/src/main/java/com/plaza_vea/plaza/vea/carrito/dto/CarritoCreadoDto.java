package com.plaza_vea.plaza.vea.carrito.dto;

import java.util.List;
import java.util.UUID;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

/** Carrito creado: el anonimo recibe token para las siguientes llamadas. */
public record CarritoCreadoDto(
        Long id,
        UUID tokenAnonimo,
        Long negocioId,
        Long distritoId,
        Long tiendaId,
        String tienda,
        ModalidadEntrega modalidad,
        String estado) {
}
