package com.mangaflow.formularios.controller;

import com.mangaflow.formularios.dto.ActualizarEstadoDTO;
import com.mangaflow.formularios.dto.FormularioRequestDTO;
import com.mangaflow.formularios.model.EstadoFormulario;
import com.mangaflow.formularios.model.FormularioContacto;
import com.mangaflow.formularios.service.FormularioContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mangas/formularios")
@RequiredArgsConstructor
@Tag(name = "Formularios de Contacto", description = "Gestión de mensajes y consultas enviadas desde el formulario de contacto")
public class FormularioContactoController {

    private final FormularioContactoService service;

    @PostMapping({"", "/contacto"})
    @Operation(summary = "Enviar formulario de contacto", description = "Endpoint público para registrar una consulta o mensaje")
    public ResponseEntity<FormularioContacto> crear(@Valid @RequestBody FormularioRequestDTO dto) {
        FormularioContacto creado = service.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping
    @Operation(summary = "Listar formularios", description = "Obtiene todos los formularios ordenados del más reciente al más antiguo")
    public ResponseEntity<List<FormularioContacto>> listarTodos(
            @RequestParam(required = false) EstadoFormulario estado) {
        if (estado != null) {
            return ResponseEntity.ok(service.listarPorEstado(estado));
        }
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/mis-mensajes")
    @Operation(summary = "Listar mensajes del usuario", description = "Obtiene las consultas enviadas por un correo específico")
    public ResponseEntity<List<FormularioContacto>> listarMisMensajes(
            @RequestParam String correo) {
        return ResponseEntity.ok(service.listarPorCorreo(correo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener formulario por ID")
    public ResponseEntity<FormularioContacto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado y respuesta", description = "Cambia el estado a PENDIENTE, LEIDO o RESPONDIDO y guarda la respuesta del administrador")
    public ResponseEntity<FormularioContacto> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoDTO dto) {
        return ResponseEntity.ok(service.actualizarEstado(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar formulario por ID")
    public ResponseEntity eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.ok(Map.of("message", "Formulario eliminado correctamente"));
    }
}