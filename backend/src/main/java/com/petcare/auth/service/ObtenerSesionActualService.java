package com.petcare.auth.service;

import org.springframework.stereotype.Service;

import com.petcare.auth.dto.SesionActualResponse;
import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.dto.UsuarioSesionResponse;

@Service
public class ObtenerSesionActualService {

	public SesionActualResponse obtener(SesionAutenticadaDto sesionActual) {
		UsuarioSesionResponse usuario = new UsuarioSesionResponse(
				sesionActual.usuarioId(),
				sesionActual.correo(),
				sesionActual.nombreCompleto());
		return new SesionActualResponse(
				usuario,
				sesionActual.rol(),
				sesionActual.permisos());
	}
}
