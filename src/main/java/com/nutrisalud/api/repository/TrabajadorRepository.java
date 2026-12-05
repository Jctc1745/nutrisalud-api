package com.nutrisalud.api.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.nutrisalud.api.entity.Trabajador;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    boolean existsByDni(String dni);
    boolean existsByCorreo(String correo);
    boolean existsByDniAndIdNot(String dni, Long id);
    boolean existsByCorreoAndIdNot(String correo, Long id);
    Optional<Trabajador> findByDni(String dni);

    @Query("SELECT DISTINCT t.empresa FROM Trabajador t ORDER BY t.empresa")
    List<String> listarEmpresas();
}