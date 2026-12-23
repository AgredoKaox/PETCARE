import {
  actualizarMascota,
  obtenerCatalogoEspecies,
  registrarMascota
} from '../services/mascotas.js';
import {
  borrarToken
} from '../services/sesion.js';

const TEXTOS = {
  guardar: 'Guardar',
  cancelar: 'Cancelar',
  etiquetas: {
    nombre: 'Nombre',
    especie: 'Especie',
    raza: 'Raza',
    fechaNacimiento: 'Fecha de nacimiento',
    peso: 'Peso',
    sexo: 'Sexo',
    color: 'Color',
    microchip: 'Microchip',
    fotoPerfilUrl: 'Foto de perfil'
  }
};

export async function inicializarFormularioMascota(contenedor, opciones) {
  if (!contenedor) {
    return;
  }

  const {
    token,
    mascota,
    alGuardar,
    alCancelar
  } = opciones;

  contenedor.innerHTML = `
    <form class="formulario-mascota" data-formulario-mascota-form>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.nombre}</span>
        <input name="nombre" required>
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.especie}</span>
        <select name="especieId" required data-formulario-especie></select>
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.raza}</span>
        <select name="razaId" data-formulario-raza></select>
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.fechaNacimiento}</span>
        <input name="fechaNacimiento" type="date">
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.peso}</span>
        <input name="pesoKg" type="number" step="0.01" min="0">
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.sexo}</span>
        <select name="sexo" required>
          <option value="macho">macho</option>
          <option value="hembra">hembra</option>
          <option value="desconocido">desconocido</option>
        </select>
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.color}</span>
        <input name="color">
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.microchip}</span>
        <input name="microchip">
      </label>
      <label class="formulario-mascota__campo">
        <span>${TEXTOS.etiquetas.fotoPerfilUrl}</span>
        <input name="fotoPerfilUrl">
      </label>
      <p data-formulario-error role="alert" hidden></p>
      <div class="formulario-mascota__acciones">
        <button type="submit">${TEXTOS.guardar}</button>
        <button type="button" data-formulario-cancelar>
          ${TEXTOS.cancelar}
        </button>
      </div>
    </form>
  `;

  const formulario = contenedor.querySelector('[data-formulario-mascota-form]');
  const especie = formulario.elements.especieId;
  const raza = formulario.elements.razaId;
  const error = contenedor.querySelector('[data-formulario-error]');
  const botonCancelar = contenedor.querySelector('[data-formulario-cancelar]');

  botonCancelar.addEventListener('click', alCancelar);

  try {
    const especies = await obtenerCatalogoEspecies(token);
    llenarEspecies(especie, raza, especies);
  } catch (errorSolicitud) {
    manejarError(errorSolicitud, error);
    return;
  }

  if (mascota) {
    cargarDatos(formulario, mascota);
    actualizarRazas(especie, raza, mascota.especieId);
    raza.value = mascota.razaId == null ? '' : String(mascota.razaId);
  }

  especie.addEventListener('change', () => {
    actualizarRazas(especie, raza, Number(especie.value));
  });

  formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const datos = leerDatos(formulario);
    try {
      if (mascota) {
        await actualizarMascota(token, mascota.id, datos);
      } else {
        await registrarMascota(token, datos);
      }
      await alGuardar();
    } catch (errorSolicitud) {
      manejarError(errorSolicitud, error);
    }
  });
}

function llenarEspecies(especie, raza, especies) {
  especie.replaceChildren();
  raza.replaceChildren();

  const opcionVacia = document.createElement('option');
  opcionVacia.value = '';
  especie.append(opcionVacia);

  especies.forEach((catalogo) => {
    const opcion = document.createElement('option');
    opcion.value = String(catalogo.id);
    opcion.textContent = catalogo.nombre;
    opcion.dataset.razas = JSON.stringify(catalogo.razas);
    especie.append(opcion);
  });
}

function actualizarRazas(especie, raza, especieId) {
  raza.replaceChildren();
  const opcionVacia = document.createElement('option');
  opcionVacia.value = '';
  raza.append(opcionVacia);

  const opcionEspecie = Array.from(especie.options)
    .find((opcion) => Number(opcion.value) === especieId);
  if (!opcionEspecie) {
    return;
  }

  const razas = JSON.parse(opcionEspecie.dataset.razas || '[]');
  razas.forEach((catalogo) => {
    const opcion = document.createElement('option');
    opcion.value = String(catalogo.id);
    opcion.textContent = catalogo.nombre;
    raza.append(opcion);
  });
}

function cargarDatos(formulario, mascota) {
  formulario.elements.nombre.value = mascota.nombre || '';
  formulario.elements.especieId.value = String(mascota.especieId);
  formulario.elements.fechaNacimiento.value = mascota.fechaNacimiento || '';
  formulario.elements.pesoKg.value = mascota.pesoKg == null
    ? ''
    : String(mascota.pesoKg);
  formulario.elements.sexo.value = mascota.sexo || 'desconocido';
  formulario.elements.color.value = mascota.color || '';
  formulario.elements.microchip.value = mascota.microchip || '';
  formulario.elements.fotoPerfilUrl.value = mascota.fotoPerfilUrl || '';
}

function leerDatos(formulario) {
  const peso = formulario.elements.pesoKg.value;
  return {
    nombre: formulario.elements.nombre.value,
    especieId: Number(formulario.elements.especieId.value),
    razaId: formulario.elements.razaId.value
      ? Number(formulario.elements.razaId.value)
      : null,
    fechaNacimiento: formulario.elements.fechaNacimiento.value || null,
    pesoKg: peso === '' ? null : Number(peso),
    sexo: formulario.elements.sexo.value,
    color: formulario.elements.color.value || null,
    microchip: formulario.elements.microchip.value || null,
    fotoPerfilUrl: formulario.elements.fotoPerfilUrl.value || null
  };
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
