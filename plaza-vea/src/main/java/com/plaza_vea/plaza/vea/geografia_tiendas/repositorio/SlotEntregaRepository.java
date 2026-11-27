package com.plaza_vea.plaza.vea.geografia_tiendas.repositorio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.SlotEntrega;

public interface SlotEntregaRepository extends JpaRepository<SlotEntrega, Long> {

    @Query("""
            select s from SlotEntrega s
             where s.tiendaId = :tiendaId
               and s.modalidad = :modalidad
               and s.fecha between :desde and :hasta
               and s.activo = true
               and s.ocupados < s.capacidad
             order by s.fecha, s.horaInicio
            """)
    List<SlotEntrega> slotsConCupo(@Param("tiendaId") Long tiendaId,
                                   @Param("modalidad") ModalidadEntrega modalidad,
                                   @Param("desde") LocalDate desde,
                                   @Param("hasta") LocalDate hasta);

    /**
     * Reserva atomica de cupo: solo incrementa si todavia queda espacio.
     * Devuelve 0 filas afectadas cuando no hay cupo, asi que dos compradores
     * simultaneos no pueden pasarse de la capacidad.
     */
    @Modifying
    @Query("""
            update SlotEntrega s
               set s.ocupados = s.ocupados + 1
             where s.id = :id
               and s.activo = true
               and s.ocupados < s.capacidad
            """)
    int ocuparCupo(@Param("id") Long id);

    /** Libera un cupo ocupado (pago rechazado). Nunca baja de cero. */
    @Modifying
    @Query("""
            update SlotEntrega s
               set s.ocupados = case when s.ocupados > 0 then s.ocupados - 1 else 0 end
             where s.id = :id
            """)
    int liberarCupo(@Param("id") Long id);
}
