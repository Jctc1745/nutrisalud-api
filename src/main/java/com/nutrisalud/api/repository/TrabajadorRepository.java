package com.nutrisalud.api.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.nutrisalud.api.entity.Trabajador;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    boolean existsByDni(String dni);
    boolean existsByCorreo(String correo);
    Optional<Trabajador> findByDni(String dni);
}