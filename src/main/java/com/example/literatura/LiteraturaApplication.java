package com.example.literatura;

import com.example.literatura.service.ConsumoApi;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.literatura.principal.Principal;


@SpringBootApplication
public class LiteraturaApplication implements CommandLineRunner {

	private final Principal principal;

	public LiteraturaApplication(Principal principal) {
		this.principal = principal;
	}

	public static void main(String[] args) {
		SpringApplication.run(LiteraturaApplication.class, args);
	}

	@Override
	public void run(String... args) {
		principal.mostrarMenu();
	}
}
