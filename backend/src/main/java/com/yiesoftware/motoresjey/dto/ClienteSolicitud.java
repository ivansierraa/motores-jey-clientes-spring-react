package com.yiesoftware.motoresjey.dto;

import com.yiesoftware.motoresjey.entidad.EstadoCliente;

/**
 * Datos que llegan para registrar o actualizar un cliente (el "formulario").
 * En el paso 6 se le agregan las anotaciones de validación.
 *
 * @param tipoDocumento   CC, CE, TI, PAS o NIT
 * @param numeroDocumento número del documento
 * @param nombre          obligatorio
 * @param apellido        opcional
 * @param telefono        opcional
 * @param email           opcional
 * @param direccion       opcional
 * @param estado          opcional; si no llega, el cliente queda ACTIVO
 * @author Iván Sierra
 */
public record ClienteSolicitud(
        String tipoDocumento,
        String numeroDocumento,
        String nombre,
        String apellido,
        String telefono,
        String email,
        String direccion,
        EstadoCliente estado) {
}