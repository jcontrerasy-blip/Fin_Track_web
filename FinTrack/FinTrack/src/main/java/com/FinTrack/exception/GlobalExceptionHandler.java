package com.FinTrack.exception;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Manejador centralizado de excepciones para toda la API.
 *
 * Garantiza que ningún error se escape como 500 sin información útil al cliente.
 *
 * Jerarquía de respuestas:
 *  ResourceNotFoundException       → 404 Not Found
 *  UnauthorizedException           → 403 Forbidden
 *  BusinessException               → 400 Bad Request
 *  MethodArgumentNotValidException → 400 Validation Error (lista de campos)
 *  HttpMessageNotReadableException → 400 Bad Request (JSON malformado)
 *  BadCredentialsException         → 401 Unauthorized
 *  Exception (fallback)            → 500 Internal Server Error
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404 — Transacción, categoría u otro recurso no encontrado. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), null);
    }

    /** 403 — El usuario intenta modificar/eliminar un recurso ajeno. */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex) {
        return build(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), null);
    }

    /** 400 — Regla de negocio violada (fecha futura, monto negativo, mes inválido). */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), null);
    }

    /**
     * 400 — Falló @Valid en el DTO de entrada.
     * Devuelve lista detallada con el mensaje de cada campo inválido.
     * Ejemplo: ["El monto es obligatorio.", "La descripcion es obligatoria."]
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        return build(
                HttpStatus.BAD_REQUEST,
                "Validation Error",
                "Errores de validacion en los campos enviados.",
                details
        );
    }

    /**
     * 400 — JSON con formato incorrecto o tipo de dato inválido.
     *
     * Captura errores de:
     *  - Fecha en formato incorrecto: "2024/06/03" en vez de "2024-06-03"
     *  - Enum inválido: "GASTO" en vez de "EXPENSE"
     *  - JSON mal formado o campo con tipo incorrecto
     *
     * Sin este handler, estos errores llegan como 500.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex) {
        return build(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "El cuerpo de la solicitud tiene un formato invalido. " +
                "Verifica: fecha debe ser yyyy-MM-dd, type debe ser INCOME o EXPENSE.",
                null
        );
    }

    /** 401 — Email o contraseña incorrectos en el login. */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
        return build(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Email o contrasena incorrectos.",
                null
        );
    }

    /**
     * 500 — Fallback para cualquier excepción no controlada explícitamente.
     * En producción: reemplazar el comentario por log.error("Error no controlado", ex).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(Exception ex) {
        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Ocurrio un error interno. Por favor intenta mas tarde.",
                null
        );
    }

    // ── Utilitario ────────────────────────────────────────────────────────────

    private ResponseEntity<ApiError> build(
            HttpStatus status,
            String error,
            String message,
            List<String> details) {

        return ResponseEntity.status(status).body(
                ApiError.builder()
                        .status(status.value())
                        .error(error)
                        .message(message)
                        .details(details)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}