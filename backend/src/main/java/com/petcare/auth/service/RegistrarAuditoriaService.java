package com.petcare.auth.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.auth.entity.Auditoria;
import com.petcare.auth.entity.Usuario;
import com.petcare.auth.repository.AuditoriaRepository;
import com.petcare.auth.repository.UsuarioRepository;

@Service
public class RegistrarAuditoriaService {

	private final AuditoriaRepository auditoriaRepository;
	private final UsuarioRepository usuarioRepository;
	private final Clock clock;

	public RegistrarAuditoriaService(AuditoriaRepository auditoriaRepository,
			UsuarioRepository usuarioRepository, Clock clock) {
		this.auditoriaRepository = auditoriaRepository;
		this.usuarioRepository = usuarioRepository;
		this.clock = clock;
	}

	@Transactional
	public void registrar(Long usuarioId, String accion, String tablaAfectada, Long registroId) {
		Usuario usuario = usuarioId == null
				? null
				: usuarioRepository.getReferenceById(usuarioId);
		LocalDateTime fecha = LocalDateTime.now(clock);
		auditoriaRepository.save(new Auditoria(usuario, accion, tablaAfectada, registroId, fecha));
	}
}
