package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.petcare.auth.dto.SesionActualResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;

class ObtenerSesionActualServiceTest {

	private final ObtenerSesionActualService service = new ObtenerSesionActualService();

	@Test
	void devuelveUsuarioRolYPermisosDeSesionActual() {
		SesionAutenticadaDto sesion = new SesionAutenticadaDto(
				9L,
				1L,
				"ana@example.com",
				"Ana",
				"Usuario",
				List.of("mascotas:leer"));

		SesionActualResponse respuesta = service.obtener(sesion);

		assertThat(respuesta.usuario().id()).isEqualTo(1L);
		assertThat(respuesta.usuario().correo()).isEqualTo("ana@example.com");
		assertThat(respuesta.usuario().nombreCompleto()).isEqualTo("Ana");
		assertThat(respuesta.rol()).isEqualTo("Usuario");
		assertThat(respuesta.permisos()).containsExactly("mascotas:leer");
	}
}
