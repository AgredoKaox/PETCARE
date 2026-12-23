package com.petcare.catalogos.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.petcare.catalogos.dto.EspecieCatalogoDto;
import com.petcare.catalogos.dto.RazaCatalogoDto;
import com.petcare.catalogos.service.ListarEspeciesService;

class CatalogoEspeciesControllerTest {

	private ListarEspeciesService listarEspeciesService;
	private MockMvc mockMvc;

	@BeforeEach
	void configurar() {
		listarEspeciesService = mock(ListarEspeciesService.class);
		CatalogoEspeciesController controller =
				new CatalogoEspeciesController(listarEspeciesService);
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	@Test
	void devuelveEspeciesConRazasAnidadas() throws Exception {
		when(listarEspeciesService.listar()).thenReturn(List.of(
				new EspecieCatalogoDto(
						1,
						"Perro",
						List.of(new RazaCatalogoDto(1, "Labrador")))));

		mockMvc.perform(get("/api/catalogos/especies"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].nombre").value("Perro"))
				.andExpect(jsonPath("$[0].razas[0].nombre").value("Labrador"));

		verify(listarEspeciesService).listar();
	}
}
