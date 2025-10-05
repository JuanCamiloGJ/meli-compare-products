package com.meli.prueba_tecnica.infrastructure.configuration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;

/**
 * Tests para GlobalExceptionHandler
 * Valida que el manejo global de errores funciona correctamente
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.TestController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldHandleProductException() throws Exception {
        mockMvc.perform(get("/test/product-exception"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("PRODUCT_ERROR"))
                .andExpect(jsonPath("$.message").value("Error del dominio de productos"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void shouldHandleIllegalArgumentException() throws Exception {
        mockMvc.perform(get("/test/illegal-argument"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_ARGUMENT"))
                .andExpect(jsonPath("$.message").value("Argumento inválido"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void shouldHandleTypeMismatchException() throws Exception {
        mockMvc.perform(get("/test/type-mismatch")
                .param("number", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INVALID_ARGUMENT"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void shouldHandleGenericException() throws Exception {
        mockMvc.perform(get("/test/generic-exception"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    /**
     * Controlador de prueba para simular diferentes tipos de excepciones
     */
    @RestController
    static class TestController {

        @GetMapping("/test/product-exception")
        public String throwProductException() throws ProductException {
            throw new ProductException("Error del dominio de productos");
        }

        @GetMapping("/test/illegal-argument")
        public String throwIllegalArgument() {
            throw new IllegalArgumentException("Argumento inválido");
        }

        @GetMapping("/test/type-mismatch")
        public String throwTypeMismatch(@RequestParam Integer number) {
            return "success";
        }

        @GetMapping("/test/generic-exception")
        public String throwGenericException() {
            throw new RuntimeException("Error genérico");
        }
    }
}
