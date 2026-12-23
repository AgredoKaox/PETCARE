package com.petcare.mascotas.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.service.ConsultarMascotaService;
import com.petcare.mascotas.service.CrearMascotaService;
import com.petcare.mascotas.service.EditarMascotaService;
import com.petcare.mascotas.service.EliminarMascotaService;
import com.petcare.mascotas.service.ListarMascotasService;

class MascotaControllerTest {

	private ListarMascotasService listarMascotasService;
	private ConsultarMascotaService consultarMascotaService;
	private CrearMascotaService crearMascotaService;
	private EditarMascotaService editarMascotaService;
	private EliminarMascotaService eliminarMascotaService;
	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		listarMascotasService = mock(ListarMascotasService.class);
		consultarMascotaService = mock(ConsultarMascotaService.class);
		crearMascotaService = mock(CrearMascotaService.class);
		editarMascotaService = mock(EditarMascotaService.class);
		eliminarMascotaService = mock(EliminarMascotaService.class);
		MascotaController controller = new MascotaController(
				listarMascotasService,
				consultarMascotaService,
				crearMascotaService,
				editarMascotaService,
				eliminarMascotaService);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
				.setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
				.build();
		establecerSesion();
	}

	@AfterEach
	void limpiarContexto() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void listaMascotasPropias() throws Exception {
		when(listarMascotasService.listar(1L))
				.thenReturn(List.of(crearRespuesta()));

		mockMvc.perform(get("/api/mascotas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].especie").value("Perro"))
				.andExpect(jsonPath("$[0].raza").value("Labrador"));

		verify(listarMascotasService).listar(1L);
	}

	@Test
	void consultaUnaMascota() throws Exception {
		when(consultarMascotaService.consultar(10L, 1L))
				.thenReturn(crearRespuesta());

		mockMvc.perform(get("/api/mascotas/10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(10));

		verify(consultarMascotaService).consultar(10L, 1L);
	}

	@Test
	void creaUnaMascotaCon201() throws Exception {
		when(crearMascotaService.crear(any(Long.class), any(MascotaRequest.class)))
				.thenReturn(crearRespuesta());

		mockMvc.perform(post("/api/mascotas")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Max","especieId":1,"razaId":1,"sexo":"macho"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.especie").value("Perro"));

		verify(crearMascotaService).crear(any(Long.class), any(MascotaRequest.class));
	}

	@Test
	void editaUnaMascotaCon200() throws Exception {
		when(editarMascotaService.editar(
				any(Long.class),
				any(Long.class),
				any(MascotaRequest.class)))
				.thenReturn(crearRespuesta());

		mockMvc.perform(put("/api/mascotas/10")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nombre":"Max","especieId":1,"razaId":1,"sexo":"macho"}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(10));
	}

	@Test
	void eliminaUnaMascotaCon204() throws Exception {
		mockMvc.perform(delete("/api/mascotas/10"))
				.andExpect(status().isNoContent());

		verify(eliminarMascotaService).eliminar(10L, 1L);
	}

	private MascotaResponse crearRespuesta() {
		return new MascotaResponse(
				10L,
				"Max",
				1,
				1,
				"Perro",
				"Labrador",
				null,
				null,
				"macho",
				null,
				null,
				null);
	}

	private void establecerSesion() {
		SesionAutenticadaDto sesion = new SesionAutenticadaDto(
				9L,
				1L,
				"laura.gomez@example.test",
				"Laura",
				"Usuario",
				List.of("mascotas.gestionar_propias"));
		SecurityContext contexto = SecurityContextHolder.createEmptyContext();
		contexto.setAuthentication(
				new UsernamePasswordAuthenticationToken(sesion, null, List.of()));
		SecurityContextHolder.setContext(contexto);
	}
}
