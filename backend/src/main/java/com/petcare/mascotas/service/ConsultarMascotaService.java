package com.petcare.mascotas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.common.excepciones.RecursoNoEncontradoException;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class ConsultarMascotaService {

	private static final String MENSAJE_NO_ENCONTRADA = "Mascota no encontrada";

	private final MascotaRepository mascotaRepository;

	public ConsultarMascotaService(MascotaRepository mascotaRepository) {
		this.mascotaRepository = mascotaRepository;
	}

	@Transactional(readOnly = true)
	public MascotaResponse consultar(Long mascotaId, Long usuarioId) {
		return mascotaRepository.buscarPorIdPropietario(mascotaId, usuarioId)
				.map(MascotaResponse::desde)
				.orElseThrow(() ->
						new RecursoNoEncontradoException(MENSAJE_NO_ENCONTRADA));
	}
}
