package com.meli.prueba_tecnica.infrastructure.entry_points.rest.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.meli.prueba_tecnica.domain.models.ComparisonResult;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto.ComparisonResponseDTO;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto.ProductDTO;

/**
 * Mapper para convertir entre modelos de dominio y DTOs de la API REST
 */
@Component
public class ProductMapper {

    /**
     * Convierte un Product de dominio a ProductDTO
     */
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setNombre(product.getNombre());
        dto.setImagen(product.getImagen());
        dto.setDescripcion(product.getDescripcion());
        dto.setPrecio(product.getPrecio());
        dto.setCalificacion(product.getCalificacion());
        dto.setMarca(product.getMarca());
        dto.setCategoria(product.getCategoria());
        dto.setEspecificaciones(product.getEspecificaciones());

        return dto;
    }

    /**
     * Convierte una lista de Product de dominio a lista de ProductDTO
     */
    public List<ProductDTO> toDTO(List<Product> products) {
        if (products == null) {
            return null;
        }

        return products.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convierte un ComparisonResult de dominio a ComparisonResponseDTO
     */
    public ComparisonResponseDTO toDTO(ComparisonResult comparisonResult) {
        if (comparisonResult == null) {
            return null;
        }

        List<ProductDTO> productDTOs = toDTO(comparisonResult.products());

        return new ComparisonResponseDTO(
            productDTOs,
            comparisonResult.comparableAttributes()
        );
    }
}
