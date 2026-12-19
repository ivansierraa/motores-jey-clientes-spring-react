package com.yiesoftware.motoresjey.repositorio;

import com.yiesoftware.motoresjey.entidad.Cliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acceso a datos de los clientes. Reemplaza al ClienteDAO + ClienteDAOImpl de
 * las evidencias anteriores: Spring Data JPA escribe la implementación.
 * <p>
 * Métodos heredados de {@link JpaRepository}: save, findById, findAll,
 * existsById, deleteById, count, entre otros.
 *
 * @author Iván Sierra
 */
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    /** ¿Ya existe una persona con ese tipo y número de documento? */
    boolean existsByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);

    /** Igual que el anterior, pero sin contar al cliente que se está editando. */
    boolean existsByTipoDocumentoAndNumeroDocumentoAndIdPersonaNot(
            String tipoDocumento, String numeroDocumento, Integer idPersona);

        /** ¿Ya existe un cliente con ese correo? */
    boolean existsByEmail(String email);

    /** Igual que el anterior, pero sin contar al cliente que se está editando. */
    boolean existsByEmailAndIdPersonaNot(String email, Integer idPersona);

    /** Todos los clientes ordenados por apellido y nombre. */
    List<Cliente> findAllByOrderByApellidoAscNombreAsc();

    /**
     * Busca por coincidencia parcial en nombre, apellido o número de documento.
     * Es una consulta JPQL: se escribe sobre las clases y atributos de Java,
     * no sobre las tablas.
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR c.numeroDocumento LIKE CONCAT('%', :texto, '%')
            ORDER BY c.apellido, c.nombre
            """)
    List<Cliente> buscar(@Param("texto") String texto);

    /**
     * Cuenta las motos del cliente. Es SQL nativo porque el módulo de motos
     * todavía no tiene su propia entidad.
     */
    @Query(value = "SELECT COUNT(*) FROM motos WHERE id_cliente = :idCliente", nativeQuery = true)
    long contarMotos(@Param("idCliente") Integer idCliente);
}