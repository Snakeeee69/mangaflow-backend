package com.mangaflow.catalogo.repository;

import com.mangaflow.catalogo.model.VotoPeticion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VotoPeticionRepository extends JpaRepository<VotoPeticion, Long> {
    Optional<VotoPeticion> findByPeticionIdAndPersonaId(Long peticionId, Long personaId);
}