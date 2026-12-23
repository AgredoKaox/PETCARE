package com.petcare.mascotas.service;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.common.excepciones.RecursoNoEncontradoException;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class EditarMascotaService {

	private static final String MENSAJE_NO_ENCONTRADA = "Mascota no encontrada";
	private static final String MENSAJE_MICROCHIP =
			"Ya existe una mascota con ese microchip";
	private static final int CODIGO_CONFLICTO = 409;

	private final MascotaRepository mascotaRepository;
	private final ValidarDatosMascotaService validarDatosMascotaService;

	public EditarMascotaService(
			MascotaRepository mascotaRepository,
			ValidarDatosMascotaService validarDatosMascotaService) {
		this.mascotaRepository = mascotaRepository;
		this.validarDatosMascotaService = validarDatosMascotaService;
	}

	@Transactional
	public MascotaResponse editar(
			Long mascotaId,
			Long usuarioId,
			MascotaRequest solicitud) {
		Map<String, Object> existente = mascotaRepository
				.buscarPorIdPropietario(mascotaId, usuarioId)
				.orElseThrow(() ->
						new RecursoNoEncontradoException(MENSAJE_NO_ENCONTRADA));

		validarDatosMascotaService.validar(solicitud);
		String microchipActual = obtenerMicrochip(existente);
		String microchipNuevo = solicitud.microchip() == null
				? microchipActual
				: solicitud.microchip();
		validarMicrochip(microchipNuevo, microchipActual);

		MascotaRequest solicitudConMicrochip =
				solicitud.conMicrochip(microchipNuevo);
		mascotaRepository.fijarUsuarioActual(usuarioId);
		mascotaRepository.editar(mascotaId, usuarioId, solicitudConMicrochip);
		return mascotaRepository.buscarPorIdPropietario(mascotaId, usuarioId)
				.map(MascotaResponse::desde)
				.orElseThrow(() ->
						new IllegalStateException("Mascota editada no encontrada"));
	}

	private String obtenerMicrochip(Map<String, Object> existente) {
		Object microchip = existente.get("microchip");
		return microchip == null ? null : microchip.toString();
	}

	private void validarMicrochip(String microchipNuevo, String microchipActual) {
		if (microchipNuevo != null
				&& !microchipNuevo.equals(microchipActual)
				&& mascotaRepository.existeMicrochip(microchipNuevo)) {
			throw new ReglaNegocioException(MENSAJE_MICROCHIP, CODIGO_CONFLICTO);
		}
	}
}
