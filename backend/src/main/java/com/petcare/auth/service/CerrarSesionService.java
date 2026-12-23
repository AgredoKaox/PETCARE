package com.petcare.auth.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.auth.dto.LogoutResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.entity.Sesion;
import com.petcare.auth.repository.SesionRepository;
import com.petcare.common.excepciones.NoAutenticadoException;

@Service
public class CerrarSesionService {

	private static final String MENSAJE_NO_AUTENTICADO = "No autenticado";
	private static final String MOTIVO_LOGOUT = "logout";

	private final SesionRepository sesionRepository;
	private final RegistrarAuditoriaService registrarAuditoriaService;
	private final Clock clock;

	public CerrarSesionService(SesionRepository sesionRepository,
			RegistrarAuditoriaService registrarAuditoriaService, Clock clock) {
		this.sesionRepository = sesionRepository;
		this.registrarAuditoriaService = registrarAuditoriaService;
		this.clock = clock;
	}

	@Transactional
	public LogoutResponse cerrar(SesionAutenticadaDto sesionActual) {
		LocalDateTime ahora = LocalDateTime.now(clock);
		Sesion sesion = sesionRepository.findById(sesionActual.sesionId())
				.orElseThrow(() -> new NoAutenticadoException(MENSAJE_NO_AUTENTICADO));

		if (sesion.getCerradaEn() != null || !sesion.getExpiraEn().isAfter(ahora)) {
			throw new NoAutenticadoException(MENSAJE_NO_AUTENTICADO);
		}

		sesion.cerrar(ahora, MOTIVO_LOGOUT);
		sesionRepository.save(sesion);
		registrarAuditoriaService.registrar(
				sesionActual.usuarioId(), "logout", "sesiones", sesionActual.sesionId());
		return new LogoutResponse("Sesión cerrada");
	}
}
