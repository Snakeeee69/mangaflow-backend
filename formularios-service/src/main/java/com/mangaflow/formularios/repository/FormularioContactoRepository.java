package com.mangaflow.formularios.repository;

import com.mangaflow.formularios.model.EstadoFormulario;
import com.mangaflow.formularios.model.FormularioContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormularioContactoRepository extends JpaRepository<FormularioContacto, Long> {

    List<FormularioContacto> findAllByOrderByFechaCreacionDesc();

    List<FormularioContacto> findByEstadoOrderByFechaCreacionDesc(EstadoFormulario estado);

    List<FormularioContacto> findByCorreoIgnoreCaseOrderByFechaCreacionDesc(String correo);
}