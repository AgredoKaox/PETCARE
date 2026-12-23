package com.petcare.mascotas.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.mascotas.repository.MascotaRepository;

@ExtendWith(MockitoExtension.class)
class EliminarMascotaServiceTest {

	@Mock
	private MascotaRepository mascotaRepository;

	@InjectMocks
	private EliminarMascotaService service;

	@Test
	void eliminaLogicamenteLaMascotaPropia() {
		when(mascotaRepository.buscarPorIdPropietario(10L, 1L))
				.thenReturn(Optional.of(Map.of("id", 10L)));

		service.eliminar(10L, 1L);

		verify(mascotaRepository).fijarUsuarioActual(1L);
		verify(mascotaRepository).eliminar(10L, 1L);
	}
}
