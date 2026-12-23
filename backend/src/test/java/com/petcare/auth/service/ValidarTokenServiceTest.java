package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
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

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.entity.Rol;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.PermisoRolRepository;
import com.petcare.auth.repository.SesionRepository;

@ExtendWith(MockitoExtension.class)
class ValidarTokenServiceTest {

	@Mock
	private SesionRepository sesionRepository;
	@Mock
	private PermisoRolRepository permisoRolRepository;
	@Mock
	private GeneradorTokenSesionService generadorTokenSesionService;

	private ValidarTokenService service;
	private final Clock clock = Clock.fixed(
			Instant.parse("2026-12-22T19:48:25Z"), ZoneOffset.UTC);

	@BeforeEach
	void configurar() {
		service = new ValidarTokenService(
				sesionRepository,
				permisoRolRepository,
				generadorTokenSesionService,
				clock);
	}

	@Test
	void validaHashExpiracionYCargaPermisos() {
		Sesion sesion = mock(Sesion.class);
		Usuario usuario = mock(Usuario.class);
		Rol rol = mock(Rol.class);
		when(generadorTokenSesionService.calcularHash("token-opaco"))
				.thenReturn("hash-token");
		when(sesionRepository.findByTokenHash("hash-token"))
				.thenReturn(Optional.of(sesion));
		when(sesion.getCerradaEn()).thenReturn(null);
		when(sesion.getExpiraEn())
				.thenReturn(java.time.LocalDateTime.now(clock).plusHours(1));
		when(sesion.getUsuario()).thenReturn(usuario);
		when(usuario.getRol()).thenReturn(rol);
		when(rol.getId()).thenReturn((short) 1);
		when(permisoRolRepository.buscarPorRolId((short) 1))
				.thenReturn(List.of("mascotas:leer"));
		when(sesion.getId()).thenReturn(9L);
		when(usuario.getId()).thenReturn(1L);
		when(usuario.getCorreo()).thenReturn("ana@example.com");
		when(usuario.getNombreCompleto()).thenReturn("Ana");
		when(rol.getNombre()).thenReturn("Usuario");

		SesionAutenticadaDto respuesta = service.validar("token-opaco");

		assertThat(respuesta.sesionId()).isEqualTo(9L);
		assertThat(respuesta.usuarioId()).isEqualTo(1L);
		assertThat(respuesta.rol()).isEqualTo("Usuario");
		assertThat(respuesta.permisos()).containsExactly("mascotas:leer");
	}
}
