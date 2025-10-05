package com.meli.prueba_tecnica.application.usecases;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Caso de uso: Obtener catálogo de filtros disponibles.
 *
 * <p>Representa la acción del usuario de obtener opciones de filtrado
 * dinámicas para construir interfaces de búsqueda. Incluye marcas,
 * categorías y especificaciones técnicas disponibles.</p>
 */
@Component
public class ObtenerCatalogoFiltrosUseCase {

    private final ProductGateway productGateway;
    private static final List<String> SUPPORTED_ATTRIBUTES = Arrays.asList(
        "marca", "categoria", "cpu", "ram", "almacenamiento", "tamaño"
    );

    public ObtenerCatalogoFiltrosUseCase(ProductGateway productGateway) {
        this.productGateway = productGateway;
    }

    /**
     * Ejecuta la obtención de valores para un atributo específico.
     *
     * @param attribute nombre del atributo solicitado
     * @return conjunto de valores únicos disponibles para el atributo
     * @throws ProductException si el atributo no es válido o hay errores de acceso
     */
    public Set<String> execute(String attribute) throws ProductException {
        validateAttribute(attribute);
        return productGateway.getAttributeValues(attribute);
    }

    /**
     * Obtiene la lista de atributos soportados para filtrado.
     *
     * @return lista de nombres de atributos disponibles
     */
    public List<String> getSupportedAttributes() {
        return SUPPORTED_ATTRIBUTES;
    }

    private void validateAttribute(String attribute) throws ProductException {
        if (attribute == null || attribute.trim().isEmpty()) {
            throw new ProductException("El nombre del atributo es requerido");
        }

        if (!SUPPORTED_ATTRIBUTES.contains(attribute.toLowerCase())) {
            throw new ProductException("Atributo '" + attribute + "' no soportado. " +
                "Atributos válidos: " + SUPPORTED_ATTRIBUTES);
        }
    }
}
