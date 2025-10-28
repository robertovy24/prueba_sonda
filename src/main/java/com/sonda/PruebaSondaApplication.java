package com.sonda;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration; // Importación necesaria para la exclusión

@SpringBootApplication(exclude = { R2dbcAutoConfiguration.class })
public class PruebaSondaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PruebaSondaApplication.class, args);
	}

}