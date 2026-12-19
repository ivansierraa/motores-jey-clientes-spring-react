package com.yiesoftware.motoresjey.servicio;

import com.yiesoftware.motoresjey.dto.ClienteRespuesta;
import com.yiesoftware.motoresjey.dto.ClienteSolicitud;
import com.yiesoftware.motoresjey.entidad.Cliente;
import com.yiesoftware.motoresjey.excepcion.RecursoNoEncontradoException;
import com.yiesoftware.motoresjey.excepcion.ReglaNegocioException;
import com.yiesoftware.motoresjey.repositorio.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del módulo de clientes.
 * <p>
 * {@code @Transactional} hace que cada método sea una sola transacción:
 * si algo falla, se deshace todo (lo que en la EV01 hacías con commit y rollback).
 *
 * @author Iván Sierra
 */
@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    /**
     * Inyección de dependencias por constructor: Spring crea el repositorio
     * y lo entrega aquí. Nunca se escribe {@code new ClienteRepository()}.
     */
    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteRespuesta> listar(String texto) {
        List<Cliente> clientes = (texto == null || texto.isBlank())
                ? clienteRepository.findAllByOrderByApellidoAscNombreAsc()
                : clienteRepository.buscar(texto.trim());
        return clientes.stream().map(ClienteRespuesta::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteRespuesta buscarPorId(Integer idPersona) {
        return ClienteRespuesta.desde(obtenerCliente(idPersona));
    }

    @Override
    public ClienteRespuesta registrar(ClienteSolicitud solicitud) {
        if (clienteRepository.existsByTipoDocumentoAndNumeroDocumento(
                solicitud.tipoDocumento(), solicitud.numeroDocumento())) {
            throw new ReglaNegocioException("Ya existe un cliente con ese documento");
        }
        String email = textoONulo(solicitud.email());
        if (email != null && clienteRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un cliente con ese correo");
        }
        Cliente cliente = new Cliente();
        copiarDatos(solicitud, cliente);
        return ClienteRespuesta.desde(clienteRepository.save(cliente));
    }

    @Override
    public ClienteRespuesta actualizar(Integer idPersona, ClienteSolicitud solicitud) {
        Cliente cliente = obtenerCliente(idPersona);
        if (clienteRepository.existsByTipoDocumentoAndNumeroDocumentoAndIdPersonaNot(
                solicitud.tipoDocumento(), solicitud.numeroDocumento(), idPersona)) {
            throw new ReglaNegocioException("Ya existe otro cliente con ese documento");
        }
        String email = textoONulo(solicitud.email());
        if (email != null && clienteRepository.existsByEmailAndIdPersonaNot(email, idPersona)) {
            throw new ReglaNegocioException("Ya existe otro cliente con ese correo");
        }
        copiarDatos(solicitud, cliente);
        // No hace falta llamar a save(): al terminar la transacción, JPA detecta
        // los cambios en el objeto y ejecuta el UPDATE solo.
        return ClienteRespuesta.desde(cliente);
    }

    @Override
    public void eliminar(Integer idPersona) {
        Cliente cliente = obtenerCliente(idPersona);
        if (clienteRepository.contarMotos(idPersona) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el cliente tiene motos registradas");
        }
        clienteRepository.delete(cliente);
    }

    /** Busca el cliente o lanza la excepción que se convierte en 404. */
    private Cliente obtenerCliente(Integer idPersona) {
        return clienteRepository.findById(idPersona)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un cliente con id " + idPersona));
    }

    /** Pasa los datos del DTO a la entidad, limpiando espacios sobrantes. */
    private void copiarDatos(ClienteSolicitud solicitud, Cliente cliente) {
        cliente.setTipoDocumento(solicitud.tipoDocumento());
        cliente.setNumeroDocumento(solicitud.numeroDocumento());
        cliente.setNombre(solicitud.nombre().trim());
        cliente.setApellido(textoONulo(solicitud.apellido()));
        cliente.setTelefono(textoONulo(solicitud.telefono()));
        cliente.setEmail(textoONulo(solicitud.email()));
        cliente.setDireccion(textoONulo(solicitud.direccion()));
        if (solicitud.estado() != null) {
            cliente.setEstado(solicitud.estado());
        }
    }

    /** Convierte un texto vacío en null para no guardar cadenas vacías. */
    private String textoONulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
