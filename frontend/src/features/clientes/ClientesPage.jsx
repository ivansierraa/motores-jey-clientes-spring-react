/**
 * Página "Clientes": lista los clientes, permite buscarlos, ir a editar
 * y eliminarlos. Corresponde a ClientesPage de la EV02 de componentes.
 */
import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router';
import Mensaje from '../../componentes/Mensaje.jsx';
import { mensajeDeError } from '../../api/clienteHttp.js';
import { eliminarCliente, listarClientes } from './clientesService.js';

function ClientesPage() {
  // Estado: la "memoria" de la página. Si cambia, React vuelve a dibujar.
  const [clientes, setClientes] = useState([]);
  const [texto, setTexto] = useState('');
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  // Mensaje de éxito que envía el formulario al volver (por ejemplo "Cliente registrado")
  const location = useLocation();
  const [exito, setExito] = useState(location.state?.exito ?? '');

  /** Pide los clientes al backend y actualiza el estado. */
  async function cargar(filtro = '') {
    setCargando(true);
    setError('');
    try {
      setClientes(await listarClientes(filtro));
    } catch (e) {
      setError(mensajeDeError(e));
    } finally {
      setCargando(false);
    }
  }

  // Efecto: se ejecuta una vez, cuando la página aparece en pantalla.
  useEffect(() => {
    cargar();
  }, []);

  function buscar(evento) {
    evento.preventDefault(); // evita que el formulario recargue la página
    setExito('');
    cargar(texto.trim());
  }

  async function eliminar(cliente) {
    const nombre = `${cliente.nombre} ${cliente.apellido ?? ''}`.trim();
    if (!window.confirm(`¿Eliminar a ${nombre}? Esta acción no se puede deshacer.`)) {
      return;
    }
    setExito('');
    setError('');
    try {
      await eliminarCliente(cliente.idPersona);
      setExito(`Cliente ${nombre} eliminado`);
      cargar(texto.trim());
    } catch (e) {
      setError(mensajeDeError(e));
    }
  }

  return (
    <section>
      <div className="titulo-pagina">
        <h1>Clientes</h1>
        <Link to="/admin/clientes/nuevo" className="boton-primario">+ Nuevo cliente</Link>
      </div>

      <form className="buscador" onSubmit={buscar} role="search">
        <label htmlFor="texto" className="oculto-visual">Buscar cliente</label>
        <input
          id="texto"
          className="campo__control"
          placeholder="Nombre, apellido o documento"
          value={texto}
          onChange={(e) => setTexto(e.target.value)}
        />
        <button type="submit" className="boton-secundario">Buscar</button>
      </form>

      <Mensaje tipo="exito" texto={exito} />
      <Mensaje tipo="error" texto={error} />

      {cargando && <p>Cargando clientes…</p>}

      {!cargando && clientes.length === 0 && !error && <p>No hay clientes para mostrar.</p>}

      {!cargando && clientes.length > 0 && (
        <div className="tabla-contenedor">
          <table className="tabla">
            <thead>
              <tr>
                <th scope="col">Documento</th>
                <th scope="col">Nombre</th>
                <th scope="col">Teléfono</th>
                <th scope="col">Correo</th>
                <th scope="col">Estado</th>
                <th scope="col">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {/* map recorre la lista y crea una fila por cliente; key ayuda a React a identificar cada fila */}
              {clientes.map((cliente) => (
                <tr key={cliente.idPersona}>
                  <td>{cliente.tipoDocumento} {cliente.numeroDocumento}</td>
                  <td>{cliente.nombre} {cliente.apellido}</td>
                  <td>{cliente.telefono ?? '—'}</td>
                  <td>{cliente.email ?? '—'}</td>
                  <td>
                    <span className={`insignia insignia--${cliente.estado.toLowerCase()}`}>{cliente.estado}</span>
                  </td>
                  <td className="tabla__acciones">
                    <Link to={`/admin/clientes/${cliente.idPersona}/editar`} className="boton-secundario">Editar</Link>
                    <button type="button" className="boton-peligro" onClick={() => eliminar(cliente)}>Eliminar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default ClientesPage;
