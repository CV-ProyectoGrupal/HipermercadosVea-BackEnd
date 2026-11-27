package com.plaza_vea.plaza.vea.entrega.servicio;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.carrito.entidad.Carrito;
import com.plaza_vea.plaza.vea.carrito.entidad.CarritoLinea;
import com.plaza_vea.plaza.vea.catalogo.entidad.Sku;
import com.plaza_vea.plaza.vea.catalogo.repositorio.SkuRepository;
import com.plaza_vea.plaza.vea.entrega.entidad.TarifaEnvio;
import com.plaza_vea.plaza.vea.entrega.repositorio.TarifaEnvioRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.transversal.dinero.Dinero;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Calculo de envio (regla g).
 *
 * <p>Solo en delivery (express y programado). En recojo el envio es cero.
 * Por cada grupo de entrega (por vendedor) se suma el volumen de sus productos
 * por cantidad y se busca la tarifa activa que coincida con modalidad, distrito
 * (o sin distrito), tienda (o sin tienda) y rango de volumen; gana la mas
 * especifica. Si no hay tarifa, error claro.
 *
 * <p>Los recargos por mezclar categorias o vendedores quedan fuera de alcance.
 */
@Service
@Transactional(readOnly = true)
public class EnvioService {

    private final TarifaEnvioRepository tarifaEnvioRepository;
    private final SkuRepository skuRepository;

    public EnvioService(TarifaEnvioRepository tarifaEnvioRepository,
                        SkuRepository skuRepository) {
        this.tarifaEnvioRepository = tarifaEnvioRepository;
        this.skuRepository = skuRepository;
    }

    /**
     * Costo de envio del carrito: suma de los envios de cada grupo de entrega.
     *
     * @return 0 en recojo.
     */
    public BigDecimal calcularEnvio(Carrito carrito, List<CarritoLinea> lineas) {
        if (carrito.getModalidad() == ModalidadEntrega.recojo) {
            return Dinero.cero();
        }
        if (lineas.isEmpty()) {
            return Dinero.cero();
        }

        List<Long> skuIds = lineas.stream().map(CarritoLinea::getSkuId).toList();
        Map<Long, Integer> volumenPorSku = new HashMap<>();
        for (Sku sku : skuRepository.findAllById(skuIds)) {
            volumenPorSku.put(sku.getId(), sku.getVolumenCm3() == null ? 0 : sku.getVolumenCm3());
        }

        // Volumen por grupo de entrega (vendedor).
        Map<Long, Integer> volumenPorVendedor = new HashMap<>();
        for (CarritoLinea linea : lineas) {
            int volumen = volumenPorSku.getOrDefault(linea.getSkuId(), 0) * linea.getCantidad();
            volumenPorVendedor.merge(linea.getVendedorId(), volumen, Integer::sum);
        }

        BigDecimal total = Dinero.cero();
        for (var grupo : volumenPorVendedor.entrySet()) {
            total = Dinero.sumar(total,
                    tarifaDe(carrito.getModalidad(), carrito.getTiendaId(),
                            carrito.getZonaId(), grupo.getValue()));
        }
        return total;
    }

    /**
     * Tarifa que cubre la combinacion; gana la mas especifica (tienda y
     * distrito por encima de las genericas).
     */
    public BigDecimal tarifaDe(ModalidadEntrega modalidad, Long tiendaId, Long zonaId,
                               int volumenCm3) {
        List<TarifaEnvio> candidatas =
                tarifaEnvioRepository.candidatas(modalidad, tiendaId, zonaId);

        TarifaEnvio mejor = null;
        for (TarifaEnvio t : candidatas) {
            if (!t.cubreVolumen(volumenCm3)) {
                continue;
            }
            if (mejor == null || t.especificidad() > mejor.especificidad()) {
                mejor = t;
            }
        }

        if (mejor == null) {
            throw new BusinessException(ErrorCode.SIN_TARIFA_ENVIO,
                    modalidad + " con volumen " + volumenCm3 + " cm3"
                            + (zonaId == null ? "" : " en la zona " + zonaId));
        }
        return mejor.getCosto();
    }
}
