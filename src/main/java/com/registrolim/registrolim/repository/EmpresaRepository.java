package com.registrolim.registrolim.repository;

import com.registrolim.registrolim.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
}