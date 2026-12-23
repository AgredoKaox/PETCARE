package com.petcare.common.salud;

import org.springframework.stereotype.Service;

@Service
public class SaludService {

	private final SaludRepository saludRepository;

	public SaludService(SaludRepository saludRepository) {
		this.saludRepository = saludRepository;
	}

	public SaludDto consultar() {
		return new SaludDto("ok", saludRepository.consultarHoraServidor());
	}
}
