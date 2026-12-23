package com.petcare.mascotas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class ListarMascotasService {

	private final MascotaRepository mascotaRepository;

	public ListarMascotasService(MascotaRepository mascotaRepository) {
		this.mascotaRepository = mascotaRepository;
	}

	@Transactional(readOnly = true)
	public List<MascotaResponse> listar(Long usuarioId) {
		return mascotaRepository.buscarTodas(usuarioId).stream()
				.map(MascotaResponse::desde)
				.toList();
	}
}
