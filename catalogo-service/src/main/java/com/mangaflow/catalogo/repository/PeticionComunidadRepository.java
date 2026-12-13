package com.mangaflow.catalogo.repository;

import com.mangaflow.catalogo.model.PeticionComunidad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PeticionComunidadRepository extends JpaRepository<PeticionComunidad, Long> {
    List<PeticionComunidad> findAllByOrderByIdDesc();
}