export function confirmarEliminacion(mascota) {
  return new Promise((resolver) => {
    const dialogo = document.createElement('dialog');
    dialogo.className = 'confirmacion-eliminacion';

    const contenido = document.createElement('div');
    contenido.className = 'confirmacion-eliminacion__dialogo';

    const nombre = document.createElement('p');
    nombre.className = 'confirmacion-eliminacion__texto';
    nombre.textContent = mascota.nombre;

    const acciones = document.createElement('div');
    acciones.className = 'confirmacion-eliminacion__acciones';

    const cancelar = document.createElement('button');
    cancelar.type = 'button';
    cancelar.className = 'confirmacion-eliminacion__boton';
    cancelar.textContent = 'Cancelar';

    const eliminar = document.createElement('button');
    eliminar.type = 'button';
    eliminar.className =
      'confirmacion-eliminacion__boton confirmacion-eliminacion__boton--peligro';
    eliminar.textContent = 'Eliminar';

    acciones.append(cancelar, eliminar);
    contenido.append(nombre, acciones);
    dialogo.append(contenido);
    document.body.append(dialogo);

    cancelar.addEventListener('click', () => {
      cerrar(false);
    });
    eliminar.addEventListener('click', () => {
      cerrar(true);
    });

    dialogo.addEventListener('cancel', (evento) => {
      evento.preventDefault();
      cerrar(false);
    });

    if (typeof dialogo.showModal === 'function') {
      dialogo.showModal();
    } else {
      dialogo.setAttribute('open', '');
    }

    function cerrar(confirmado) {
      dialogo.close();
      dialogo.remove();
      resolver(confirmado);
    }
  });
}
