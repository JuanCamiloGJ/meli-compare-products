package com.meli.prueba_tecnica.application.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.ComparisonResult;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Tests unitarios para CompararProductosUseCase
 * Valida las reglas de negocio específicas de comparación
 */
@ExtendWith(MockitoExtension.class)
class CompararProductosUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private CompararProductosUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CompararProductosUseCase(productGateway);
    }

    @Test
    void shouldCompareProductsSuccessfully() throws ProductException {
        // Given
        List<String> productIds = Arrays.asList("p1", "p2");
        List<Product> products = createMockProducts();
        Set<String> comparableAttributes = Set.of("cpu", "ram");
        
        when(productGateway.getProductsByIds(productIds)).thenReturn(products);
        when(productGateway.getComparableAttributes(products)).thenReturn(comparableAttributes);

        // When
        ComparisonResult result = useCase.execute(productIds);

        // Then
        assertNotNull(result);
        assertEquals(2, result.products().size());
        assertEquals(comparableAttributes, result.comparableAttributes());

        verify(productGateway).getProductsByIds(productIds);
        verify(productGateway).getComparableAttributes(products);
    }

    @Test
    void shouldThrowExceptionWhenIdsListIsNull() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(null));
        
        assertEquals("Se requiere al menos un producto para comparar", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenIdsListIsEmpty() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(Collections.emptyList()));
        
        assertEquals("Se requiere al menos un producto para comparar", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenDuplicateIds() {
        // Given
        List<String> duplicateIds = Arrays.asList("p1", "p2", "p1"); // p1 duplicado

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(duplicateIds));
        
        assertEquals("No se pueden comparar productos duplicados", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenSomeProductsNotFound() throws ProductException {
        // Given
        List<String> productIds = Arrays.asList("p1", "p2", "p3");
        List<Product> foundProducts = Arrays.asList(createMockProduct("p1"), createMockProduct("p2"));
        // Solo se encuentran 2 de 3 productos solicitados
        
        when(productGateway.getProductsByIds(productIds)).thenReturn(foundProducts);

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(productIds));
        
        assertEquals("Algunos productos solicitados no existen", exception.getMessage());
        verify(productGateway).getProductsByIds(productIds);
        verifyNoMoreInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenOnlyOneProductFound() throws ProductException {
        // Given
        List<String> productIds = Arrays.asList("p1", "p2");
        List<Product> oneProduct = Arrays.asList(createMockProduct("p1"));
        
        when(productGateway.getProductsByIds(productIds)).thenReturn(oneProduct);

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(productIds));
        
        assertEquals("Se necesitan al menos 2 productos para realizar una comparación", exception.getMessage());
    }

    @Test
    void shouldHandleGatewayException() throws ProductException {
        // Given
        List<String> productIds = Arrays.asList("p1", "p2");
        when(productGateway.getProductsByIds(productIds))
            .thenThrow(new ProductException("Error de acceso a datos"));

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(productIds));
        
        assertEquals("Error de acceso a datos", exception.getMessage());
    }

    @Test
    void shouldConvertResultToResponse() throws ProductException {
        // Given
        List<String> productIds = Arrays.asList("p1", "p2");
        List<Product> products = createMockProducts();
        Set<String> comparableAttributes = Set.of("cpu", "ram");
        
        when(productGateway.getProductsByIds(productIds)).thenReturn(products);
        when(productGateway.getComparableAttributes(products)).thenReturn(comparableAttributes);

        // When
        ComparisonResult result = useCase.execute(productIds);
        Map<String, Object> response = result.toResponse();

        // Then
        assertNotNull(response);
        assertTrue(response.containsKey("productos"));
        assertTrue(response.containsKey("atributos_comparables"));
        assertEquals(products, response.get("productos"));
        assertEquals(comparableAttributes, response.get("atributos_comparables"));
    }

    private List<Product> createMockProducts() {
        return Arrays.asList(
            createMockProduct("p1"),
            createMockProduct("p2")
        );
    }

    private Product createMockProduct(String id) {
        Product product = new Product();
        product.setId(id);
        product.setNombre("Product " + id);
        product.setPrecio(1000);
        product.setEspecificaciones(Map.of("cpu", "Intel i5", "ram", "8GB"));
        return product;
    }
}
