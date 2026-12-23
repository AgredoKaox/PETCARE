package com.petcare.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import com.petcare.auth.security.FiltroAutenticacionBearer;
import com.petcare.auth.security.PuntoEntradaAutenticacion;

@Configuration
@EnableMethodSecurity
public class ConfiguracionSeguridad {

	private final CorsConfigurationSource corsConfigurationSource;
	private final FiltroAutenticacionBearer filtroAutenticacionBearer;
	private final PuntoEntradaAutenticacion puntoEntradaAutenticacion;

	public ConfiguracionSeguridad(CorsConfigurationSource corsConfigurationSource,
			FiltroAutenticacionBearer filtroAutenticacionBearer,
			PuntoEntradaAutenticacion puntoEntradaAutenticacion) {
		this.corsConfigurationSource = corsConfigurationSource;
		this.filtroAutenticacionBearer = filtroAutenticacionBearer;
		this.puntoEntradaAutenticacion = puntoEntradaAutenticacion;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.cors(cors -> cors.configurationSource(corsConfigurationSource))
				.httpBasic(httpBasic -> httpBasic.disable())
				.formLogin(formLogin -> formLogin.disable())
				.sessionManagement(session -> session
						.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
				.addFilterBefore(
						filtroAutenticacionBearer,
						UsernamePasswordAuthenticationFilter.class)
				.authorizeHttpRequests(autorizaciones -> autorizaciones
						.requestMatchers(org.springframework.http.HttpMethod.GET, "/api/salud").permitAll()
						.requestMatchers(org.springframework.http.HttpMethod.POST, "/api/auth/login").permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(excepciones -> excepciones
						.authenticationEntryPoint(puntoEntradaAutenticacion));

		return http.build();
	}

	@Bean
	public BCryptPasswordEncoder bCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	@ConditionalOnMissingBean(UserDetailsService.class)
	public UserDetailsService userDetailsService() {
		return nombreUsuario -> {
			throw new UsernameNotFoundException("Usuario no encontrado");
		};
	}
}
