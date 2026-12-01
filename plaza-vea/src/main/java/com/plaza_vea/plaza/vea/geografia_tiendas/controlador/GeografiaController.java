package com.plaza_vea.plaza.vea.geografia_tiendas.controlador;

import java.time.LocalDate;
import java.util.List;

import com.plaza_vea.plaza.vea.catalogo.dto.ProductoListadoDto;
import com.plaza_vea.plaza.vea.transversal.paginacion.PageResponse;
import com.plaza_vea.plaza.vea.transversal.paginacion.Paginacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.geografia_tiendas.dto.CoberturaDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.dto.SlotDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.dto.ZonaDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.servicio.GeografiaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Geografia y disponibilidad. Publico: sin autenticacion.
 *
 * <p>El controlador solo recibe, valida y responde; toda la regla de negocio
 * esta en {@link GeografiaService}.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "1. Geografia y disponibilidad",
        description = "Zonas, cobertura de un distrito, modalidades por SKU y slots de entrega")
public class GeografiaController {

    private final GeografiaService geografiaService;

    public GeografiaController(GeografiaService geografiaService) {
        this.geografiaService = geografiaService;
    }

    @GetMapping("/zonas")
    @Operation(summary = "Listar zonas por nivel y padre",
            description = "Para elegir departamento, provincia y distrito. "
                    + "Nivel obligatorio: departamento | provincia | distrito. "
                    + "Si se envia padreId, devuelve solo las hijas de ese padre. "
                    + "page empieza en 0 y size define las zonas por pagina "
                    + "(por defecto 20, maximo 50).")
    public PageResponse<ZonaDto> zonas(@RequestParam String nivel,
                                       @RequestParam(required = false) Long padreId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {

        //aqui hacemos los metodos de la paginaciónca
        Pageable pageable = Paginacion.pageable(page, size);
        List<ZonaDto> Zonas=  geografiaService.listarZonas(nivel, padreId);

        int inicio = (int) Math.min(pageable.getOffset(), Zonas.size());
        int fin = (int) Math.min((long) inicio + pageable.getPageSize(), Zonas.size());

        List<ZonaDto> contenido = Zonas.subList(inicio, fin);
        Page<ZonaDto> pagina =
                new PageImpl<>(contenido, pageable, Zonas.size());
        return Paginacion.de(pagina, zona -> zona);
    }

    @GetMapping("/cobertura")
    @Operation(summary = "Cobertura de un distrito para un negocio",
            description = "Devuelve las modalidades disponibles y las tiendas que lo atienden. "
                    + "Si no hay cobertura activa responde SIN_COBERTURA_ZONA.")
    public CoberturaDto cobertura(@RequestParam Long distritoId,
                                  @RequestParam Long negocioId) {
        return geografiaService.consultarCobertura(distritoId, negocioId);
    }

    @GetMapping("/slots")
    @Operation(summary = "Slots de entrega con cupo entre dos fechas",
            description = "Solo devuelve los slots con ocupados < capacidad. "
                    + "Rango maximo de 30 dias. "
                    + "page empieza en 0 y size define los slots por pagina "
                    + "(por defecto 20, maximo 50).")
    public PageResponse<SlotDto> slots(
            @RequestParam Long tiendaId,
            @RequestParam ModalidadEntrega modalidad,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = Paginacion.pageable(page, size);
        List<SlotDto> slots = geografiaService.listarSlots(tiendaId, modalidad, desde, hasta);

        int inicio = (int) Math.min(pageable.getOffset(), slots.size());
        int fin = (int) Math.min((long) inicio + pageable.getPageSize(), slots.size());

        List<SlotDto> contenido = slots.subList(inicio, fin);
        Page<SlotDto> pagina = new PageImpl<>(contenido, pageable, slots.size());

        return Paginacion.de(pagina, slot -> slot);
    }
}
