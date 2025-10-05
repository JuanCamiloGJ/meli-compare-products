package com.meli.prueba_tecnica.application.usecases;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.ComparisonResult;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Caso de uso: Comparar productos seleccionados por el usuario.
 *
 * <p>Representa la acción específica del usuario de comparar múltiples
 * productos para tomar una decisión de compra. Incluye la lógica de
 * negocio para determinar qué atributos son comparables y presentar
 * la información de manera útil.</p>
 */
@Component
public class CompararProductosUseCase {

    private final ProductGateway productGateway;

    public CompararProductosUseCase(ProductGateway productGateway) {
        this.productGateway = productGateway;
    }

    /**
     * Ejecuta la comparación de productos seleccionados.
     *
     * @param productIds IDs de los productos a comparar
     * @return resultado de la comparación con productos y atributos comparables
     * @throws ProductException si hay errores de validación o acceso a datos
     */
    public ComparisonResult execute(List<String> productIds) throws ProductException {
        // Validaciones específicas del caso de uso de comparación
        validateComparisonRequest(productIds);

        // Obtener productos
        List<Product> products = productGateway.getProductsByIds(productIds);

        // Aplicar reglas de negocio de comparación
        validateProductsForComparison(products, productIds);

        // Determinar atributos comparables
        Set<String> comparableAttributes = productGateway.getComparableAttributes(products);

        return new ComparisonResult(products, comparableAttributes);
    }

    private void validateComparisonRequest(List<String> productIds) throws ProductException {
        if (productIds == null || productIds.isEmpty()) {
            throw new ProductException("Se requiere al menos un producto para comparar");
        }
        // Verificar IDs únicos
        Set<String> uniqueIds = Set.copyOf(productIds);
        if (uniqueIds.size() != productIds.size()) {
            throw new ProductException("No se pueden comparar productos duplicados");
        }

    }

    private void validateProductsForComparison(List<Product> products, List<String> requestedIds)
            throws ProductException {
        if (products.size() < 2) {
            throw new ProductException("Se necesitan al menos 2 productos para realizar una comparación");
        }

        if (products.size() != requestedIds.size()) {
            throw new ProductException("Algunos productos solicitados no existen");
        }

    }
}
