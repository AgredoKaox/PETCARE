package com.petcare.catalogos.repository;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EspecieRepository {

	private final JdbcClient jdbcClient;

	public EspecieRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public List<Map<String, Object>> buscarTodas() {
		return jdbcClient.sql("""
				SELECT e.id AS especie_id,
					e.nombre AS especie_nombre,
					r.id AS raza_id,
					r.nombre AS raza_nombre
				FROM especies e
				LEFT JOIN razas r ON r.especie_id = e.id
				ORDER BY e.id, r.id
				""")
				.query((resultSet, fila) -> convertirFila(resultSet))
				.list();
	}

	private Map<String, Object> convertirFila(java.sql.ResultSet resultSet)
			throws java.sql.SQLException {
		Map<String, Object> fila = new LinkedHashMap<>();
		fila.put("especie_id", resultSet.getInt("especie_id"));
		fila.put("especie_nombre", resultSet.getString("especie_nombre"));
		fila.put("raza_id", resultSet.getObject("raza_id"));
		fila.put("raza_nombre", resultSet.getString("raza_nombre"));
		return fila;
	}
}
