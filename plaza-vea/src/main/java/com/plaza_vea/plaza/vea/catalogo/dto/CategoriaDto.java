package com.plaza_vea.plaza.vea.catalogo.dto;

import java.util.List;

/** Nodo del arbol de categorias. */
public record CategoriaDto(
        Long id,
        String nombre,
        String slug,
        int nivel,
        int orden,
        List<CategoriaDto> subcategorias) {
}
