package com.plaza_vea.plaza.vea.catalogo.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.catalogo.dto.CategoriaDto;
import com.plaza_vea.plaza.vea.catalogo.dto.DisponibilidadDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoDetalleDto;
import com.plaza_vea.plaza.vea.catalogo.dto.ProductoListadoDto;
import com.plaza_vea.plaza.vea.catalogo.dto.PromocionVisibleDto;
import com.plaza_vea.plaza.vea.catalogo.dto.SkuDto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Categoria;
import com.plaza_vea.plaza.vea.catalogo.entidad.Coleccion;
import com.plaza_vea.plaza.vea.catalogo.entidad.Marca;
import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.entidad.SkuModalidad;
import com.plaza_vea.plaza.vea.catalogo.repositorio.CategoriaRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ColeccionRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ColeccionSkuRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.MarcaRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ProductoRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuModalidadRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.TiendaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.servicio.GeografiaService;
import com.plaza_vea.plaza.vea.organizacion.repositorio.VendedorRepository;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Promocion;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionAlcance;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionAlcanceRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionRepository;
import com.plaza_vea.plaza.vea.stock.entidad.Stock;
import com.plaza_vea.plaza.vea.stock.repositorio.StockRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;
import com.plaza_vea.plaza.vea.transversal.json.Json;

/**
 * Catalogo: arbol de categorias, listado filtrable y ficha de producto.
 *
 * <p>Solo lectura. Los precios vigentes y el stock se resuelven aqui para que el
 * controlador no toque repositorios.
 */
