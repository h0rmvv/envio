package com.vetnova.envio.dto;

import com.vetnova.envio.enums.TipoEnvio;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnvioRequestDTO {
    
    @NotNull(message = "El idPedido es obligatorio")
    private Long idPedido;
    
    @NotNull(message = "El tipoEnvio es obligatorio")
    private TipoEnvio tipoEnvio;
    
    private Long idSucursalOrigen;
    
    private Long idSucursalDestino;
    
    private String direccionEntrega;

    @AssertTrue(message = "La direccionEntrega no puede estar vacía para un DESPACHO_CLIENTE")
    public boolean isDireccionValida() {
        if (TipoEnvio.DESPACHO_CLIENTE.equals(tipoEnvio)) {
            return direccionEntrega != null && !direccionEntrega.trim().isEmpty();
        }
        return true;
    }
}
