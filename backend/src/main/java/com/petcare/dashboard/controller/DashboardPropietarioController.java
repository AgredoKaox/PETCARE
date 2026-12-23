package com.petcare.dashboard.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.dashboard.dto.DashboardPropietarioDto;
import com.petcare.dashboard.service.ObtenerDashboardPropietarioService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardPropietarioController {

	private final ObtenerDashboardPropietarioService obtenerDashboardPropietarioService;

	public DashboardPropietarioController(
			ObtenerDashboardPropietarioService obtenerDashboardPropietarioService) {
		this.obtenerDashboardPropietarioService = obtenerDashboardPropietarioService;
	}

	@GetMapping("/propietario")
	@PreAuthorize("hasAuthority('PERM_dashboard.ver_propio')")
	public DashboardPropietarioDto obtener(
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return obtenerDashboardPropietarioService.obtener(sesionActual.usuarioId());
	}
}
