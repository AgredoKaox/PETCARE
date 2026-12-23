package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.auth.dto.LogoutResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.repository.SesionRepository;

@ExtendWith(MockitoExtension.class)
class CerrarSesionServiceTest {

	@Mock
	private SesionRepository sesionRepository;
	@Mock
	private RegistrarAuditoriaService registrarAuditoriaService;

	private CerrarSesionService service;
	private final Clock clock = Clock.fixed(
			Instant.parse("2026-12-22T19:48:25Z"), ZoneOffset.UTC);

	@BeforeEach
	void configurar() {
		service = new CerrarSesionService(
				sesionRepository, registrarAuditoriaService, clock);
	}

	@Test
	void cierraSesionYRegistraLogout() {
		Sesion sesion = mock(Sesion.class);
		when(sesionRepository.findById(9L)).thenReturn(Optional.of(sesion));
		when(sesion.getCerradaEn()).thenReturn(null);
		when(sesion.getExpiraEn()).thenReturn(java.time.LocalDateTime.now(clock).plusHours(1));

		LogoutResponse respuesta = service.cerrar(
				new SesionAutenticadaDto(
						9L, 1L, "ana@example.com", "Ana", "Usuario", List.of()));

		assertThat(respuesta.mensaje()).isEqualTo("Sesión cerrada");
		verify(sesion).cerrar(java.time.LocalDateTime.now(clock), "logout");
		verify(sesionRepository).save(sesion);
		verify(registrarAuditoriaService).registrar(1L, "logout", "sesiones", 9L);
	}
}
