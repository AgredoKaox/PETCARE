package com.petcare.mascotas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class CrearMascotaService {

	private static final long MAXIMO_MASCOTAS_ACTIVAS = 50;
	private static final String MENSAJE_MAXIMO =
			"Máximo 50 mascotas por usuario";
	private static final String MENSAJE_MICROCHIP =
			"Ya existe una mascota con ese microchip";
	private static final int CODIGO_CONFLICTO = 409;

	private final MascotaRepository mascotaRepository;
	private final ValidarDatosMascotaService validarDatosMascotaService;

	public CrearMascotaService(
			MascotaRepository mascotaRepository,
			ValidarDatosMascotaService validarDatosMascotaService) {
		this.mascotaRepository = mascotaRepository;
		this.validarDatosMascotaService = validarDatosMascotaService;
	}

	@Transactional
	public MascotaResponse crear(Long usuarioId, MascotaRequest solicitud) {
		validarDatosMascotaService.validar(solicitud);
		validarLimite(usuarioId);
		validarMicrochip(solicitud.microchip());

		mascotaRepository.fijarUsuarioActual(usuarioId);
		Long mascotaId = mascotaRepository.crear(usuarioId, solicitud);
		return mascotaRepository.buscarPorIdPropietario(mascotaId, usuarioId)
				.map(MascotaResponse::desde)
				.orElseThrow(() ->
						new IllegalStateException("Mascota creada no encontrada"));
	}

	private void validarLimite(Long usuarioId) {
		if (mascotaRepository.contarActivas(usuarioId) >= MAXIMO_MASCOTAS_ACTIVAS) {
			throw new ReglaNegocioException(MENSAJE_MAXIMO);
		}
	}

	private void validarMicrochip(String microchip) {
		if (microchip != null
				&& mascotaRepository.existeMicrochip(microchip)) {
			throw new ReglaNegocioException(MENSAJE_MICROCHIP, CODIGO_CONFLICTO);
		}
	}
}
