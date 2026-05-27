package com.vetnova.envio.service;

import com.vetnova.envio.dto.EnvioRequestDTO;
import com.vetnova.envio.dto.EnvioResponseDTO;
import com.vetnova.envio.dto.TrackingRequestDTO;
import com.vetnova.envio.entity.HistorialTracking;

import java.util.List;

public interface EnvioService {
    EnvioResponseDTO crearEnvio(EnvioRequestDTO requestDTO);
    EnvioResponseDTO actualizarEstado(Long id, TrackingRequestDTO trackingDTO);
    List<HistorialTracking> obtenerTrazabilidad(Long idPedido);
}
