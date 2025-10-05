package com.meli.prueba_tecnica.infrastructure.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger usando solo anotaciones declarativas
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "API Comparador de Productos",
        description = """
                API REST para comparar productos y obtener sus especificaciones.

                Esta API permite:
                - Buscar productos por diferentes criterios
                - Obtener detalles completos de un producto específico
                - Comparar múltiples productos y sus especificaciones
                - Obtener catálogo de filtros disponibles

                Desarrollada usando Clean Architecture con Spring Boot.
                """,
        version = "1.0.0",
        contact = @Contact(
            name = "Equipo de Desarrollo",
            email = "juancamilogjnt@gmail.com",
            url = "https://github.com/JuanCamiloGJ"
        ),
        license = @License(
            name = "Apache 2.0",
            url = "https://www.apache.org/licenses/LICENSE-2.0"
        )
    )
)
public class OpenApiConfig {
}
