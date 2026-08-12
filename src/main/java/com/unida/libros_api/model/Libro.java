package com.unida.libros_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    private Integer cantidad;
    private Double precio;

    public Libro() {}

    public Libro(String titulo, String autor, Integer cantidad, Double precio) {
        this.titulo = titulo;
        this.autor = autor;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    // Estado calculado con operador ternario (requisito del examen)
    @Transient
    public String getEstado() {
        return (cantidad != null && cantidad > 0) ? "Disponible" : "Agotado";
    }
}