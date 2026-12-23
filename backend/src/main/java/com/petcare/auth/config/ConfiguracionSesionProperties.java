package com.petcare.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;

@Validated
@ConfigurationProperties("petcare.sesion")
public record ConfiguracionSesionProperties(
		@Min(1) long inactividadMinutos,
		@Min(1) long expiracionHoras) {
}
