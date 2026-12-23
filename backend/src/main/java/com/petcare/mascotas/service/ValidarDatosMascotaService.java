package com.petcare.mascotas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.petcare.common.excepciones.ReglaNegocioException;
import com.petcare.mascotas.dto.MascotaRequest;
import com.petcare.mascotas.repository.MascotaRepository;

@Service
public class ValidarDatosMascotaService {

	private static final String ESPECIE_OBLIGATORIA = "La especie es obligatoria";
	private static final String RAZA_INCOMPATIBLE =
			"La raza no corresponde a la especie seleccionada";
	private static final String SEXO_INVALIDO =
			"El sexo debe ser macho, hembra o desconocido";
	private static final String PESO_INVALIDO = "El peso debe ser mayor que cero";
	private static final String FECHA_FUTURA =
			"La fecha de nacimiento no puede ser futura";
	private static final Set<String> SEXOS_PERMITIDOS =
			Set.of("macho", "hembra", "desconocido");

	private final MascotaRepository mascotaRepository;
	private final Clock clock;

	public ValidarDatosMascotaService(MascotaRepository mascotaRepository, Clock clock) {
		this.mascotaRepository = mascotaRepository;
		this.clock = clock;
	}

	public void validar(MascotaRequest solicitud) {
		validarEspecie(solicitud.especieId());
		validarSexo(solicitud.sexo());
		validarPeso(solicitud.pesoKg());
		validarFechaNacimiento(solicitud.fechaNacimiento());
		validarRaza(solicitud.especieId(), solicitud.razaId());
	}

	private void validarEspecie(Integer especieId) {
		if (especieId == null || !mascotaRepository.existeEspecie(especieId)) {
			throw new ReglaNegocioException(ESPECIE_OBLIGATORIA);
		}
	}

	private void validarSexo(String sexo) {
		if (!SEXOS_PERMITIDOS.contains(sexo)) {
			throw new ReglaNegocioException(SEXO_INVALIDO);
		}
	}

	private void validarPeso(java.math.BigDecimal pesoKg) {
		if (pesoKg != null && pesoKg.signum() <= 0) {
			throw new ReglaNegocioException(PESO_INVALIDO);
		}
	}

	private void validarFechaNacimiento(LocalDate fechaNacimiento) {
		if (fechaNacimiento != null
				&& fechaNacimiento.isAfter(LocalDate.now(clock))) {
			throw new ReglaNegocioException(FECHA_FUTURA);
		}
	}

	private void validarRaza(Integer especieId, Integer razaId) {
		if (razaId != null
				&& !mascotaRepository.existeRazaParaEspecie(razaId, especieId)) {
			throw new ReglaNegocioException(RAZA_INCOMPATIBLE);
		}
	}
}
