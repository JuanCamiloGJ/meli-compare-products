package com.meli.prueba_tecnica.application.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Tests unitarios para ObtenerDetalleProductoUseCase
 */
@ExtendWith(MockitoExtension.class)
class ObtenerDetalleProductoUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private ObtenerDetalleProductoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ObtenerDetalleProductoUseCase(productGateway);
    }

    @Test
    void shouldReturnProductWhenExists() throws ProductException {
        // Given
        String productId = "p1";
        Product expectedProduct = createMockProduct();
        when(productGateway.getProductById(productId)).thenReturn(Optional.of(expectedProduct));

        // When
        Product result = useCase.execute(productId);

        // Then
        assertNotNull(result);
        assertEquals(expectedProduct.getId(), result.getId());
        assertEquals(expectedProduct.getNombre(), result.getNombre());
        verify(productGateway).getProductById(productId);
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() throws ProductException {
        // Given
        String productId = "nonexistent";
        when(productGateway.getProductById(productId)).thenReturn(Optional.empty());

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(productId));
        
        assertEquals("Producto con ID 'nonexistent' no encontrado", exception.getMessage());
        verify(productGateway).getProductById(productId);
    }

    @Test
    void shouldThrowExceptionWhenProductIdIsNull() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(null));
        
        assertEquals("El ID del producto es requerido", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenProductIdIsEmpty() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(""));
        
        assertEquals("El ID del producto es requerido", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenProductIdIsBlank() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute("   "));
        
        assertEquals("El ID del producto es requerido", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldHandleGatewayException() throws ProductException {
        // Given
        String productId = "p1";
        when(productGateway.getProductById(productId))
            .thenThrow(new ProductException("Error de acceso a datos"));

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(productId));
        
        assertEquals("Error de acceso a datos", exception.getMessage());
    }

    private Product createMockProduct() {
        Product product = new Product();
        product.setId("p1");
        product.setNombre("Laptop Test");
        product.setDescripcion("Laptop para testing");
        product.setPrecio(1500);
        product.setCalificacion(4.5);
        product.setMarca("TestBrand");
        product.setCategoria("Laptops");
        product.setEspecificaciones(Map.of("cpu", "Intel i5", "ram", "8GB"));
        return product;
    }
}
