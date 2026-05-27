package com.vetnova.envio.controller;

import com.vetnova.envio.dto.EnvioRequestDTO;
import com.vetnova.envio.dto.EnvioResponseDTO;
import com.vetnova.envio.dto.TrackingRequestDTO;
import com.vetnova.envio.entity.HistorialTracking;
import com.vetnova.envio.service.EnvioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/envios")
@RequiredArgsConstructor
public class EnvioController {

    private final EnvioService envioService;

    @PostMapping
    public ResponseEntity<EnvioResponseDTO> crearEnvio(@Valid @RequestBody EnvioRequestDTO requestDTO) {
        EnvioResponseDTO response = envioService.crearEnvio(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<EnvioResponseDTO> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody TrackingRequestDTO trackingDTO) {
        EnvioResponseDTO response = envioService.actualizarEstado(id, trackingDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{idPedido}/tracking")
    public ResponseEntity<List<HistorialTracking>> obtenerTrazabilidad(@PathVariable Long idPedido) {
        List<HistorialTracking> trazabilidad = envioService.obtenerTrazabilidad(idPedido);
        return ResponseEntity.ok(trazabilidad);
    }
}
