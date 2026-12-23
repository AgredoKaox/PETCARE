package com.petcare.auth.dto;

import java.util.List;

public record SesionActualResponse(
		UsuarioSesionResponse usuario,
		String rol,
		List<String> permisos) {

	public SesionActualResponse {
		permisos = List.copyOf(permisos);
	}
}
