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
	 * Borra una fila existente y la vuelve a insertar identica para comprobar
	 * que el enum viaja como valor de la base y no como nombre Java.
	 *
	 * <p>NO asume combinaciones libres: la unica cobertura (1,6,2,express) se
	 * libero cuando el usuario aplico su ajuste de datos y el insert anterior
	 * empezo a chocar con la restriccion unica. Borrando primero, el test no
	 * depende de que esa combinacion este vacia.
	 *
	 * <p>El rollback de la transaccion devuelve la fila a su estado original.
	 */
	@Test
	@Transactional
	void escribeModalidadEnMinuscula() {
		Cobertura original = coberturaRepository.findAll().get(0);
		ModalidadEntrega esperada = original.getModalidad();

		Cobertura copia = new Cobertura();
		copia.setTiendaId(original.getTiendaId());
		copia.setZonaId(original.getZonaId());
		copia.setNegocioId(original.getNegocioId());
		copia.setModalidad(original.getModalidad());
		copia.setActiva(original.isActiva());

		coberturaRepository.delete(original);
		coberturaRepository.flush();

		Cobertura guardada = coberturaRepository.saveAndFlush(copia);
		Cobertura leida = coberturaRepository.findById(guardada.getId()).orElseThrow();
		assertEquals(esperada, leida.getModalidad());
	}
}
