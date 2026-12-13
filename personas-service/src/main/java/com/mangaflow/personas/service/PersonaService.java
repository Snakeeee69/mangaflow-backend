package com.mangaflow.personas.service;

import com.mangaflow.personas.dto.ActualizarPerfilRequest;
import com.mangaflow.personas.dto.PersonaRequest;
import com.mangaflow.personas.dto.PersonaResponse;
import com.mangaflow.personas.exception.BusinessRuleException;
import com.mangaflow.personas.exception.ResourceNotFoundException;
import com.mangaflow.personas.model.Persona;
import com.mangaflow.personas.model.Rol;
import com.mangaflow.personas.repository.PersonaRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Validated
public class PersonaService {

    private final PersonaRepository personaRepository;

    @Value("${app.upload.dir:uploads/personas}")
    private String uploadDir;

    public PersonaService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    private PersonaResponse mapToResponse(Persona persona) {
        return PersonaResponse.builder()
                .id(persona.getId())
                .nombre(persona.getNombre())
                .correo(persona.getCorreo())
                .telefono(persona.getTelefono())
                .direccion(persona.getDireccion())
                .fotoPerfil(persona.getFotoPerfil())
                .rol(persona.getRol())
                .activo(persona.getActivo())
                .build();
    }

    private Persona buscarEntidadPorId(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una persona con el ID: " + id));
    }

    public List<PersonaResponse> listarTodas() {
        return personaRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PersonaResponse> listarActivas() {
        return personaRepository.findByActivoTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public PersonaResponse buscarPorId(Long id) {
        return mapToResponse(buscarEntidadPorId(id));
    }

    public PersonaResponse crear(@Valid PersonaRequest request) {
        if (personaRepository.existsByCorreo(request.getCorreo())) {
            throw new BusinessRuleException("Ya existe una persona registrada con el correo: " + request.getCorreo());
        }

        Persona nuevaPersona = Persona.builder()
                .nombre(request.getNombre())
                .correo(request.getCorreo())
                .telefono(request.getTelefono())
                .direccion(request.getDireccion())
                .rol(request.getRol())
                .activo(true)
                .build();

        return mapToResponse(personaRepository.save(nuevaPersona));
    }

    public PersonaResponse actualizar(Long id, @Valid PersonaRequest request) {
        Persona persona = buscarEntidadPorId(id);

        if (!persona.getCorreo().equals(request.getCorreo())
                && personaRepository.existsByCorreo(request.getCorreo())) {
            throw new BusinessRuleException("El correo ya está en uso por otra persona");
        }

        persona.setNombre(request.getNombre());
        persona.setCorreo(request.getCorreo());
        persona.setTelefono(request.getTelefono());
        persona.setDireccion(request.getDireccion());
        persona.setRol(request.getRol());

        return mapToResponse(personaRepository.save(persona));
    }

    public PersonaResponse actualizarPerfil(Long id, @Valid ActualizarPerfilRequest request) {
        Persona persona = buscarEntidadPorId(id);
        persona.setNombre(request.getNombre().trim());

        if (StringUtils.hasText(request.getTelefono())) {
            persona.setTelefono(request.getTelefono().trim());
        }
        if (StringUtils.hasText(request.getDireccion())) {
            persona.setDireccion(request.getDireccion().trim());
        }

        return mapToResponse(personaRepository.save(persona));
    }

    public PersonaResponse subirFotoPerfil(Long id, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessRuleException("Debes seleccionar un archivo de imagen válido");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessRuleException("El archivo debe ser una imagen (JPG, PNG, WEBP, GIF)");
        }

        Persona persona = buscarEntidadPorId(id);

        try {
            Path directorio = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directorio);

            String original = StringUtils.cleanPath(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "avatar.png");
            String extension = "";
            int punto = original.lastIndexOf('.');
            if (punto >= 0) {
                extension = original.substring(punto);
            }

            String nombreArchivo = "persona_" + id + "_" + UUID.randomUUID() + extension;
            Path destino = directorio.resolve(nombreArchivo);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            String urlPublica = "http://localhost:8081/uploads/personas/" + nombreArchivo;
            persona.setFotoPerfil(urlPublica);

            return mapToResponse(personaRepository.save(persona));
        } catch (IOException e) {
            throw new BusinessRuleException("No se pudo guardar la imagen de perfil en el servidor");
        }
    }

    public void eliminar(Long id) {
        Persona persona = buscarEntidadPorId(id);
        personaRepository.delete(persona);
    }

    public PersonaResponse desactivar(Long id) {
        Persona persona = buscarEntidadPorId(id);
        persona.setActivo(false);
        return mapToResponse(personaRepository.save(persona));
    }

    public List<PersonaResponse> buscarPorRol(Rol rol) {
        return personaRepository.findByRol(rol).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public boolean existePersona(Long id) {
        return personaRepository.existsById(id);
    }
}