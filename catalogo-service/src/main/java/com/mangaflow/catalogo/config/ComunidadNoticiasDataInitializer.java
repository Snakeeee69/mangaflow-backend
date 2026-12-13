package com.mangaflow.catalogo.config;

import com.mangaflow.catalogo.model.ComentarioNoticia;
import com.mangaflow.catalogo.model.ComentarioPeticion;
import com.mangaflow.catalogo.model.Noticia;
import com.mangaflow.catalogo.model.PeticionComunidad;
import com.mangaflow.catalogo.repository.NoticiaRepository;
import com.mangaflow.catalogo.repository.PeticionComunidadRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ComunidadNoticiasDataInitializer implements CommandLineRunner {

    private final NoticiaRepository noticiaRepository;
    private final PeticionComunidadRepository peticionRepository;

    public ComunidadNoticiasDataInitializer(NoticiaRepository noticiaRepository, PeticionComunidadRepository peticionRepository) {
        this.noticiaRepository = noticiaRepository;
        this.peticionRepository = peticionRepository;
    }

    @Override
    public void run(String... args) {
        if (noticiaRepository.count() == 0) {
            Noticia n1 = Noticia.builder()
                    .titulo("Gachiakuta vuelve en 2027: Rudo sobrevivió a la basura, pero todavía le falta descubrir la verdad")
                    .resumen("El nuevo tráiler de la segunda temporada anticipa enemigos más poderosos y confirma su regreso a Crunchyroll.")
                    .contenido("Arrojaron a Rudo al mismo lugar donde terminaba toda la basura de su mundo, convencidos de que jamás volverían a verlo. Sin embargo, nuestro protagonista no solamente consiguió sobrevivir, sino que cada vez está más cerca de descubrir los secretos de quienes lo condenaron.\n\n## Rudo tendrá que descubrir los secretos del mundo que lo desechó\n\nLa historia sigue a Rudo, un muchacho que vive en los barrios marginales de una ciudad flotante conocida como la Esfera.\n\n## El manga también regresó después de tres meses de pausa\n\nEl manga de Gachiakuta retomó su serialización en Weekly Shonen Magazine.")
                    .categoria("Anime")
                    .imagen("/images/noticias/gachiakuta.jpg")
                    .fechaPublicacion("8 de diciembre de 2026")
                    .autor("Mirukaru")
                    .build();
            n1.getComentarios().add(ComentarioNoticia.builder().autor("Alnuyn").texto("¡Qué sorpresa! Voy a disfrutar mucho esta segunda temporada el próximo año.").fecha("Hace 5 horas").noticia(n1).build());
            n1.getComentarios().add(ComentarioNoticia.builder().autor("MAYDAY").texto("El arte y las peleas de los Limpiadores son brutales, ojalá traigan más tomos físicos a MangaFlow.").fecha("Hace 4 horas").noticia(n1).build());

            Noticia n2 = Noticia.builder()
                    .titulo("Yancha Gal no Anjou-san tendrá anime: ¡nueve años esperando ver a esta gyaru hacer sonrojar a Seto!")
                    .resumen("El propio Yuichi Katou confirmó la adaptación de su comedia romántica, que ya cuenta con 18 volúmenes publicados.")
                    .contenido("El mangaka Yuichi Katou confirmó que Yancha Gal no Anjou-san tendrá una adaptación al anime, una noticia que llega después de más de nueve años de publicación.\n\n## Una comedia romántica que va más allá de las bromas\n\nLa historia sigue a Seto y a Anna Anjou, una popular y extrovertida gyaru que disfruta ponerlo nervioso constantemente.")
                    .categoria("Manga")
                    .imagen("/images/noticias/yancha-gal.jpg")
                    .fechaPublicacion("12 de diciembre de 2026")
                    .autor("Mirukaru")
                    .build();
            n2.getComentarios().add(ComentarioNoticia.builder().autor("Agni_Yoruichi").texto("Ya era hora después de 9 años de espera, ¡qué ganas de ver a Anjou animada!").fecha("Hace 10 horas").noticia(n2).build());

            Noticia n3 = Noticia.builder()
                    .titulo("Crunchyroll confirma el estreno internacional de la película de The Apothecary Diaries para marzo")
                    .resumen("The Apothecary Diaries: The Late Lady’s Treasure llegará a cines de Latinoamérica y Norteamérica con subtítulos y doblaje.")
                    .contenido("Crunchyroll anunció las fechas de estreno en cines para The Apothecary Diaries: The Late Lady’s Treasure, la nueva película basada en la popular saga de novelas ligeras.")
                    .categoria("Anime")
                    .imagen("/images/noticias/crunchyroll_confirma.jpg")
                    .fechaPublicacion("11 de diciembre de 2026")
                    .autor("Mirukaru")
                    .build();

            Noticia n4 = Noticia.builder()
                    .titulo("Shangri-La Frontier vuelve en enero con seis meses de anime, pero Sunraku cambiará de videojuego")
                    .resumen("La tercera temporada llevará a Sunraku a un torneo de lucha virtual y contará con música de Porno Graffitti y HALVES.")
                    .contenido("Los responsables del anime presentaron el tráiler principal de su tercera temporada, que se estrena el 10 de enero de 2027 a través de Crunchyroll.")
                    .categoria("Cultura Otaku")
                    .imagen("/images/noticias/shangri_la.jpg")
                    .fechaPublicacion("8 de diciembre de 2026")
                    .autor("Ryo")
                    .build();

            Noticia n5 = Noticia.builder()
                    .titulo("Fallece Jun Maeda a los 51 años, el genio detrás de Clannad y Angel Beats!")
                    .resumen("El guionista, compositor y cofundador de Key deja un legado eterno que marcó a generaciones de fanáticos del anime.")
                    .contenido("La compañía Visual Arts/Key confirmó que el reconocido guionista, compositor y cofundador de Key falleció el 28 de noviembre de 2026 a los 51 años.")
                    .categoria("Cultura Otaku")
                    .imagen("/images/noticias/jun_maeda.jpg")
                    .fechaPublicacion("8 de diciembre de 2026")
                    .autor("Aiko")
                    .build();
            n5.getComentarios().add(ComentarioNoticia.builder().autor("CoinSpark").texto("QEPD gran maestro. Clannad y Angel Beats! marcaron mi vida para siempre.").fecha("Hace 6 horas").noticia(n5).build());

            noticiaRepository.saveAll(List.of(n1, n2, n3, n4, n5));
        }

        if (peticionRepository.count() == 0) {
            PeticionComunidad p1 = PeticionComunidad.builder()
                    .titulo("Chainsaw Man")
                    .descripcion("El manga de Tatsuki Fujimoto sobre Denji y sus aventuras como cazador de demonios. Sería increíble tenerlo en físico en la tienda.")
                    .autor("Carlos M.")
                    .imagen("/images/peticiones/chainsaw_man.webp")
                    .votosSi(47)
                    .votosNo(3)
                    .fecha("2026-05-10")
                    .build();
            p1.getComentarios().add(ComentarioPeticion.builder().autor("Valentina R.").contenido("¡Totalmente de acuerdo! La edición de Ivrea quedaría genial en el catálogo físico.").fecha("2026-05-11").peticion(p1).build());
            p1.getComentarios().add(ComentarioPeticion.builder().autor("Tomás G.").contenido("Yo compraría los primeros 5 tomos apenas lleguen a Eurocentro.").fecha("2026-05-12").peticion(p1).build());

            PeticionComunidad p2 = PeticionComunidad.builder()
                    .titulo("Blue Lock")
                    .descripcion("Manga de fútbol con una premisa única: 300 delanteros encerrados compitiendo por un cupo en la selección japonesa.")
                    .autor("Valentina R.")
                    .imagen("/images/peticiones/blue_lock.webp")
                    .votosSi(34)
                    .votosNo(6)
                    .fecha("2026-05-18")
                    .build();
            p2.getComentarios().add(ComentarioPeticion.builder().autor("Diego P.").contenido("El arte de los partidos es brutal, voto que sí.").fecha("2026-05-19").peticion(p2).build());

            PeticionComunidad p3 = PeticionComunidad.builder()
                    .titulo("Dungeon Meshi (Tragones y Mazmorras)")
                    .descripcion("El manga de cocina y fantasía de Ryoko Kui. Los tomos físicos son una joya para coleccionar.")
                    .autor("Tomás G.")
                    .imagen("/images/peticiones/dungeon_meshi.jpg")
                    .votosSi(29)
                    .votosNo(2)
                    .fecha("2026-06-01")
                    .build();
            p3.getComentarios().add(ComentarioPeticion.builder().autor("Camila S.").contenido("Ojalá traigan la edición completa, es de mis favoritos.").fecha("2026-06-02").peticion(p3).build());

            peticionRepository.saveAll(List.of(p1, p2, p3));
        }
    }
}