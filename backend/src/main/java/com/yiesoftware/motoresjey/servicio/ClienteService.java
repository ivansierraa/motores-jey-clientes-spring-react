package com.yiesoftware.motoresjey.servicio;

import com.yiesoftware.motoresjey.dto.ClienteRespuesta;
import com.yiesoftware.motoresjey.dto.ClienteSolicitud;
import java.util.List;

/**
 * Operaciones del módulo Gestión de Clientes (RF-03). Es el "contrato":
 * dice qué se puede hacer, no cómo.
 *
 * @author Iván Sierra
 */
public interface ClienteService {

    /** Lista todos los clientes, o solo los que coinciden con el texto si se envía. */
    List<ClienteRespuesta> listar(String texto);

    /** Busca un cliente por su id; lanza 404 si no existe. */
    ClienteRespuesta buscarPorId(Integer idPersona);

    /** Registra un cliente nuevo; lanza 409 si el documento o el correo ya existen. */
    ClienteRespuesta registrar(ClienteSolicitud solicitud);

    /** Actualiza los datos de un cliente existente. */
    ClienteRespuesta actualizar(Integer idPersona, ClienteSolicitud solicitud);

    /** Elimina un cliente; lanza 409 si tiene motos registradas. */
    void eliminar(Integer idPersona);
}