package com.yiesoftware.motoresjey.repositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.yiesoftware.motoresjey.entidad.Cliente;
import com.yiesoftware.motoresjey.entidad.EstadoCliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas del repositorio de clientes contra la base MySQL real.
 * <p>
 * {@code @Transactional} en una prueba hace ROLLBACK al terminar: el cliente
 * de prueba se guarda, se consulta y luego se deshace, así la base queda igual.
 *
 * @author Iván Sierra
 */
@SpringBootTest
@Transactional
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    void guardaUnClienteEnPersonasYClientes() {
        Cliente cliente = new Cliente();
        cliente.setTipoDocumento("CC");
        cliente.setNumeroDocumento("999000111");
        cliente.setNombre("Prueba");
        cliente.setApellido("Repositorio");

        Cliente guardado = clienteRepository.saveAndFlush(cliente);

        assertNotNull(guardado.getIdPersona(), "MySQL debe generar el id");
        assertEquals(EstadoCliente.ACTIVO, guardado.getEstado(), "@PrePersist pone ACTIVO");
        assertNotNull(guardado.getFechaRegistro(), "@PrePersist pone la fecha");
    }

    @Test
    void consultasDerivadasYPersonalizadas() {
        Cliente cliente = new Cliente();
        cliente.setTipoDocumento("CC");
        cliente.setNumeroDocumento("999000222");
        cliente.setNombre("Zoila");
        cliente.setApellido("Prueba");
        cliente.setEmail("zoila.prueba@correo.com");
        Cliente guardado = clienteRepository.saveAndFlush(cliente);

        assertTrue(clienteRepository.existsByTipoDocumentoAndNumeroDocumento("CC", "999000222"));
        assertFalse(clienteRepository.existsByTipoDocumentoAndNumeroDocumento("CC", "000"));
        assertTrue(clienteRepository.existsByEmail("zoila.prueba@correo.com"));
        assertFalse(clienteRepository.existsByEmailAndIdPersonaNot("zoila.prueba@correo.com", guardado.getIdPersona()));
        assertTrue(clienteRepository.buscar("zoil").stream()
                .anyMatch(c -> c.getIdPersona().equals(guardado.getIdPersona())));
        assertEquals(0, clienteRepository.contarMotos(guardado.getIdPersona()));
    }
}