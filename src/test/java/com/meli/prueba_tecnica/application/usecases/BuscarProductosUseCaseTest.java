package com.meli.prueba_tecnica.application.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Tests unitarios para BuscarProductosUseCase
 * Valida la lógica de negocio independiente de infraestructura
 */
@ExtendWith(MockitoExtension.class)
class BuscarProductosUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private BuscarProductosUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new BuscarProductosUseCase(productGateway);
    }

    @Test
    void shouldExecuteSearchWithValidFilter() throws ProductException {
        // Given
        ProductFilter filter = createValidFilter();
        List<Product> expectedProducts = createMockProducts();
        when(productGateway.searchProducts(any(ProductFilter.class))).thenReturn(expectedProducts);

        // When
        List<Product> result = useCase.execute(filter);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productGateway).searchProducts(filter);
    }

    @Test
    void shouldThrowExceptionWhenFilterIsNull() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(null));
        
        assertEquals("Los criterios de búsqueda son requeridos", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenMinPriceGreaterThanMaxPrice() {
        // Given
        ProductFilter filter = new ProductFilter();
        filter.setMinPrice(2000L);
        filter.setMaxPrice(1000L);
        filter.setPage(1);
        filter.setSize(20);

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(filter));
        
        assertEquals("El precio mínimo no puede ser mayor que el máximo", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWithInvalidPagination() {
        // Given
        ProductFilter filter = new ProductFilter();
        filter.setPage(0); // Página inválida
        filter.setSize(20);

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(filter));
        
        assertEquals("Parámetros de paginación inválidos", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldApplyDefaultSortWhenNotSpecified() throws ProductException {
        // Given
        ProductFilter filter = createValidFilter();
        filter.setSort(null); // Sin ordenamiento específico
        when(productGateway.searchProducts(any(ProductFilter.class))).thenReturn(createMockProducts());

        // When
        useCase.execute(filter);

        // Then
        verify(productGateway).searchProducts(argThat(f -> "rating".equals(f.getSort())));
    }

    @Test
    void shouldLimitResultsForBroadSearch() throws ProductException {
        // Given
        ProductFilter filter = new ProductFilter();
        filter.setPage(1);
        filter.setSize(50); // Búsqueda amplia con muchos resultados
        // Sin filtros específicos (búsqueda muy amplia)
        when(productGateway.searchProducts(any(ProductFilter.class))).thenReturn(createMockProducts());

        // When
        useCase.execute(filter);

        // Then
        verify(productGateway).searchProducts(argThat(f -> f.getSize() <= 20));
    }

    @Test
    void shouldHandleGatewayException() throws ProductException {
        // Given
        ProductFilter filter = createValidFilter();
        when(productGateway.searchProducts(any(ProductFilter.class)))
            .thenThrow(new ProductException("Error de acceso a datos"));

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(filter));
        
        assertEquals("Error de acceso a datos", exception.getMessage());
    }

    private ProductFilter createValidFilter() {
        ProductFilter filter = new ProductFilter();
        filter.setBrand("Lenovo");
        filter.setMinPrice(1000L);
        filter.setMaxPrice(3000L);
        filter.setPage(1);
        filter.setSize(20);
        return filter;
    }

    private List<Product> createMockProducts() {
        Product product1 = new Product();
        product1.setId("p1");
        product1.setNombre("Laptop Lenovo");
        product1.setPrecio(2000);

        Product product2 = new Product();
        product2.setId("p2");
        product2.setNombre("Monitor Samsung");
        product2.setPrecio(1500);

        return Arrays.asList(product1, product2);
    }
}
