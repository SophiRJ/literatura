package com.example.literatura.service;

import com.example.literatura.model.*;
import com.example.literatura.repository.AutorRepository;
import com.example.literatura.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final ConsumoApi consumoApi;
    private final ConvierteDatos conversor;

    private static final String URL_BASE = "https://gutendex.com/books?search=";

    public LibroService(LibroRepository libroRepository,
                        AutorRepository autorRepository,
                        ConsumoApi consumoApi,
                        ConvierteDatos conversor) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.consumoApi = consumoApi;
        this.conversor = conversor;
    }

    // ----------------------------
    // Opción 1: Buscar libro en API y guardar en DB
    // ----------------------------
    public Optional<Libro> buscarYGuardarLibro(String titulo) {
        try {
            // Codificar el título para evitar errores con ñ, tildes, etc.
            String encoded = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
            String url = URL_BASE + encoded;

            var json = consumoApi.obtenerDatos(url);

            System.out.println("JSON recibido: " + json);

            Resultados resultados = conversor.obtenerDatos(json, Resultados.class);

            if (resultados.resultados().isEmpty()) {
                return Optional.empty(); // no se encontró nada
            }

            DatosLibro datos = resultados.resultados().get(0); // tomamos el primero

            // Procesar autor
            Autor autorEntidad = null;
            if (!datos.autores().isEmpty()) {
                DatosAutor datosAutor = datos.autores().get(0);

                autorEntidad = autorRepository.findByNombre(datosAutor.nombre())
                        .orElseGet(() -> {
                            Autor nuevo = new Autor();
                            nuevo.setNombre(datosAutor.nombre());
                            nuevo.setAnioNacimiento(datosAutor.nacimiento());
                            nuevo.setAnioMuerte(datosAutor.muerte());
                            return autorRepository.save(nuevo);
                        });
            }

            // Crear libro
            Libro libro = new Libro();
            libro.setTitulo(datos.titulo());
            libro.setIdioma(datos.idiomas().isEmpty() ? "desconocido" : datos.idiomas().get(0));
            libro.setDescargas(datos.descargas());
            libro.setAutor(autorEntidad);

            return Optional.of(libroRepository.save(libro));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }


    // ----------------------------
    // Opción 2: Listar libros registrados
    // ----------------------------
    public List<Libro> listarLibrosRegistrados() {
        return libroRepository.findAll();
    }

    // ----------------------------
    // Opción 3: Listar autores registrados
    // ----------------------------
    public List<Autor> listarAutoresRegistrados() {
        return autorRepository.findAll();
    }

    // ----------------------------
    // Opción 4: Listar autores vivos en un año dado
    // ----------------------------
    public List<Autor> listarAutoresVivosEn(int anio) {
        return autorRepository.findByAnioNacimientoLessThanEqualAndAnioMuerteGreaterThanEqual(anio, anio);
    }

    // ----------------------------
    // Opción 5: Listar libros por idioma
    // ----------------------------
    public List<Libro> listarLibrosPorIdioma(String idioma) {
        return libroRepository.findByIdioma(idioma);
    }
}

