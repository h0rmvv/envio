package com.vetnova.envio.service;

import com.vetnova.envio.dto.EnvioRequestDTO;
import com.vetnova.envio.dto.EnvioResponseDTO;
import com.vetnova.envio.dto.NotificacionRequestDTO;
import com.vetnova.envio.dto.TrackingRequestDTO;
import com.vetnova.envio.entity.Envio;
import com.vetnova.envio.entity.HistorialTracking;
import com.vetnova.envio.enums.EstadoEnvio;
import com.vetnova.envio.exception.InvalidShippingStateException;
import com.vetnova.envio.feign.NotificacionesClient;
import com.vetnova.envio.repository.EnvioRepository;
import com.vetnova.envio.repository.HistorialTrackingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnvioServiceImpl implements EnvioService {

    private final EnvioRepository envioRepository;
    private final HistorialTrackingRepository trackingRepository;
    private final NotificacionesClient notificacionesClient;

    @Override
    @Transactional
    public EnvioResponseDTO crearEnvio(EnvioRequestDTO requestDTO) {
        log.info("Iniciando creación de envío para pedido ID: {}", requestDTO.getIdPedido());

        Envio envio = Envio.builder()
                .idPedido(requestDTO.getIdPedido())
                .tipoEnvio(requestDTO.getTipoEnvio())
                .idSucursalOrigen(requestDTO.getIdSucursalOrigen())
                .idSucursalDestino(requestDTO.getIdSucursalDestino())
                .direccionEntrega(requestDTO.getDireccionEntrega())
                .estadoActual(EstadoEnvio.PREPARANDO)
                .build();

        Envio savedEnvio = envioRepository.save(envio);

        HistorialTracking tracking = HistorialTracking.builder()
                .estado(EstadoEnvio.PREPARANDO)
                .observacion("El envío está siendo preparado")
                .envio(savedEnvio)
                .build();

        trackingRepository.save(tracking);
        log.info("Envío creado exitosamente con ID: {} en estado PREPARANDO", savedEnvio.getId());

        return mapToResponseDTO(savedEnvio);
    }

    @Override
    @Transactional
    public EnvioResponseDTO actualizarEstado(Long id, TrackingRequestDTO trackingDTO) {
        log.info("Actualizando estado de envío ID: {} a {}", id, trackingDTO.getEstado());

        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con ID: " + id));

        if (envio.getEstadoActual() == EstadoEnvio.ENTREGADO || envio.getEstadoActual() == EstadoEnvio.CANCELADO) {
            log.error("Fallo al actualizar estado. El envío {} ya se encuentra en un estado final: {}", id, envio.getEstadoActual());
            throw new InvalidShippingStateException("No se puede modificar un envío que ya está en estado " + envio.getEstadoActual());
        }

        envio.setEstadoActual(trackingDTO.getEstado());
        Envio updatedEnvio = envioRepository.save(envio);

        HistorialTracking tracking = HistorialTracking.builder()
                .estado(trackingDTO.getEstado())
                .observacion(trackingDTO.getObservacion())
                .envio(updatedEnvio)
                .build();

        trackingRepository.save(tracking);
        log.info("Estado del envío {} actualizado a {}", updatedEnvio.getId(), trackingDTO.getEstado());

        if (trackingDTO.getEstado() == EstadoEnvio.ENTREGADO) {
            notificarEntrega(updatedEnvio);
        }

        return mapToResponseDTO(updatedEnvio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistorialTracking> obtenerTrazabilidad(Long idPedido) {
        Envio envio = envioRepository.findByIdPedido(idPedido)
                .orElseThrow(() -> new RuntimeException("No existe envío para el pedido ID: " + idPedido));
                
        return trackingRepository.findByEnvioIdOrderByFechaRegistroDesc(envio.getId());
    }
    
    private void notificarEntrega(Envio envio) {
        try {
            log.info("Enviando notificación de entrega al microservicio de notificaciones para pedido ID: {}", envio.getIdPedido());
            NotificacionRequestDTO notificacion = new NotificacionRequestDTO(
                    envio.getIdPedido(),
                    "Su pedido ha sido entregado exitosamente en " + 
                    (envio.getDireccionEntrega() != null ? envio.getDireccionEntrega() : "sucursal destino")
            );
            notificacionesClient.enviarNotificacion(notificacion);
        } catch (Exception e) {
            log.error("Error al enviar notificación de entrega para el pedido ID: {}. Causa: {}", envio.getIdPedido(), e.getMessage());
            // No se lanza la excepción para no revertir la transacción del cambio de estado si la notificación falla.
        }
    }

    private EnvioResponseDTO mapToResponseDTO(Envio envio) {
        return EnvioResponseDTO.builder()
                .id(envio.getId())
                .idPedido(envio.getIdPedido())
                .tipoEnvio(envio.getTipoEnvio())
                .idSucursalOrigen(envio.getIdSucursalOrigen())
                .idSucursalDestino(envio.getIdSucursalDestino())
                .direccionEntrega(envio.getDireccionEntrega())
                .estadoActual(envio.getEstadoActual())
                .fechaCreacion(envio.getFechaCreacion())
                .build();
    }
}
