package com.petcare.mascotas.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.common.excepciones.RecursoNoEncontradoException;
import com.petcare.mascotas.repository.MascotaRepository;

@ExtendWith(MockitoExtension.class)
class ConsultarMascotaServiceTest {

	@Mock
	private MascotaRepository mascotaRepository;

	@InjectMocks
	private ConsultarMascotaService service;

	@Test
	void devuelve404ParaMascotaAjena() {
		when(mascotaRepository.buscarPorIdPropietario(10L, 1L))
				.thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.consultar(10L, 1L))
				.isInstanceOf(RecursoNoEncontradoException.class)
				.hasMessage("Mascota no encontrada");
	}
}
