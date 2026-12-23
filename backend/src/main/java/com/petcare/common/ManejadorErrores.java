package com.petcare.common;

import java.sql.SQLException;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.petcare.common.excepciones.NoAutenticadoException;
import com.petcare.common.excepciones.RecursoNoEncontradoException;
import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.common.excepciones.SinPermisoException;

@RestControllerAdvice
public class ManejadorErrores {

	private static final Logger LOGGER = LoggerFactory.getLogger(ManejadorErrores.class);
	private static final String MENSAJE_ERROR_INTERNO = "Error interno del servidor";
	private static final String MENSAJE_SIN_PERMISO =
			"No tienes permiso para esta acción";
	private static final String MENSAJE_RECURSO_EXISTENTE = "El recurso ya existe.";

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Map<String, String>> manejarRecursoNoEncontrado(
			RecursoNoEncontradoException excepcion) {
		return responder(HttpStatus.NOT_FOUND, excepcion.getMessage());
	}

	@ExceptionHandler(ReglaNegocioException.class)
	public ResponseEntity<Map<String, String>> manejarReglaNegocio(ReglaNegocioException excepcion) {
		return responder(
				HttpStatus.valueOf(excepcion.getCodigoEstado()),
				excepcion.getMessage());
	}

	@ExceptionHandler(NoAutenticadoException.class)
	public ResponseEntity<Map<String, String>> manejarNoAutenticado(NoAutenticadoException excepcion) {
		return responder(HttpStatus.UNAUTHORIZED, excepcion.getMessage());
	}

	@ExceptionHandler(SinPermisoException.class)
	public ResponseEntity<Map<String, String>> manejarSinPermiso(SinPermisoException excepcion) {
		return responder(HttpStatus.FORBIDDEN, excepcion.getMessage());
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Map<String, String>> manejarAccesoDenegado(
			AccessDeniedException excepcion) {
		return responder(HttpStatus.FORBIDDEN, MENSAJE_SIN_PERMISO);
	}

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<Map<String, String>> manejarErrorDatos(DataAccessException excepcion) {
		SQLException sqlException = buscarSqlException(excepcion);
		if (sqlException != null && "45000".equals(sqlException.getSQLState())) {
			LOGGER.error("Error de regla de negocio en la base de datos", excepcion);
			return responder(HttpStatus.UNPROCESSABLE_CONTENT, sqlException.getMessage());
		}
		if (sqlException != null && "23000".equals(sqlException.getSQLState())) {
			LOGGER.error("Error de integridad de datos", excepcion);
			return responder(HttpStatus.CONFLICT, MENSAJE_RECURSO_EXISTENTE);
		}

		LOGGER.error("Error de acceso a datos", excepcion);
		return responder(HttpStatus.INTERNAL_SERVER_ERROR, MENSAJE_ERROR_INTERNO);
	}

	private SQLException buscarSqlException(Throwable excepcion) {
		Throwable causa = excepcion;
		while (causa != null) {
			if (causa instanceof SQLException sqlException) {
				return sqlException;
			}
			causa = causa.getCause();
		}
		return null;
	}

	private ResponseEntity<Map<String, String>> responder(HttpStatus estado, String mensaje) {
		return ResponseEntity.status(estado).body(Map.of("error", mensaje));
	}
}
