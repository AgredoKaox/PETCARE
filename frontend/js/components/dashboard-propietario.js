import {
  obtenerDashboardPropietario
} from '../services/dashboard.js';

const TEXTOS = {
  carga: 'Cargando tu resumen…',
  error: 'No pudimos cargar tu resumen. Intenta de nuevo.',
  aviso: 'Datos de demostración',
  etiquetas: {
    totalMascotas: 'Mascotas',
    citasProximas7d: 'Citas próximas (7 días)',
    vacunasPendientes30d: 'Vacunas por vencer (30 días)',
    vacunasVencidas: 'Vacunas vencidas',
    tratamientosActivos: 'Tratamientos activos',
    alertasPendientes: 'Alertas pendientes'
  }
};

const listenersDashboard = new WeakMap();

export async function inicializarDashboardPropietario(contenedor, token) {
  if (!contenedor) {
    return;
  }

  const carga = contenedor.querySelector('[data-dashboard-carga]');
  const error = contenedor.querySelector('[data-dashboard-error]');
  const datos = contenedor.querySelector('[data-dashboard-datos]');
  const aviso = contenedor.querySelector('[data-dashboard-aviso]');

  carga.textContent = TEXTOS.carga;
  error.textContent = TEXTOS.error;
  aviso.textContent = TEXTOS.aviso;

  Object.entries(TEXTOS.etiquetas).forEach(([clave, texto]) => {
    const etiqueta = contenedor.querySelector(
      `[data-dashboard-etiqueta="${clave}"]`);
    etiqueta.textContent = texto;
  });

  if (!listenersDashboard.has(contenedor)) {
    const listener = () => {
      actualizarDashboard(contenedor, token);
    };
    window.addEventListener('mascotas-cambiadas', listener);
    listenersDashboard.set(contenedor, listener);
  }

  await actualizarDashboard(contenedor, token);
}

async function actualizarDashboard(contenedor, token) {
  const carga = contenedor.querySelector('[data-dashboard-carga]');
  const error = contenedor.querySelector('[data-dashboard-error]');
  const datos = contenedor.querySelector('[data-dashboard-datos]');

  carga.hidden = false;
  error.hidden = true;
  datos.hidden = true;

  try {
    const resumen = await obtenerDashboardPropietario(token);
    Object.keys(TEXTOS.etiquetas).forEach((clave) => {
      const valor = contenedor.querySelector(
        `[data-dashboard-valor="${clave}"]`);
      valor.textContent = resumen[clave];
    });
    datos.hidden = false;
  } catch (errorSolicitud) {
    error.hidden = false;
  } finally {
    carga.hidden = true;
  }
}
