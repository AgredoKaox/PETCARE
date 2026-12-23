const BASE_URL = 'http://localhost:8080';

function crearErrorApi(status, codigo) {
  const error = new Error(codigo);
  error.status = status;
  error.codigo = codigo;
  return error;
}

async function leerRespuesta(response) {
  const contentType = response.headers.get('content-type') || '';
  if (!contentType.includes('application/json')) {
    return null;
  }

  try {
    return await response.json();
  } catch (error) {
    throw crearErrorApi(response.status, 'RESPUESTA_INVALIDA');
  }
}

async function solicitar(ruta, opciones) {
  let response;

  try {
    response = await fetch(BASE_URL + ruta, opciones);
  } catch (error) {
    if (error instanceof TypeError) {
      throw crearErrorApi(0, 'SIN_CONEXION');
    }
    throw error;
  }

  const cuerpo = await leerRespuesta(response);

  if (!response.ok) {
    throw crearErrorApi(response.status, cuerpo && cuerpo.error ? 'ERROR_API' : 'ERROR_API');
  }

  return cuerpo;
}

export async function iniciarSesion(correo, password) {
  return solicitar('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ correo, password })
  });
}

export async function obtenerSesion(token) {
  return solicitar('/api/auth/sesion', {
    method: 'GET',
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}

export async function cerrarSesion(token) {
  return solicitar('/api/auth/logout', {
    method: 'POST',
    headers: {
      Authorization: 'Bearer ' + token
    }
  });
}
