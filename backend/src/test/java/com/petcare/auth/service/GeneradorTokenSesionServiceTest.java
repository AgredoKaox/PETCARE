package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GeneradorTokenSesionServiceTest {

	private final GeneradorTokenSesionService service = new GeneradorTokenSesionService();

	@Test
	void calculaHashSha256() {
		assertThat(service.calcularHash("abc"))
				.isEqualTo("ba7816bf8f01cfea414140de5dae2223"
						+ "b00361a396177a9cb410ff61f20015ad");
	}
}
