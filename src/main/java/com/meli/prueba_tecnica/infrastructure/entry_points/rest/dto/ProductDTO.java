package com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(description = "DTO que representa un producto del catálogo para la API REST")
public class ProductDTO {

    @Schema(description = "Identificador único del producto", example = "p1")
    private String id;

    @Schema(description = "Nombre del producto", example = "MacBook Pro 13 M1")
    private String nombre;

    @Schema(description = "URL de la imagen principal del producto", example = "https://example.com/image.jpg")
    private String imagen;

    @Schema(description = "Descripción detallada del producto", example = "Laptop profesional con chip M1 de Apple, ideal para desarrollo y diseño")
    private String descripcion;

    @Schema(description = "Precio del producto en pesos colombianos", example = "1599000")
    private long precio;

    @Schema(description = "Calificación promedio del producto", example = "4.8", minimum = "0", maximum = "5")
    private double calificacion;

    @Schema(description = "Marca del producto", example = "Apple")
    private String marca;

    @Schema(description = "Categoría del producto", example = "Laptops")
    private String categoria;

    @Schema(description = "Especificaciones técnicas del producto",
            example = "{\"cpu\": \"Apple M1\", \"ram\": \"8GB\", \"storage\": \"256GB SSD\"}")
    private Map<String, String> especificaciones;

    public ProductDTO() {}
}
