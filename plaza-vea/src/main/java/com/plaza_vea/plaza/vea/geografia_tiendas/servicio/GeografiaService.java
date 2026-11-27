package com.plaza_vea.plaza.vea.geografia_tiendas.servicio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.geografia_tiendas.dto.CoberturaDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.dto.SlotDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.dto.TiendaCoberturaDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.dto.ZonaDto;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Cobertura;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Tienda;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Zona;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.CoberturaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.SlotEntregaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.TiendaRepository;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.ZonaRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;
import com.plaza_vea.plaza.vea.transversal.error.ErrorCode;

/**
 * Geografia y disponibilidad: zonas, cobertura de un distrito y slots de entrega.
 *
 * <p>Solo lectura. No conoce el catalogo: la interseccion cobertura x SKU la
 * resuelve el servicio de catalogo, que es quien sabe de SKUs.
 */
@Service
@Transactional(readOnly = true)
public class GeografiaService {

    private final ZonaRepository zonaRepository;
    private final CoberturaRepository coberturaRepository;
    private final TiendaRepository tiendaRepository;
    private final SlotEntregaRepository slotEntregaRepository;

    public GeografiaService(ZonaRepository zonaRepository,
                            CoberturaRepository coberturaRepository,
                            TiendaRepository tiendaRepository,
                            SlotEntregaRepository slotEntregaRepository) {
        this.zonaRepository = zonaRepository;
        this.coberturaRepository = coberturaRepository;
        this.tiendaRepository = tiendaRepository;
        this.slotEntregaRepository = slotEntregaRepository;
    }

    /** Zonas de un nivel; si se indica padre, solo las hijas de ese padre. */
    public List<ZonaDto> listarZonas(String nivel, Long padreId) {
        if (nivel == null || nivel.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDACION, "el parametro 'nivel' es obligatorio");
        }
        String nivelNormalizado = nivel.trim().toLowerCase();
        if (!List.of(Zona.NIVEL_DEPARTAMENTO, Zona.NIVEL_PROVINCIA, Zona.NIVEL_DISTRITO)
                .contains(nivelNormalizado)) {
            throw new BusinessException(ErrorCode.VALIDACION,
                    "nivel debe ser departamento, provincia o distrito");
        }

        List<Zona> zonas = padreId == null
                ? switch (nivelNormalizado) {
                    case Zona.NIVEL_DEPARTAMENTO -> zonaRepository
                            .findByNivelAndPadreIdIsNullOrderByNombre(nivelNormalizado);
                    default -> zonaRepository.findByNivelOrderByNombre(nivelNormalizado);
                }
                : zonaRepository.findByNivelAndPadreIdOrderByNombre(nivelNormalizado, padreId);

        return zonas.stream().map(this::aDto).toList();
    }

    /** Distrito valido; si no lo es, error de validacion. */
    public Zona exigirDistrito(Long distritoId) {
        Zona zona = zonaRepository.findById(distritoId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ZONA_NO_ENCONTRADO));
        if (!Zona.NIVEL_DISTRITO.equals(zona.getNivel())) {
            throw new BusinessException(ErrorCode.VALIDACION, "la zona indicada no es un distrito");
        }
        return zona;
    }

    /**
     * Cobertura de un distrito para un negocio: modalidades y tiendas que lo atienden.
     * Sin cobertura activa -> {@code SIN_COBERTURA_ZONA}.
     */
    public CoberturaDto consultarCobertura(Long distritoId, Long negocioId) {
        exigirDistrito(distritoId);

        List<Cobertura> coberturas = coberturaRepository
                .findByZonaIdAndNegocioIdAndActivaTrue(distritoId, negocioId);
        if (coberturas.isEmpty()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }

        List<ModalidadEntrega> modalidades = coberturas.stream()
                .map(Cobertura::getModalidad)
                .distinct()
                .sorted()
                .toList();

        List<Long> tiendaIds = coberturas.stream()
                .map(Cobertura::getTiendaId)
                .distinct()
                .toList();

        List<TiendaCoberturaDto> tiendas = tiendaRepository.findAllById(tiendaIds).stream()
                .filter(Tienda::isActiva)
                .map(t -> new TiendaCoberturaDto(
                        t.getId(), t.getCodigo(), t.getNombre(), t.getDireccion(),
                        t.isAdmiteRecojo(), t.isAdmiteDelivery()))
                .toList();

        if (tiendas.isEmpty()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }

        return new CoberturaDto(distritoId, negocioId, modalidades, tiendas);
    }

    /** Modalidades cubiertas activamente para un negocio en un distrito. */
    public List<ModalidadEntrega> modalidadesCubiertas(Long distritoId, Long negocioId) {
        exigirDistrito(distritoId);
        List<ModalidadEntrega> cubiertas = coberturaRepository.modalidadesCubiertas(distritoId, negocioId);
        if (cubiertas.isEmpty()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }
        return cubiertas;
    }

    /** Tienda elegida para atender una combinacion distrito + negocio + modalidad. */
    public Long resolverTienda(Long distritoId, Long negocioId, ModalidadEntrega modalidad) {
        List<Cobertura> coberturas = coberturaRepository
                .buscarCobertura(distritoId, negocioId, modalidad);
        if (coberturas.isEmpty()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }
        return tiendaActiva(coberturas.get(0).getTiendaId());
    }

    /**
     * Tienda que atiende un distrito para un negocio, sin importar la modalidad.
     *
     * <p>Se usa para calcular precio y stock en el catalogo: que un producto solo
     * tenga disponible en recojo no impide mostrarlo con su stock.
     */
    public Long resolverTiendaSinModalidad(Long distritoId, Long negocioId) {
        List<Cobertura> coberturas = coberturaRepository
                .findByZonaIdAndNegocioIdAndActivaTrue(distritoId, negocioId);
        if (coberturas.isEmpty()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }
        return tiendaActiva(coberturas.get(0).getTiendaId());
    }

    private Long tiendaActiva(Long tiendaId) {
        Tienda tienda = tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SIN_COBERTURA_ZONA));
        if (!tienda.isActiva()) {
            throw new BusinessException(ErrorCode.SIN_COBERTURA_ZONA);
        }
        return tienda.getId();
    }

    /** Slots con cupo entre dos fechas, para una tienda y modalidad. */
    public List<SlotDto> listarSlots(Long tiendaId, ModalidadEntrega modalidad,
                                     LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new BusinessException(ErrorCode.VALIDACION, "desde y hasta son obligatorios");
        }
        if (hasta.isBefore(desde)) {
            throw new BusinessException(ErrorCode.VALIDACION, "'hasta' no puede ser anterior a 'desde'");
        }
        if (desde.plusDays(30).isBefore(hasta)) {
            throw new BusinessException(ErrorCode.VALIDACION, "el rango maximo es de 30 dias");
        }
        tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RECURSO_NO_ENCONTRADO, "tienda"));

        return slotEntregaRepository.slotsConCupo(tiendaId, modalidad, desde, hasta).stream()
                .map(SlotDto::desde)
                .toList();
    }

    private ZonaDto aDto(Zona z) {
        return new ZonaDto(z.getId(), z.getUbigeo(), z.getNombre(), z.getNivel(), z.getPadreId());
    }
}
