package com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Schema(description = "DTO de respuesta para errores de la API")
public class ErrorResponseDTO {

    @Schema(description = "Código de error específico", example = "PRODUCT_NOT_FOUND")
    private String error;

    @Schema(description = "Mensaje descriptivo del error", example = "No se encontró el producto con ID: MLM123456789")
    private String message;

    @Schema(description = "Identificador único para rastrear el error", example = "abc123-def456-ghi789")
    private String traceId;

    public ErrorResponseDTO() {}

    public ErrorResponseDTO(String error, String message, String traceId) {
        this.error = error;
        this.message = message;
        this.traceId = traceId;
    }
}
