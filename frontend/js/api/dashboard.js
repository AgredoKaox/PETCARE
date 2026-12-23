const BASE_URL = 'http://localhost:8080';

function crearErrorApi(status) {
  const error = new Error('ERROR_API');
  error.status = status;
  return error;
}

async function leerRespuesta(response) {
  const contentType = response.headers.get('content-type') || '';
  if (!contentType.includes('application/json')) {
    return null;
  }

  return response.json();
}

export async function obtenerDashboard(token) {
  let response;

  try {
    response = await fetch(BASE_URL + '/api/dashboard/propietario', {
      method: 'GET',
      headers: {
        Authorization: 'Bearer ' + token
      }
    });
  } catch (error) {
    if (error instanceof TypeError) {
      throw crearErrorApi(0);
    }
    throw error;
  }

  const cuerpo = await leerRespuesta(response);
  if (!response.ok) {
    throw crearErrorApi(response.status);
  }

  return cuerpo;
}
