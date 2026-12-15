package com.yiesoftware.motoresjey.dto;

import com.yiesoftware.motoresjey.entidad.Cliente;
import com.yiesoftware.motoresjey.entidad.EstadoCliente;
import java.time.LocalDateTime;

/**
 * Datos del cliente que la API devuelve en JSON. Separa lo que se muestra
 * hacia afuera de la entidad que se guarda en la base de datos.
 *
 * @author Iván Sierra
 */
public record ClienteRespuesta(
        Integer idPersona,
        String tipoDocumento,
        String numeroDocumento,
        String nombre,
        String apellido,
        String telefono,
        String email,
        String direccion,
        LocalDateTime fechaRegistro,
        EstadoCliente estado) {

    /**
     * Convierte una entidad en su respuesta.
     *
     * @param cliente entidad leída de la base de datos
     * @return la respuesta lista para enviarse como JSON
     */
    public static ClienteRespuesta desde(Cliente cliente) {
        return new ClienteRespuesta(
                cliente.getIdPersona(),
                cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.getDireccion(),
                cliente.getFechaRegistro(),
                cliente.getEstado());
    }
}
