package com.manresa.blogging_platform_api.dto.error;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponse {
    private String message;     // El mensaje amigable ("Post no encontrado")
    private int status;         // El número del error (ej: 400)
    private LocalDateTime time; // La fecha y hora exacta del error
}