package com.meli.prueba_tecnica.infrastructure.entry_points.rest;

import java.util.List;
import java.util.Set;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.meli.prueba_tecnica.application.usecases.BuscarProductosUseCase;
import com.meli.prueba_tecnica.application.usecases.CompararProductosUseCase;
import com.meli.prueba_tecnica.application.usecases.ObtenerCatalogoFiltrosUseCase;
import com.meli.prueba_tecnica.application.usecases.ObtenerDetalleProductoUseCase;
import com.meli.prueba_tecnica.domain.models.ComparisonResult;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto.ComparisonResponseDTO;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto.ProductDTO;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.mapper.ProductMapper;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "API para gestión y comparación de productos")
public class ProductsController {
    private final BuscarProductosUseCase buscarProductosUseCase;
    private final CompararProductosUseCase compararProductosUseCase;
    private final ObtenerCatalogoFiltrosUseCase obtenerCatalogoFiltrosUseCase;
    private final ObtenerDetalleProductoUseCase obtenerDetalleProductoUseCase;
    private final ProductMapper productMapper;

    @Operation(
        summary = "Buscar productos con filtros",
        description = """
            Permite buscar productos aplicando diversos filtros como texto, rango de precios,
            marca, especificaciones técnicas, con soporte para ordenamiento y paginación.
            
            Ejemplos de uso:
            - Buscar por texto: ?search=laptop
            - Filtrar por precio: ?minPrice=500&maxPrice=2000
            - Filtrar por marca: ?brand=Apple
            - Filtrar por especificaciones: ?spec.cpu=Intel&spec.ram=8GB
            - Combinar filtros: ?search=laptop&brand=Dell&minPrice=1000&sort=price
            """
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de productos encontrados",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProductDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros de búsqueda inválidos",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = """
                {
                    "error": "INVALID_PARAMETER",
                    "message": "El precio mínimo no puede ser mayor al máximo",
                    "timestamp": "2024-01-15T10:30:00Z"
                }
                """)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor"
        )
    })
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getProducts(
            @Parameter(description = "Texto a buscar en nombre y descripción del producto", example = "laptop gaming")
            @RequestParam(required = false) String search,

            @Parameter(description = "Precio mínimo en pesos", example = "500000")
            @RequestParam(required = false) Long minPrice,

            @Parameter(description = "Precio máximo en pesos", example = "2000000")
            @RequestParam(required = false) Long maxPrice,

            @Parameter(description = "Marca del producto", example = "Apple")
            @RequestParam(required = false) String brand,

            @Parameter(description = "Tipo de procesador", example = "Intel i7")
            @RequestParam(value = "spec.cpu", required = false) String cpu,

            @Parameter(description = "Cantidad de memoria RAM", example = "16GB")
            @RequestParam(value = "spec.ram", required = false) String ram,

            @Parameter(description = "Criterio de ordenamiento", example = "price",
                       schema = @Schema(allowableValues = {"rating", "price", "-rating", "-price"}))
            @RequestParam(required = false) String sort,

            @Parameter(description = "Número de página (comenzando en 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,

            @Parameter(description = "Cantidad de productos por página", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        ProductFilter filter = new ProductFilter();
        filter.setSearch(search);
        filter.setMinPrice(minPrice);
        filter.setMaxPrice(maxPrice);
        filter.setBrand(brand);
        filter.setCpu(cpu);
        filter.setRam(ram);
        filter.setSort(sort);
        filter.setPage(page);
        filter.setSize(size);

        List<Product> products = buscarProductosUseCase.execute(filter);
        List<ProductDTO> productDTOs = productMapper.toDTO(products);
        return ResponseEntity.ok(productDTOs);
    }

    @Operation(
        summary = "Obtener detalle de un producto",
        description = """
            Obtiene la información completa de un producto específico por su ID,
            incluyendo todas sus especificaciones técnicas, imágenes y detalles.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Producto encontrado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ProductDTO.class),
                examples = @ExampleObject(value = """
                {
                    "id": "MLM123456789",
                    "nombre": "MacBook Pro 13",
                    "descripcion": "Laptop profesional con chip M1",
                    "precio": 1599000,
                    "marca": "Apple",
                    "categoria": "Laptops",
                    "calificacion": 4.8,
                    "especificaciones": {
                        "cpu": "Apple M1",
                        "ram": "8GB",
                        "storage": "256GB SSD"
                    }
                }
                """)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Producto no encontrado",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = """
                {
                    "error": "PRODUCT_NOT_FOUND",
                    "message": "No se encontró el producto con ID: MLM999999999",
                    "timestamp": "2024-01-15T10:30:00Z"
                }
                """)
            )
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(
            @Parameter(description = "ID único del producto", example = "p1", required = true)
            @PathVariable String id) {
        Product product = obtenerDetalleProductoUseCase.execute(id);
        ProductDTO productDTO = productMapper.toDTO(product);
        return ResponseEntity.ok(productDTO);
    }

    @Operation(
        summary = "Comparar múltiples productos",
        description = """
            Compara entre 2 y 5 productos diferentes, mostrando sus características
            en paralelo e identificando los atributos que son comparables entre ellos.
            
            Útil para ayudar a los usuarios a tomar decisiones de compra al ver
            las diferencias y similitudes entre productos similares.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Comparación realizada exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ComparisonResponseDTO.class),
                examples = @ExampleObject(value = """
                {
                    "productos": [
                        {
                            "id": "MLM123456789",
                            "nombre": "MacBook Pro 13",
                            "precio": 1599000,
                            "especificaciones": {
                                "cpu": "Apple M1",
                                "ram": "8GB"
                            }
                        },
                        {
                            "id": "MLM987654321",
                            "nombre": "Dell XPS 13",
                            "precio": 1299000,
                            "especificaciones": {
                                "cpu": "Intel i7",
                                "ram": "16GB"
                            }
                        }
                    ],
                    "atributos_comparables": ["cpu", "ram", "precio", "marca"]
                }
                """)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros de comparación inválidos",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = """
                {
                    "error": "INVALID_COMPARISON",
                    "message": "Se requieren entre 2 y 5 productos para comparar",
                    "timestamp": "2024-01-15T10:30:00Z"
                }
                """)
            )
        )
    })
    @GetMapping("/compare")
    public ResponseEntity<ComparisonResponseDTO> compareProducts(
            @Parameter(
                description = "Lista de IDs de productos a comparar (mínimo 2, máximo 5)",
                example = "p1,p3,p5",
                required = true
            )
            @RequestParam List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("ids is required");
        }
        ComparisonResult comparisonResult = compararProductosUseCase.execute(ids);
        ComparisonResponseDTO responseDTO = productMapper.toDTO(comparisonResult);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
        summary = "Obtener catálogo de categorías",
        description = """
            Obtiene la lista completa de categorías disponibles en el catálogo.
            Útil para mostrar filtros de categoría en la interfaz de usuario.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de categorías obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = """
                [
                    "Laptops",
                    "Smartphones",
                    "Tablets",
                    "Accesorios",
                    "Gaming"
                ]
                """)
            )
        )
    })
    @GetMapping("/categories")
    public ResponseEntity<Set<String>> getCategories() {
        Set<String> categories = obtenerCatalogoFiltrosUseCase.execute("categoria");
        return ResponseEntity.ok(categories);
    }

    @Operation(
        summary = "Obtener valores de un atributo específico",
        description = """
            Obtiene todos los valores únicos disponibles para un atributo específico.
            Permite construir filtros dinámicos basados en los datos reales del catálogo.
            
            Atributos soportados: marca, categoria, cpu, ram, storage, etc.
            """
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Valores del atributo obtenidos exitosamente",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(value = """
                [
                    "Apple",
                    "Samsung",
                    "Dell",
                    "Lenovo",
                    "HP"
                ]
                """)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Atributo no válido o no soportado"
        )
    })
    @GetMapping("/attributes")
    public ResponseEntity<Set<String>> getAttributes(
            @Parameter(
                description = "Nombre del atributo para obtener sus valores únicos",
                example = "marca",
                required = true,
                schema = @Schema(allowableValues = {"marca", "categoria", "cpu", "ram", "almacenamiento", "tamaño"})
            )
            @RequestParam String attribute) {
        Set<String> values = obtenerCatalogoFiltrosUseCase.execute(attribute);
        return ResponseEntity.ok(values);
    }
}
