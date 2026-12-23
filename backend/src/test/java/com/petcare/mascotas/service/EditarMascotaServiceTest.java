package com.petcare.mascotas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.repository.MascotaRepository;

@ExtendWith(MockitoExtension.class)
class EditarMascotaServiceTest {

	@Mock
	private MascotaRepository mascotaRepository;

	@Mock
	private ValidarDatosMascotaService validarDatosMascotaService;

	@InjectMocks
	private EditarMascotaService service;

	@Test
	void conservaElMicrochipCuandoLaSolicitudNoLoInforma() {
		MascotaRequest solicitud = crearSolicitud();
		Map<String, Object> existente = crearFila();
		when(mascotaRepository.buscarPorIdPropietario(10L, 1L))
				.thenReturn(Optional.of(existente))
				.thenReturn(Optional.of(existente));

		MascotaResponse respuesta = service.editar(10L, 1L, solicitud);

		ArgumentCaptor<MascotaRequest> captor =
				ArgumentCaptor.forClass(MascotaRequest.class);
		verify(mascotaRepository).editar(any(Long.class), any(Long.class), captor.capture());
		assertThat(captor.getValue().microchip()).isEqualTo("MICRO-1");
		assertThat(respuesta.microchip()).isEqualTo("MICRO-1");
	}

	private MascotaRequest crearSolicitud() {
		return new MascotaRequest(
				"Max editado",
				1,
				1,
				null,
				null,
				"macho",
				null,
				null,
				null);
	}

	private Map<String, Object> crearFila() {
		return Map.of(
				"id", 10L,
				"nombre", "Max",
				"especie_id", 1,
				"raza_id", 1,
				"especie", "Perro",
				"raza", "Labrador",
				"sexo", "macho",
				"microchip", "MICRO-1");
	}
}
