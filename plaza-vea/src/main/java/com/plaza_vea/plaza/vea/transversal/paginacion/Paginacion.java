package com.plaza_vea.plaza.vea.transversal.paginacion;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Paginacion unificada del API: tope fijo de 50 elementos por pagina.
 *
 * <p>Los listados nunca devuelven entidades crudas ni tamanios ilimitados.
 */
public final class Paginacion {

    public static final int TAMANO_MAXIMO = 50;
    public static final int TAMANO_DEFECTO = 20;

    private Paginacion() {
    }

    /** Construye el {@link Pageable} limitando el tamano a {@link #TAMANO_MAXIMO}. */
    public static Pageable pageable(int pagina, int tamano, String... orden) {
        int size = Math.min(Math.max(tamano, 1), TAMANO_MAXIMO);
        int number = Math.max(pagina, 0);
        Sort sort = orden.length == 0 ? Sort.unsorted() : Sort.by(orden);
        return PageRequest.of(number, size, sort);
    }

    /**
     * Corta una lista completa en la pagina pedida.
     *
     * <p>Se usa cuando el servicio devuelve la lista entera y el corte se hace
     * en memoria. Los limites se protegen con {@code Math.min} para que una
     * pagina fuera de rango no lance {@code IndexOutOfBounds}.
     */
    public static <T> Page<T> paginar(List<T> completa, Pageable pageable) {
        int inicio = (int) Math.min(pageable.getOffset(), completa.size());
        int fin = (int) Math.min((long) inicio + pageable.getPageSize(), completa.size());
        return new org.springframework.data.domain.PageImpl<>(
                completa.subList(inicio, fin), pageable, completa.size());
    }

    /** Convierte una pagina de entidades a una respuesta con solo los datos del DTO. */
    public static <E, D> PageResponse<D> de(Page<E> page, java.util.function.Function<E, D> mapper) {
        List<D> contenido = page.getContent().stream().map(mapper).toList();
        return new PageResponse<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
