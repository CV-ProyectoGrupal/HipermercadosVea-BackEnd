package com.plaza_vea.plaza.vea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.Cobertura;
import com.plaza_vea.plaza.vea.geografia_tiendas.entidad.ModalidadEntrega;
import com.plaza_vea.plaza.vea.geografia_tiendas.repositorio.CoberturaRepository;
import com.plaza_vea.plaza.vea.transversal.env.EnvLoader;

/**
 * Prueba de mapeo del enum de PostgreSQL {@code modalidad_entrega} contra la base real.
 *
 * <p>Cubre lectura, filtro y escritura. La escritura va en una transaccion con
 * rollback: no deja ningun cambio en la base.
 */
@SpringBootTest
class MapeoEnumPostgresTest {

	static {
		EnvLoader.load();
	}

	@Autowired
	private CoberturaRepository coberturaRepository;

	@Test
	void leeModalidadComoEnum() {
		List<Cobertura> todas = coberturaRepository.findAll();
		assertFalse(todas.isEmpty(), "debe haber coberturas de prueba en la base");
		assertEquals(ModalidadEntrega.class, todas.get(0).getModalidad().getClass());
	}

	@Test
	void filtraPorModalidadEnum() {
		List<Cobertura> express = coberturaRepository.buscarCobertura(5L, 1L, ModalidadEntrega.express);
		assertFalse(express.isEmpty(), "debe existir cobertura express en zona 5 para negocio 1");
		assertEquals(ModalidadEntrega.express, express.get(0).getModalidad());
	}

	/**
	 * Escritura: comprueba que escribe 'express' (valor de la BD) y no 'EXPRESS'.
	 * Usa una combinacion (tienda, zona, negocio, modalidad) libre; el rollback
	 * de la transaccion deshace el insert.
	 */
	@Test
	@Transactional
	void escribeModalidadEnMinuscula() {
		Cobertura copia = new Cobertura();
		copia.setTiendaId(1L);
		copia.setZonaId(6L);          // Chimbote
		copia.setNegocioId(2L);       // Electro: solo tiene recojo, express esta libre
		copia.setModalidad(ModalidadEntrega.express);
		copia.setActiva(false);
		Cobertura guardada = coberturaRepository.saveAndFlush(copia);

		Cobertura leida = coberturaRepository.findById(guardada.getId()).orElseThrow();
		assertEquals(ModalidadEntrega.express, leida.getModalidad());
	}
}
