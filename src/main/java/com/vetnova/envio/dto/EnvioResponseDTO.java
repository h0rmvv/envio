package com.vetnova.envio.dto;

import com.vetnova.envio.enums.EstadoEnvio;
import com.vetnova.envio.enums.TipoEnvio;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class EnvioResponseDTO {
    private Long id;
    private Long idPedido;
    private TipoEnvio tipoEnvio;
    private Long idSucursalOrigen;
    private Long idSucursalDestino;
    private String direccionEntrega;
    private EstadoEnvio estadoActual;
    private LocalDateTime fechaCreacion;
}
