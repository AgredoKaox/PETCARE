package com.petcare.mascotas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record MascotaResponse(
		Long id,
		String nombre,
		Integer especieId,
		Integer razaId,
		String especie,
		String raza,
		LocalDate fechaNacimiento,
		BigDecimal pesoKg,
		String sexo,
		String color,
		String microchip,
		String fotoPerfilUrl) {

	public static MascotaResponse desde(Map<String, Object> fila) {
		return new MascotaResponse(
				obtenerLong(fila, "id"),
				obtenerString(fila, "nombre"),
				obtenerInteger(fila, "especie_id"),
				obtenerInteger(fila, "raza_id"),
				obtenerString(fila, "especie"),
				obtenerString(fila, "raza"),
				obtenerLocalDate(fila, "fecha_nacimiento"),
				obtenerBigDecimal(fila, "peso_kg"),
				obtenerString(fila, "sexo"),
				obtenerString(fila, "color"),
				obtenerString(fila, "microchip"),
				obtenerString(fila, "foto_perfil_url"));
	}

	private static String obtenerString(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor == null ? null : valor.toString();
	}

	private static Long obtenerLong(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor instanceof Number numero ? numero.longValue() : null;
	}

	private static Integer obtenerInteger(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor instanceof Number numero ? numero.intValue() : null;
	}

	private static LocalDate obtenerLocalDate(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor instanceof LocalDate fecha ? fecha : null;
	}

	private static BigDecimal obtenerBigDecimal(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor instanceof BigDecimal decimal ? decimal : null;
	}
}
