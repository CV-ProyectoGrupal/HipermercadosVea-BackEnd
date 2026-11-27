package com.plaza_vea.plaza.vea;

import com.plaza_vea.plaza.vea.transversal.env.EnvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlazaVeaApplication {

	public static void main(String[] args) {
		// Primero .env (solo si el entorno no define ya la variable), luego Spring.
		EnvLoader.load();
		SpringApplication.run(PlazaVeaApplication.class, args);
	}

}
