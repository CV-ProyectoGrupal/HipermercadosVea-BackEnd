package com.plaza_vea.plaza.vea.entrega.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.entrega.entidad.TarifaEnvio;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;

public interface TarifaEnvioRepository extends JpaRepository<TarifaEnvio, Long> {

    /** Tarifas activas candidatas para una modalidad (el filtro fino va en el servicio). */
    @Query("""
            select t from TarifaEnvio t
             where t.activa = true
               and t.modalidad = :modalidad
               and (t.tiendaId is null or t.tiendaId = :tiendaId)
               and (t.zonaId is null or t.zonaId = :zonaId)
            """)
    List<TarifaEnvio> candidatas(@Param("modalidad") ModalidadEntrega modalidad,
                                 @Param("tiendaId") Long tiendaId,
                                 @Param("zonaId") Long zonaId);
}
