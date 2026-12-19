/**
 * Formulario para registrar (/admin/clientes/nuevo) o editar
 * (/admin/clientes/:id/editar) un cliente. Es la misma página para las
 * dos acciones: si la dirección trae un id, está editando.
 */
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import Mensaje from '../../componentes/Mensaje.jsx';
import { mensajeDeError } from '../../api/clienteHttp.js';
import { actualizarCliente, obtenerCliente, registrarCliente } from './clientesService.js';

/** Valores iniciales de un formulario vacío. */
const CLIENTE_VACIO = {
  tipoDocumento: 'CC',
  numeroDocumento: '',
  nombre: '',
  apellido: '',
  telefono: '',
  email: '',
  direccion: '',
  estado: 'ACTIVO',
};

/**
 * Revisa los datos antes de enviarlos (las mismas reglas del backend),
 * para avisar al usuario sin esperar al servidor.
 *
 * @returns {Object} un objeto { campo: mensaje }; vacío si todo está bien
 */
function validar(cliente) {
  const errores = {};
  if (!/^\d{5,15}$/.test(cliente.numeroDocumento)) {
    errores.numeroDocumento = 'Solo números, entre 5 y 15 dígitos';
  }
  if (!cliente.nombre.trim()) {
    errores.nombre = 'El nombre es obligatorio';
  }
  if (cliente.telefono && !/^\d{7,15}$/.test(cliente.telefono)) {
    errores.telefono = 'Solo números, entre 7 y 15 dígitos';
  }
  if (cliente.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cliente.email)) {
    errores.email = 'El correo no tiene un formato válido';
  }
  return errores;
}

function ClienteFormPage() {
  const { id } = useParams(); // undefined cuando es un cliente nuevo
  const esEdicion = Boolean(id);
  const navigate = useNavigate();

  const [cliente, setCliente] = useState(CLIENTE_VACIO);
  const [errores, setErrores] = useState({});
  const [errorGeneral, setErrorGeneral] = useState('');
  const [guardando, setGuardando] = useState(false);

  // Si está editando, trae los datos actuales del cliente al abrir la página.
  useEffect(() => {
    if (!esEdicion) {
      return;
    }
    obtenerCliente(id)
      .then((datos) => {
        // Los campos vacíos llegan como null; el input necesita ''.
        const limpio = { ...CLIENTE_VACIO };
        for (const campo of Object.keys(CLIENTE_VACIO)) {
          limpio[campo] = datos[campo] ?? '';
        }
        setCliente(limpio);
      })
      .catch((e) => setErrorGeneral(mensajeDeError(e)));
  }, [id, esEdicion]);

  /** Un solo manejador para todos los campos: usa el atributo name del input. */
  function cambiar(evento) {
    const { name, value } = evento.target;
    setCliente((anterior) => ({ ...anterior, [name]: value }));
  }

  async function guardar(evento) {
    evento.preventDefault();
    setErrorGeneral('');
    const erroresLocales = validar(cliente);
    setErrores(erroresLocales);
    if (Object.keys(erroresLocales).length > 0) {
      return;
    }
    setGuardando(true);
    try {
      if (esEdicion) {
        await actualizarCliente(id, cliente);
      } else {
        await registrarCliente(cliente);
      }
      const accion = esEdicion ? 'actualizado' : 'registrado';
      navigate('/admin/clientes', { state: { exito: `Cliente ${cliente.nombre} ${accion}` } });
    } catch (e) {
      // Si el backend devolvió errores por campo (400), se pintan debajo de cada campo.
      setErrores(e.response?.data?.campos ?? {});
      setErrorGeneral(mensajeDeError(e));
    } finally {
      setGuardando(false);
    }
  }

  /** Dibuja un campo de texto con su etiqueta y su mensaje de error. */
  function campoTexto(nombre, etiqueta, opciones = {}) {
    return (
      <div className="campo">
        <label htmlFor={nombre} className="campo__etiqueta">{etiqueta}</label>
        <input
          id={nombre}
          name={nombre}
          className="campo__control"
          value={cliente[nombre]}
          onChange={cambiar}
          aria-invalid={Boolean(errores[nombre])}
          aria-describedby={errores[nombre] ? `${nombre}-error` : undefined}
          {...opciones}
        />
        {errores[nombre] && <span id={`${nombre}-error`} className="campo__error">{errores[nombre]}</span>}
      </div>
    );
  }

  return (
    <section>
      <h1>{esEdicion ? 'Editar cliente' : 'Nuevo cliente'}</h1>
      <Mensaje tipo="error" texto={errorGeneral} />

      <form className="formulario" onSubmit={guardar} noValidate>
        <div className="campo">
          <label htmlFor="tipoDocumento" className="campo__etiqueta">Tipo de documento *</label>
          <select id="tipoDocumento" name="tipoDocumento" className="campo__control"
                  value={cliente.tipoDocumento} onChange={cambiar}>
            <option value="CC">Cédula de ciudadanía</option>
            <option value="CE">Cédula de extranjería</option>
            <option value="TI">Tarjeta de identidad</option>
            <option value="PAS">Pasaporte</option>
            <option value="NIT">NIT</option>
          </select>
        </div>
        {campoTexto('numeroDocumento', 'Número de documento *', { inputMode: 'numeric', required: true })}
        {campoTexto('nombre', 'Nombre *', { maxLength: 50, required: true })}
        {campoTexto('apellido', 'Apellido', { maxLength: 50 })}
        {campoTexto('telefono', 'Teléfono', { inputMode: 'tel' })}
        {campoTexto('email', 'Correo', { type: 'email', maxLength: 100 })}
        {campoTexto('direccion', 'Dirección', { maxLength: 100 })}

        {esEdicion && (
          <div className="campo">
            <label htmlFor="estado" className="campo__etiqueta">Estado</label>
            <select id="estado" name="estado" className="campo__control"
                    value={cliente.estado} onChange={cambiar}>
              <option value="ACTIVO">Activo</option>
              <option value="INACTIVO">Inactivo</option>
            </select>
          </div>
        )}

        <div className="formulario__botones">
          <button type="submit" className="boton-primario" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Guardar'}
          </button>
          <Link to="/admin/clientes" className="boton-secundario">Cancelar</Link>
        </div>
      </form>
    </section>
  );
}

export default ClienteFormPage;