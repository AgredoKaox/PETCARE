package com.petcare.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.petcare.common.excepciones.ReglaNegocioException;

class ManejadorErroresTest {

	private final ManejadorErrores manejadorErrores = new ManejadorErrores();

	@Test
	void reglaNegocioExistenteSigueDevolviendo422() {
		ResponseEntity<?> respuesta = manejadorErrores.manejarReglaNegocio(
				new ReglaNegocioException("Regla inválida"));

		assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(respuesta.getBody())
				.isEqualTo(java.util.Map.of("error", "Regla inválida"));
	}

	@Test
	void reglaNegocioConEstado409Devuelve409() {
		ResponseEntity<?> respuesta = manejadorErrores.manejarReglaNegocio(
				new ReglaNegocioException("Duplicado", 409));

		assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(respuesta.getBody())
				.isEqualTo(java.util.Map.of("error", "Duplicado"));
	}

	@Test
	void traduceSqlState45000A422ConMensajeDeNegocio() {
		SQLException sqlException = new SQLException("La regla de negocio falló", "45000");
		DataAccessResourceFailureException excepcion =
				new DataAccessResourceFailureException("Error de datos", sqlException);

		ResponseEntity<?> respuesta = manejadorErrores.manejarErrorDatos(excepcion);

		assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(respuesta.getBody()).isEqualTo(java.util.Map.of("error", "La regla de negocio falló"));
	}

	@Test
	void traduceSqlState23000A409ConMensajeGenerico() {
		SQLException sqlException = new SQLException("Duplicado", "23000");
		DataAccessResourceFailureException excepcion =
				new DataAccessResourceFailureException("Error de datos", sqlException);

		ResponseEntity<?> respuesta = manejadorErrores.manejarErrorDatos(excepcion);

		assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
		assertThat(respuesta.getBody()).isEqualTo(java.util.Map.of("error", "El recurso ya existe."));
	}
}
