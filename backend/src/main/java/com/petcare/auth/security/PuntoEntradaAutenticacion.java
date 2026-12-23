package com.petcare.auth.security;

import java.io.IOException;
import java.util.Map;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class PuntoEntradaAutenticacion implements AuthenticationEntryPoint {

	private static final String MENSAJE_NO_AUTENTICADO = "No autenticado";

	private final ObjectMapper objectMapper;

	public PuntoEntradaAutenticacion(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException excepcion) throws IOException {
		escribirError(response, HttpServletResponse.SC_UNAUTHORIZED, MENSAJE_NO_AUTENTICADO);
	}

	public void escribirErrorInterno(HttpServletResponse response) throws IOException {
		escribirError(
				response,
				HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
				"Error interno del servidor.");
	}

	private void escribirError(HttpServletResponse response, int estado, String mensaje)
			throws IOException {
		response.setStatus(estado);
		response.setContentType("application/json");
		objectMapper.writeValue(
				response.getOutputStream(),
				Map.of("error", mensaje));
	}
}
