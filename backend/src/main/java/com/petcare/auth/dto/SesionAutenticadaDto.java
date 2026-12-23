package com.petcare.auth.dto;

import java.util.List;

public record SesionAutenticadaDto(
		Long sesionId,
		Long usuarioId,
		String correo,
		String nombreCompleto,
		String rol,
		List<String> permisos) {

	public SesionAutenticadaDto {
		permisos = List.copyOf(permisos);
	}
}
