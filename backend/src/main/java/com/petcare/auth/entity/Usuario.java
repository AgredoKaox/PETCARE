package com.petcare.auth.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "rol_id", nullable = false)
	private Rol rol;

	@Column(name = "nombre_completo", nullable = false, length = 150)
	private String nombreCompleto;

	@Column(name = "correo", nullable = false, length = 255)
	private String correo;

	@Column(name = "password_hash", nullable = false, length = 255)
	private String passwordHash;

	@Column(name = "correo_verificado", nullable = false)
	private boolean correoVerificado;

	@Column(name = "intentos_fallidos", nullable = false)
	@JdbcTypeCode(SqlTypes.TINYINT)
	private Short intentosFallidos;

	@Column(name = "bloqueado_hasta")
	private LocalDateTime bloqueadoHasta;

	@Column(name = "ultimo_acceso")
	private LocalDateTime ultimoAcceso;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	protected Usuario() {
	}

	public Long getId() {
		return id;
	}

	public Rol getRol() {
		return rol;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getCorreo() {
		return correo;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public boolean isCorreoVerificado() {
		return correoVerificado;
	}

	public Short getIntentosFallidos() {
		return intentosFallidos;
	}

	public LocalDateTime getBloqueadoHasta() {
		return bloqueadoHasta;
	}

	public LocalDateTime getUltimoAcceso() {
		return ultimoAcceso;
	}

	public LocalDateTime getDeletedAt() {
		return deletedAt;
	}

	public void registrarIntentoFallido() {
		short intentosActuales = intentosFallidos == null ? 0 : intentosFallidos;
		intentosFallidos = (short) Math.min(intentosActuales + 1, 10);
	}

	public void establecerBloqueadoHasta(LocalDateTime bloqueadoHasta) {
		this.bloqueadoHasta = bloqueadoHasta;
	}

	public void reiniciarBloqueo() {
		intentosFallidos = 0;
		bloqueadoHasta = null;
	}

	public void registrarAcceso(LocalDateTime fechaAcceso) {
		ultimoAcceso = fechaAcceso;
	}
}
