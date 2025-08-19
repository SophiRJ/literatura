package com.example.literatura.principal;

import com.example.literatura.service.LibroService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class Principal {

    private final LibroService libroService;
    private final Scanner scanner = new Scanner(System.in);

    public Principal(LibroService libroService) {
        this.libroService = libroService;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("""
                    ---- MENÚ ----
                    1. Buscar libro y registrar
                    2. Listar libros registrados
                    3. Listar autores registrados
                    4. Listar autores vivos en un año
                    5. Listar libros por idioma
                    0. Salir
                    """);
            opcion = Integer.parseInt(scanner.nextLine());

            switch (opcion) {
                case 1 -> {
                    System.out.print("Título a buscar: ");
                    String titulo = scanner.nextLine();
                    var libro = libroService.buscarYGuardarLibro(titulo);
                    libro.ifPresentOrElse(
                            l -> System.out.println("Guardado: " + l.getTitulo()),
                            () -> System.out.println("No se encontró el libro en la API")
                    );

                }
                case 2 -> libroService.listarLibrosRegistrados().forEach(l -> System.out.println(l.getTitulo()));
                case 3 -> libroService.listarAutoresRegistrados().forEach(a -> System.out.println(a.getNombre()));
                case 4 -> {
                    System.out.print("Año: ");
                    int anio = Integer.parseInt(scanner.nextLine());
                    libroService.listarAutoresVivosEn(anio).forEach(a -> System.out.println(a.getNombre()));
                }
                case 5 -> {
                    System.out.print("Idioma: ");
                    String idioma = scanner.nextLine();
                    libroService.listarLibrosPorIdioma(idioma).forEach(l -> System.out.println(l.getTitulo()));
                }
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción no válida");
            }
        }
    }
}
