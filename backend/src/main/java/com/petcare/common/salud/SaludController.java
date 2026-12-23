package com.petcare.common.salud;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/salud")
public class SaludController {

	private final SaludService saludService;

	public SaludController(SaludService saludService) {
		this.saludService = saludService;
	}

	@GetMapping
	public SaludDto consultar() {
		return saludService.consultar();
	}
}
