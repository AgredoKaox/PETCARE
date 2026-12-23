package com.petcare.mascotas.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.repository.MascotaRepository;

@ExtendWith(MockitoExtension.class)
class CrearMascotaServiceTest {

	@Mock
	private MascotaRepository mascotaRepository;

	@Mock
	private ValidarDatosMascotaService validarDatosMascotaService;

	@InjectMocks
	private CrearMascotaService service;

	@Test
	void rechazaElLimiteDe50Mascotas() {
		MascotaRequest solicitud = crearSolicitud();
		when(mascotaRepository.contarActivas(1L)).thenReturn(50L);

		assertThatThrownBy(() -> service.crear(1L, solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("Máximo 50 mascotas por usuario");

		verify(validarDatosMascotaService).validar(solicitud);
	}

	@Test
	void rechazaMicrochipDuplicadoCon409() {
		MascotaRequest solicitud = crearSolicitud();
		when(mascotaRepository.contarActivas(1L)).thenReturn(1L);
		when(mascotaRepository.existeMicrochip("MICRO-1")).thenReturn(true);

		assertThatThrownBy(() -> service.crear(1L, solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("Ya existe una mascota con ese microchip")
				.extracting("codigoEstado")
				.isEqualTo(409);
	}

	private MascotaRequest crearSolicitud() {
		return new MascotaRequest(
				"Max",
				1,
				1,
				null,
				null,
				"macho",
				null,
				"MICRO-1",
				null);
	}
}
