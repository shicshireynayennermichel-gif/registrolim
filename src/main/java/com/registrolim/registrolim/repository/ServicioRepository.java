
package com.registrolim.registrolim.repository;

import com.registrolim.registrolim.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    @Query(value = """
        SELECT s.*
        FROM servicios s
        LEFT JOIN equipos e ON e.id = s.equipo_id
        WHERE LOWER(COALESCE(e.serie, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
           OR LOWER(COALESCE(e.modelo, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
           OR LOWER(COALESCE(e.marca, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
           OR LOWER(COALESCE(s.tipo_servicio, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
           OR LOWER(COALESCE(s.diagnostico, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
           OR LOWER(COALESCE(s.solucion, '')) 
                  LIKE LOWER(CONCAT('%', :termino, '%'))
        ORDER BY s.fecha_ingreso DESC
        """, nativeQuery = true)
    List<Servicio> buscarPorPalabraOSerie(
            @Param("termino") String termino
    );
    List<Servicio> findByEquipoIdOrderByFechaIngresoDesc(Long equipoId);
}
