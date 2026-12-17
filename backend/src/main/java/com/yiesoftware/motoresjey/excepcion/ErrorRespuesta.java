package com.yiesoftware.motoresjey.excepcion;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de los errores que devuelve la API.
 *
 * @param fecha   momento del error
 * @param estado  código HTTP (400, 404, 409, 500)
 * @param mensaje explicación para el usuario
 * @param campos  errores por campo del formulario (vacío si no aplica)
 * @author Iván Sierra
 */
public record ErrorRespuesta(LocalDateTime fecha, int estado, String mensaje, Map<String, String> campos) {
}