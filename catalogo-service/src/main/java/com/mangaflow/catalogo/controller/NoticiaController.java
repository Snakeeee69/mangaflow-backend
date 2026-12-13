package com.mangaflow.catalogo.controller;

import com.mangaflow.catalogo.exception.ResourceNotFoundException;
import com.mangaflow.catalogo.model.ComentarioNoticia;
import com.mangaflow.catalogo.model.Noticia;
import com.mangaflow.catalogo.repository.NoticiaRepository;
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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/mangas/noticias")
public class NoticiaController {

    private final NoticiaRepository noticiaRepository;

    @Value("${app.upload.dir:uploads/catalogo}")
    private String uploadDir;

    public NoticiaController(NoticiaRepository noticiaRepository) {
        this.noticiaRepository = noticiaRepository;
    }

    @GetMapping
    public ResponseEntity<List<Noticia>> listar() {
        return ResponseEntity.ok(noticiaRepository.findAllByOrderByIdDesc());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Noticia> crear(
            @RequestParam("titulo") String titulo,
            @RequestParam("resumen") String resumen,
            @RequestParam(value = "contenido", required = false) String contenido,
            @RequestParam(value = "categoria", defaultValue = "Anime") String categoria,
            @RequestParam(value = "autor", defaultValue = "Redacción MangaFlow") String autor,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo
    ) throws IOException {
        String urlImagen = "/images/logo/logoMangaFlow.png";
        if (archivo != null && !archivo.isEmpty()) {
            urlImagen = guardarImagen(archivo, "noticia");
        }

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-CL")));

        Noticia noticia = Noticia.builder()
                .titulo(titulo.trim())
                .resumen(resumen.trim())
                .contenido((contenido != null && !contenido.isBlank()) ? contenido.trim() : resumen.trim())
                .categoria(categoria)
                .autor(autor)
                .imagen(urlImagen)
                .fechaPublicacion(fecha)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(noticiaRepository.save(noticia));
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<Noticia> comentar(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Noticia noticia = noticiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Noticia no encontrada"));

        String autor = body.getOrDefault("autor", "Lector").trim();
        String texto = body.getOrDefault("texto", "").trim();
        if (texto.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        ComentarioNoticia comentario = ComentarioNoticia.builder()
                .autor(autor)
                .texto(texto)
                .fecha(fecha)
                .noticia(noticia)
                .build();

        noticia.getComentarios().add(comentario);
        return ResponseEntity.ok(noticiaRepository.save(noticia));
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