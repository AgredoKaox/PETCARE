package com.petcare.common.salud;

import java.time.LocalDateTime;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SaludRepository {

	private final JdbcClient jdbcClient;

	public SaludRepository(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	public LocalDateTime consultarHoraServidor() {
		return jdbcClient.sql("SELECT NOW()")
				.query(LocalDateTime.class)
				.single();
	}
}
