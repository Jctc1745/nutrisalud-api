package com.nutrisalud.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.nutrisalud.api.entity.NotificacionCorreo;

public interface NotificacionCorreoRepository extends JpaRepository<NotificacionCorreo, Long> {
}