package com.meli.prueba_tecnica.application.usecases;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Caso de uso: Obtener detalles de un producto específico.
 *
 * <p>Representa la acción del usuario de ver los detalles completos
 * de un producto específico, típicamente para una página de detalle
 * del producto o antes de agregarlo al carrito.</p>
 */
@Component
public class ObtenerDetalleProductoUseCase {

    private final ProductGateway productGateway;

    public ObtenerDetalleProductoUseCase(ProductGateway productGateway) {
        this.productGateway = productGateway;
    }

    /**
     * Ejecuta la obtención de detalles del producto.
     *
     * @param productId ID del producto solicitado
     * @return producto encontrado
     * @throws ProductException si el producto no existe o hay errores de acceso
     */
    public Product execute(String productId) throws ProductException {
        validateProductId(productId);

        Optional<Product> product = productGateway.getProductById(productId);

        return product.orElseThrow(() ->
            new ProductException("Producto con ID '" + productId + "' no encontrado"));
    }

    private void validateProductId(String productId) throws ProductException {
        if (productId == null || productId.trim().isEmpty()) {
            throw new ProductException("El ID del producto es requerido");
        }
    }
}
