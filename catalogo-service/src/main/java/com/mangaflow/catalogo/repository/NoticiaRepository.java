package com.mangaflow.catalogo.repository;

import com.mangaflow.catalogo.model.Noticia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticiaRepository extends JpaRepository<Noticia, Long> {
    List<Noticia> findAllByOrderByIdDesc();
}