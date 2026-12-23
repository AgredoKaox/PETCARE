package com.petcare.mascotas.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.common.excepciones.RecursoNoEncontradoException;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class EliminarMascotaService {

	private static final String MENSAJE_NO_ENCONTRADA = "Mascota no encontrada";

	private final MascotaRepository mascotaRepository;

	public EliminarMascotaService(MascotaRepository mascotaRepository) {
		this.mascotaRepository = mascotaRepository;
	}

	@Transactional
	public void eliminar(Long mascotaId, Long usuarioId) {
		mascotaRepository.buscarPorIdPropietario(mascotaId, usuarioId)
				.orElseThrow(() ->
						new RecursoNoEncontradoException(MENSAJE_NO_ENCONTRADA));
		mascotaRepository.fijarUsuarioActual(usuarioId);
		mascotaRepository.eliminar(mascotaId, usuarioId);
	}
}
