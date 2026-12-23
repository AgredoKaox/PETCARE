package com.petcare.dashboard.dto;

public record DashboardPropietarioDto(
		long totalMascotas,
		long citasProximas7d,
		long vacunasPendientes30d,
		long vacunasVencidas,
		long tratamientosActivos,
		long alertasPendientes) {
}
