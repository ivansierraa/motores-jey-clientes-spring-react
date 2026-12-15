package com.yiesoftware.motoresjey.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Cliente del taller. Hereda los datos personales de {@link Persona} y agrega
 * los propios de la tabla {@code clientes}.
 * <p>
 * Al guardar un cliente, JPA inserta primero en {@code personas} y luego en
 * {@code clientes} con la misma llave, dentro de una sola transacción.
 *
 * @author Iván Sierra
 */
@Entity
@Table(name = "clientes")
@PrimaryKeyJoinColumn(name = "id_persona")
public class Cliente extends Persona {

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /** Se guarda como texto ('ACTIVO' o 'INACTIVO'), no como número. */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoCliente estado;

    /** Constructor vacío obligatorio para JPA. */
    public Cliente() {
    }

    /**
     * Se ejecuta automáticamente justo antes del INSERT: pone la fecha de
     * registro y, si no llegó estado, deja al cliente ACTIVO.
     */
    @PrePersist
    void antesDeRegistrar() {
        fechaRegistro = LocalDateTime.now().withNano(0);
        if (estado == null) {
            estado = EstadoCliente.ACTIVO;
        }
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public EstadoCliente getEstado() {
        return estado;
    }

    public void setEstado(EstadoCliente estado) {
        this.estado = estado;
    }
}