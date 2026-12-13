package com.mangaflow.catalogo.controller;

import com.mangaflow.catalogo.exception.ResourceNotFoundException;
import com.mangaflow.catalogo.model.ComentarioPeticion;
import com.mangaflow.catalogo.model.PeticionComunidad;
import com.mangaflow.catalogo.model.VotoPeticion;
import com.mangaflow.catalogo.repository.PeticionComunidadRepository;
import com.mangaflow.catalogo.repository.VotoPeticionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/mangas/comunidad")
public class ComunidadController {

    private final PeticionComunidadRepository peticionRepository;
    private final VotoPeticionRepository votoRepository;

    @Value("${app.upload.dir:uploads/catalogo}")
    private String uploadDir;

    public ComunidadController(PeticionComunidadRepository peticionRepository, VotoPeticionRepository votoRepository) {
        this.peticionRepository = peticionRepository;
        this.votoRepository = votoRepository;
    }

    @GetMapping("/peticiones")
    public ResponseEntity<List<PeticionComunidad>> listar(@RequestParam(required = false) Long personaId) {
        List<PeticionComunidad> lista = peticionRepository.findAllByOrderByIdDesc();
        if (personaId != null) {
            for (PeticionComunidad p : lista) {
                votoRepository.findByPeticionIdAndPersonaId(p.getId(), personaId)
                        .ifPresent(v -> p.setMiVoto(v.getTipo()));
            }
        }
        return ResponseEntity.ok(lista);
    }

    @PostMapping(value = "/peticiones", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PeticionComunidad> crear(
            @RequestParam("titulo") String titulo,
            @RequestParam(value = "descripcion", defaultValue = "") String descripcion,
            @RequestParam(value = "autor", defaultValue = "Lector") String autor,
            @RequestParam(value = "personaId", required = false) Long personaId,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo
    ) throws IOException {
        String urlImagen = "/images/logo/logoMangaFlow.png";
        if (archivo != null && !archivo.isEmpty()) {
            urlImagen = guardarImagen(archivo, "peticion");
        }

        PeticionComunidad peticion = PeticionComunidad.builder()
                .titulo(titulo.trim())
                .descripcion(descripcion.trim())
                .autor(autor.trim())
                .imagen(urlImagen)
                .votosSi(personaId != null ? 1 : 0)
                .votosNo(0)
                .fecha(LocalDate.now().toString())
                .build();

        PeticionComunidad guardada = peticionRepository.save(peticion);

        if (personaId != null) {
            votoRepository.save(VotoPeticion.builder()
                    .peticionId(guardada.getId())
                    .personaId(personaId)
                    .tipo("SI")
                    .build());
            guardada.setMiVoto("SI");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PostMapping("/peticiones/{id}/votar")
    public ResponseEntity<PeticionComunidad> votar(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        PeticionComunidad peticion = peticionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Petición no encontrada"));

        Long personaId = Long.valueOf(String.valueOf(body.get("personaId")));
        String tipo = String.valueOf(body.get("voto"));

        Optional<VotoPeticion> existenteOpt = votoRepository.findByPeticionIdAndPersonaId(id, personaId);
        if (existenteOpt.isPresent()) {
            VotoPeticion existente = existenteOpt.get();
            if (existente.getTipo().equals(tipo)) {
                if ("SI".equals(tipo)) peticion.setVotosSi(Math.max(0, peticion.getVotosSi() - 1));
                else peticion.setVotosNo(Math.max(0, peticion.getVotosNo() - 1));
                votoRepository.delete(existente);
                peticion.setMiVoto(null);
            } else {
                if ("SI".equals(existente.getTipo())) peticion.setVotosSi(Math.max(0, peticion.getVotosSi() - 1));
                else peticion.setVotosNo(Math.max(0, peticion.getVotosNo() - 1));
                if ("SI".equals(tipo)) peticion.setVotosSi(peticion.getVotosSi() + 1);
                else peticion.setVotosNo(peticion.getVotosNo() + 1);
                existente.setTipo(tipo);
                votoRepository.save(existente);
                peticion.setMiVoto(tipo);
            }
        } else {
            if ("SI".equals(tipo)) peticion.setVotosSi(peticion.getVotosSi() + 1);
            else peticion.setVotosNo(peticion.getVotosNo() + 1);
            votoRepository.save(VotoPeticion.builder()
                    .peticionId(id)
                    .personaId(personaId)
                    .tipo(tipo)
                    .build());
            peticion.setMiVoto(tipo);
        }

        return ResponseEntity.ok(peticionRepository.save(peticion));
    }

    @PostMapping("/peticiones/{id}/comentarios")
    public ResponseEntity<PeticionComunidad> comentar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        PeticionComunidad peticion = peticionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Petición no encontrada"));

        String autor = body.getOrDefault("autor", "Lector").trim();
        String contenido = body.getOrDefault("contenido", "").trim();
        if (contenido.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ComentarioPeticion comentario = ComentarioPeticion.builder()
                .autor(autor)
                .contenido(contenido)
                .fecha(LocalDate.now().toString())
                .peticion(peticion)
                .build();

        peticion.getComentarios().add(comentario);
        return ResponseEntity.ok(peticionRepository.save(peticion));
    }

    private String guardarImagen(MultipartFile archivo, String prefijo) throws IOException {
        Path directorio = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(directorio);
        String original = StringUtils.cleanPath(archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "img.png");
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".png";
        String nombre = prefijo + "_" + UUID.randomUUID() + ext;
        Files.copy(archivo.getInputStream(), directorio.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        return "http://localhost:8083/uploads/catalogo/" + nombre;
    }
}