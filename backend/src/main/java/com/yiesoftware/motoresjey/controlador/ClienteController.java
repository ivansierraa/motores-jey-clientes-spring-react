package com.yiesoftware.motoresjey.controlador;

import com.yiesoftware.motoresjey.dto.ClienteRespuesta;
import com.yiesoftware.motoresjey.dto.ClienteSolicitud;
import com.yiesoftware.motoresjey.servicio.ClienteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ventanilla REST del módulo de clientes. Recibe las peticiones HTTP, las pasa
 * al servicio y devuelve JSON con el código de estado adecuado.
 *
 * <pre>
 * GET    /api/clientes            listar (o buscar con ?texto=)
 * GET    /api/clientes/{id}       ver uno
 * POST   /api/clientes            registrar
 * PUT    /api/clientes/{id}       actualizar
 * DELETE /api/clientes/{id}       eliminar
 * </pre>
 *
 * @author Iván Sierra
 */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    /** 200 con la lista. El parámetro texto es opcional. */
    @GetMapping
    public List<ClienteRespuesta> listar(@RequestParam(required = false) String texto) {
        return clienteService.listar(texto);
    }

    /** 200 con el cliente, o 404 si no existe. */
    @GetMapping("/{id}")
    public ClienteRespuesta buscarPorId(@PathVariable Integer id) {
        return clienteService.buscarPorId(id);
    }

    /** 201 con el cliente creado y la cabecera Location apuntando a él. */
    @PostMapping
    public ResponseEntity<ClienteRespuesta> registrar(@Valid @RequestBody ClienteSolicitud solicitud) {
        ClienteRespuesta creado = clienteService.registrar(solicitud);
        URI ubicacion = URI.create("/api/clientes/" + creado.idPersona());
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /** 200 con el cliente actualizado. */
    @PutMapping("/{id}")
    public ClienteRespuesta actualizar(@PathVariable Integer id,
                                       @Valid @RequestBody ClienteSolicitud solicitud) {
        return clienteService.actualizar(id, solicitud);
    }

    /** 204 sin cuerpo si se eliminó. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}