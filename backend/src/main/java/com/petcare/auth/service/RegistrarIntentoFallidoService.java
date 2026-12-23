package com.petcare.auth.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.UsuarioRepository;
import com.petcare.common.excepciones.NoAutenticadoException;

@Service
public class RegistrarIntentoFallidoService {

	private static final int MAX_INTENTOS_BLOQUEO = 5;
	private static final Duration DURACION_BLOQUEO = Duration.ofMinutes(15);

	private final UsuarioRepository usuarioRepository;
	private final RegistrarAuditoriaService registrarAuditoriaService;
	private final Clock clock;

	public RegistrarIntentoFallidoService(UsuarioRepository usuarioRepository,
			RegistrarAuditoriaService registrarAuditoriaService, Clock clock) {
		this.usuarioRepository = usuarioRepository;
		this.registrarAuditoriaService = registrarAuditoriaService;
		this.clock = clock;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void registrar(Long usuarioId) {
		Usuario usuario = usuarioRepository.findById(usuarioId)
				.orElseThrow(() -> new NoAutenticadoException("No autenticado"));
		LocalDateTime ahora = LocalDateTime.now(clock);

		usuario.registrarIntentoFallido();
		if (usuario.getIntentosFallidos() >= MAX_INTENTOS_BLOQUEO) {
			usuario.establecerBloqueadoHasta(ahora.plus(DURACION_BLOQUEO));
		}

		usuarioRepository.save(usuario);
		registrarAuditoriaService.registrar(
				usuarioId, "login_fallido", "usuarios", usuarioId);

		if (usuario.getIntentosFallidos() >= MAX_INTENTOS_BLOQUEO) {
			registrarAuditoriaService.registrar(
					usuarioId, "bloqueo_temporal", "usuarios", usuarioId);
		}
	}
}
