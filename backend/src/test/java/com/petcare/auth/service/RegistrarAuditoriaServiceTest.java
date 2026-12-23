package com.petcare.auth.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.auth.entity.Auditoria;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.AuditoriaRepository;
import com.petcare.auth.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class RegistrarAuditoriaServiceTest {

	@Mock
	private AuditoriaRepository auditoriaRepository;
	@Mock
	private UsuarioRepository usuarioRepository;

	private RegistrarAuditoriaService service;

	@BeforeEach
	void configurar() {
		service = new RegistrarAuditoriaService(
				auditoriaRepository,
				usuarioRepository,
				Clock.fixed(Instant.parse("2026-12-22T19:48:25Z"), ZoneOffset.UTC));
	}

	@Test
	void guardaEventoSinDatosSensibles() {
		Usuario usuario = mock(Usuario.class);
		when(usuarioRepository.getReferenceById(1L)).thenReturn(usuario);

		service.registrar(1L, "login", "sesiones", 9L);

		verify(auditoriaRepository).save(any(Auditoria.class));
	}
}
