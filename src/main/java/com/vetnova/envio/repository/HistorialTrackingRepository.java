package com.vetnova.envio.repository;

import com.vetnova.envio.entity.HistorialTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialTrackingRepository extends JpaRepository<HistorialTracking, Long> {
    List<HistorialTracking> findByEnvioIdOrderByFechaRegistroDesc(Long envioId);
}
