package com.petcare.catalogos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.catalogos.dto.EspecieCatalogoDto;
import com.petcare.catalogos.repository.EspecieRepository;

@ExtendWith(MockitoExtension.class)
class ListarEspeciesServiceTest {

	@Mock
	private EspecieRepository especieRepository;

	@InjectMocks
	private ListarEspeciesService service;

	@Test
	void agrupaLasRazasDentroDeLaEspecie() {
		when(especieRepository.buscarTodas()).thenReturn(List.of(
				Map.of(
						"especie_id", 1,
						"especie_nombre", "Perro",
						"raza_id", 10,
						"raza_nombre", "Labrador"),
				Map.of(
						"especie_id", 1,
						"especie_nombre", "Perro",
						"raza_id", 11,
						"raza_nombre", "Criollo")));

		List<EspecieCatalogoDto> resultado = service.listar();

		assertThat(resultado).hasSize(1);
		assertThat(resultado.getFirst().razas()).hasSize(2);
		assertThat(resultado.getFirst().razas().getFirst().nombre())
				.isEqualTo("Labrador");
	}
}
