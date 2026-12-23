package com.petcare.auth.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.Duration;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.auth.config.ConfiguracionSesionProperties;
import com.petcare.auth.dto.DatosConexion;
import com.petcare.auth.dto.LoginRequest;
import com.petcare.auth.dto.LoginResponse;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.SesionRepository;
import com.petcare.auth.repository.UsuarioRepository;
import com.petcare.common.excepciones.NoAutenticadoException;

@Service
public class IniciarSesionService {

	private static final String MENSAJE_CREDENCIALES = "Correo o contraseña incorrectos";
	private static final int MAX_INTENTOS_BLOQUEO = 5;
	private static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

	private final UsuarioRepository usuarioRepository;
	private final SesionRepository sesionRepository;
	private final BCryptPasswordEncoder passwordEncoder;
	private final GeneradorTokenSesionService generadorTokenSesionService;
	private final RegistrarAuditoriaService registrarAuditoriaService;
	private final ConfiguracionSesionProperties configuracionSesion;
	private final Clock clock;

	public IniciarSesionService(UsuarioRepository usuarioRepository,
			SesionRepository sesionRepository, BCryptPasswordEncoder passwordEncoder,
			GeneradorTokenSesionService generadorTokenSesionService,
			RegistrarAuditoriaService registrarAuditoriaService,
			ConfiguracionSesionProperties configuracionSesion, Clock clock) {
		this.usuarioRepository = usuarioRepository;
		this.sesionRepository = sesionRepository;
		this.passwordEncoder = passwordEncoder;
		this.generadorTokenSesionService = generadorTokenSesionService;
		this.registrarAuditoriaService = registrarAuditoriaService;
		this.configuracionSesion = configuracionSesion;
		this.clock = clock;
	}

	@Transactional
	public LoginResponse iniciar(LoginRequest solicitud, DatosConexion datosConexion) {
		LocalDateTime ahora = LocalDateTime.now(clock);
		if (solicitud == null
				|| solicitud.correo() == null
				|| solicitud.correo().isBlank()
				|| solicitud.password() == null
				|| solicitud.password().isBlank()) {
			registrarAuditoriaService.registrar(null, "login_fallido", "usuarios", null);
			throw new NoAutenticadoException(MENSAJE_CREDENCIALES);
		}

		Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(solicitud.correo())
				.orElse(null);

		if (usuario == null) {
			registrarAuditoriaService.registrar(null, "login_fallido", "usuarios", null);
			throw new NoAutenticadoException(MENSAJE_CREDENCIALES);
		}

		if (usuario.getDeletedAt() != null) {
			registrarAuditoriaService.registrar(
					usuario.getId(), "login_fallido", "usuarios", usuario.getId());
			throw new NoAutenticadoException(MENSAJE_CREDENCIALES);
		}

		if (usuario.getBloqueadoHasta() != null
				&& usuario.getBloqueadoHasta().isAfter(ahora)) {
			throw new NoAutenticadoException(MENSAJE_CREDENCIALES);
		}

		if (!passwordEncoder.matches(solicitud.password(), usuario.getPasswordHash())) {
			registrarIntentoFallido(usuario, ahora);
			throw new NoAutenticadoException(MENSAJE_CREDENCIALES);
		}

		usuario.reiniciarBloqueo();
		usuario.registrarAcceso(ahora);

		String token = generadorTokenSesionService.generarToken();
		LocalDateTime expiraEn = ahora.plusHours(configuracionSesion.expiracionHoras());
		Sesion sesion = new Sesion(
				usuario,
				generadorTokenSesionService.calcularHash(token),
				datosConexion.dispositivo(),
				datosConexion.ip(),
				ahora,
				ahora,
				expiraEn);
		Sesion sesionGuardada = sesionRepository.save(sesion);

		registrarAuditoriaService.registrar(
				usuario.getId(), "login", "sesiones", sesionGuardada.getId());
		return new LoginResponse(token);
	}

	private void registrarIntentoFallido(Usuario usuario, LocalDateTime ahora) {
		usuario.registrarIntentoFallido();
		registrarAuditoriaService.registrar(
				usuario.getId(), "login_fallido", "usuarios", usuario.getId());

		if (usuario.getIntentosFallidos() >= MAX_INTENTOS_BLOQUEO) {
			usuario.establecerBloqueadoHasta(ahora.plus(DURACION_BLOQUEO));
			registrarAuditoriaService.registrar(
					usuario.getId(), "bloqueo_temporal", "usuarios", usuario.getId());
		}
	}
}
