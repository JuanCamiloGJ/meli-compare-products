package com.meli.prueba_tecnica.infrastructure.controllers;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.meli.prueba_tecnica.application.usecases.BuscarProductosUseCase;
import com.meli.prueba_tecnica.application.usecases.CompararProductosUseCase;
import com.meli.prueba_tecnica.application.usecases.ObtenerCatalogoFiltrosUseCase;
import com.meli.prueba_tecnica.application.usecases.ObtenerDetalleProductoUseCase;
import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.ProductsController;

/**
 * Tests de integración para ProductsController
 * Enfocados en validar comportamiento crítico de la API REST
 */
@WebMvcTest(ProductsController.class)
class ProductsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuscarProductosUseCase buscarProductosUseCase;

    @MockitoBean
    private CompararProductosUseCase compararProductosUseCase;

    @MockitoBean
    private ObtenerDetalleProductoUseCase obtenerDetalleUseCase;

    @MockitoBean
    private ObtenerCatalogoFiltrosUseCase obtenerCatalogoUseCase;

    @Test
    void shouldValidateParameterMapping_ComplexFilterScenario() throws Exception {
        // Given: Parámetros complejos con caracteres especiales y espacios
        List<Product> mockProducts = createMockProducts();
        when(buscarProductosUseCase.execute(any())).thenReturn(mockProducts);

        // When & Then: Validar que el mapeo de parámetros funciona correctamente
        mockMvc.perform(get("/api/products")
                .param("search", "laptop gaming") // Espacios
                .param("brand", "Lenovo") 
                .param("spec.cpu", "Intel i7-12700H") // Caracteres especiales
                .param("minPrice", "1500000")
                .param("maxPrice", "3500000")
                .param("sort", "-price,rating") // Múltiples criterios
                .param("page", "2")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldHandleProductExceptionFromUseCase() throws Exception {
        // Given: UseCase lanza ProductException específica
        when(obtenerDetalleUseCase.execute("invalid-id"))
                .thenThrow(new ProductException("Producto con ID 'invalid-id' no encontrado"));

        // When & Then: Validar manejo específico de ProductException
        mockMvc.perform(get("/api/products/invalid-id"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("PRODUCT_ERROR"))
                .andExpect(jsonPath("$.message").value("Producto con ID 'invalid-id' no encontrado"))
                .andExpect(jsonPath("$.traceId").exists())
                .andExpect(jsonPath("$.traceId").isString());
    }

    @Test
    void shouldValidateComparisonResponse_CorrectStructure() throws Exception {
        // Given: Resultado de comparación con estructura específica
        List<Product> products = createMockProducts();
        Set<String> comparableAttributes = Set.of("cpu", "ram", "precio");
        
        // Mockear el resultado del caso de uso directamente
        when(compararProductosUseCase.execute(anyList())).thenAnswer(invocation -> {
            List<String> ids = invocation.getArgument(0);
            // Simular que el caso de uso retorna un mapa con la estructura esperada
            return Map.of(
                "productos", products,
                "atributos_comparables", comparableAttributes
            );
        });

        // When & Then: Validar estructura exacta de respuesta de comparación
        mockMvc.perform(get("/api/products/compare")
                .param("ids", "p1,p2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.productos").isArray())
                .andExpect(jsonPath("$.productos.length()").value(2))
                .andExpect(jsonPath("$.productos[0]").exists())
                .andExpect(jsonPath("$.productos[0].id").exists())
                .andExpect(jsonPath("$.atributos_comparables").isArray())
                .andExpect(jsonPath("$.atributos_comparables", containsInAnyOrder("cpu", "ram", "precio")));
    }

    @Test
    void shouldValidateErrorHandling_MissingRequiredParameter() throws Exception {
        // When & Then: Validar error cuando falta parámetro requerido en comparación
        mockMvc.perform(get("/api/products/compare")) // Sin parámetro ids
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_ARGUMENT"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void shouldValidateParameterConversion_InvalidTypes() throws Exception {
        // When & Then: Validar manejo de tipos de parámetros inválidos
        mockMvc.perform(get("/api/products")
                .param("minPrice", "not-a-number")
                .param("page", "invalid-page"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_ARGUMENT"))
                .andExpect(jsonPath("$.message", containsString("Tipo de argumento inválido")));
    }

    @Test
    void shouldValidateAttributeEndpoint_ParameterValidation() throws Exception {
        // Given: Valores de atributo válidos
        Set<String> brands = Set.of("Lenovo", "Samsung", "HP");
        when(obtenerCatalogoUseCase.execute("marca")).thenReturn(brands);

        // When & Then: Validar endpoint de atributos con parámetro válido
        mockMvc.perform(get("/api/products/attributes")
                .param("attribute", "marca"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$", containsInAnyOrder("Lenovo", "Samsung", "HP")));
    }

    @Test
    void shouldValidateContentType_AlwaysJson() throws Exception {
        // Given: Diferentes tipos de requests
        when(buscarProductosUseCase.execute(any())).thenReturn(createMockProducts());

        // When & Then: Todas las respuestas deben ser JSON
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(header().string("Content-Type", "application/json"));
    }

    @Test
    void shouldValidateUseCaseInteraction_CorrectParameterPassing() throws Exception {
        // Given: Mock que valida parámetros específicos
        when(buscarProductosUseCase.execute(any())).thenAnswer(invocation -> {
            // Verificar que los parámetros se pasan correctamente al use case
            var filter = invocation.getArgument(0, com.meli.prueba_tecnica.domain.models.ProductFilter.class);
            assertEquals("laptop", filter.getSearch());
            assertEquals("Lenovo", filter.getBrand());
            assertEquals(2, filter.getPage());
            assertEquals(10, filter.getSize());
            return createMockProducts();
        });

        // When & Then: Verificar que controller pasa parámetros correctamente
        mockMvc.perform(get("/api/products")
                .param("search", "laptop")
                .param("brand", "Lenovo")
                .param("page", "2")
                .param("size", "10"))
                .andExpect(status().isOk());
    }

    private List<Product> createMockProducts() {
        return Arrays.asList(
            createMockProduct("p1", "Laptop Lenovo", 2000000),
            createMockProduct("p2", "Monitor Samsung", 800000)
        );
    }

    private Product createMockProduct(String id, String nombre, long precio) {
        Product product = new Product();
        product.setId(id);
        product.setNombre(nombre);
        product.setPrecio(precio);
        product.setCalificacion(4.5);
        product.setMarca("Lenovo");
        product.setCategoria("Laptops");
        product.setEspecificaciones(Map.of("cpu", "Intel i5", "ram", "8GB"));
        return product;
    }
}
