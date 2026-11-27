package com.plaza_vea.plaza.vea.transversal.paginacion;

import java.util.List;

/** Respuesta paginada generica. El contenido siempre es una lista de DTOs. */
public record PageResponse<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas) {
}
