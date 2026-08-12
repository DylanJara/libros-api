package com.unida.libros_api.controller;

import com.unida.libros_api.model.Libro;
import com.unida.libros_api.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/libros")
public class LibroController {

    @Autowired
    private LibroRepository libroRepository;

    // CREAR
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Libro libro) {
        // Validaciones con estructuras de control (requisito del examen)
        if (libro.getPrecio() == null || libro.getPrecio() <= 0) {
            return ResponseEntity.badRequest().body("El precio debe ser mayor a 0");
        }
        if (libro.getCantidad() == null || libro.getCantidad() < 0) {
            return ResponseEntity.badRequest().body("La cantidad no puede ser negativa");
        }
        Libro guardado = libroRepository.save(libro);
        return ResponseEntity.status(201).body(guardado);
    }

    // LEER TODOS
    @GetMapping
    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    // LEER UNO
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return libroRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body("Libro no encontrado con id: " + id));
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Libro datosNuevos) {
        if (!libroRepository.existsById(id)) {
            return ResponseEntity.status(404).body("Libro no encontrado con id: " + id);
        }
        if (datosNuevos.getPrecio() == null || datosNuevos.getPrecio() <= 0) {
            return ResponseEntity.badRequest().body("El precio debe ser mayor a 0");
        }
        if (datosNuevos.getCantidad() == null || datosNuevos.getCantidad() < 0) {
            return ResponseEntity.badRequest().body("La cantidad no puede ser negativa");
        }

        Libro libro = libroRepository.findById(id).get();
        libro.setTitulo(datosNuevos.getTitulo());
        libro.setAutor(datosNuevos.getAutor());
        libro.setCantidad(datosNuevos.getCantidad());
        libro.setPrecio(datosNuevos.getPrecio());

        return ResponseEntity.ok(libroRepository.save(libro));
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!libroRepository.existsById(id)) {
            return ResponseEntity.status(404).body("Libro no encontrado con id: " + id);
        }
        libroRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ESTADÍSTICAS
    @GetMapping("/estadisticas")
    public Map<String, Object> estadisticas() {
        List<Libro> libros = libroRepository.findAll();

        int total = libros.size();
        double sumaPrecios = 0;
        int disponibles = 0;
        int agotados = 0;

        for (Libro libro : libros) {
            sumaPrecios += libro.getPrecio();
            if (libro.getCantidad() > 0) {
                disponibles++;
            } else {
                agotados++;
            }
        }

        double promedio = total > 0 ? sumaPrecios / total : 0;

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("totalLibros", total);
        resultado.put("promedioPrecios", promedio);
        resultado.put("librosDisponibles", disponibles);
        resultado.put("librosAgotados", agotados);

        return resultado;
    }
}