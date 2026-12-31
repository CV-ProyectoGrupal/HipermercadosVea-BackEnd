package com.plaza_vea.plaza.vea.precios_promociones.servicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.catalogo.entidad.Producto;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.repositorio.CategoriaRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ColeccionSkuRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.ProductoRepository;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Tienda;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.TiendaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.servicio.GeografiaService;
import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaCondicionDto;
import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaDto;
import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaProductoDto;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PrecioBase;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.Promocion;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionAlcance;
import com.plaza_vea.plaza.vea.precios_promociones.entidad.PromocionCondicion;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PrecioBaseRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionAlcanceRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionCondicionRepository;
import com.plaza_vea.plaza.vea.precios_promociones.repositorio.PromocionRepository;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;

@Service
@Transactional(readOnly = true)
public class OfertaService {
    private final PromocionRepository promociones;
    private final PromocionAlcanceRepository alcances;
    private final PromocionCondicionRepository condiciones;
    private final ProductoRepository productos;
    private final SkuRepository skus;
    private final PrecioBaseRepository precios;
    private final CategoriaRepository categorias;
    private final ColeccionSkuRepository colecciones;
    private final MotorPrecios motorPrecios;
    private final GeografiaService geografia;
    private final TiendaRepository tiendas;

    public OfertaService(PromocionRepository promociones, PromocionAlcanceRepository alcances,
                         PromocionCondicionRepository condiciones, ProductoRepository productos,
                         SkuRepository skus, PrecioBaseRepository precios,
                         CategoriaRepository categorias, ColeccionSkuRepository colecciones,
                         MotorPrecios motorPrecios, GeografiaService geografia,
                         TiendaRepository tiendas) {
        this.promociones = promociones;
        this.alcances = alcances;
        this.condiciones = condiciones;
        this.productos = productos;
        this.skus = skus;
        this.precios = precios;
        this.categorias = categorias;
        this.colecciones = colecciones;
        this.motorPrecios = motorPrecios;
        this.geografia = geografia;
        this.tiendas = tiendas;
    }

    public List<OfertaDto> listar(Long negocioId) {
        return listar(negocioId, null);
    }

    public List<OfertaDto> listar(Long negocioId, Long zonaId) {
        Long tiendaId = null;
        if (zonaId != null) {
            geografia.exigirDistrito(zonaId);
            tiendaId = tiendas.tiendasCubiertas(zonaId, negocioId).stream()
                    .map(Tienda::getId)
                    .findFirst()
                    .orElse(null);
        }
        Instant ahora = Instant.now();
        List<Promocion> vigentes = promociones.automaticas(ahora, negocioId);
        if (vigentes.isEmpty()) {
            return List.of();
        }
        List<Long> promocionIds = vigentes.stream().map(Promocion::getId).toList();
        Map<Long, List<PromocionAlcance>> alcancePorPromocion = alcances.findByPromocionIdIn(promocionIds)
                .stream().collect(Collectors.groupingBy(PromocionAlcance::getPromocionId));
        Map<Long, List<PromocionCondicion>> condicionPorPromocion = condiciones.findByPromocionIdIn(promocionIds)
                .stream().collect(Collectors.groupingBy(PromocionCondicion::getPromocionId));

        List<Producto> activos = productos.listar(negocioId, null, null, null, null);
        Map<Long, Producto> productoPorId = activos.stream()
                .collect(Collectors.toMap(Producto::getId, producto -> producto));
        List<Sku> variantes = activos.isEmpty() ? List.of()
                : skus.findByProductoIdInAndActivoTrue(activos.stream().map(Producto::getId).toList());
        variantes = variantes.stream().sorted(Comparator.comparing(Sku::getId)).toList();
        List<Long> skuIds = variantes.stream().map(Sku::getId).toList();
        Map<Long, PrecioBase> precioPorSku = new LinkedHashMap<>();
        Map<Long, Set<Long>> coleccionesPorSku = new HashMap<>();
        if (!skuIds.isEmpty()) {
            // Si tiendaId es null, el repositorio devuelve solo precios generales del negocio.
            precios.vigentes(skuIds, negocioId, tiendaId, ahora)
                    .forEach(precio -> precioPorSku.putIfAbsent(precio.getSkuId(), precio));
            colecciones.findBySkuIdIn(skuIds).forEach(relacion -> coleccionesPorSku
                    .computeIfAbsent(relacion.getSkuId(), id -> new HashSet<>())
                    .add(relacion.getColeccionId()));
        }
        Map<Long, Set<Long>> ramas = new HashMap<>();
        List<OfertaDto> resultado = new ArrayList<>();
        for (Promocion promocion : vigentes) {
            List<PromocionAlcance> alcance = alcancePorPromocion.getOrDefault(promocion.getId(), List.of());
            List<OfertaProductoDto> alcanzados = new ArrayList<>();
            for (Sku sku : variantes) {
                Producto producto = productoPorId.get(sku.getProductoId());
                PrecioBase precio = precioPorSku.get(sku.getId());
                if (precio == null || !alcanza(alcance, sku, producto, ramas, coleccionesPorSku)) {
                    continue;
                }
                BigDecimal precioLista = Dinero.redondear(precio.getPrecio());
                BigDecimal descuento = motorPrecios.valorUnitario(promocion, precioLista, 1)
                        .max(Dinero.cero()).min(precioLista);
                alcanzados.add(new OfertaProductoDto(producto.getId(), sku.getId(), producto.getNombre(),
                        producto.getSlug(), sku.getCodigo(), precio.getMoneda(), precioLista,
                        Dinero.restar(precioLista, descuento)));
            }
            List<OfertaCondicionDto> requisitos = condicionPorPromocion
                    .getOrDefault(promocion.getId(), List.of()).stream()
                    .map(condicion -> new OfertaCondicionDto(condicion.getTipo(), condicion.getValorNumerico(),
                            condicion.getMedioPagoId(), condicion.getModalidad()))
                    .toList();
            resultado.add(new OfertaDto(promocion.getNombre(), promocion.getTipo(), promocion.getValor(),
                    promocion.getIniciaEn(), promocion.getTerminaEn(), promocion.isMuestraCuentaRegresiva(),
                    requisitos, alcanzados));
        }
        return resultado;
    }

    private boolean alcanza(List<PromocionAlcance> alcance, Sku sku, Producto producto,
                            Map<Long, Set<Long>> ramas, Map<Long, Set<Long>> coleccionesPorSku) {
        for (PromocionAlcance regla : alcance) {
            if (regla.getSkuId() != null && regla.getSkuId().equals(sku.getId())) {
                return true;
            }
            if (regla.getMarcaId() != null && regla.getMarcaId().equals(producto.getMarcaId())) {
                return true;
            }
            if (regla.getCategoriaId() != null && ramas.computeIfAbsent(regla.getCategoriaId(),
                    id -> new HashSet<>(categorias.idsRama(id))).contains(producto.getCategoriaId())) {
                return true;
            }
            if (regla.getColeccionId() != null && coleccionesPorSku
                    .getOrDefault(sku.getId(), Set.of()).contains(regla.getColeccionId())) {
                return true;
            }
        }
        return false;
    }
}
