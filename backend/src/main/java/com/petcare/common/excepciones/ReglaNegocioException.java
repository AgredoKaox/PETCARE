package com.petcare.common.excepciones;

public class ReglaNegocioException extends RuntimeException {

	private static final int CODIGO_ESTADO_422 = 422;

	private final int codigoEstado;

	public ReglaNegocioException(String mensaje) {
		this(mensaje, CODIGO_ESTADO_422);
	}

	public ReglaNegocioException(String mensaje, int codigoEstado) {
		super(mensaje);
		this.codigoEstado = codigoEstado;
	}

	public int getCodigoEstado() {
		return codigoEstado;
	}
}
