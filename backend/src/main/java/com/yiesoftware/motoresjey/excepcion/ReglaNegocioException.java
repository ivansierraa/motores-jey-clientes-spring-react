package com.yiesoftware.motoresjey.excepcion;

/**
 * Se lanza cuando una operación rompe una regla del taller, por ejemplo un
 * documento repetido o eliminar un cliente que tiene motos. La API responde 409.
 *
 * @author Iván Sierra
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}