package com.petcare.mascotas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.dto.MascotaResponse;
import com.petcare.mascotas.service.ConsultarMascotaService;
import com.petcare.mascotas.service.CrearMascotaService;
import com.petcare.mascotas.service.EditarMascotaService;
import com.petcare.mascotas.service.EliminarMascotaService;
import com.petcare.mascotas.service.ListarMascotasService;

@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

	private final ListarMascotasService listarMascotasService;
	private final ConsultarMascotaService consultarMascotaService;
	private final CrearMascotaService crearMascotaService;
	private final EditarMascotaService editarMascotaService;
	private final EliminarMascotaService eliminarMascotaService;

	public MascotaController(
			ListarMascotasService listarMascotasService,
			ConsultarMascotaService consultarMascotaService,
			CrearMascotaService crearMascotaService,
			EditarMascotaService editarMascotaService,
			EliminarMascotaService eliminarMascotaService) {
		this.listarMascotasService = listarMascotasService;
		this.consultarMascotaService = consultarMascotaService;
		this.crearMascotaService = crearMascotaService;
		this.editarMascotaService = editarMascotaService;
		this.eliminarMascotaService = eliminarMascotaService;
	}

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public List<MascotaResponse> listar(
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return listarMascotasService.listar(sesionActual.usuarioId());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public MascotaResponse consultar(
			@PathVariable Long id,
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return consultarMascotaService.consultar(id, sesionActual.usuarioId());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public MascotaResponse crear(
			@RequestBody MascotaRequest solicitud,
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return crearMascotaService.crear(sesionActual.usuarioId(), solicitud);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public MascotaResponse editar(
			@PathVariable Long id,
			@RequestBody MascotaRequest solicitud,
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		return editarMascotaService.editar(
				id,
				sesionActual.usuarioId(),
				solicitud);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasAuthority('PERM_mascotas.gestionar_propias')")
	public void eliminar(
			@PathVariable Long id,
			@AuthenticationPrincipal SesionAutenticadaDto sesionActual) {
		eliminarMascotaService.eliminar(id, sesionActual.usuarioId());
	}
}
