import {
  crearMascota,
  editarMascota,
  eliminarMascota,
  listarEspecies,
  listarMascotas,
  obtenerMascota
} from '../api/mascotas.js';

export async function obtenerMascotas(token) {
  return listarMascotas(token);
}

export async function obtenerMascotaPorId(token, id) {
  return obtenerMascota(token, id);
}

export async function registrarMascota(token, datos) {
  return crearMascota(token, datos);
}

export async function actualizarMascota(token, id, datos) {
  return editarMascota(token, id, datos);
}

export async function borrarMascota(token, id) {
  return eliminarMascota(token, id);
}

export async function obtenerCatalogoEspecies(token) {
  return listarEspecies(token);
}
