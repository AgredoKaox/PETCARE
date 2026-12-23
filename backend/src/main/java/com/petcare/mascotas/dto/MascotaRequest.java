package com.petcare.mascotas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MascotaRequest(
		String nombre,
		Integer especieId,
		Integer razaId,
		LocalDate fechaNacimiento,
		BigDecimal pesoKg,
		String sexo,
		String color,
		String microchip,
		String fotoPerfilUrl) {

	public MascotaRequest conMicrochip(String microchipActual) {
		return new MascotaRequest(
				nombre,
				especieId,
				razaId,
				fechaNacimiento,
				pesoKg,
				sexo,
				color,
				microchipActual,
				fotoPerfilUrl);
	}

	public MascotaRequest conSexo(String sexoActual) {
		return new MascotaRequest(
				nombre,
				especieId,
				razaId,
				fechaNacimiento,
				pesoKg,
				sexoActual,
				color,
				microchip,
				fotoPerfilUrl);
	}

	public MascotaRequest conPeso(BigDecimal pesoActual) {
		return new MascotaRequest(
				nombre,
				especieId,
				razaId,
				fechaNacimiento,
				pesoActual,
				sexo,
				color,
				microchip,
				fotoPerfilUrl);
	}

	public MascotaRequest conFechaNacimiento(LocalDate fechaActual) {
		return new MascotaRequest(
				nombre,
				especieId,
				razaId,
				fechaActual,
				pesoKg,
				sexo,
				color,
				microchip,
				fotoPerfilUrl);
	}
}
