package com.petcare.dashboard.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.petcare.dashboard.dto.DashboardPropietarioDto;
import com.petcare.dashboard.repository.DashboardUsuarioRepository;

@Service
public class ObtenerDashboardPropietarioService {

	private final DashboardUsuarioRepository dashboardUsuarioRepository;

	public ObtenerDashboardPropietarioService(
			DashboardUsuarioRepository dashboardUsuarioRepository) {
		this.dashboardUsuarioRepository = dashboardUsuarioRepository;
	}

	public DashboardPropietarioDto obtener(Long usuarioId) {
		Map<String, Object> fila = dashboardUsuarioRepository.buscarPorUsuarioId(usuarioId);
		return new DashboardPropietarioDto(
				obtenerLong(fila, "total_mascotas"),
				obtenerLong(fila, "citas_proximas_7d"),
				obtenerLong(fila, "vacunas_pendientes_30d"),
				obtenerLong(fila, "vacunas_vencidas"),
				obtenerLong(fila, "tratamientos_activos"),
				obtenerLong(fila, "alertas_pendientes"));
	}

	private long obtenerLong(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		if (valor instanceof Number numero) {
			return numero.longValue();
		}
		throw new IllegalStateException("Valor inválido en la vista dashboard");
	}
}
