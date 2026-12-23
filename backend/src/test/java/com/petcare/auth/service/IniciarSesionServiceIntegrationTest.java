package com.petcare.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.petcare.auth.dto.DatosConexion;
import com.petcare.auth.dto.LoginRequest;
import com.petcare.common.excepciones.NoAutenticadoException;

@SpringBootTest
@ActiveProfiles("test")
class IniciarSesionServiceIntegrationTest {

	private static final String CORREO = "laura.gomez@example.test";

	@Autowired
	private IniciarSesionService iniciarSesionService;
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void prepararUsuario() {
		jdbcTemplate.update("DELETE FROM auditoria");
		jdbcTemplate.update("DELETE FROM sesiones");
		jdbcTemplate.update("DELETE FROM usuarios");
		jdbcTemplate.update("DELETE FROM roles");
		jdbcTemplate.update(
				"INSERT INTO roles (id, nombre) VALUES (?, ?)",
				1,
				"Usuario");
		jdbcTemplate.update("""
				INSERT INTO usuarios (
				    id, rol_id, nombre_completo, correo, password_hash,
				    correo_verificado, intentos_fallidos, bloqueado_hasta,
				    ultimo_acceso, deleted_at
				) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""",
				1L,
				1,
				"Laura Gomez",
				CORREO,
				passwordEncoder.encode("Password1!"),
				true,
				0,
				null,
				null,
				null);
	}

	@Test
	void persisteCincoIntentosFallidosYElBloqueo() {
		for (int intento = 0; intento < 5; intento++) {
			assertThatThrownBy(() -> iniciarSesionService.iniciar(
					new LoginRequest(CORREO, "incorrecta"),
					new DatosConexion("127.0.0.1", "Prueba")))
					.isInstanceOf(NoAutenticadoException.class)
					.hasMessage("Correo o contraseña incorrectos");
		}

		Integer intentos = jdbcTemplate.queryForObject(
				"SELECT intentos_fallidos FROM usuarios WHERE id = ?",
				Integer.class,
				1L);
		Object bloqueadoHasta = jdbcTemplate.queryForObject(
				"SELECT bloqueado_hasta FROM usuarios WHERE id = ?",
				Object.class,
				1L);
		Integer loginFallido = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM auditoria WHERE accion = ?",
				Integer.class,
				"login_fallido");
		Integer bloqueoTemporal = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM auditoria WHERE accion = ?",
				Integer.class,
				"bloqueo_temporal");

		assertThat(intentos).isEqualTo(5);
		assertThat(bloqueadoHasta).isNotNull();
		assertThat(loginFallido).isEqualTo(5);
		assertThat(bloqueoTemporal).isEqualTo(1);
	}
}
