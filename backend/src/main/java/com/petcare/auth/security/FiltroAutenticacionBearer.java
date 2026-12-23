package com.petcare.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.petcare.auth.dto.SesionAutenticadaDto;
import com.petcare.auth.service.ValidarTokenService;
import com.petcare.common.excepciones.NoAutenticadoException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FiltroAutenticacionBearer extends OncePerRequestFilter {

	private static final String CABECERA_AUTHORIZATION = "Authorization";
	private static final String PREFIJO_BEARER = "Bearer ";

	private final ValidarTokenService validarTokenService;
	private final PuntoEntradaAutenticacion puntoEntradaAutenticacion;

	public FiltroAutenticacionBearer(ValidarTokenService validarTokenService,
			PuntoEntradaAutenticacion puntoEntradaAutenticacion) {
		this.validarTokenService = validarTokenService;
		this.puntoEntradaAutenticacion = puntoEntradaAutenticacion;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return "/api/auth/login".equals(request.getRequestURI());
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String authorization = request.getHeader(CABECERA_AUTHORIZATION);
		if (authorization == null) {
			filterChain.doFilter(request, response);
			return;
		}

		if (!authorization.regionMatches(true, 0, PREFIJO_BEARER, 0, PREFIJO_BEARER.length())) {
			puntoEntradaAutenticacion.commence(
					request, response, new BadCredentialsException("Credenciales inválidas"));
			return;
		}

		String token = authorization.substring(PREFIJO_BEARER.length()).trim();
		if (token.isEmpty()) {
			puntoEntradaAutenticacion.commence(
					request, response, new BadCredentialsException("Credenciales inválidas"));
			return;
		}

		try {
			SesionAutenticadaDto sesion = validarTokenService.validar(token);
			List<SimpleGrantedAuthority> autoridades = sesion.permisos().stream()
					.map(permiso -> new SimpleGrantedAuthority("PERM_" + permiso))
					.toList();
			UsernamePasswordAuthenticationToken autenticacion =
					new UsernamePasswordAuthenticationToken(sesion, null, autoridades);
			SecurityContextHolder.getContext().setAuthentication(autenticacion);
			filterChain.doFilter(request, response);
		} catch (NoAutenticadoException excepcion) {
			SecurityContextHolder.clearContext();
			puntoEntradaAutenticacion.commence(
					request, response, new BadCredentialsException("Credenciales inválidas"));
		} catch (DataAccessException excepcion) {
			SecurityContextHolder.clearContext();
			puntoEntradaAutenticacion.escribirErrorInterno(response);
		}
	}
}
