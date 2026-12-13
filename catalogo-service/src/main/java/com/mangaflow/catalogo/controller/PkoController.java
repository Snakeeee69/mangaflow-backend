package com.mangaflow.catalogo.controller;

import com.mangaflow.catalogo.model.FormatoManga;
import com.mangaflow.catalogo.model.Manga;
import com.mangaflow.catalogo.model.PkoConocimiento;
import com.mangaflow.catalogo.repository.MangaRepository;
import com.mangaflow.catalogo.repository.PkoConocimientoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mangas/pko")
public class PkoController {

    private final MangaRepository mangaRepository;
    private final PkoConocimientoRepository pkoRepository;

    public PkoController(MangaRepository mangaRepository, PkoConocimientoRepository pkoRepository) {
        this.mangaRepository = mangaRepository;
        this.pkoRepository = pkoRepository;
    }

    @PostMapping("/chat")
    public ResponseEntity responder(@RequestBody Map<String, String> body) {
        String preguntaOriginal = body.getOrDefault("pregunta", "").trim();
        if (preguntaOriginal.isEmpty()) {
            return ResponseEntity.ok(Map.of("respuesta",
                    "¡Uwaa, me pillaste distraída! 😅 Escríbeme tu consulta y corro a revisarla por ti."));
        }

        String q = normalizar(preguntaOriginal);
        List<Manga> activos = mangaRepository.findByActivoTrue();

        for (Manga m : activos) {
            String tituloNorm = normalizar(m.getTitulo());
            String autorNorm = normalizar(m.getAutor());
            if ((!tituloNorm.isEmpty() && q.contains(tituloNorm))
                    || (autorNorm.length() > 4 && q.contains(autorNorm))) {
                return ResponseEntity.ok(Map.of("respuesta", formatearDetalleManga(m)));
            }
        }

        List<Manga> filtradosPorCategoria = activos.stream()
                .filter(m -> {
                    String demo = normalizar(m.getDemografia());
                    String gen = normalizar(m.getGenero());
                    return (!demo.isEmpty() && q.contains(demo))
                            || contieneAlgunGenero(q, gen);
                })
                .limit(4)
                .collect(Collectors.toList());

        if (!filtradosPorCategoria.isEmpty()) {
            String lista = filtradosPorCategoria.stream()
                    .map(m -> "• " + m.getTitulo() + " (" + m.getGenero() + ") — "
                            + (m.getFormato() == FormatoManga.DIGITAL
                            ? "Solo Digital $" + formatearPrecio(m.getPrecioDigital()) + " (" + formatearTomos(m.getNumeroTomo()) + ")"
                            : "Físico $" + formatearPrecio(m.getPrecioFisico()) + " (" + formatearTomos(m.getNumeroTomo()) + " · Stock: " + (m.getStock() != null ? m.getStock() : 0) + " unid.)"))
                    .collect(Collectors.joining("\n"));
            return ResponseEntity.ok(Map.of("respuesta",
                    "¡Sí, sí! Busqué entre todas las cajas de la bodega (¡y casi me tropiezo con una!) y encontré esto para ti:\n\n"
                            + lista));
        }

        if (q.contains("recomienda") || q.contains("recomendacion") || q.contains("sugiere")
                || q.contains("catalogo") || q.contains("que mangas") || q.contains("tienen")) {
            List<Manga> destacados = activos.stream()
                    .sorted(Comparator.comparing(Manga::getStock, Comparator.nullsFirst(Comparator.reverseOrder())))
                    .limit(4)
                    .collect(Collectors.toList());

            if (!destacados.isEmpty()) {
                String lista = destacados.stream()
                        .map(m -> "• " + m.getTitulo() + " (" + m.getDemografia() + ") — "
                                + (m.getFormato() == FormatoManga.DIGITAL
                                ? "Solo Digital $" + formatearPrecio(m.getPrecioDigital()) + " (" + formatearTomos(m.getNumeroTomo()) + ")"
                                : "Físico $" + formatearPrecio(m.getPrecioFisico()) + " (" + formatearTomos(m.getNumeroTomo()) + " · Stock: " + (m.getStock() != null ? m.getStock() : 0) + " unid.)"))
                        .collect(Collectors.joining("\n"));
                return ResponseEntity.ok(Map.of("respuesta",
                        "¡Tenemos " + activos.size() + " obras activas bien cuidadas en MangaFlow! 🌱✨ Te recomiendo estas con mucho entusiasmo:\n\n"
                                + lista
                                + "\n\n¡Pregúntame por cualquier título y te cuento su sinopsis, tomos y stock exacto!"));
            }
        }

        PkoConocimiento mejorMatch = null;
        int mejorPuntaje = 0;

        for (PkoConocimiento item : pkoRepository.findAllByOrderByPrioridadDesc()) {
            int puntaje = 0;
            for (String kw : item.getPalabrasClave().split(",")) {
                String kwNorm = normalizar(kw.trim());
                if (!kwNorm.isEmpty() && q.contains(kwNorm)) {
                    puntaje += item.getPrioridad();
                }
            }
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorMatch = item;
            }
        }

