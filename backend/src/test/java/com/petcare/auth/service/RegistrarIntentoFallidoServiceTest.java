package com.petcare.auth.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class RegistrarIntentoFallidoServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;
	@Mock
	private RegistrarAuditoriaService registrarAuditoriaService;

	private RegistrarIntentoFallidoService service;
	private final Clock clock = Clock.fixed(
			Instant.parse("2026-12-22T19:48:25Z"), ZoneOffset.UTC);

	@BeforeEach
	void configurar() {
		service = new RegistrarIntentoFallidoService(
				usuarioRepository, registrarAuditoriaService, clock);
	}

	@Test
	void cargaUsuarioPorIdGuardaYRegistraBloqueo() {
		Usuario usuario = mock(Usuario.class);
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
		when(usuario.getIntentosFallidos()).thenReturn((short) 5);

		service.registrar(1L);

		verify(usuario).registrarIntentoFallido();
		verify(usuario).establecerBloqueadoHasta(
				LocalDateTime.now(clock).plusMinutes(15));
		verify(usuarioRepository).save(usuario);
		verify(registrarAuditoriaService).registrar(
				1L, "login_fallido", "usuarios", 1L);
		verify(registrarAuditoriaService).registrar(
				1L, "bloqueo_temporal", "usuarios", 1L);
	}
}
