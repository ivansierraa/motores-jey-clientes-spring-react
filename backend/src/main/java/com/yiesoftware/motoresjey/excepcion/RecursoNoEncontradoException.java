package com.yiesoftware.motoresjey.excepcion;

/**
 * Se lanza cuando se pide un registro que no existe. La API responde 404.
 *
 * @author Iván Sierra
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}