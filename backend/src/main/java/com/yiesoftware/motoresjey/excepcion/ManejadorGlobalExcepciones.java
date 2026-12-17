package com.yiesoftware.motoresjey.excepcion;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Atrapa las excepciones de todos los controladores y las convierte en una
 * respuesta JSON con el código HTTP correcto. Así ningún controlador necesita
 * bloques try-catch.
 *
 * @author Iván Sierra
 */
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    /** 400: alguna anotación de validación del DTO no se cumplió. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return construir(HttpStatus.BAD_REQUEST, "Hay datos inválidos en el formulario", campos);
    }

    /** 400: el JSON llegó mal escrito o con un valor imposible (por ejemplo, un estado inexistente). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", Map.of());
    }

    /** 404: el cliente pedido no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    /** 409: se rompió una regla de negocio que revisó el servicio. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorRespuesta> manejarReglaNegocio(ReglaNegocioException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    /** 409: la base de datos rechazó la operación (llave foránea o valor único). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarIntegridad(DataIntegrityViolationException ex) {
        return construir(HttpStatus.CONFLICT,
                "La base de datos rechazó la operación porque hay registros relacionados o datos repetidos",
                Map.of());
    }

    /** Arma la respuesta con el formato único {@link ErrorRespuesta}. */
    private ResponseEntity<ErrorRespuesta> construir(HttpStatus estado, String mensaje, Map<String, String> campos) {
        ErrorRespuesta cuerpo = new ErrorRespuesta(LocalDateTime.now(), estado.value(), mensaje, campos);
        return ResponseEntity.status(estado).body(cuerpo);
    }
}