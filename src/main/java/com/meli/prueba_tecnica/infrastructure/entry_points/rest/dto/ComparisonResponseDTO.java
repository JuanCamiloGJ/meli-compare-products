package com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto;

import java.util.List;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(description = "DTO de respuesta para la comparación entre múltiples productos")
public class ComparisonResponseDTO {

    @Schema(description = "Lista de productos comparados con toda su información")
    private List<ProductDTO> productos;

    @Schema(description = "Conjunto de atributos que son comparables entre los productos",
            example = "[\"cpu\", \"ram\", \"storage\", \"precio\", \"marca\"]")
    private Set<String> atributos_comparables;

    public ComparisonResponseDTO() {}

    public ComparisonResponseDTO(List<ProductDTO> productos, Set<String> atributos_comparables) {
        this.productos = productos;
        this.atributos_comparables = atributos_comparables;
    }
}
