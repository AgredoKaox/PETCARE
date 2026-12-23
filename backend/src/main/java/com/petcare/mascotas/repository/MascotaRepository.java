package com.petcare.mascotas.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.petcare.mascotas.dto.MascotaRequest;

@Repository
public class MascotaRepository {

	private final JdbcClient jdbcClient;

	public MascotaRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public List<Map<String, Object>> buscarTodas(Long usuarioId) {
		return jdbcClient.sql("""
				SELECT m.id, m.nombre, m.especie_id, m.raza_id,
					e.nombre AS especie, r.nombre AS raza,
					m.fecha_nacimiento, m.peso_kg, m.sexo, m.color,
					m.microchip, m.foto_perfil_url
				FROM mascotas m
				JOIN especies e ON e.id = m.especie_id
				LEFT JOIN razas r ON r.id = m.raza_id
					AND r.especie_id = m.especie_id
				WHERE m.usuario_id = :usuarioId
					AND m.deleted_at IS NULL
				ORDER BY m.id
				""")
				.param("usuarioId", usuarioId)
				.query((resultSet, fila) -> convertirFila(resultSet))
				.list();
	}

	public Optional<Map<String, Object>> buscarPorIdPropietario(
			Long mascotaId,
			Long usuarioId) {
		return jdbcClient.sql("""
				SELECT m.id, m.nombre, m.especie_id, m.raza_id,
					e.nombre AS especie, r.nombre AS raza,
					m.fecha_nacimiento, m.peso_kg, m.sexo, m.color,
					m.microchip, m.foto_perfil_url
				FROM mascotas m
				JOIN especies e ON e.id = m.especie_id
				LEFT JOIN razas r ON r.id = m.raza_id
					AND r.especie_id = m.especie_id
				WHERE m.id = :mascotaId
					AND m.usuario_id = :usuarioId
					AND m.deleted_at IS NULL
				""")
				.param("mascotaId", mascotaId)
				.param("usuarioId", usuarioId)
				.query((resultSet, fila) -> convertirFila(resultSet))
				.optional();
	}

	public long contarActivas(Long usuarioId) {
		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM mascotas
				WHERE usuario_id = :usuarioId
					AND deleted_at IS NULL
				""")
				.param("usuarioId", usuarioId)
				.query(Long.class)
				.single();
	}

	public boolean existeMicrochip(String microchip) {
		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM mascotas
				WHERE microchip = :microchip
				""")
				.param("microchip", microchip)
				.query(Long.class)
				.single() > 0;
	}

	public boolean existeEspecie(Integer especieId) {
		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM especies
				WHERE id = :especieId
				""")
				.param("especieId", especieId)
				.query(Long.class)
				.single() > 0;
	}

	public boolean existeRazaParaEspecie(Integer razaId, Integer especieId) {
		return jdbcClient.sql("""
				SELECT COUNT(*)
				FROM razas
				WHERE id = :razaId
					AND especie_id = :especieId
				""")
				.param("razaId", razaId)
				.param("especieId", especieId)
				.query(Long.class)
				.single() > 0;
	}

	public Long crear(Long usuarioId, MascotaRequest solicitud) {
		jdbcClient.sql("""
				INSERT INTO mascotas (
					usuario_id, especie_id, raza_id, nombre,
					fecha_nacimiento, peso_kg, sexo, color,
					microchip, foto_perfil_url
				) VALUES (
					:usuarioId, :especieId, :razaId, :nombre,
					:fechaNacimiento, :pesoKg, :sexo, :color,
					:microchip, :fotoPerfilUrl
				)
				""")
				.param("usuarioId", usuarioId)
				.param("especieId", solicitud.especieId())
				.param("razaId", solicitud.razaId())
				.param("nombre", solicitud.nombre())
				.param("fechaNacimiento", solicitud.fechaNacimiento())
				.param("pesoKg", solicitud.pesoKg())
				.param("sexo", solicitud.sexo())
				.param("color", solicitud.color())
				.param("microchip", solicitud.microchip())
				.param("fotoPerfilUrl", solicitud.fotoPerfilUrl())
				.update();
		return jdbcClient.sql("SELECT LAST_INSERT_ID()")
				.query(Long.class)
				.single();
	}

	public void editar(Long mascotaId, Long usuarioId, MascotaRequest solicitud) {
		jdbcClient.sql("""
				UPDATE mascotas
				SET especie_id = :especieId,
					raza_id = :razaId,
					nombre = :nombre,
					fecha_nacimiento = :fechaNacimiento,
					peso_kg = :pesoKg,
					sexo = :sexo,
					color = :color,
					microchip = :microchip,
					foto_perfil_url = :fotoPerfilUrl
				WHERE id = :mascotaId
					AND usuario_id = :usuarioId
					AND deleted_at IS NULL
				""")
				.param("mascotaId", mascotaId)
				.param("usuarioId", usuarioId)
				.param("especieId", solicitud.especieId())
				.param("razaId", solicitud.razaId())
				.param("nombre", solicitud.nombre())
				.param("fechaNacimiento", solicitud.fechaNacimiento())
				.param("pesoKg", solicitud.pesoKg())
				.param("sexo", solicitud.sexo())
				.param("color", solicitud.color())
				.param("microchip", solicitud.microchip())
				.param("fotoPerfilUrl", solicitud.fotoPerfilUrl())
				.update();
	}

	public void eliminar(Long mascotaId, Long usuarioId) {
		jdbcClient.sql("""
				UPDATE mascotas
				SET deleted_at = CURRENT_TIMESTAMP
				WHERE id = :mascotaId
					AND usuario_id = :usuarioId
					AND deleted_at IS NULL
				""")
				.param("mascotaId", mascotaId)
				.param("usuarioId", usuarioId)
				.update();
	}

	public void fijarUsuarioActual(Long usuarioId) {
		jdbcClient.sql("SET @usuario_actual = :usuarioId")
				.param("usuarioId", usuarioId)
				.update();
	}

	private Map<String, Object> convertirFila(ResultSet resultSet) throws SQLException {
		Map<String, Object> fila = new LinkedHashMap<>();
		fila.put("id", resultSet.getLong("id"));
		fila.put("nombre", resultSet.getString("nombre"));
		fila.put("especie_id", resultSet.getInt("especie_id"));
		fila.put("raza_id", obtenerIntegerNulo(resultSet, "raza_id"));
		fila.put("especie", resultSet.getString("especie"));
		fila.put("raza", resultSet.getString("raza"));
		fila.put("fecha_nacimiento", obtenerFecha(resultSet, "fecha_nacimiento"));
		fila.put("peso_kg", resultSet.getBigDecimal("peso_kg"));
		fila.put("sexo", resultSet.getString("sexo"));
		fila.put("color", resultSet.getString("color"));
		fila.put("microchip", resultSet.getString("microchip"));
		fila.put("foto_perfil_url", resultSet.getString("foto_perfil_url"));
		return fila;
	}

	private Integer obtenerIntegerNulo(ResultSet resultSet, String columna)
			throws SQLException {
		int valor = resultSet.getInt(columna);
		return resultSet.wasNull() ? null : valor;
	}

	private java.time.LocalDate obtenerFecha(ResultSet resultSet, String columna)
			throws SQLException {
		java.sql.Date fecha = resultSet.getDate(columna);
		return fecha == null ? null : fecha.toLocalDate();
	}
}
