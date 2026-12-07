package com.deso.capitalhumano.exception;

import com.deso.capitalhumano.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Manejo centralizado de errores (@RestControllerAdvice + @ExceptionHandler): los controladores
 * no dejan escapar las excepciones de las capas inferiores y todas las respuestas de error
 * tienen el mismo formato ({@link ErrorResponse}).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> noEncontrado(RecursoNoEncontradoException e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage(), List.of());
    }

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<ErrorResponse> validacion(ValidacionException e) {
        return respuesta(HttpStatus.BAD_REQUEST, "Los datos ingresados no son válidos", e.getErrores());
    }

    /** Validaciones con anotaciones (@NotBlank, @Size, ...) de los DTO de entrada. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validacionAnotaciones(MethodArgumentNotValidException e) {
        List<String> errores = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .distinct()
                .toList();
        return respuesta(HttpStatus.BAD_REQUEST, "Los datos ingresados no son válidos", errores);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> formatoInvalido(Exception e) {
        return respuesta(HttpStatus.BAD_REQUEST, "El formato de los datos enviados no es válido", List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> argumentoInvalido(IllegalArgumentException e) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage(), List.of());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MissingServletRequestPartException.class})
    public ResponseEntity<ErrorResponse> faltaParametro(Exception e) {
        return respuesta(HttpStatus.BAD_REQUEST, "Faltan datos obligatorios en la solicitud", List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> rutaInexistente(NoResourceFoundException e) {
        return respuesta(HttpStatus.NOT_FOUND, "El recurso solicitado no existe", List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> metodoNoSoportado(HttpRequestMethodNotSupportedException e) {
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED, "Operación no permitida sobre este recurso", List.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> archivoGrande(MaxUploadSizeExceededException e) {
        return respuesta(HttpStatus.BAD_REQUEST, "El archivo supera el tamaño máximo permitido", List.of());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorResponse> conflicto(ConflictoException e) {
        List<String> errores = e.getErrores().size() > 1 ? e.getErrores() : List.of();
        return respuesta(HttpStatus.CONFLICT, e.getErrores().size() > 1 ? "No se puede realizar la operación" : e.getMessage(), errores);
    }

    @ExceptionHandler(EstadoInvalidoException.class)
    public ResponseEntity<ErrorResponse> estadoInvalido(EstadoInvalidoException e) {
        return respuesta(HttpStatus.CONFLICT, e.getMessage(), List.of());
    }

    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<ErrorResponse> noAutenticado(NoAutenticadoException e) {
        return respuesta(HttpStatus.UNAUTHORIZED, e.getMessage(), List.of());
    }

    @ExceptionHandler(SinPermisoException.class)
    public ResponseEntity<ErrorResponse> sinPermiso(SinPermisoException e) {
        return respuesta(HttpStatus.FORBIDDEN, e.getMessage(), List.of());
    }

    /** Error de acceso a datos: no se envía al cliente el mensaje original ni el stack trace. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> accesoADatos(DataAccessException e) {
        log.error("Error de acceso a datos", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error al acceder a los datos. Intente nuevamente más tarde", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> inesperado(Exception e) {
        log.error("Error inesperado", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado en el sistema", List.of());
    }

    private static ResponseEntity<ErrorResponse> respuesta(HttpStatus status, String mensaje, List<String> errores) {
        return ResponseEntity.status(status).body(new ErrorResponse(mensaje, errores.isEmpty() ? null : errores));
    }
}
