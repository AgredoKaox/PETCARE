package com.petcare.dashboard.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petcare.dashboard.dto.DashboardPropietarioDto;
import com.petcare.dashboard.repository.DashboardUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ObtenerDashboardPropietarioServiceTest {

	@Mock
	private DashboardUsuarioRepository dashboardUsuarioRepository;

	@InjectMocks
	private ObtenerDashboardPropietarioService service;

	@Test
	void convierteLosCamposDeLaVistaADtoCamelCase() {
		when(dashboardUsuarioRepository.buscarPorUsuarioId(1L))
				.thenReturn(Map.of(
						"total_mascotas", 2L,
						"citas_proximas_7d", 3L,
						"vacunas_pendientes_30d", 4L,
						"vacunas_vencidas", 5L,
						"tratamientos_activos", 6L,
						"alertas_pendientes", 7L));

		DashboardPropietarioDto resultado = service.obtener(1L);

		assertThat(resultado.totalMascotas()).isEqualTo(2L);
		assertThat(resultado.citasProximas7d()).isEqualTo(3L);
		assertThat(resultado.vacunasPendientes30d()).isEqualTo(4L);
		assertThat(resultado.vacunasVencidas()).isEqualTo(5L);
		assertThat(resultado.tratamientosActivos()).isEqualTo(6L);
		assertThat(resultado.alertasPendientes()).isEqualTo(7L);
		verify(dashboardUsuarioRepository).buscarPorUsuarioId(1L);
	}
}
