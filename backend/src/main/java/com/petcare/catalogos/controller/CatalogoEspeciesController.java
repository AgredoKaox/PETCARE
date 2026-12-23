package com.petcare.catalogos.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petcare.catalogos.dto.EspecieCatalogoDto;
import com.petcare.catalogos.service.ListarEspeciesService;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoEspeciesController {

	private final ListarEspeciesService listarEspeciesService;

	public CatalogoEspeciesController(ListarEspeciesService listarEspeciesService) {
		this.listarEspeciesService = listarEspeciesService;
	}

	@GetMapping("/especies")
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public List<EspecieCatalogoDto> listar() {
		return listarEspeciesService.listar();
	}
}
