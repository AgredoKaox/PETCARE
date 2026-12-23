package com.petcare.catalogos.dto;

import java.util.List;

public record EspecieCatalogoDto(
		int id,
		String nombre,
		List<RazaCatalogoDto> razas) {

	public EspecieCatalogoDto {
		razas = List.copyOf(razas);
	}
}