@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final SkuRepository skuRepository;
    private final MarcaRepository marcaRepository;
    private final ColeccionRepository coleccionRepository;
    private final ColeccionSkuRepository coleccionSkuRepository;
    private final SkuModalidadRepository skuModalidadRepository;
    private final PrecioBaseRepository precioBaseRepository;
    private final StockRepository stockRepository;
    private final PromocionRepository promocionRepository;
    private final PromocionAlcanceRepository promocionAlcanceRepository;
    private final GeografiaService geografiaService;
    private final TiendaRepository tiendaRepository;
    private final VendedorRepository vendedorRepository;

    public CatalogoService(CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           SkuRepository skuRepository,
                           MarcaRepository marcaRepository,
                           ColeccionRepository coleccionRepository,
                           ColeccionSkuRepository coleccionSkuRepository,
                           SkuModalidadRepository skuModalidadRepository,
                           PrecioBaseRepository precioBaseRepository,
                           StockRepository stockRepository,
                           PromocionRepository promocionRepository,
                           PromocionAlcanceRepository promocionAlcanceRepository,
                           GeografiaService geografiaService,
                           TiendaRepository tiendaRepository,
                           VendedorRepository vendedorRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.skuRepository = skuRepository;
        this.marcaRepository = marcaRepository;
        this.coleccionRepository = coleccionRepository;
        this.coleccionSkuRepository = coleccionSkuRepository;
        this.skuModalidadRepository = skuModalidadRepository;
        this.precioBaseRepository = precioBaseRepository;
        this.stockRepository = stockRepository;
        this.promocionRepository = promocionRepository;
        this.promocionAlcanceRepository = promocionAlcanceRepository;
        this.geografiaService = geografiaService;
        this.tiendaRepository = tiendaRepository;
        this.vendedorRepository = vendedorRepository;
    }

    // ------------------------------------------------------------------
    // Arbol de categorias
    // ------------------------------------------------------------------

    public List<CategoriaDto> arbolDeCategorias() {
        List<Categoria> todas = categoriaRepository.findByActivaTrueOrderByOrdenAscNombreAsc();
        Map<Long, List<Categoria>> porPadre = new HashMap<>();
        for (Categoria c : todas) {
            Long padre = c.getPadreId() == null ? -1L : c.getPadreId();
            porPadre.computeIfAbsent(padre, k -> new ArrayList<>()).add(c);
        }
        return construir(-1L, porPadre);
    }

    private List<CategoriaDto> construir(Long padre, Map<Long, List<Categoria>> porPadre) {
        return porPadre.getOrDefault(padre, List.of()).stream()
                .sorted(Comparator.comparingInt(Categoria::getOrden).thenComparing(Categoria::getNombre))
                .map(c -> new CategoriaDto(c.getId(), c.getNombre(), c.getSlug(),
                        c.getNivel(), c.getOrden(),
                        construir(c.getId(), porPadre)))
                .toList();
    }

    // ------------------------------------------------------------------
    // Listado simple (todos los productos)
    // ------------------------------------------------------------------

    public List<ProductoDetalleDto> listarTodos() {
        return productoRepository.findAll().stream()
                .map(p -> new ProductoDetalleDto(
                        p.getId(),
                        p.getNombre(),
                        p.getSlug(),
                        p.getDescripcion(),
                        p.getInfoInteres(),
                        p.getCategoriaId(),
                        nombreDeCategoria(p.getCategoriaId()),
                        p.getMarcaId(),
                        null,
                        p.getVendedorId(),
                        nombreDeVendedor(p.getVendedorId()),
                        parsearAtributos(p.getAtributos()),
                        List.of(),
                        null,
                        null))
                .toList();
    }

    //----------------------------------------------------------------


    // ------------------------------------------------------------------
    // Listado filtrable
    // ------------------------------------------------------------------

    /**
     * Listado de productos con precio vigente y disponibilidad en la tienda que
     * atiende el distrito indicado.
     *
     * @param negocioId   filtra por negocio; obligatorio para poder calcular precio
     *                    y tienda, porque el precio vive en el negocio.
     * @param distritoId  si se indica, se resuelve la tienda por cobertura y se
     *                    calcula el stock real de esa tienda.
     */
    public List<ProductoListadoDto> listarProductos(Long negocioId,
                                                    Long categoriaId,
                                                    Long marcaId,
                                                    String texto,
                                                    String coleccionCodigo,
                                                    Long distritoId) {
        if (negocioId == null) {
            throw new BusinessException(ErrorCode.VALIDACION, "el parametro 'negocioId' es obligatorio");
        }

        List<Long> categorias = null;
        if (categoriaId != null) {
            exigirCategoria(categoriaId);
            categorias = categoriaRepository.idsRama(categoriaId);
        }

        Long coleccionId = null;
        if (coleccionCodigo != null && !coleccionCodigo.isBlank()) {
            Coleccion coleccion = coleccionRepository.findByCodigoIgnoreCaseAndActivaTrue(coleccionCodigo)
                    .orElseThrow(() -> new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO,
                            "coleccion " + coleccionCodigo));
            coleccionId = coleccion.getId();
        }

        String textoLimpio = (texto == null || texto.isBlank()) ? null : texto.trim();
        String patron = textoLimpio == null ? null : "%" + textoLimpio.toLowerCase() + "%";
        List<Producto> productos = productoRepository.listar(
                negocioId, categorias, marcaId, patron, coleccionId);

        if (productos.isEmpty()) {
            return List.of();
        }

        Instant ahora = Instant.now();
        List<Long> productoIds = productos.stream().map(Producto::getId).toList();
        List<Sku> skus = skuRepository.findByProductoIdInAndActivoTrue(productoIds);
        if (skus.isEmpty()) {
            return List.of();
        }

        // Tienda que atiende el distrito (si se indico): determina el precio
        // especifico valido y el stock a mostrar.
        Long tiendaId = distritoId == null ? null
                : geografiaService.resolverTiendaSinModalidad(distritoId, negocioId);

        // Precio vigente por SKU para el negocio y esa tienda.
        List<Long> skuIds = skus.stream().map(Sku::getId).toList();
        Map<Long, PrecioBase> precioPorSku = mejorPrecio(precioBaseRepository
                .vigentes(skuIds, negocioId, tiendaId, ahora), negocioId);

        Map<Long, Integer> librePorSku = stockLibre(skus, tiendaId);

        Map<Long, List<Sku>> skusDeProducto = new HashMap<>();
        for (Sku s : skus) {
            skusDeProducto.computeIfAbsent(s.getProductoId(), k -> new ArrayList<>()).add(s);
        }

        Map<Long, String> marcas = nombresDeMarcas(productos);

        List<ProductoListadoDto> resultado = new ArrayList<>();
        for (Producto p : productos) {
            List<Sku> skusPropios = skusDeProducto.getOrDefault(p.getId(), List.of()).stream()
                    .sorted(Comparator.comparing(Sku::getId))
                    .toList();
            if (skusPropios.isEmpty()) {
                continue;
            }
            // El precio que se muestra es el del primer SKU activo del producto.
            PrecioBase precio = precioPorSku.get(skusPropios.get(0).getId());
            if (precio == null) {
                continue;
            }
            boolean hayStock = skusPropios.stream()
                    .anyMatch(s -> librePorSku.getOrDefault(s.getId(), 0) > 0);

            resultado.add(new ProductoListadoDto(
                    p.getId(),
                    p.getNombre(),
                    p.getSlug(),
                    p.getCategoriaId(),
                    p.getMarcaId(),
                    p.getMarcaId() == null ? null : marcas.get(p.getMarcaId()),
                    p.getVendedorId(),
                    imagenPrincipal(skusPropios.get(0)),
                    precio.getPrecio(),
                    precio.getMoneda(),
                    hayStock));
        }
        return resultado;
    }

    public List<ProductoListadoDto> listarProductosOrdenados(Long negocioId,
                                                             Long categoriaId,
                                                             Long marcaId,
                                                             String texto,
                                                             String coleccionCodigo,
                                                             Long distritoId,
                                                             String orden) {
        List<ProductoListadoDto> productos = listarProductos(
                negocioId, categoriaId, marcaId, texto, coleccionCodigo, distritoId);

        if (orden == null || orden.isBlank()) {
            return productos;
        }

        Comparator<ProductoListadoDto> comparador = switch (orden.trim().toLowerCase()) {
            case "precio_asc" -> Comparator.comparing(
                    ProductoListadoDto::precio, Comparator.nullsLast(Comparator.naturalOrder()));
            case "precio_desc" -> Comparator.comparing(
                    ProductoListadoDto::precio, Comparator.nullsLast(Comparator.reverseOrder()));
            case "nuevo" -> Comparator.comparing(
                    ProductoListadoDto::id, Comparator.nullsLast(Comparator.reverseOrder()));
            default -> throw new BusinessException(ErrorCode.VALIDACION,
                    "el parametro 'orden' debe ser precio_asc, precio_desc o nuevo");
        };

        return productos.stream()
                .sorted(comparador)
                .toList();
    }

    // ------------------------------------------------------------------
    // Ficha por slug
    // ------------------------------------------------------------------

    public ProductoDetalleDto detallePorSlug(String slug, Long negocioId, Long distritoId) {
        if (negocioId == null) {
            throw new BusinessException(ErrorCode.VALIDACION, "el parametro 'negocioId' es obligatorio");
        }
        Producto producto = productoRepository.findBySlugAndActivoTrue(slug)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCTO_NO_ENCONTRADO));

        Instant ahora = Instant.now();
        List<Sku> skus = skuRepository.findByProductoIdAndActivoTrueOrderByCodigo(producto.getId());
        if (skus.isEmpty()) {
            throw new BusinessException(ErrorCode.SKU_NO_ENCONTRADO);
        }

        List<Long> skuIds = skus.stream().map(Sku::getId).toList();

        Long tiendaId = distritoId == null ? null
                : geografiaService.resolverTiendaSinModalidad(distritoId, negocioId);

        Map<Long, PrecioBase> precioPorSku = mejorPrecio(
                precioBaseRepository.vigentes(skuIds, negocioId, tiendaId, ahora), negocioId);

        List<SkuDto> skusDto = new ArrayList<>();
        int stockTotal = 0;
        for (Sku s : skus) {
            PrecioBase precio = precioPorSku.get(s.getId());
            skusDto.add(new SkuDto(
                    s.getId(), s.getCodigo(), s.getEan(), s.getVariante(),
                    s.getPesoG(), s.getVolumenCm3(), s.isActivo(),
                    parsearImagenes(s.getImagenes()),
                    precio == null ? null : precio.getPrecio(),
                    precio == null ? null : precio.getMoneda()));
            if (tiendaId != null) {
                stockTotal += stockRepository.libreEn(s.getId(), tiendaId);
            }
        }

        List<ModalidadEntrega> modalidades = tiendaId == null || distritoId == null
                ? List.of()
                : modalidadesPermitidas(skuIds.get(0), distritoId, negocioId);

        DisponibilidadDto disponibilidad = new DisponibilidadDto(
                distritoId,
                tiendaId,
                tiendaId == null ? null : nombreDeTienda(tiendaId),
                stockTotal,
                tiendaId != null && stockTotal > 0,
                modalidades);

        return new ProductoDetalleDto(
                producto.getId(),
                producto.getNombre(),
                producto.getSlug(),
                producto.getDescripcion(),
                producto.getInfoInteres(),
                producto.getCategoriaId(),
                nombreDeCategoria(producto.getCategoriaId()),
                producto.getMarcaId(),
                producto.getMarcaId() == null ? null : nombresDeMarcas(List.of(producto))
                        .get(producto.getMarcaId()),
                producto.getVendedorId(),
                nombreDeVendedor(producto.getVendedorId()),
                parsearAtributos(producto.getAtributos()),
                skusDto,
                promocionVisible(skuIds.get(0), producto, negocioId, ahora),
                disponibilidad);
    }

    // ------------------------------------------------------------------
    // Modalidades permitidas: cobertura activa INTERSECCION restricciones del SKU
    // ------------------------------------------------------------------

    /**
     * Modalidades de un SKU en un distrito. Una fila con {@code permitido=false}
     * bloquea; si no hay fila, se permite. Si no hay cobertura, error
     * {@code SIN_COBERTURA_ZONA}.
     */
    public List<ModalidadEntrega> modalidadesPermitidas(Long skuId, Long distritoId, Long negocioId) {
        List<ModalidadEntrega> cubiertas = geografiaService.modalidadesCubiertas(distritoId, negocioId);

        Map<ModalidadEntrega, Boolean> restricciones = new HashMap<>();
        for (SkuModalidad sm : skuModalidadRepository.findBySkuId(skuId)) {
            restricciones.put(sm.getModalidad(), sm.isPermitido());
        }

        return cubiertas.stream()
                .filter(m -> restricciones.getOrDefault(m, Boolean.TRUE))
                .sorted()
                .toList();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Mejor precio por SKU: primero el de tienda sobre el general y, dentro de
     * cada grupo, el de vigencia mas reciente. El repositorio ya los trae
     * ordenados, aqui solo nos quedamos con el primero de cada SKU.
     */
    private Map<Long, PrecioBase> mejorPrecio(List<PrecioBase> precios, Long negocioId) {
        Map<Long, PrecioBase> mejor = new LinkedHashMap<>();
        for (PrecioBase pb : precios) {
            if (!negocioId.equals(pb.getNegocioId())) {
                continue;
            }
            mejor.putIfAbsent(pb.getSkuId(), pb);
        }
        return mejor;
    }

    private Map<Long, Integer> stockLibre(List<Sku> skus, Long tiendaId) {
        if (tiendaId == null) {
            return Map.of();
        }
        List<Long> skuIds = skus.stream().map(Sku::getId).toList();
        Map<Long, Integer> libre = new HashMap<>();
        for (Stock st : stockRepository.findByTiendaIdAndSkuIdIn(tiendaId, skuIds)) {
            libre.put(st.getSkuId(), st.getCantidadDisponible() - st.getCantidadReservada());
        }
        return libre;
    }

    private Map<Long, String> nombresDeMarcas(List<Producto> productos) {
        List<Long> marcaIds = productos.stream()
                .map(Producto::getMarcaId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (marcaIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> nombres = new HashMap<>();
        for (Marca m : marcaRepository.findAllById(marcaIds)) {
            nombres.put(m.getId(), m.getNombre());
        }
        return nombres;
    }

    /** Promocion automatica visible en la ficha: vigente y cuyo alcance llega al SKU. */
    private PromocionVisibleDto promocionVisible(Long skuId, Producto producto,
                                                 Long negocioId, Instant ahora) {
        List<Promocion> candidatas = promocionRepository.automaticas(ahora, negocioId);
        if (candidatas.isEmpty()) {
            return null;
        }
        List<PromocionAlcance> alcances = promocionAlcanceRepository
                .findByPromocionIdIn(candidatas.stream().map(Promocion::getId).toList());

        List<Long> categorias = categoriaRepository.idsRama(producto.getCategoriaId());
        List<Long> colecciones = coleccionSkuRepository.findBySkuIdIn(List.of(skuId)).stream()
                .map(c -> c.getColeccionId())
                .distinct()
                .toList();

        for (Promocion p : candidatas) { // ya viene ordenada por prioridad y valor
            boolean alcanza = alcances.stream()
                    .filter(a -> a.getPromocionId().equals(p.getId()))
                    .anyMatch(a -> alcanceLlega(a, skuId, producto, categorias, colecciones));
            if (alcanza) {
                return new PromocionVisibleDto(p.getId(), p.getCodigo(), p.getNombre(),
                        p.getTipo(), p.getValor(), describir(p));
            }
        }
        return null;
    }

    private boolean alcanceLlega(PromocionAlcance a, Long skuId, Producto producto,
                                 List<Long> categorias, List<Long> colecciones) {
        if (a.getSkuId() != null) {
            return a.getSkuId().equals(skuId);
        }
        if (a.getCategoriaId() != null) {
            return categorias.contains(a.getCategoriaId());
        }
        if (a.getMarcaId() != null) {
            return a.getMarcaId().equals(producto.getMarcaId());
        }
        if (a.getColeccionId() != null) {
            return colecciones.contains(a.getColeccionId());
        }
        return false;
    }

    private String describir(Promocion p) {
        if (Promocion.TIPO_DESCUENTO_PORCENTAJE.equals(p.getTipo())) {
            return p.getValor() + "% de descuento";
        }
        return "S/ " + p.getValor().toPlainString() + " de descuento";
    }

    private void exigirCategoria(Long categoriaId) {
        categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO, "categoria"));
    }

    private String nombreDeCategoria(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categoriaRepository.findById(categoriaId)
                .map(Categoria::getNombre)
                .orElse(null);
    }

    private String nombreDeTienda(Long tiendaId) {
        return tiendaRepository.findById(tiendaId)
                .map(t -> t.getNombre())
                .orElse(null);
    }

    private String nombreDeVendedor(Long vendedorId) {
        return vendedorRepository.findById(vendedorId)
                .map(v -> v.getNombre())
                .orElse(null);
    }

    private String imagenPrincipal(Sku sku) {
        List<String> imagenes = parsearImagenes(sku.getImagenes());
        return imagenes.isEmpty() ? null : imagenes.get(0);
    }

    /** JSON de imagenes a lista de URLs (orden del array). */
    private List<String> parsearImagenes(String json) {
        return Json.urlsDeImagenes(json);
    }

    /** Atributos JSON a mapa clave-valor. */
    private Map<String, Object> parsearAtributos(String json) {
        return Json.mapa(json);
    }

    /** Disponibilidad de un SKU puntual en un distrito (usado por el carrito). */
    public DisponibilidadDto disponibilidadDeSku(Long skuId, Long distritoId, Long negocioId) {
        Sku sku = skuRepository.findById(skuId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SKU_NO_ENCONTRADO));
        if (!sku.isActivo()) {
            throw new BusinessException(ErrorCode.SKU_INACTIVO);
        }
        Long tiendaId = geografiaService.resolverTiendaSinModalidad(distritoId, negocioId);
        int libre = stockRepository.libreEn(skuId, tiendaId);
        return new DisponibilidadDto(distritoId, tiendaId, null, libre, libre > 0,
                modalidadesPermitidas(skuId, distritoId, negocioId));
    }

    /** Precio vigente de un SKU en un negocio y tienda (lo usa el carrito). */
    public BigDecimal precioVigenteDeSku(Long skuId, Long negocioId, Long tiendaId, Instant ahora) {
        List<PrecioBase> precios = precioBaseRepository.vigentesDeSku(skuId, negocioId, tiendaId, ahora);
        if (precios.isEmpty()) {
            throw new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO,
                    "sin precio vigente para el SKU " + skuId);
        }
        return precios.get(0).getPrecio();
    }
}
