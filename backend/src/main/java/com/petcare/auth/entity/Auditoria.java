package com.petcare.auth.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoria")
public class Auditoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "usuario_id")
	private Usuario usuario;

	@Column(name = "accion", nullable = false, length = 30)
	private String accion;

	@Column(name = "tabla_afectada", nullable = false, length = 64)
	private String tablaAfectada;

	@Column(name = "registro_id")
	private Long registroId;

	@Column(name = "fecha", nullable = false)
	private LocalDateTime fecha;

	protected Auditoria() {
	}

	public Auditoria(Usuario usuario, String accion, String tablaAfectada,
			Long registroId, LocalDateTime fecha) {
		this.usuario = usuario;
		this.accion = accion;
		this.tablaAfectada = tablaAfectada;
		this.registroId = registroId;
		this.fecha = fecha;
	}
}
