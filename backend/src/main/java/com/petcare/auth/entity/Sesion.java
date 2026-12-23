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
@Table(name = "sesiones")
public class Sesion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@Column(name = "token_hash", nullable = false, columnDefinition = "CHAR(64)")
	private String tokenHash;

	@Column(name = "dispositivo", length = 150)
	private String dispositivo;

	@Column(name = "ip", length = 45)
	private String ip;

	@Column(name = "creada_en", nullable = false)
	private LocalDateTime creadaEn;

	@Column(name = "ultima_actividad", nullable = false)
	private LocalDateTime ultimaActividad;

	@Column(name = "expira_en", nullable = false)
	private LocalDateTime expiraEn;

	@Column(name = "aviso_inactividad_en")
	private LocalDateTime avisoInactividadEn;

	@Column(name = "cerrada_en")
	private LocalDateTime cerradaEn;

	@Column(name = "motivo_cierre", length = 20)
	private String motivoCierre;

	protected Sesion() {
	}

	public Sesion(Usuario usuario, String tokenHash, String dispositivo, String ip,
			LocalDateTime creadaEn, LocalDateTime ultimaActividad, LocalDateTime expiraEn) {
		this.usuario = usuario;
		this.tokenHash = tokenHash;
		this.dispositivo = dispositivo;
		this.ip = ip;
		this.creadaEn = creadaEn;
		this.ultimaActividad = ultimaActividad;
		this.expiraEn = expiraEn;
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public String getDispositivo() {
		return dispositivo;
	}

	public String getIp() {
		return ip;
	}

	public LocalDateTime getCreadaEn() {
		return creadaEn;
	}

	public LocalDateTime getUltimaActividad() {
		return ultimaActividad;
	}

	public LocalDateTime getExpiraEn() {
		return expiraEn;
	}

	public LocalDateTime getAvisoInactividadEn() {
		return avisoInactividadEn;
	}

	public LocalDateTime getCerradaEn() {
		return cerradaEn;
	}

	public String getMotivoCierre() {
		return motivoCierre;
	}

	public void cerrar(LocalDateTime fechaCierre, String motivo) {
		cerradaEn = fechaCierre;
		motivoCierre = motivo;
	}
}
