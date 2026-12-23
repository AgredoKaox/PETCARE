package com.petcare.catalogos.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.petcare.catalogos.dto.EspecieCatalogoDto;
import com.petcare.catalogos.dto.RazaCatalogoDto;
import com.petcare.catalogos.repository.EspecieRepository;

@Service
public class ListarEspeciesService {

	private final EspecieRepository especieRepository;

	public ListarEspeciesService(EspecieRepository especieRepository) {
		this.especieRepository = especieRepository;
	}

	@Transactional(readOnly = true)
	public List<EspecieCatalogoDto> listar() {
		Map<Integer, String> nombresEspecies = new LinkedHashMap<>();
		Map<Integer, List<RazaCatalogoDto>> razasPorEspecie =
				new LinkedHashMap<>();

		for (Map<String, Object> fila : especieRepository.buscarTodas()) {
			Integer especieId = obtenerInteger(fila, "especie_id");
			nombresEspecies.putIfAbsent(
					especieId,
					obtenerString(fila, "especie_nombre"));
			razasPorEspecie.computeIfAbsent(especieId, clave -> new java.util.ArrayList<>());

			Object razaId = fila.get("raza_id");
			if (razaId instanceof Number numero) {
				razasPorEspecie.get(especieId).add(
						new RazaCatalogoDto(
								numero.intValue(),
								obtenerString(fila, "raza_nombre")));
			}
		}

		return nombresEspecies.entrySet().stream()
				.map(entrada -> new EspecieCatalogoDto(
						entrada.getKey(),
						entrada.getValue(),
						razasPorEspecie.get(entrada.getKey())))
				.toList();
	}

	private Integer obtenerInteger(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor instanceof Number numero ? numero.intValue() : null;
	}

	private String obtenerString(Map<String, Object> fila, String columna) {
		Object valor = fila.get(columna);
		return valor == null ? null : valor.toString();
	}
}
