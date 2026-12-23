package com.petcare.dashboard.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.common.ManejadorErrores;
import com.petcare.dashboard.dto.DashboardPropietarioDto;
import com.petcare.dashboard.service.ObtenerDashboardPropietarioService;

class DashboardPropietarioControllerTest {

	private ObtenerDashboardPropietarioService service;
	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		service = org.mockito.Mockito.mock(ObtenerDashboardPropietarioService.class);
		DashboardPropietarioController controller =
				new DashboardPropietarioController(service);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
				.setControllerAdvice(new ManejadorErrores())
				.build();
		establecerSesion();
	}

	@AfterEach
	void limpiarContexto() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void devuelveLosSeisKpis() throws Exception {
		when(service.obtener(1L)).thenReturn(new DashboardPropietarioDto(
				1L, 2L, 3L, 4L, 5L, 6L));

		mockMvc.perform(get("/api/dashboard/propietario"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalMascotas").value(1))
				.andExpect(jsonPath("$.citasProximas7d").value(2))
				.andExpect(jsonPath("$.vacunasPendientes30d").value(3))
				.andExpect(jsonPath("$.vacunasVencidas").value(4))
				.andExpect(jsonPath("$.tratamientosActivos").value(5))
				.andExpect(jsonPath("$.alertasPendientes").value(6));

		verify(service).obtener(1L);
	}

	@Test
	void devuelve403ConMensajeGenerico() throws Exception {
		when(service.obtener(1L)).thenThrow(new AccessDeniedException("detalle"));

		mockMvc.perform(get("/api/dashboard/propietario"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error")
						.value("No tienes permiso para esta acción"));
	}

	@Test
	void devuelve500SinDetalleTecnico() throws Exception {
		when(service.obtener(1L))
				.thenThrow(new DataAccessResourceFailureException("detalle técnico"));

		mockMvc.perform(get("/api/dashboard/propietario"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.error")
						.value("Error interno del servidor"));
	}

	private void establecerSesion() {
		SesionAutenticadaDto sesion = new SesionAutenticadaDto(
				9L,
				1L,
				"laura.gomez@example.test",
				"Laura Gómez",
				"Usuario",
				List.of("dashboard.ver_propio"));
		SecurityContext contexto = SecurityContextHolder.createEmptyContext();
		contexto.setAuthentication(
				new UsernamePasswordAuthenticationToken(sesion, null, List.of()));
		SecurityContextHolder.setContext(contexto);
	}
}