        if (mejorMatch != null) {
            return ResponseEntity.ok(Map.of("respuesta", mejorMatch.getRespuesta()));
        }

        return ResponseEntity.ok(Map.of("respuesta",
                "¡Uwaa, perdón, perdón! 💦 Revisé toda la estantería y no encontré un título exacto con esa frase (¡espero no haber desordenado nada!).\n\n"
                        + "Ahorita tenemos " + activos.size() + " mangas activos. Puedes preguntarme por:\n"
                        + "• Un título o autor (ej. \"Berserk\", \"One Piece\", \"Frieren\")\n"
                        + "• Un género o demografía (ej. \"Shonen\", \"Seinen\", \"Romance\", \"Horror\")\n"
                        + "• Puntos, cupones digitales o retiro en Eurocentro."));
    }

    private String formatearDetalleManga(Manga m) {
        StringBuilder sb = new StringBuilder();
        sb.append("¡Aquí está! Lo encontré sano y salvo en la estantería ✨\n\n")
                .append(m.getTitulo()).append(" — ").append(m.getAutor())
                .append(" (").append(m.getDemografia()).append(" · ").append(m.getGenero()).append(")\n")
                .append("• Volúmenes disponibles: ").append(formatearTomos(m.getNumeroTomo())).append("\n");

        if (m.getFormato() == FormatoManga.DIGITAL) {
            sb.append("• Formato: Solo Digital ($").append(formatearPrecio(m.getPrecioDigital())).append(" CLP)");
            if (Boolean.TRUE.equals(m.getProximamenteFisico())) {
                sb.append("\n• Edición física: ¡Próximamente en tienda!");
            }
        } else {
            sb.append("• Precio Físico: $").append(formatearPrecio(m.getPrecioFisico())).append(" CLP")
                    .append(" (Stock en bodega: ").append(m.getStock() != null ? m.getStock() : 0).append(" unid.)\n")
                    .append("• Precio Digital: $").append(formatearPrecio(m.getPrecioDigital())).append(" CLP");
        }

        if (m.getSinopsis() != null && !m.getSinopsis().isBlank()) {
            sb.append("\n\n").append(m.getSinopsis());
        }
        return sb.toString();
    }

    private String formatearTomos(Integer numeroTomo) {
        int tomos = (numeroTomo != null && numeroTomo > 0) ? numeroTomo : 1;
        return tomos == 1 ? "1 tomo" : tomos + " tomos";
    }

    private boolean contieneAlgunGenero(String preguntaNorm, String generosMangaNorm) {
        if (generosMangaNorm.isEmpty()) return false;
        for (String g : generosMangaNorm.split(",")) {
            String limpio = g.trim();
            if (limpio.length() > 3 && preguntaNorm.contains(limpio)) {
                return true;
            }
        }
        return false;
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase().trim();
    }

    private String formatearPrecio(Double precio) {
        if (precio == null) return "0";
        return String.format("%,d", Math.round(precio)).replace(',', '.');
    }
}