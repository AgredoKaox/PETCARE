package com.petcare.mascotas.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.repository.MascotaRepository;

@ExtendWith(MockitoExtension.class)
class ValidarDatosMascotaServiceTest {

	@Mock
	private MascotaRepository mascotaRepository;

	private ValidarDatosMascotaService service;

	@BeforeEach
	void configurar() {
		Clock clock = Clock.fixed(
				Instant.parse("2026-12-23T12:00:00Z"),
				ZoneOffset.UTC);
		service = new ValidarDatosMascotaService(mascotaRepository, clock);
	}

	@Test
	void rechazaRazaQueNoPerteneceALaEspecie() {
		MascotaRequest solicitud = crearSolicitud();
		when(mascotaRepository.existeEspecie(1)).thenReturn(true);
		when(mascotaRepository.existeRazaParaEspecie(2, 1)).thenReturn(false);

		assertThatThrownBy(() -> service.validar(solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("La raza no corresponde a la especie seleccionada");
	}

	@Test
	void rechazaSexoInvalido() {
		MascotaRequest solicitud = crearSolicitud().conSexo("otro");
		when(mascotaRepository.existeEspecie(1)).thenReturn(true);

		assertThatThrownBy(() -> service.validar(solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("El sexo debe ser macho, hembra o desconocido");
	}

	@Test
	void rechazaPesoCero() {
		MascotaRequest solicitud = crearSolicitud().conPeso(BigDecimal.ZERO);
		when(mascotaRepository.existeEspecie(1)).thenReturn(true);

		assertThatThrownBy(() -> service.validar(solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("El peso debe ser mayor que cero");
	}

	@Test
	void rechazaFechaFutura() {
		MascotaRequest solicitud = crearSolicitud()
				.conFechaNacimiento(LocalDate.of(2026, 12, 24));
		when(mascotaRepository.existeEspecie(1)).thenReturn(true);

		assertThatThrownBy(() -> service.validar(solicitud))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessage("La fecha de nacimiento no puede ser futura");
	}

	private MascotaRequest crearSolicitud() {
		return new MascotaRequest(
				"Max",
				1,
				2,
				null,
				null,
				"macho",
				null,
				null,
				null);
	}
}
