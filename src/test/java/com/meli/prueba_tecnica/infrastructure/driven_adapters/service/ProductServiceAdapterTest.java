package com.meli.prueba_tecnica.infrastructure.driven_adapters.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;

/**
 * Tests de integración para ProductServiceAdapter
 * Enfocados en validar lógica de negocio específica, no funcionalidad obvia
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.main.allow-bean-definition-overriding=true"
})
class ProductServiceAdapterTest {

    private ProductServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ProductServiceAdapter();
    }

    @Test
    void shouldValidateComparableAttributesLogic_ExcludeNAValues() throws ProductException {
        // Given: Productos con diferentes especificaciones (algunos con N/A)
        List<Product> mixedProducts = adapter.getProductsByIds(Arrays.asList("p1", "p2", "p3"));

        // When: Analizar atributos comparables
        Set<String> comparableAttributes = adapter.getComparableAttributes(mixedProducts);

        // Then: Solo debe incluir atributos que NO tengan "N/A" en al menos 2 productos
        // p1 (laptop): cpu="Ryzen 5", ram="16GB", almacenamiento="512GB SSD"
        // p2 (monitor): cpu="N/A", ram="N/A", almacenamiento="N/A", tamaño="24''"
        // p3 (monitor): cpu="N/A", ram="N/A", almacenamiento="N/A", tamaño="27''"
        
        assertTrue(comparableAttributes.contains("tamaño"), 
            "Tamaño debería ser comparable (2 monitores lo tienen)");
        assertFalse(comparableAttributes.contains("cpu"), 
            "CPU no debería ser comparable (monitores tienen N/A)");
        assertFalse(comparableAttributes.contains("ram"), 
            "RAM no debería ser comparable (monitores tienen N/A)");
    }

    @Test
    void shouldApplyPriceFilterWithExactBoundaryConditions() throws ProductException {
        // Given: Filtro con límites exactos de productos existentes
        ProductFilter filter = new ProductFilter();
        filter.setMinPrice(2000000L); // Precio exacto de p1 (Laptop Lenovo)
        filter.setMaxPrice(2000000L); // Mismo precio exacto
        filter.setPage(1);
        filter.setSize(20);

        // When: Buscar productos
        List<Product> products = adapter.searchProducts(filter);

        // Then: Debe incluir productos con precio exacto en los límites
        assertFalse(products.isEmpty(), "Debe encontrar productos con precio exacto en límites");
        assertTrue(products.stream().allMatch(p -> p.getPrecio() == 2000000L),
            "Todos los productos deben tener precio exactamente 2000000");
        assertTrue(products.stream().anyMatch(p -> "p1".equals(p.getId())),
            "Debe incluir el producto p1 que tiene precio exacto");
    }

    @Test
    void shouldValidateCaseInsensitiveSpecificationMatching() throws ProductException {
        // Given: Filtro con especificación en diferentes casos
        ProductFilter filter = new ProductFilter();
        filter.setCpu("RYZEN 5 5500U"); // Mayúsculas vs "Ryzen 5 5500U" en JSON
        filter.setPage(1);
        filter.setSize(20);

        // When: Buscar productos
        List<Product> products = adapter.searchProducts(filter);

        // Then: La búsqueda debe ser case-insensitive
        assertFalse(products.isEmpty(), "Debe encontrar productos con matching case-insensitive");
        assertTrue(products.stream().allMatch(p -> 
            "Ryzen 5 5500U".equalsIgnoreCase(p.getEspecificaciones().get("cpu"))),
            "Matching de CPU debe ser case-insensitive");
    }

    @Test
    void shouldValidateComplexSortingLogic_MultipleFields() throws ProductException {
        // Given: Ordenamiento por múltiples campos (precio desc, rating asc)
        ProductFilter filter = new ProductFilter();
        filter.setSort("price,-rating"); // Precio asc, rating desc
        filter.setPage(1);
        filter.setSize(20);

        // When: Obtener productos ordenados
        List<Product> products = adapter.searchProducts(filter);

        // Then: Validar orden correcto por múltiples criterios
        assertFalse(products.isEmpty());
        for (int i = 1; i < products.size(); i++) {
            Product current = products.get(i);
            Product previous = products.get(i - 1);
            
            // Si tienen el mismo precio, el rating debe estar en orden descendente
            if (previous.getPrecio() == current.getPrecio()) {
                assertTrue(previous.getCalificacion() >= current.getCalificacion(),
                    "Con igual precio, rating debe estar en orden descendente");
            } else {
                // Si precios diferentes, debe estar en orden ascendente
                assertTrue(previous.getPrecio() <= current.getPrecio(),
                    "Precios deben estar en orden ascendente");
            }
        }
    }

    @Test
    void shouldValidatePaginationWithSmallDataset() throws ProductException {
        // Given: Dataset pequeño (4 productos) con paginación que excede datos
        ProductFilter filter = new ProductFilter();
        filter.setPage(3); // Página que podría exceder datos
        filter.setSize(2);  // Solo 2 por página

        // When: Obtener página específica
        List<Product> products = adapter.searchProducts(filter);

        // Then: Manejar correctamente paginación que excede datos
        // Página 1: productos 1-2, Página 2: productos 3-4, Página 3: vacía
        assertTrue(products.isEmpty() || products.size() <= 2,
            "Página 3 debe estar vacía o tener máximo 2 productos");
    }

    @Test
    void shouldValidateAttributeValues_FilterValidValues() throws ProductException {
        // When: Obtener valores de CPU (que incluye "N/A" en monitores)
        Set<String> cpuValues = adapter.getAttributeValues("cpu");

        // Then: NO debe incluir valores "N/A" según lógica de filtrado
        assertFalse(cpuValues.contains("N/A"), 
            "Los valores de atributos no deben incluir 'N/A'");
        assertFalse(cpuValues.contains("n/a"), 
            "Los valores de atributos no deben incluir 'n/a'");
        assertTrue(cpuValues.contains("Ryzen 5 5500U"), 
            "Debe incluir valores válidos como 'Ryzen 5 5500U'");
        assertTrue(cpuValues.contains("Intel i5 1135G7"), 
            "Debe incluir valores válidos como 'Intel i5 1135G7'");
    }

    @Test
    void shouldValidateSearchCriteria_NameAndDescriptionLogic() throws ProductException {
        // Given: Búsqueda que debería coincidir en descripción pero no en nombre
        ProductFilter filter = new ProductFilter();
        filter.setSearch("tecnología VA"); // Está en descripción del monitor, no en nombre
        filter.setPage(1);
        filter.setSize(20);

        // When: Buscar productos
        List<Product> products = adapter.searchProducts(filter);

        // Then: Debe encontrar por descripción aunque no esté en el nombre
        assertFalse(products.isEmpty(), "Debe encontrar productos por coincidencia en descripción");
        assertTrue(products.stream().anyMatch(p -> 
            p.getDescripcion().toLowerCase().contains("tecnología va")),
            "Debe incluir productos donde la búsqueda coincide en descripción");
    }

    @Test
    void shouldValidateComplexFilterCombination_RealWorldScenario() throws ProductException {
        // Given: Escenario real: buscar laptops Lenovo entre 1M-3M, ordenadas por precio
        ProductFilter filter = new ProductFilter();
        filter.setSearch("laptop");
        filter.setBrand("Lenovo");
        filter.setMinPrice(1000000L);
        filter.setMaxPrice(3000000L);
        filter.setSort("price");
        filter.setPage(1);
        filter.setSize(10);

        // When: Aplicar filtros combinados
        List<Product> products = adapter.searchProducts(filter);

        // Then: Todos los productos deben cumplir TODOS los criterios
        assertTrue(products.stream().allMatch(p -> 
            (p.getNombre().toLowerCase().contains("laptop") || 
             p.getDescripcion().toLowerCase().contains("laptop")) &&
            "Lenovo".equals(p.getMarca()) &&
            p.getPrecio() >= 1000000L && 
            p.getPrecio() <= 3000000L),
            "Todos los productos deben cumplir todos los criterios de filtrado");
        
        // Validar ordenamiento
        for (int i = 1; i < products.size(); i++) {
            assertTrue(products.get(i-1).getPrecio() <= products.get(i).getPrecio(),
                "Productos deben estar ordenados por precio ascendente");
        }
    }

    @Test
    void shouldValidateEmptyResultHandling_NoMatches() throws ProductException {
        // Given: Filtros que no deberían coincidir con ningún producto
        ProductFilter filter = new ProductFilter();
        filter.setBrand("MarcaInexistente");
        filter.setMinPrice(10000000L); // Precio muy alto
        filter.setPage(1);
        filter.setSize(20);

        // When: Buscar con criterios que no coinciden
        List<Product> products = adapter.searchProducts(filter);

        // Then: Debe manejar correctamente resultado vacío
        assertTrue(products.isEmpty(), 
            "Filtros sin coincidencias deben retornar lista vacía");
    }
}
