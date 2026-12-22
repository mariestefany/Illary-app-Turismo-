package com.illary.app.prototipo.data

import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Resena
import com.illary.app.prototipo.model.Ruta

/**
 * Datos de ejemplo en memoria para ver la interfaz sin API ni base de datos.
 * Cuando exista el backend, estas listas se reemplazan por llamadas al repositorio.
 *
 * duenoId = 1 es el responsable de demo (entra con un correo que contenga "negocio").
 */
object DatosDemo {

    val lugares: List<Lugar> = listOf(
        Lugar(
            id = 1,
            nombre = "Islas flotantes de los Uros",
            tipo = "atractivo",
            emoji = "🛶",
            descripcion = "Islas hechas a mano con totora sobre el lago Titicaca. Las familias uro viven y trabajan allí desde hace generaciones.",
            x = 0.66f, y = 0.42f,
            lat = -15.8185, lon = -69.969,
        ),
        Lugar(
            id = 2,
            nombre = "Isla Taquile",
            tipo = "atractivo",
            emoji = "🧶",
            descripcion = "Isla de habla quechua conocida por su textilería tradicional: los hombres tejen los gorros y las mujeres, las fajas y mantas.",
            x = 0.82f, y = 0.26f,
            lat = -15.7697, lon = -69.6866,
        ),
        Lugar(
            id = 3,
            nombre = "Catedral de Puno",
            tipo = "atractivo",
            emoji = "⛪",
            descripcion = "Templo de estilo barroco frente a la Plaza de Armas, construido entre los siglos XVII y XVIII.",
            x = 0.36f, y = 0.60f,
            lat = -15.8406, lon = -70.0281,
        ),
        Lugar(
            id = 4,
            nombre = "Mirador Kuntur Wasi",
            tipo = "atractivo",
            emoji = "🦅",
            descripcion = "Mirador sobre la ciudad con una escultura de cóndor. Buen lugar para ver Puno y el lago al atardecer.",
            x = 0.24f, y = 0.50f,
            lat = -15.8437, lon = -70.0339,
        ),
        Lugar(
            id = 5,
            nombre = "Chullpas de Sillustani",
            tipo = "atractivo",
            emoji = "🗿",
            descripcion = "Torres funerarias de piedra junto a la laguna Umayo, a las afueras de Puno.",
            x = 0.20f, y = 0.18f,
            lat = -15.7217, lon = -70.1578,
        ),
        Lugar(
            id = 6,
            nombre = "Picantería Sabor Altiplano",
            tipo = "restaurante",
            emoji = "🍲",
            descripcion = "Cocina puneña: trucha, sopa de quinua y platos de temporada.",
            duenoId = 1,
            x = 0.40f, y = 0.68f,
            lat = -15.8388, lon = -70.0262,
        ),
        Lugar(
            id = 7,
            nombre = "Hotel Lago Azul",
            tipo = "hotel",
            emoji = "🏨",
            descripcion = "Habitaciones con vista al lago, desayuno incluido y calefacción.",
            duenoId = 1,
            x = 0.46f, y = 0.56f,
            lat = -15.837, lon = -70.0215,
        ),
        Lugar(
            id = 8,
            nombre = "Café Qhapaq",
            tipo = "restaurante",
            emoji = "☕",
            descripcion = "Café de la zona de la Plaza de Armas con repostería y café de altura.",
            duenoId = 2,
            x = 0.32f, y = 0.72f,
            lat = -15.8413, lon = -70.0292,
        ),
        Lugar(
            id = 9,
            nombre = "Hostal Wiñay",
            tipo = "hotel",
            emoji = "🛏️",
            descripcion = "Hostal familiar cerca del centro. Está esperando la aprobación de un administrador.",
            estado = "pendiente",
            duenoId = 2,
            x = 0.30f, y = 0.55f,
            lat = -15.8425, lon = -70.027,
        ),
    )

