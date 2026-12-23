package com.petcare.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.service.ValidarTokenService;

class FiltroAutenticacionBearerTest {

	@AfterEach
	void limpiarContexto() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void cargaSesionYPermisosEnContexto() throws Exception {
		ValidarTokenService validarTokenService = mock(ValidarTokenService.class);
		PuntoEntradaAutenticacion puntoEntrada = mock(PuntoEntradaAutenticacion.class);
		FiltroAutenticacionBearer filtro = new FiltroAutenticacionBearer(
				validarTokenService, puntoEntrada);
		SesionAutenticadaDto sesion = new SesionAutenticadaDto(
				9L,
				1L,
				"ana@example.com",
				"Ana",
				"Usuario",
				List.of("mascotas:leer"));
		when(validarTokenService.validar("token-opaco")).thenReturn(sesion);
		MockHttpServletRequest request = new MockHttpServletRequest(
				"GET", "/api/auth/sesion");
		request.addHeader("Authorization", "Bearer token-opaco");
		MockHttpServletResponse response = new MockHttpServletResponse();

		filtro.doFilter(request, response, new MockFilterChain());

		verify(validarTokenService).validar("token-opaco");
		assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
				.isEqualTo(sesion);
		assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
				.extracting("authority")
				.containsExactly("PERM_mascotas:leer");
	}
}
