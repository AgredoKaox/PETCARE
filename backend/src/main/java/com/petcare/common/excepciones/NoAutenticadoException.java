package com.petcare.common.excepciones;

public class NoAutenticadoException extends RuntimeException {

	public NoAutenticadoException(String mensaje) {
		super(mensaje);
	}
}
