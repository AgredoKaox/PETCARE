package com.petcare.dashboard.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardUsuarioRepository {

	private final JdbcClient jdbcClient;

	public DashboardUsuarioRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public Map<String, Object> buscarPorUsuarioId(Long usuarioId) {
		return jdbcClient.sql("""
				SELECT
					total_mascotas,
					citas_proximas_7d,
					vacunas_pendientes_30d,
					vacunas_vencidas,
					tratamientos_activos,
					alertas_pendientes
				FROM vista_dashboard_usuario
				WHERE usuario_id = :usuarioId
				""")
				.param("usuarioId", usuarioId)
				.query((resultSet, fila) -> convertirFila(resultSet))
				.single();
	}

	private Map<String, Object> convertirFila(ResultSet resultSet) throws SQLException {
		Map<String, Object> fila = new LinkedHashMap<>();
		fila.put("total_mascotas", resultSet.getLong("total_mascotas"));
		fila.put("citas_proximas_7d", resultSet.getLong("citas_proximas_7d"));
		fila.put("vacunas_pendientes_30d",
				resultSet.getLong("vacunas_pendientes_30d"));
		fila.put("vacunas_vencidas", resultSet.getLong("vacunas_vencidas"));
		fila.put("tratamientos_activos", resultSet.getLong("tratamientos_activos"));
		fila.put("alertas_pendientes", resultSet.getLong("alertas_pendientes"));
		return fila;
	}
}
