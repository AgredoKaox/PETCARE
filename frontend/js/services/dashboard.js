import {
  obtenerDashboard
} from '../api/dashboard.js';

export async function obtenerDashboardPropietario(token) {
  return obtenerDashboard(token);
}
