package com.petcare.mascotas.integration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.h2.api.Trigger;

public class MascotasHistorialTrigger implements Trigger {

	@Override
	public void init(
			Connection connection,
			String schemaName,
			String triggerName,
			String tableName,
			boolean before,
			int type) {
	}

	@Override
	public void fire(Connection connection, Object[] oldRow, Object[] newRow)
			throws SQLException {
		long usuarioId;
		try (PreparedStatement consulta = connection.prepareStatement(
				"SELECT @usuario_actual");
				ResultSet resultado = consulta.executeQuery()) {
			resultado.next();
			usuarioId = resultado.getLong(1);
		}

		try (PreparedStatement insert = connection.prepareStatement("""
				INSERT INTO historial_cambios (
					usuario_id,
					tabla_afectada,
					registro_id,
					accion
				) VALUES (?, ?, ?, ?)
				""")) {
			insert.setLong(1, usuarioId);
			insert.setString(2, "mascotas");
			insert.setLong(3, ((Number) newRow[0]).longValue());
			insert.setString(4, "update");
			insert.executeUpdate();
		}
	}

	@Override
	public void close() {
	}

	@Override
	public void remove() {
	}
}
