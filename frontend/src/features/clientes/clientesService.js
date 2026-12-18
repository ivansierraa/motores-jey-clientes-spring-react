/**
 * Funciones que llaman a los endpoints /api/clientes del backend.
 * Cada una devuelve directamente los datos (response.data).
 */
import clienteHttp from '../../api/clienteHttp.js';

const RUTA = '/clientes';

/** GET /api/clientes o /api/clientes?texto=... */
export async function listarClientes(texto = '') {
  const respuesta = await clienteHttp.get(RUTA, { params: texto ? { texto } : {} });
  return respuesta.data;
}

/** GET /api/clientes/{id} */
export async function obtenerCliente(id) {
  const respuesta = await clienteHttp.get(`${RUTA}/${id}`);
  return respuesta.data;
}

/** POST /api/clientes */
export async function registrarCliente(cliente) {
  const respuesta = await clienteHttp.post(RUTA, cliente);
  return respuesta.data;
}

/** PUT /api/clientes/{id} */
export async function actualizarCliente(id, cliente) {
  const respuesta = await clienteHttp.put(`${RUTA}/${id}`, cliente);
  return respuesta.data;
}

/** DELETE /api/clientes/{id} */
export async function eliminarCliente(id) {
  await clienteHttp.delete(`${RUTA}/${id}`);
}
