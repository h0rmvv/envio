package com.vetnova.envio.feign;

import com.vetnova.envio.dto.NotificacionRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "vetnova-notificaciones", url = "${notificaciones.service.url}")
public interface NotificacionesClient {
    
    @PostMapping("/api/v1/notificaciones")
    void enviarNotificacion(@RequestBody NotificacionRequestDTO request);
}
