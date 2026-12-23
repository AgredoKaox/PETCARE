package com.petcare.common.salud;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaludServiceTest {

	@Mock
	private SaludRepository saludRepository;

	@InjectMocks
	private SaludService saludService;

	@Test
	void consultaLaHoraServidorYConstruyeElDto() {
		LocalDateTime horaServidor = LocalDateTime.of(2026, 12, 22, 19, 30);
		when(saludRepository.consultarHoraServidor()).thenReturn(horaServidor);

		SaludDto resultado = saludService.consultar();

		assertThat(resultado.estado()).isEqualTo("ok");
		assertThat(resultado.horaServidor()).isEqualTo(horaServidor);
	}
}
