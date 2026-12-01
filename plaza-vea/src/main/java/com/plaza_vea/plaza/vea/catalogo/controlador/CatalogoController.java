package com.plaza_vea.plaza.vea.catalogo.controlador;

import java.util.List;

import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.transversal.paginacion.PageResponse;
import com.plaza_vea.plaza.vea.transversal.paginacion.Paginacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.catalogo.dto.CategoriaDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoDetalleDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoListadoDto;
import com.plaza_vea.plaza.vea.catalogo.servicio.CatalogoService;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Catalogo. Publico: sin autenticacion.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "2. Catalogo",
        description = "Arbol de categorias, listado filtrable de productos y ficha por slug")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/categorias")
    @Operation(summary = "Arbol de categorias",
            description = "Categorias activas anidadas. page empieza en 0 y size limita "
                    + "las categorias raiz por pagina (por defecto 20, maximo 50).")
    public PageResponse<CategoriaDto> categorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = Paginacion.pageable(page, size);
        List<CategoriaDto> categorias = catalogoService.arbolDeCategorias();

        int inicio = (int) Math.min(pageable.getOffset(), categorias.size());
        int fin = (int) Math.min((long) inicio + pageable.getPageSize(), categorias.size());
        List<CategoriaDto> contenido = categorias.subList(inicio, fin);
        Page<CategoriaDto> pagina =
                new PageImpl<>(contenido, pageable, categorias.size());

        return Paginacion.de(pagina, categoria -> categoria);
    }

    @GetMapping("/productos")
    @Operation(summary = "Listado de productos filtrable",
            description = "Filtros: negocioId (obligatorio), categoriaId (incluye sus "
                    + "subcategorias), marcaId, texto de busqueda y coleccion (por codigo). "
                    + "Cada producto trae su precio vigente y si hay stock en la tienda "
                    + "que atiende el distrito indicado en distritoId. "
                    + "page empieza en 0 y size define los productos por pagina "
                    + "(por defecto 20, maximo 50).")
    public PageResponse<ProductoListadoDto> productos(
            @RequestParam Long negocioId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long marcaId,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String coleccion,
            @RequestParam(required = false) Long distritoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {


        //aqui hacemos los metodos de la paginaciónca
        Pageable pageable = Paginacion.pageable(page, size);
        List<ProductoListadoDto> Productos = catalogoService.listarProductos(
                negocioId, categoriaId, marcaId, texto, coleccion, distritoId);

        int inicio = (int) Math.min(pageable.getOffset(), Productos.size());
        int fin = (int) Math.min((long) inicio + pageable.getPageSize(), Productos.size());


        List<ProductoListadoDto> contenido = Productos.subList(inicio, fin);
        Page<ProductoListadoDto> pagina =
                new PageImpl<>(contenido, pageable, Productos.size());

        return Paginacion.de(pagina, dto -> dto);
    }

    @GetMapping("/productos/{slug}")
    @Operation(summary = "Detalle de producto por slug",
            description = "Ficha, atributos, SKUs con imagenes, precio vigente, "
                    + "promocion aplicable visible y disponibilidad en el distrito.")
    public ProductoDetalleDto detalle(@PathVariable String slug,
                                      @RequestParam Long negocioId,
                                      @RequestParam(required = false) Long distritoId) {
        return catalogoService.detallePorSlug(slug, negocioId, distritoId);
    }

    @GetMapping("/skus/{skuId}/modalidades")
    @Operation(summary = "Modalidades permitidas de un SKU en un distrito",
            description = "Interseccion cobertura activa x restricciones del SKU.")
    public List<ModalidadEntrega> modalidades(@PathVariable Long skuId,
                                              @RequestParam Long distritoId,
                                              @RequestParam Long negocioId) {
        return catalogoService.modalidadesPermitidas(skuId, distritoId, negocioId);
    }
}
