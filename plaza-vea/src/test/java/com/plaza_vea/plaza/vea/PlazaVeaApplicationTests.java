package com.plaza_vea.plaza.vea;

import com.plaza_vea.plaza.vea.transversal.env.EnvLoader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PlazaVeaApplicationTests {

	static {
		// El contexto de prueba no pasa por main(), asi que .env se carga ahi.
		EnvLoader.load();
	}

	@Test
	void contextLoads() {
	}

}