    val resenas: List<Resena> = listOf(
        Resena(1, 1, "María", 5, "Una experiencia muy bonita. Conviene ir temprano para ver el lago con calma."),
        Resena(2, 1, "Carlos", 4, "Muy interesante conocer cómo viven. Lleva sol y abrigo."),
        Resena(3, 2, "Lucía", 5, "Hermosa isla, el recorrido a pie se siente tranquilo aunque hay que subir."),
        Resena(4, 3, "Jorge", 4, "Una fachada impresionante. Vale la pena pasar por la plaza a la noche."),
        Resena(5, 6, "Rosa", 5, "La sopa de quinua estaba deliciosa y la atención fue rápida."),
        Resena(6, 7, "Miguel", 4, "Habitaciones limpias y buena vista. El desayuno podría ser más variado."),
    )

    val rutas: List<Ruta> = listOf(
        Ruta(
            id = 1,
            nombre = "Lago Titicaca en un día",
            emoji = "🛶",
            duracion = "1 día",
            descripcion = "Sal temprano por el lago: empieza en Puno, visita las islas de los Uros y termina en Taquile.",
            lugarIds = listOf(3, 1, 2),
        ),
        Ruta(
            id = 2,
            nombre = "Puno histórico",
            emoji = "⛪",
            duracion = "medio día",
            descripcion = "Caminata por el centro: catedral, mirador al atardecer y café para cerrar.",
            lugarIds = listOf(3, 4, 8),
        ),
        Ruta(
            id = 3,
            nombre = "Piedra y sabores",
            emoji = "🗿",
            duracion = "1 día",
            descripcion = "Por la mañana las chullpas de Sillustani y por la tarde un almuerzo de cocina puneña.",
            lugarIds = listOf(5, 6, 3),
        ),
    )

    /** Historias por lugar (clave = id del lugar). */
    val capitulos: Map<Int, List<Capitulo>> = mapOf(
        1 to listOf(
            Capitulo(
                titulo = "Una isla hecha de totora",
                texto = "Las familias uro construyen sus islas con bloques de raíces de totora y las cubren con capas de caña. Cada cierto tiempo agregan una capa nueva, porque la de abajo se va pudriendo.",
                consejo = "Camina despacio: el suelo cede un poco y eso es normal.",
            ),
            Capitulo(
                titulo = "Vivir sobre el agua",
                texto = "Las casas, los botes y hasta los hornos se hacen con totora. La planta también se come: se pela el tallo y se consume fresco.",
                consejo = "Pregunta antes de tomar fotos de las personas.",
            ),
        ),
        2 to listOf(
            Capitulo(
                titulo = "Una isla que teje",
                texto = "En Taquile el tejido es parte de la vida diaria. Los gorros y fajas indican el estado civil y el cargo de quien los lleva.",
                consejo = "Compra directamente en la cooperativa de la plaza: el dinero queda en la comunidad.",
            ),
            Capitulo(
                titulo = "Escalones y altura",
                texto = "El camino a la plaza sube por escalinatas de piedra. A más de 3800 metros de altura, el cansancio llega antes de lo que se espera.",
                consejo = "Toma agua y haz pausas; evita cargar mucho peso.",
            ),
        ),
        3 to listOf(
            Capitulo(
                titulo = "Una fachada tallada en piedra",
                texto = "La catedral de Puno es de estilo barroco. Su fachada trabajada en piedra mezcla formas europeas con detalles de la región.",
                consejo = "Mira los relieves con luz de la mañana: se aprecian mejor.",
            ),
            Capitulo(
                titulo = "El corazón de la plaza",
                texto = "La catedral está frente a la Plaza de Armas, el punto de encuentro de la ciudad. Desde aquí parten muchos de los recorridos a pie.",
                consejo = "Si hay misa, entra en silencio y sin flash.",
            ),
        ),
        5 to listOf(
            Capitulo(
                titulo = "Torres para los antepasados",
                texto = "Las chullpas son torres de piedra donde se enterraba a personas importantes. Las más altas de Sillustani se levantan junto a la laguna Umayo.",
                consejo = "Lleva sombrero y protector solar: casi no hay sombra.",
            ),
            Capitulo(
                titulo = "Piedra sobre piedra",
                texto = "Los bloques están muy bien ajustados, algunos más anchos arriba que abajo. Esa técnica se ve de cerca en las torres mejor conservadas.",
                consejo = "No te subas a las piedras: son frágiles.",
            ),
        ),
    )
}
