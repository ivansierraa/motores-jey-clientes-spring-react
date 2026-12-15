package com.yiesoftware.motoresjey.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.yiesoftware.motoresjey.dto.ClienteRespuesta;
import com.yiesoftware.motoresjey.dto.ClienteSolicitud;
import com.yiesoftware.motoresjey.entidad.EstadoCliente;
import com.yiesoftware.motoresjey.excepcion.RecursoNoEncontradoException;
import com.yiesoftware.motoresjey.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas de las reglas de negocio del servicio de clientes.
 * Cada prueba hace ROLLBACK al final, así la base queda igual.
 *
 * @author Iván Sierra
 */
@SpringBootTest
@Transactional
class ClienteServiceTest {

    @Autowired
    private ClienteService clienteService;

    /** Arma una solicitud de prueba con el documento y el correo indicados. */
    private ClienteSolicitud solicitud(String documento, String email) {
        return new ClienteSolicitud("CC", documento, " Ana ", "Prueba", "", email, null, null);
    }

    @Test
    void registraLimpiandoLosDatos() {
        ClienteRespuesta creado = clienteService.registrar(solicitud("999000333", "ana.prueba@correo.com"));

        assertNotNull(creado.idPersona());
        assertEquals("Ana", creado.nombre(), "quita los espacios sobrantes");
        assertNull(creado.telefono(), "el texto vacío se guarda como null");
        assertEquals(EstadoCliente.ACTIVO, creado.estado());
    }

    @Test
    void noPermiteDocumentoRepetido() {
        clienteService.registrar(solicitud("999000444", null));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> clienteService.registrar(solicitud("999000444", null)));
        assertEquals("Ya existe un cliente con ese documento", error.getMessage());
    }

    @Test
    void actualizaLosDatos() {
        ClienteRespuesta creado = clienteService.registrar(solicitud("999000555", null));
        ClienteSolicitud cambios = new ClienteSolicitud("CC", "999000555", "Ana María", "Prueba",
                "3001234567", null, null, EstadoCliente.INACTIVO);

        ClienteRespuesta actualizado = clienteService.actualizar(creado.idPersona(), cambios);

        assertEquals("Ana María", actualizado.nombre());
        assertEquals(EstadoCliente.INACTIVO, actualizado.estado());
    }

    @Test
    void avisaCuandoElClienteNoExiste() {
        assertThrows(RecursoNoEncontradoException.class, () -> clienteService.buscarPorId(-1));
        assertThrows(RecursoNoEncontradoException.class, () -> clienteService.eliminar(-1));
    }
}