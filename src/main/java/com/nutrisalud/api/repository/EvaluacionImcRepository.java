
package com.nutrisalud.api.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.nutrisalud.api.entity.EvaluacionImc;

public interface EvaluacionImcRepository extends JpaRepository<EvaluacionImc, Long> {

    @Query("""
            SELECT e FROM EvaluacionImc e JOIN FETCH e.trabajador t
            WHERE (:dni = '' OR t.dni = :dni)
              AND e.anulada = false
              AND e.fechaEvaluacion >= :desde
              AND e.fechaEvaluacion < :hasta
            ORDER BY e.fechaEvaluacion DESC
            """)
    List<EvaluacionImc> buscar(@Param("dni") String dni,
                               @Param("desde") LocalDateTime desde,
                               @Param("hasta") LocalDateTime hasta);
}
