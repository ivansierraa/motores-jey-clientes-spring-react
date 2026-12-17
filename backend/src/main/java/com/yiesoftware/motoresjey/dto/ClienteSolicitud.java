package com.yiesoftware.motoresjey.dto;

import com.yiesoftware.motoresjey.entidad.EstadoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que llegan en el cuerpo (JSON) de un POST o un PUT.
 * Las anotaciones de validación se revisan antes de llegar al servicio.
 *
 * @param tipoDocumento   CC, CE, TI, PAS o NIT
 * @param numeroDocumento solo números, de 5 a 15 dígitos
 * @param nombre          obligatorio
 * @param apellido        opcional
 * @param telefono        opcional (puede llegar vacío), de 7 a 15 dígitos
 * @param email           opcional, con formato de correo
 * @param direccion       opcional
 * @param estado          opcional; si no llega, el cliente queda ACTIVO
 * @author Iván Sierra
 */
public record ClienteSolicitud(

        @NotBlank(message = "El tipo de documento es obligatorio")
        @Pattern(regexp = "CC|CE|TI|PAS|NIT", message = "Tipo de documento no válido (CC, CE, TI, PAS o NIT)")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Pattern(regexp = "\\d{5,15}", message = "El documento debe tener solo números, entre 5 y 15 dígitos")
        String numeroDocumento,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite máximo 50 caracteres")
        String nombre,

        @Size(max = 50, message = "El apellido admite máximo 50 caracteres")
        String apellido,

        @Pattern(regexp = "(\\d{7,15})?", message = "El teléfono debe tener solo números, entre 7 y 15 dígitos")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo admite máximo 100 caracteres")
        String email,

        @Size(max = 100, message = "La dirección admite máximo 100 caracteres")
        String direccion,

        EstadoCliente estado) {
}