package com.meli.prueba_tecnica.application.usecases;

import java.util.List;

import org.springframework.stereotype.Component;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Caso de uso: Buscar productos con filtros específicos.
 *
 * <p>Representa la acción del usuario de buscar productos aplicando
 * diferentes criterios como precio, marca, especificaciones técnicas,
 * con capacidades de ordenamiento y paginación.</p>
 *
 * <p>Este caso de uso encapsula toda la lógica de negocio específica
 * para la búsqueda de productos, incluyendo validaciones de filtros
 * y reglas de negocio relacionadas.</p>
 */
@Component
public class BuscarProductosUseCase {

    private final ProductGateway productGateway;

    public BuscarProductosUseCase(ProductGateway productGateway) {
        this.productGateway = productGateway;
    }

    /**
     * Ejecuta la búsqueda de productos con los filtros especificados.
     *
     * @param filter criterios de búsqueda del usuario
     * @return lista de productos que cumplen los criterios
     * @throws ProductException si hay errores de validación o acceso a datos
     */
    public List<Product> execute(ProductFilter filter) throws ProductException {
        // Validaciones específicas del caso de uso de búsqueda
        validateSearchCriteria(filter);

        // Aplicar reglas de negocio específicas para búsqueda
        applySearchBusinessRules(filter);

        return productGateway.searchProducts(filter);
    }

    private void validateSearchCriteria(ProductFilter filter) throws ProductException {
        if (filter == null) {
            throw new ProductException("Los criterios de búsqueda son requeridos");
        }

        // Validar rango de precios
        if (filter.getMinPrice() != null && filter.getMaxPrice() != null) {
            if (filter.getMinPrice() > filter.getMaxPrice()) {
                throw new ProductException("El precio mínimo no puede ser mayor que el máximo");
            }
        }

        // Validar paginación
        if (filter.getPage() < 1 || filter.getSize() < 1 || filter.getSize() > 100) {
            throw new ProductException("Parámetros de paginación inválidos");
        }
    }

    private void applySearchBusinessRules(ProductFilter filter) {
        // Regla de negocio: Si no se especifica ordenamiento, ordenar por relevancia
        if (filter.getSort() == null || filter.getSort().isEmpty()) {
            filter.setSort("rating"); // Por defecto ordenar por calificación
        }

        // Regla de negocio: Limitar resultados para búsquedas muy amplias
        if (isVeryBroadSearch(filter)) {
            filter.setSize(Math.min(filter.getSize(), 20)); // Máximo 20 para búsquedas amplias
        }
    }

    private boolean isVeryBroadSearch(ProductFilter filter) {
        return filter.getSearch() == null &&
               filter.getBrand() == null &&
               filter.getMinPrice() == null &&
               filter.getMaxPrice() == null;
    }
}
