import {
  obtenerSesion
} from '../api/autenticacion.js';

const CLAVE_TOKEN = 'petcare.token';

export function guardarToken(token) {
  window.sessionStorage.setItem(CLAVE_TOKEN, token);
}

export function obtenerToken() {
  return window.sessionStorage.getItem(CLAVE_TOKEN);
}

export function borrarToken() {
  window.sessionStorage.removeItem(CLAVE_TOKEN);
}

export async function obtenerSesionActual(token) {
  return obtenerSesion(token);
}
