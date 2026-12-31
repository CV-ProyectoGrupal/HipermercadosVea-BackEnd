package com.plaza_vea.plaza.vea.precios_promociones.controlador;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.precios_promociones.dto.OfertaDto;
import com.plaza_vea.plaza.vea.precios_promociones.servicio.OfertaService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {
    private final OfertaService ofertas;

    public OfertaController(OfertaService ofertas) {
        this.ofertas = ofertas;
    }

    @GetMapping
    @Operation(summary = "Listar ofertas vigentes del negocio",
            description = "Incluye productos por SKU con precios del negocio o de la tienda que cubre zonaId "
                    + "(si se indica un distrito con cobertura; en caso contrario usa precios generales). "
                    + "precioOferta es una referencia para una unidad aplicando solo esa promocion. "
                    + "Las condiciones se validan al cotizar el carrito; el monto fijo se reparte "
                    + "entre las unidades alcanzadas en la compra. Las promociones se filtran solo por negocioId.")
    public List<OfertaDto> listar(@RequestParam Long negocioId,
                                  @RequestParam(required = false) Long zonaId) {
        return ofertas.listar(negocioId, zonaId);
    }
}
