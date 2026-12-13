package com.mangaflow.catalogo.config;

import com.mangaflow.catalogo.model.PkoConocimiento;
import com.mangaflow.catalogo.repository.PkoConocimientoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PkoDataInitializer implements CommandLineRunner {

    private final PkoConocimientoRepository pkoRepository;

    public PkoDataInitializer(PkoConocimientoRepository pkoRepository) {
        this.pkoRepository = pkoRepository;
    }

    @Override
    public void run(String... args) {
        if (pkoRepository.count() > 0) return;

        pkoRepository.saveAll(List.of(
                PkoConocimiento.builder()
                        .tema("Saludo")
                        .palabrasClave("hola,buenas,hey,saludos,quien eres,que haces,p-ko,pko")
                        .respuesta("¡H-hola! ¡Soy P-KO! ¡A tu servicio! 🍅✨\n¡Estaba regando los tomos de la estantería (y casi boto toda la pila, ¡perdón, perdón!), pero ya estoy lista para ayudarte! Pregúntame por precios, stock en vivo, recomendaciones o retiros en Eurocentro. ¡Daré mi mejor esfuerzo!")
                        .prioridad(10)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Puntos y Recompensas")
                        .palabrasClave("punto,puntos,canje,canjear,recompensa,recompensas,fidelidad")
                        .respuesta("¡Me encanta ayudar con los puntos! 🌱✨ En MangaFlow ganas 10 puntos por cada $1.000 en compras de mangas físicos y también trayendo tus mangas usados en buen estado a la tienda.\n¡Después puedes canjearlos en la sección Puntos por figuras, marcapáginas, pósters y tomos especiales! (¡Ojalá también pudiera canjear pepinos frescos, pero por ahora son puras recompensas otaku!)")
                        .prioridad(20)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Cupones y Formato Digital")
                        .palabrasClave("cupon,cupón,cupones,digital,digitales,descuento,2300")
                        .respuesta("¡Ooh, los tomos digitales son súper prácticos y no pesan nada cuando vas cargando cajas! 📚✨ Cada tomo digital cuesta $2.300 CLP y se desbloquea al instante en tu biblioteca.\n¡Y lo mejor es que cada compra digital te regala un cupón de $2.300 de descuento para tu próxima compra de un manga físico!")
                        .prioridad(20)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Ubicación y Retiros")
                        .palabrasClave("ubicacion,ubicación,tienda,retiro,retiran,donde,dirección,direccion,eurocentro,horario")
                        .respuesta("¡Nuestra casita... digo, nuestra tienda y punto de retiro presencial está en Eurocentro: Ahumada 85, Planta -1, Local 12, Santiago Centro! 🏪✨\nAtendemos de lunes a sábado de 11:00 a 19:30 hrs. ¡No olvides traer el código de tu pedido o canje para que te lo entregue sin tropezarme en el camino!")
                        .prioridad(20)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Envíos y Despachos")
                        .palabrasClave("envio,envío,envios,despacho,delivery,region,regiones,starken,chilexpress")
                        .respuesta("¡Hacemos envíos a todo Chile para mangas físicos! 📦💨 Yo misma ayudo a embalar los paquetes con mucho cariño (¡y prometo no aplastarlos por accidente!). También puedes elegir retiro gratuito en nuestro local de Eurocentro al finalizar tu compra en el carrito.")
                        .prioridad(15)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Medios de Pago")
                        .palabrasClave("pago,pagar,tarjeta,debito,débito,credito,crédito,webpay,transferencia")
                        .respuesta("¡Puedes pagar con tarjeta de débito, crédito o transferencia bancaria directo en el checkout de MangaFlow! 💳✨ Apenas se confirma el pago, tus mangas digitales se activan al tiro y los físicos quedan listos para preparar.")
                        .prioridad(15)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Comunidad y Peticiones")
                        .palabrasClave("peticion,petición,comunidad,votar,pedir,no esta,no está,traer")
                        .respuesta("¡Si buscas un manga que todavía no cultivamos en el catálogo, ve a la sección Comunidad! 🌱📖 Ahí puedes publicar tu petición con una portada y dejar que otros lectores voten para traerlo a la tienda.")
                        .prioridad(15)
                        .build(),
                PkoConocimiento.builder()
                        .tema("Easter Egg Arakawa")
                        .palabrasClave("arakawa,puente,pepino,pepinos,verdura,verduras,jefe,sonchou,regadera")
                        .respuesta("¡¿E-eh?! ¡¿Cómo sabes de mi huerto bajo el puente?! 😳🥒✨ ¡S-sí, me encanta cultivar verduras y pepinos frescos con mucho esmero! Aunque aquí en MangaFlow cambio la regadera por cuidar cada tomo del catálogo para que llegue impecable a tus manos. ¡No se lo digas al Jefe!")
                        .prioridad(25)
                        .build()
        ));
    }
}