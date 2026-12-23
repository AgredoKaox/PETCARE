package com.petcare.common.salud;

import java.time.LocalDateTime;

public record SaludDto(String estado, LocalDateTime horaServidor) {
}
