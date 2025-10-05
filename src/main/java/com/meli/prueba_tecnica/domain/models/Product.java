package com.meli.prueba_tecnica.domain.models;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Product {

    private String id;
    private String nombre;
    private String imagen;
    private String descripcion;
    private long precio;
    private double calificacion;
    private String marca;
    private String categoria;
    private Map<String, String> especificaciones;

    public Product() {}

    public Product(String id, String nombre, String imagen, String descripcion, long precio, double calificacion, String marca, String categoria, Map<String, String> especificaciones) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.descripcion = descripcion;
        this.precio = precio;
        this.calificacion = calificacion;
        this.marca = marca;
        this.categoria = categoria;
        this.especificaciones = especificaciones;
    }

}
