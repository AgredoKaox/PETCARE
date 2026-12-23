const BASE_URL = 'http://localhost:8080';

function crearErrorApi(status, mensaje) {
  const error = new Error(mensaje || 'ERROR_API');
  error.status = status;
  error.mensaje = mensaje || null;
  return error;
}

async function leerRespuesta(response) {
  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get('content-type') || '';
  if (!contentType.includes('application/json')) {
    return null;
  }

  return response.json();
}

async function solicitar(ruta, opciones) {
  let response;

  try {
    response = await fetch(BASE_URL + ruta, opciones);
  } catch (error) {
    if (error instanceof TypeError) {
      throw crearErrorApi(0, null);
    }
    throw error;
  }

  const cuerpo = await leerRespuesta(response);
  if (!response.ok) {
    throw crearErrorApi(
      response.status,
      cuerpo && cuerpo.error ? cuerpo.error : null);
  }

  return cuerpo;
}

function crearCabeceras(token) {
  return {
    Authorization: 'Bearer ' + token
  };
}

export async function listarMascotas(token) {
  return solicitar('/api/mascotas', {
    method: 'GET',
    headers: crearCabeceras(token)
  });
}

export async function obtenerMascota(token, id) {
  return solicitar('/api/mascotas/' + id, {
    method: 'GET',
    headers: crearCabeceras(token)
  });
}

export async function crearMascota(token, datos) {
  return solicitar('/api/mascotas', {
    method: 'POST',
    headers: {
      ...crearCabeceras(token),
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(datos)
  });
}

export async function editarMascota(token, id, datos) {
  return solicitar('/api/mascotas/' + id, {
    method: 'PUT',
    headers: {
      ...crearCabeceras(token),
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(datos)
  });
}

export async function eliminarMascota(token, id) {
  return solicitar('/api/mascotas/' + id, {
    method: 'DELETE',
    headers: crearCabeceras(token)
  });
}

export async function listarEspecies(token) {
  return solicitar('/api/catalogos/especies', {
    method: 'GET',
    headers: crearCabeceras(token)
  });
}
