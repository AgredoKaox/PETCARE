package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.petcare.auth.config.ConfiguracionSesionProperties;
import com.petcare.auth.dto.DatosConexion;
import com.petcare.auth.dto.LoginRequest;
import com.petcare.auth.dto.LoginResponse;
import com.petcare.auth.entity.Rol;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.SesionRepository;
import com.petcare.auth.repository.UsuarioRepository;
import com.petcare.common.excepciones.NoAutenticadoException;

@ExtendWith(MockitoExtension.class)
class IniciarSesionServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;
	@Mock
	private SesionRepository sesionRepository;
	@Mock
	private BCryptPasswordEncoder passwordEncoder;
	@Mock
	private GeneradorTokenSesionService generadorTokenSesionService;
	@Mock
	private RegistrarAuditoriaService registrarAuditoriaService;

	private IniciarSesionService service;
	private final Clock clock = Clock.fixed(
			Instant.parse("2026-12-22T19:48:25Z"), ZoneOffset.UTC);

	@BeforeEach
	void configurar() {
		service = new IniciarSesionService(
				usuarioRepository,
				sesionRepository,
				passwordEncoder,
				generadorTokenSesionService,
				registrarAuditoriaService,
				new ConfiguracionSesionProperties(30, 8),
				clock);
	}

	@Test
	void iniciaSesionYRegistraLogin() {
		Usuario usuario = mock(Usuario.class);
		Rol rol = mock(Rol.class);
		Sesion sesion = mock(Sesion.class);
		when(usuarioRepository.findByCorreoIgnoreCase("ana@example.com"))
				.thenReturn(Optional.of(usuario));
		when(usuario.getDeletedAt()).thenReturn(null);
		when(usuario.getBloqueadoHasta()).thenReturn(null);
		when(usuario.getPasswordHash()).thenReturn("hash-bcrypt");
		when(passwordEncoder.matches("Password1!", "hash-bcrypt")).thenReturn(true);
		when(generadorTokenSesionService.generarToken()).thenReturn("token-opaco");
		when(generadorTokenSesionService.calcularHash("token-opaco")).thenReturn("hash-token");
		when(sesionRepository.save(any(Sesion.class))).thenReturn(sesion);
		when(sesion.getId()).thenReturn(9L);
		when(usuario.getId()).thenReturn(1L);

		LoginResponse respuesta = service.iniciar(
				new LoginRequest("ana@example.com", "Password1!"),
				new DatosConexion("127.0.0.1", "Prueba"));

		assertThat(respuesta.token()).isEqualTo("token-opaco");
		verify(usuario).reiniciarBloqueo();
		verify(usuario).registrarAcceso(LocalDateTime.now(clock));
		verify(registrarAuditoriaService).registrar(1L, "login", "sesiones", 9L);
	}

	@Test
	void registraIntentoFallidoYBloqueoAlQuintoIntento() {
		Usuario usuario = mock(Usuario.class);
		when(usuarioRepository.findByCorreoIgnoreCase("ana@example.com"))
				.thenReturn(Optional.of(usuario));
		when(usuario.getDeletedAt()).thenReturn(null);
		when(usuario.getBloqueadoHasta()).thenReturn(null);
		when(usuario.getPasswordHash()).thenReturn("hash-bcrypt");
		when(passwordEncoder.matches("incorrecta", "hash-bcrypt")).thenReturn(false);
		when(usuario.getIntentosFallidos()).thenReturn((short) 5);
		when(usuario.getId()).thenReturn(1L);

		assertThatThrownBy(() -> service.iniciar(
				new LoginRequest("ana@example.com", "incorrecta"),
				new DatosConexion("127.0.0.1", null)))
				.isInstanceOf(NoAutenticadoException.class)
				.hasMessage("Correo o contraseña incorrectos");

		verify(usuario).registrarIntentoFallido();
		verify(usuario).establecerBloqueadoHasta(
				LocalDateTime.now(clock).plusMinutes(15));
		verify(registrarAuditoriaService).registrar(
				1L, "login_fallido", "usuarios", 1L);
		verify(registrarAuditoriaService).registrar(
				1L, "bloqueo_temporal", "usuarios", 1L);
	}
}
