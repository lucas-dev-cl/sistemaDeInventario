package com.inventario.sistemaDeInventario;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication
public class SistemaDeInventarioApplication {

	@Autowired
	private Environment env;

	public static void main(String[] args) {
		SpringApplication.run(SistemaDeInventarioApplication.class, args);
	}

	@PostConstruct
	public void printActiveProfiles() {
		System.out.println("Active Profiles: " + Arrays.toString(env.getActiveProfiles()));
	}

}
