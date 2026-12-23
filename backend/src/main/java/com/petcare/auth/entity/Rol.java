package com.petcare.auth.entity;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Immutable
@Table(name = "roles")
public class Rol {

	@Id
	@JdbcTypeCode(SqlTypes.TINYINT)
	private Short id;

	@Column(name = "nombre", nullable = false, length = 30)
	private String nombre;

	protected Rol() {
	}

	public Short getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}
}
