package com.vetnova.envio.dto;

import com.vetnova.envio.enums.EstadoEnvio;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TrackingRequestDTO {
    
    @NotNull(message = "El estado es obligatorio")
    private EstadoEnvio estado;
    
    private String observacion;
}
