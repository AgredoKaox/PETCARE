import {
  iniciarSesion
} from '../api/autenticacion.js';
import {
  guardarToken
} from '../services/sesion.js';
import {
  obtenerMensajeError
} from '../utils/mensajes.js';

function mostrarErrorCampo(formulario, campo, mensaje) {
  const error = formulario.querySelector('[data-error-campo="' + campo.name + '"]');
  campo.setAttribute('aria-invalid', 'true');
  campo.classList.add('formulario-login__entrada--error');

  if (error) {
    error.textContent = mensaje;
    error.hidden = false;
  }
}

function limpiarErrorCampo(formulario, campo) {
  const error = formulario.querySelector('[data-error-campo="' + campo.name + '"]');
  campo.removeAttribute('aria-invalid');
  campo.classList.remove('formulario-login__entrada--error');

  if (error) {
    error.textContent = '';
    error.hidden = true;
  }
}

function validarFormulario(formulario) {
  let primerCampoInvalido = null;

  formulario.querySelectorAll('[required]').forEach((campo) => {
    const vacio = !campo.value.trim();
    const correoInvalido = campo.type === 'email' && !campo.validity.valid;

    if (vacio || correoInvalido) {
      mostrarErrorCampo(
        formulario,
        campo,
        vacio ? 'Este campo es obligatorio' : 'Ingresa un correo electrónico válido'
      );
      primerCampoInvalido = primerCampoInvalido || campo;
    } else {
      limpiarErrorCampo(formulario, campo);
    }
  });

  return primerCampoInvalido;
}

function configurarAlternarContrasena(formulario) {
  const boton = formulario.querySelector('[data-alternar-contrasena]');
  const entrada = formulario.querySelector('[name="password"]');

  if (!boton || !entrada) {
    return;
  }

  boton.addEventListener('click', () => {
    const visible = entrada.type === 'text';
    const iconoVisible = boton.querySelector('[data-icono-visible]');
    const iconoOculto = boton.querySelector('[data-icono-oculto]');

    entrada.type = visible ? 'password' : 'text';
    boton.setAttribute('aria-pressed', visible ? 'false' : 'true');
    boton.setAttribute('aria-label', visible ? 'Mostrar contraseña' : 'Ocultar contraseña');

    if (iconoVisible && iconoOculto) {
      iconoVisible.hidden = !visible;
      iconoOculto.hidden = visible;
    }
  });
}

export function inicializarFormularioLogin(formulario) {
  if (!formulario) {
    return;
  }

  const mensaje = formulario.querySelector('[data-mensaje-login]');
  const boton = formulario.querySelector('[type="submit"]');

  formulario.querySelectorAll('[required]').forEach((campo) => {
    campo.addEventListener('input', () => limpiarErrorCampo(formulario, campo));
  });

  configurarAlternarContrasena(formulario);

  formulario.addEventListener('submit', async (event) => {
    event.preventDefault();
    const primerCampoInvalido = validarFormulario(formulario);

    if (primerCampoInvalido) {
      primerCampoInvalido.focus();
      return;
    }

    const correo = formulario.elements.correo.value.trim();
    const password = formulario.elements.password.value;

    boton.disabled = true;
    mensaje.hidden = true;

    try {
      const respuesta = await iniciarSesion(correo, password);
      guardarToken(respuesta.token);
      window.location.assign('./pages/panel.html');
    } catch (error) {
      mensaje.textContent = obtenerMensajeError(error);
      mensaje.hidden = false;
      boton.disabled = false;
    }
  });
}

const formulario = document.querySelector('[data-formulario-login] .formulario-login__formulario');
inicializarFormularioLogin(formulario);
