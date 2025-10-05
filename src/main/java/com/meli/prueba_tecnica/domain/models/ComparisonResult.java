package com.meli.prueba_tecnica.domain.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Resultado de la comparación de productos.
 */
public record ComparisonResult(
    List<Product> products,
    Set<String> comparableAttributes
) {

    public Map<String, Object> toResponse() {
        Map<String, Object> response = new HashMap<>();
        response.put("productos", products);
        response.put("atributos_comparables", comparableAttributes);
        return response;
    }
}
