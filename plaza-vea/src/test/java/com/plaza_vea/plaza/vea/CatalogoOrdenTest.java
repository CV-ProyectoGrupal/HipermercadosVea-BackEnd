package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.catalogo.dto.ProductoListadoDto;
import com.plaza_vea.plaza.vea.catalogo.servicio.CatalogoService;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;

class CatalogoOrdenTest {

    private CatalogoService servicio;

    @BeforeEach
    void preparar() {
        List<ProductoListadoDto> muestra = List.of(
                producto(10L, "Arroz", new BigDecimal("18.50")),
                producto(30L, "Aceite", new BigDecimal("9.90")),
                producto(20L, "Leche", new BigDecimal("25.00")));

        servicio = new CatalogoService(
                null, null, null, null, null, null, null,
                null, null, null, null, null, null, null) {
            @Override
            public List<ProductoListadoDto> listarProductos(Long negocioId,
                                                            Long categoriaId,
                                                            Long marcaId,
                                                            String texto,
                                                            String coleccionCodigo,
                                                            Long distritoId) {
                return muestra;
            }
        };
    }

    @Test
    void ordenaPorPrecioAscDescYNuevo() {
        List<Long> asc = servicio.listarProductosOrdenados(1L, null, null, null, null, null, "precio_asc")
                .stream().map(ProductoListadoDto::id).toList();
        List<Long> desc = servicio.listarProductosOrdenados(1L, null, null, null, null, null, "precio_desc")
                .stream().map(ProductoListadoDto::id).toList();
        List<Long> nuevo = servicio.listarProductosOrdenados(1L, null, null, null, null, null, "nuevo")
                .stream().map(ProductoListadoDto::id).toList();
        List<Long> porDefecto = servicio.listarProductosOrdenados(1L, null, null, null, null, null, null)
                .stream().map(ProductoListadoDto::id).toList();

        assertEquals(List.of(30L, 10L, 20L), asc);
        assertEquals(List.of(20L, 10L, 30L), desc);
        assertEquals(List.of(30L, 20L, 10L), nuevo);
        assertEquals(List.of(10L, 30L, 20L), porDefecto);
    }

    @Test
    void rechazaOrdenInvalido() {
        assertThrows(BusinessException.class, () ->
                servicio.listarProductosOrdenados(1L, null, null, null, null, null, "invalido"));
    }

    private static ProductoListadoDto producto(Long id, String nombre, BigDecimal precio) {
        return new ProductoListadoDto(id, nombre, nombre.toLowerCase(), 1L, 1L, "Marca", 1L, null, precio, "PEN", true);
    }
}
