import {
  borrarMascota,
  obtenerMascotaPorId,
  obtenerMascotas
} from '../services/mascotas.js';
import {
  borrarToken
} from '../services/sesion.js';
import {
  inicializarFormularioMascota
} from './formulario-mascota.js';
import {
  confirmarEliminacion
} from './confirmacion-eliminacion.js';

const TEXTOS = {
  titulo: 'Mascotas',
  crear: 'Crear mascota',
  cargar: 'Cargando',
  vacio: 'No hay mascotas',
  editar: 'Editar',
  eliminar: 'Eliminar'
};

export async function inicializarMascotas(contenedor, token) {
  if (!contenedor) {
    return;
  }

  contenedor.innerHTML = `
    <section class="mascotas" data-mascotas>
      <header class="mascotas__cabecera">
        <h2 class="mascotas__titulo">${TEXTOS.titulo}</h2>
        <button class="mascotas__boton" type="button" data-mascotas-crear>
          ${TEXTOS.crear}
        </button>
      </header>
      <p class="mascotas__estado" data-mascotas-cargando hidden>
        ${TEXTOS.cargar}
      </p>
      <p class="mascotas__estado" data-mascotas-vacio hidden>
        ${TEXTOS.vacio}
      </p>
      <p class="mascotas__estado" data-mascotas-error role="alert" hidden></p>
      <div class="mascotas__lista" data-mascotas-lista hidden></div>
      <div data-formulario-mascota hidden></div>
    </section>
  `;

  const cargando = contenedor.querySelector('[data-mascotas-cargando]');
  const vacio = contenedor.querySelector('[data-mascotas-vacio]');
  const error = contenedor.querySelector('[data-mascotas-error]');
  const lista = contenedor.querySelector('[data-mascotas-lista]');
  const formulario = contenedor.querySelector('[data-formulario-mascota]');
  const botonCrear = contenedor.querySelector('[data-mascotas-crear]');

  botonCrear.addEventListener('click', () => {
    abrirFormulario(null);
  });

  async function cargarMascotas() {
    mostrarEstado(cargando, vacio, error, lista, true);
    try {
      const mascotas = await obtenerMascotas(token);
      renderizarMascotas(mascotas);
    } catch (errorSolicitud) {
      cargando.hidden = true;
      if (errorSolicitud.status === 403) {
        contenedor.hidden = true;
        return;
      }
      manejarError(errorSolicitud, error);
    }
  }

  async function abrirFormulario(mascota) {
    let mascotaActual = mascota;
    if (mascota && !mascota.especieId) {
      try {
        mascotaActual = await obtenerMascotaPorId(token, mascota.id);
      } catch (errorSolicitud) {
        manejarError(errorSolicitud, error);
        return;
      }
    }

    formulario.hidden = false;
    await inicializarFormularioMascota(formulario, {
      token,
      mascota: mascotaActual,
      alGuardar: async () => {
        formulario.hidden = true;
        await cargarMascotas();
        window.dispatchEvent(new CustomEvent('mascotas-cambiadas'));
      },
      alCancelar: () => {
        formulario.hidden = true;
      }
    });
  }

  async function eliminar(mascota) {
    const confirmado = await confirmarEliminacion(mascota);
    if (!confirmado) {
      return;
    }

    try {
      await borrarMascota(token, mascota.id);
      await cargarMascotas();
      window.dispatchEvent(new CustomEvent('mascotas-cambiadas'));
    } catch (errorSolicitud) {
      manejarError(errorSolicitud, error);
    }
  }

  function renderizarMascotas(mascotas) {
    lista.replaceChildren();
    if (!mascotas.length) {
      mostrarEstado(cargando, vacio, error, lista, false, true);
      return;
    }

    mascotas.forEach((mascota) => {
      const tarjeta = document.createElement('article');
      tarjeta.className = 'mascotas__tarjeta';

      const nombre = document.createElement('h3');
      nombre.className = 'mascotas__nombre';
      nombre.textContent = mascota.nombre;

      const especie = document.createElement('p');
      especie.className = 'mascotas__dato';
      especie.textContent = mascota.especie;

      const raza = document.createElement('p');
      raza.className = 'mascotas__dato';
      raza.textContent = mascota.raza || '';

      const acciones = document.createElement('div');
      acciones.className = 'mascotas__acciones';

      const botonEditar = document.createElement('button');
      botonEditar.className = 'mascotas__boton';
      botonEditar.type = 'button';
      botonEditar.textContent = TEXTOS.editar;
      botonEditar.addEventListener('click', () => {
        abrirFormulario(mascota);
      });

      const botonEliminar = document.createElement('button');
      botonEliminar.className = 'mascotas__boton mascotas__boton--eliminar';
      botonEliminar.type = 'button';
      botonEliminar.textContent = TEXTOS.eliminar;
      botonEliminar.addEventListener('click', () => {
        eliminar(mascota);
      });

      acciones.append(botonEditar, botonEliminar);
      tarjeta.append(nombre, especie, raza, acciones);
      lista.append(tarjeta);
    });

    mostrarEstado(cargando, vacio, error, lista, false, false, true);
  }

  await cargarMascotas();
}

function mostrarEstado(
  cargando,
  vacio,
  error,
  lista,
  cargandoActivo,
  vacioActivo = false,
  listaActiva = false) {
  cargando.hidden = !cargandoActivo;
  vacio.hidden = !vacioActivo;
  error.hidden = true;
  lista.hidden = !listaActiva;
}

function manejarError(errorSolicitud, elementoError) {
  if (errorSolicitud.status === 401) {
    borrarToken();
    window.location.replace('../index.html');
    return;
  }

  elementoError.textContent = errorSolicitud.mensaje || '';
  elementoError.hidden = false;
}
