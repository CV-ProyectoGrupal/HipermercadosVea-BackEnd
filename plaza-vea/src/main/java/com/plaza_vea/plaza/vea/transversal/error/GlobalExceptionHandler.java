package com.plaza_vea.plaza.vea.transversal.error;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

/**
 * Manejador global de errores.
 *
 * <p>Reglas:
 * <ul>
 *   <li>{@link BusinessException} -> codigo de negocio propio, mensaje en espanol.</li>
 *   <li>Errores de validacion -> detalle campo por campo.</li>
 *   <li>Cualquier otra excepcion -> ERROR_INTERNO sin filtrar informacion interna.</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> manejarNegocio(BusinessException ex) {
        ErrorCode code = ex.getErrorCode();
        ApiErrorResponse body = ex.getDetail() == null
                ? ApiErrorResponse.of(code, code.getMessage(), Instant.now())
                : ApiErrorResponse.of(code, code.getMessage(), ex.getDetail(), Instant.now());
        return ResponseEntity.status(code.getHttpStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
        List<ApiErrorResponse.CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(this::aCampoInvalido)
                .toList();
        ApiErrorResponse body = new ApiErrorResponse(
                ErrorCode.VALIDACION.getCode(),
                ErrorCode.VALIDACION.getMessage(),
                Instant.now(),
                null,
                campos);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiErrorResponse> manejarLectura(RuntimeException ex) {
        String detalle = ex instanceof MethodArgumentTypeMismatchException tipo
                ? "Valor invalido para el parametro '" + tipo.getName() + "'"
                : "Cuerpo de la peticion ilegible o mal formado";
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.VALIDACION, detalle, Instant.now());
        return ResponseEntity.badRequest().body(body);
    }

    /** Parametro obligatorio ausente o vacio: 400 con detalle del parametro. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> manejarParametroFaltante(
            MissingServletRequestParameterException ex) {
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.VALIDACION,
                "Falta el parametro obligatorio '" + ex.getParameterName() + "'", Instant.now());
        return ResponseEntity.badRequest().body(body);
    }

    /** Metodo HTTP no permitido sobre un recurso existente. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> manejarMetodoNoSoportado(
            HttpRequestMethodNotSupportedException ex) {
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.VALIDACION,
                "Metodo HTTP no soportado: " + ex.getMethod(), Instant.now());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> manejarRecurso(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of(ErrorCode.RECURSO_NO_ENCONTRADO, Instant.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> manejarInterno(Exception ex) {
        // Se registra completo en log; jamas se devuelve al cliente.
        log.error("Error no controlado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.of(ErrorCode.ERROR_INTERNO, Instant.now()));
    }

    private ApiErrorResponse.CampoInvalido aCampoInvalido(FieldError error) {
        return new ApiErrorResponse.CampoInvalido(error.getField(), error.getDefaultMessage());
    }
}
