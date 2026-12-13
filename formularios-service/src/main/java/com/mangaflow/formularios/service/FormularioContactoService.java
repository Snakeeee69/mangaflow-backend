package com.mangaflow.formularios.service;

import com.mangaflow.formularios.dto.ActualizarEstadoDTO;
import com.mangaflow.formularios.dto.FormularioRequestDTO;
import com.mangaflow.formularios.model.EstadoFormulario;
import com.mangaflow.formularios.model.FormularioContacto;
import com.mangaflow.formularios.repository.FormularioContactoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FormularioContactoService {

    private final FormularioContactoRepository repository;

    public FormularioContacto crear(FormularioRequestDTO dto) {
        FormularioContacto formulario = FormularioContacto.builder()
                .nombre(dto.getNombre().trim())
                .correo(dto.getCorreo().trim())
                .telefono(dto.getTelefono() != null && !dto.getTelefono().isBlank() ? dto.getTelefono().trim() : null)
                .asunto(dto.getAsunto().trim())
                .mensaje(dto.getMensaje().trim())
                .estado(EstadoFormulario.PENDIENTE)
                .build();
        return repository.save(formulario);
    }

    public List<FormularioContacto> listarTodos() {
        return repository.findAllByOrderByFechaCreacionDesc();
    }

    public List<FormularioContacto> listarPorEstado(EstadoFormulario estado) {
        return repository.findByEstadoOrderByFechaCreacionDesc(estado);
    }

    public List<FormularioContacto> listarPorCorreo(String correo) {
        return repository.findByCorreoIgnoreCaseOrderByFechaCreacionDesc(correo.trim());
    }

    public FormularioContacto obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formulario no encontrado con ID: " + id));
    }

    public FormularioContacto actualizarEstado(Long id, ActualizarEstadoDTO dto) {
        FormularioContacto formulario = obtenerPorId(id);
        formulario.setEstado(dto.getEstado());
        if (dto.getRespuestaAdmin() != null) {
            formulario.setRespuestaAdmin(dto.getRespuestaAdmin().trim());
        }
        return repository.save(formulario);
    }

    public void eliminar(Long id) {
        FormularioContacto formulario = obtenerPorId(id);
        repository.delete(formulario);
    }
}