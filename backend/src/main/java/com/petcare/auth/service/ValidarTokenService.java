package com.petcare.auth.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.PermisoRolRepository;
import com.petcare.auth.repository.SesionRepository;
import com.petcare.common.excepciones.NoAutenticadoException;

@Service
public class ValidarTokenService {

	private static final String MENSAJE_NO_AUTENTICADO = "No autenticado";

	private final SesionRepository sesionRepository;
	private final PermisoRolRepository permisoRolRepository;
	private final GeneradorTokenSesionService generadorTokenSesionService;
	private final Clock clock;

	public ValidarTokenService(SesionRepository sesionRepository,
			PermisoRolRepository permisoRolRepository,
			GeneradorTokenSesionService generadorTokenSesionService, Clock clock) {
		this.sesionRepository = sesionRepository;
		this.permisoRolRepository = permisoRolRepository;
		this.generadorTokenSesionService = generadorTokenSesionService;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public SesionAutenticadaDto validar(String token) {
		String tokenHash = generadorTokenSesionService.calcularHash(token);
		Sesion sesion = sesionRepository.findByTokenHash(tokenHash)
				.orElseThrow(() -> new NoAutenticadoException(MENSAJE_NO_AUTENTICADO));

		LocalDateTime ahora = LocalDateTime.now(clock);
		if (sesion.getCerradaEn() != null || !sesion.getExpiraEn().isAfter(ahora)) {
			throw new NoAutenticadoException(MENSAJE_NO_AUTENTICADO);
		}

		Usuario usuario = sesion.getUsuario();
		List<String> permisos = permisoRolRepository.buscarPorRolId(usuario.getRol().getId());
		return new SesionAutenticadaDto(
				sesion.getId(),
				usuario.getId(),
				usuario.getCorreo(),
				usuario.getNombreCompleto(),
				usuario.getRol().getNombre(),
				permisos);
	}
}
