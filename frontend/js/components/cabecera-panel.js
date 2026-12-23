import {
  cerrarSesion
} from '../api/autenticacion.js';
import {
  borrarToken,
  obtenerToken
} from '../services/sesion.js';

function obtenerIniciales(nombre) {
  return nombre
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((parte) => parte.charAt(0).toUpperCase())
    .join('');
}

export function inicializarCabeceraPanel(cabecera, datos) {
  if (!cabecera) {
    return;
  }

  const nombre = cabecera.querySelector('[data-cabecera-nombre]');
  const rol = cabecera.querySelector('[data-cabecera-rol]');
  const avatar = cabecera.querySelector('[data-cabecera-avatar]');
  const boton = cabecera.querySelector('[data-cerrar-sesion]');

  nombre.textContent = datos.nombre;
  rol.textContent = datos.rol;
  avatar.textContent = obtenerIniciales(datos.nombre);

  boton.addEventListener('click', async () => {
    const token = obtenerToken();

    if (!token) {
      window.location.replace('../index.html');
      return;
    }

    try {
      await cerrarSesion(token);
    } finally {
      borrarToken();
      window.location.replace('../index.html');
    }
  });
}
