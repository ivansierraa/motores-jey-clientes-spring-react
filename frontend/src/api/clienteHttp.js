/**
 * Cliente HTTP compartido. Todas las peticiones a Spring Boot salen de aquí,
 * así la dirección del backend se escribe una sola vez.
 */
import axios from 'axios';

const clienteHttp = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

/**
 * Saca un mensaje legible de un error de Axios, usando el formato
 * ErrorRespuesta que devuelve el ManejadorGlobalExcepciones del backend.
 */
export function mensajeDeError(error) {
  if (error.response?.data?.mensaje) {
    return error.response.data.mensaje;
  }
  return 'No fue posible conectar con el servidor. ¿Está encendido Spring Boot?';
}

export default clienteHttp;