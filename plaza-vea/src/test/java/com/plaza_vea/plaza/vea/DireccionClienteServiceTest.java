package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.plaza_vea.plaza.vea.cliente.dto.DireccionEntradaDto;
import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.cliente.entidad.DireccionCliente;
import com.plaza_vea.plaza.vea.cliente.repositorio.ClienteRepository;
import com.plaza_vea.plaza.vea.cliente.repositorio.DireccionClienteRepository;
import com.plaza_vea.plaza.vea.cliente.servicio.DireccionClienteService;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Zona;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.ZonaRepository;
import com.plaza_vea.plaza.vea.transversal.error.BusinessException;

class DireccionClienteServiceTest {
    private DireccionClienteRepository direcciones;
    private ClienteRepository clientes;
    private ZonaRepository zonas;
    private DireccionClienteService servicio;

    @BeforeEach
    void preparar() {
        direcciones = mock(DireccionClienteRepository.class);
        clientes = mock(ClienteRepository.class);
        zonas = mock(ZonaRepository.class);
        servicio = new DireccionClienteService(direcciones, clientes, zonas);
    }

    @Test
    void crearPredeterminadaDesmarcaLaAnterior() {
        DireccionCliente anterior = new DireccionCliente();
        anterior.setEsPredeterminada(true);
        when(zonas.findByIdAndNivel(6L, Zona.NIVEL_DISTRITO)).thenReturn(Optional.of(new Zona()));
        when(clientes.bloquearPorId(1L)).thenReturn(Optional.of(new Cliente()));
        when(direcciones.findByClienteIdAndActivaTrueOrderByEsPredeterminadaDesc(1L))
                .thenReturn(List.of(anterior));
        when(direcciones.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var resultado = servicio.crear(1L, new DireccionEntradaDto("Casa", " Calle 1 ", null, 6L, true));

        assertFalse(anterior.isEsPredeterminada());
        assertTrue(resultado.esPredeterminada());
        assertEquals("Calle 1", resultado.direccion());
        verify(direcciones).flush();
    }

    @Test
    void rechazaZonaQueNoEsDistrito() {
        assertThrows(BusinessException.class, () -> servicio.crear(1L,
                new DireccionEntradaDto("Casa", "Calle 1", null, 9L, false)));
        verify(direcciones, never()).save(any());
    }

    @Test
    void desactivaSoloDireccionActivaDelCliente() {
        DireccionCliente direccion = new DireccionCliente();
        direccion.setEsPredeterminada(true);
        when(direcciones.findByIdAndClienteIdAndActivaTrue(5L, 1L))
                .thenReturn(Optional.of(direccion));
        servicio.desactivar(1L, 5L);
        assertFalse(direccion.isActiva());
        assertFalse(direccion.isEsPredeterminada());
        assertThrows(BusinessException.class, () -> servicio.desactivar(2L, 5L));
    }
}
