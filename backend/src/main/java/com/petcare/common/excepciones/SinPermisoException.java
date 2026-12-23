package com.petcare.common.excepciones;

public class SinPermisoException extends RuntimeException {

	public SinPermisoException(String mensaje) {
		super(mensaje);
	}
}
