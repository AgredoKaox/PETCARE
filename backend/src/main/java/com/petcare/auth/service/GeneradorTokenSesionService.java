package com.petcare.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

@Service
public class GeneradorTokenSesionService {

	private static final int LONGITUD_TOKEN_BYTES = 32;

	private final SecureRandom secureRandom = new SecureRandom();

	public String generarToken() {
		byte[] bytes = new byte[LONGITUD_TOKEN_BYTES];
		secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	public String calcularHash(String token) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		} catch (NoSuchAlgorithmException excepcion) {
			throw new IllegalStateException("No se pudo calcular el hash del token", excepcion);
		}
	}
}
