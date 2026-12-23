package com.petcare.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.petcare.auth.dto.DatosConexion;
import com.petcare.auth.dto.LoginRequest;
import com.petcare.auth.dto.LoginResponse;
import com.petcare.auth.dto.LogoutResponse;
import com.petcare.auth.dto.SesionActualResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.dto.UsuarioSesionResponse;
import com.petcare.auth.service.CerrarSesionService;
import com.petcare.auth.service.IniciarSesionService;
import com.petcare.auth.service.ObtenerSesionActualService;

class AuthControllerTest {

	private IniciarSesionService iniciarSesionService;
	private CerrarSesionService cerrarSesionService;
	private ObtenerSesionActualService obtenerSesionActualService;
	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		iniciarSesionService = mock(IniciarSesionService.class);
		cerrarSesionService = mock(CerrarSesionService.class);
		obtenerSesionActualService = mock(ObtenerSesionActualService.class);
		AuthController controller = new AuthController(
				iniciarSesionService,
				cerrarSesionService,
				obtenerSesionActualService);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
				.build();
	}

	@AfterEach
	void limpiarContexto() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void loginDevuelveToken() throws Exception {
		when(iniciarSesionService.iniciar(any(LoginRequest.class), any(DatosConexion.class)))
				.thenReturn(new LoginResponse("token-opaco"));

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.header("User-Agent", "Prueba")
						.content("""
								{"correo":"ana@example.com","password":"Password1!"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("token-opaco"));

		verify(iniciarSesionService).iniciar(
				any(LoginRequest.class), any(DatosConexion.class));
	}

	@Test
	void logoutDevuelveConfirmacion() throws Exception {
		SesionAutenticadaDto sesion = crearSesion();
		establecerSesion(sesion);
		when(cerrarSesionService.cerrar(sesion))
				.thenReturn(new LogoutResponse("Sesión cerrada"));

		mockMvc.perform(post("/api/auth/logout"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mensaje").value("Sesión cerrada"));

		verify(cerrarSesionService).cerrar(sesion);
	}

	@Test
	void sesionDevuelveUsuarioRolYPermisos() throws Exception {
		SesionAutenticadaDto sesion = crearSesion();
		establecerSesion(sesion);
		when(obtenerSesionActualService.obtener(sesion))
				.thenReturn(new SesionActualResponse(
						new UsuarioSesionResponse(1L, "ana@example.com", "Ana"),
						"Usuario",
						List.of("mascotas:leer")));

		mockMvc.perform(get("/api/auth/sesion"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuario.id").value(1))
				.andExpect(jsonPath("$.usuario.correo").value("ana@example.com"))
				.andExpect(jsonPath("$.usuario.nombreCompleto").value("Ana"))
				.andExpect(jsonPath("$.rol").value("Usuario"))
				.andExpect(jsonPath("$.permisos[0]").value("mascotas:leer"));

		verify(obtenerSesionActualService).obtener(sesion);
	}

	private SesionAutenticadaDto crearSesion() {
		return new SesionAutenticadaDto(
				9L,
				1L,
				"ana@example.com",
				"Ana",
				"Usuario",
				List.of("mascotas:leer"));
	}

	private void establecerSesion(SesionAutenticadaDto sesion) {
		SecurityContext contexto = SecurityContextHolder.createEmptyContext();
		contexto.setAuthentication(
				new UsernamePasswordAuthenticationToken(sesion, null, List.of()));
		SecurityContextHolder.setContext(contexto);
	}
}
