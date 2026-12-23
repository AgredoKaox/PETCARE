package com.petcare.auth.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PermisoRolRepository {

	private static final String CONSULTAR_PERMISOS =
			"SELECT permiso FROM vista_permisos_rol WHERE rol_id = ?";

	private final JdbcTemplate jdbcTemplate;

	public PermisoRolRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<String> buscarPorRolId(Short rolId) {
		return jdbcTemplate.queryForList(CONSULTAR_PERMISOS, String.class, rolId);
	}
}
