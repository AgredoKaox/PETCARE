export function obtenerMensajeError(error) {
  if (error && error.codigo === 'SIN_CONEXION') {
    return 'No hay conexión con el servidor';
  }

  if (error && error.status === 401) {
    return 'Correo o contraseña incorrectos';
  }

  if (error && error.status === 400) {
    return 'Revisa los datos ingresados';
  }

  return 'No se pudo completar la solicitud';
}
