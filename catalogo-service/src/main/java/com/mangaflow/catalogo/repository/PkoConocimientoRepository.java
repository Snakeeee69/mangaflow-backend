package com.mangaflow.catalogo.repository;

import com.mangaflow.catalogo.model.PkoConocimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PkoConocimientoRepository extends JpaRepository<PkoConocimiento, Long> {
    List<PkoConocimiento> findAllByOrderByPrioridadDesc();
}