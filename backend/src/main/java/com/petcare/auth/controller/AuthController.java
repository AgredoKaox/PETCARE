package com.petcare.auth.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petcare.auth.dto.DatosConexion;
import com.petcare.auth.dto.LoginRequest;
import com.petcare.auth.dto.LoginResponse;
import com.petcare.auth.dto.LogoutResponse;
import com.petcare.auth.dto.SesionActualResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.service.CerrarSesionService;
import com.petcare.auth.service.IniciarSesionService;
import com.petcare.auth.service.ObtenerSesionActualService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final int MAX_LONGITUD_DISPOSITIVO = 150;

	private final IniciarSesionService iniciarSesionService;
	private final CerrarSesionService cerrarSesionService;
	private final ObtenerSesionActualService obtenerSesionActualService;

	public AuthController(IniciarSesionService iniciarSesionService,
			CerrarSesionService cerrarSesionService,
			ObtenerSesionActualService obtenerSesionActualService) {
		this.iniciarSesionService = iniciarSesionService;
		this.cerrarSesionService = cerrarSesionService;
		this.obtenerSesionActualService = obtenerSesionActualService;
	}

	@PostMapping("/login")
	public LoginResponse iniciarSesion(
			@RequestBody LoginRequest solicitud,
			HttpServletRequest request) {
		DatosConexion datosConexion = extraerDatosConexion(request);
		return iniciarSesionService.iniciar(solicitud, datosConexion);
	}

	@PostMapping("/logout")
	@PreAuthorize("isAuthenticated()")
	public LogoutResponse cerrarSesion(
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return cerrarSesionService.cerrar(sesionActual);
	}

	@GetMapping("/sesion")
	@PreAuthorize("isAuthenticated()")
	public SesionActualResponse obtenerSesionActual(
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return obtenerSesionActualService.obtener(sesionActual);
	}

	private DatosConexion extraerDatosConexion(HttpServletRequest request) {
		String dispositivo = request.getHeader("User-Agent");
		if (dispositivo != null && dispositivo.length() > MAX_LONGITUD_DISPOSITIVO) {
			dispositivo = dispositivo.substring(0, MAX_LONGITUD_DISPOSITIVO);
		}
		return new DatosConexion(request.getRemoteAddr(), dispositivo);
	}
}
