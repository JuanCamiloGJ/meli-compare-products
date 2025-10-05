package com.meli.prueba_tecnica.infrastructure.configuration;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.infrastructure.entry_points.rest.dto.ErrorResponseDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public static final String INVALID_ARGUMENT = "INVALID_ARGUMENT";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
    public static final String PRODUCT_ERROR = "PRODUCT_ERROR";

    @ExceptionHandler(ProductException.class)
    public ResponseEntity<ErrorResponseDTO> handleProductException(ProductException ex) {
        logger.error("ProductException occurred: {}", ex.getMessage(), ex);
        ErrorResponseDTO errorDTO = new ErrorResponseDTO(PRODUCT_ERROR, ex.getMessage(), UUID.randomUUID().toString());
        return ResponseEntity.badRequest().body(errorDTO);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> handleIllegalArgument(IllegalArgumentException ex) {
        logger.warn("IllegalArgumentException occurred: {}", ex.getMessage(), ex);
        return buildErrorResponse(INVALID_ARGUMENT, ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        logger.warn("MethodArgumentTypeMismatchException occurred - parameter: {}, value: {}, type: {}",
                   ex.getName(), ex.getValue(), ex.getRequiredType());
        String message = String.format("Tipo de argumento inválido: %s", ex.getName());
        return buildErrorResponse(INVALID_ARGUMENT, message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex) {
        logger.warn("MethodArgumentNotValidException occurred: {}", ex.getBindingResult());
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Argumento no válido");
        return buildErrorResponse(INVALID_ARGUMENT, message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorResponseDTO> handleIO(IOException ex) {
        logger.error("IOException occurred: {}", ex.getMessage(), ex);
        return buildErrorResponse(INTERNAL_ERROR, "Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneral(Exception ex) {
        logger.error("Unexpected exception occurred: {} - {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);
        // No exponer detalles internos en producción
        String message = "Error interno del servidor";
        return buildErrorResponse(INTERNAL_ERROR, message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorResponseDTO> buildErrorResponse(String errorCode, String message, HttpStatus status) {
        String traceId = UUID.randomUUID().toString();
        logger.info("Building error response - code: {}, message: {}, status: {}, traceId: {}",
                   errorCode, message, status, traceId);
        ErrorResponseDTO errorDTO = new ErrorResponseDTO(errorCode, message, traceId);
        return ResponseEntity.status(status).body(errorDTO);
    }
}
