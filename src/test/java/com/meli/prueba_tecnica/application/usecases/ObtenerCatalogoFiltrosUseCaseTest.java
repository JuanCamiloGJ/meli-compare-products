package com.meli.prueba_tecnica.application.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

/**
 * Tests unitarios para ObtenerCatalogoFiltrosUseCase
 */
@ExtendWith(MockitoExtension.class)
class ObtenerCatalogoFiltrosUseCaseTest {

    @Mock
    private ProductGateway productGateway;

    private ObtenerCatalogoFiltrosUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ObtenerCatalogoFiltrosUseCase(productGateway);
    }

    @Test
    void shouldReturnAttributeValuesWhenValidAttribute() throws ProductException {
        // Given
        String attribute = "marca";
        Set<String> expectedValues = Set.of("Lenovo", "Samsung", "HP");
        when(productGateway.getAttributeValues(attribute)).thenReturn(expectedValues);

        // When
        Set<String> result = useCase.execute(attribute);

        // Then
        assertNotNull(result);
        assertEquals(expectedValues, result);
        verify(productGateway).getAttributeValues(attribute);
    }

    @Test
    void shouldReturnSupportedAttributes() {
        // When
        List<String> supportedAttributes = useCase.getSupportedAttributes();

        // Then
        assertNotNull(supportedAttributes);
        assertTrue(supportedAttributes.contains("marca"));
        assertTrue(supportedAttributes.contains("categoria"));
        assertTrue(supportedAttributes.contains("cpu"));
        assertTrue(supportedAttributes.contains("ram"));
        assertTrue(supportedAttributes.contains("almacenamiento"));
        assertTrue(supportedAttributes.contains("tamaño"));
    }

    @Test
    void shouldThrowExceptionWhenAttributeIsNull() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(null));
        
        assertEquals("El nombre del atributo es requerido", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenAttributeIsEmpty() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(""));
        
        assertEquals("El nombre del atributo es requerido", exception.getMessage());
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldThrowExceptionWhenAttributeIsNotSupported() {
        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute("atributo_inexistente"));
        
        assertTrue(exception.getMessage().contains("Atributo 'atributo_inexistente' no soportado"));
        verifyNoInteractions(productGateway);
    }

    @Test
    void shouldAcceptSupportedAttributesCaseInsensitive() throws ProductException {
        // Given
        String attribute = "MARCA"; // Mayúsculas
        Set<String> expectedValues = Set.of("Lenovo", "Samsung");
        when(productGateway.getAttributeValues("MARCA")).thenReturn(expectedValues);

        // When
        Set<String> result = useCase.execute(attribute);

        // Then
        assertNotNull(result);
        assertEquals(expectedValues, result);
    }

    @Test
    void shouldHandleGatewayException() throws ProductException {
        // Given
        String attribute = "marca";
        when(productGateway.getAttributeValues(attribute))
            .thenThrow(new ProductException("Error de acceso a datos"));

        // When & Then
        ProductException exception = assertThrows(ProductException.class, 
            () -> useCase.execute(attribute));
        
        assertEquals("Error de acceso a datos", exception.getMessage());
    }
}
