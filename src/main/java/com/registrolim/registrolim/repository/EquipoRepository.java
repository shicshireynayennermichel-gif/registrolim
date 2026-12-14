
package com.registrolim.registrolim.repository;

import com.registrolim.registrolim.entity.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    boolean existsBySerie(String serie);

}
