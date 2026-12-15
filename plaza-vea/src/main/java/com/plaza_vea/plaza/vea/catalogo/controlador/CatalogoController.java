package com.plaza_vea.plaza.vea.catalogo.controlador;

import java.util.List;

import com.plaza_vea.plaza.vea.transversal.paginacion.PageResponse;
import com.plaza_vea.plaza.vea.transversal.paginacion.Paginacion;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.catalogo.dto.CategoriaDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoDetalleDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoListadoDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ServicioAdicionalDto;
import com.plaza_vea.plaza.vea.catalogo.servicio.CatalogoService;
import com.plaza_vea.plaza.vea.catalogo.servicio.ServicioAdicionalService;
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
    private final ServicioAdicionalService servicioAdicionalService;

    public CatalogoController(CatalogoService catalogoService,
                              ServicioAdicionalService servicioAdicionalService) {
        this.catalogoService = catalogoService;
        this.servicioAdicionalService = servicioAdicionalService;
    }

    @GetMapping("/categorias")
    @Operation(summary = "Arbol de categorias",
            description = "Categorias activas anidadas. page empieza en 0 y size limita "
                    + "las categorias raiz por pagina (por defecto 20, maximo 50).")
    public PageResponse<CategoriaDto> categorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = Paginacion.pageable(page, size);
        return Paginacion.de(
                Paginacion.paginar(catalogoService.arbolDeCategorias(), pageable),
                categoria -> categoria);
    }

    @GetMapping("/productos")
    @Operation(summary = "Listado de productos",
            description = "Filtros: negocioId (obligatorio), categoriaId, marcaId, texto, "
                    + "coleccion, distritoId. Orden: precio_asc, precio_desc, nuevo. "
                    + "page empieza en 0 y size define los productos por pagina "
                    + "(por defecto 20, maximo 50).")
    public PageResponse<ProductoListadoDto> productos(
            @RequestParam Long negocioId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long marcaId,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String coleccion,
            @RequestParam(required = false) Long distritoId,
            @RequestParam(required = false) String orden,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<ProductoListadoDto> productos = catalogoService.listarProductosOrdenados(
                negocioId, categoriaId, marcaId, texto, coleccion, distritoId, orden);
        Pageable pageable = Paginacion.pageable(page, size);
        return Paginacion.de(Paginacion.paginar(productos, pageable), dto -> dto);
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

    @GetMapping("/skus/{skuId}/servicios")
    @Operation(summary = "Listar servicios adicionales de un SKU",
            description = "Devuelve garantias e instalacion activos del SKU con sus meses de vigencia. "
                    + "Si se envia negocioId, calcula el precio usando porcentaje_sobre_precio.")
    public List<ServicioAdicionalDto> servicios(@PathVariable Long skuId,
                                                @RequestParam(required = false) Long negocioId) {
        return servicioAdicionalService.listarPorSku(skuId, negocioId);
    }
}
