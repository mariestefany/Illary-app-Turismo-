package com.illary.app.prototipo.ui.navigation

/** Pantallas que se abren encima de las pestañas, igual que `view` en el prototipo. */
sealed interface Destino {
    object Bienvenida : Destino
    object Registro : Destino
    object Login : Destino
    object Pedir : Destino
    data class Detalle(val id: Int) : Destino
    data class Reservar(val id: Int) : Destino
    data class Resena(val id: Int) : Destino
    data class Historia(val id: Int) : Destino
    data class RutaDetalle(val id: Int) : Destino
}

enum class Tab(val etiqueta: String, val icono: String) {
    INICIO("inicio", "🧭"),
    MAPA("mapa", "🗺️"),
    RUTAS("rutas", "🚩"),
    ITINERARIO("itinerario", "🗓️"),
    RESERVAS("reservas", "🎟️"),
    PERFIL("perfil", "👤"),
    NEGOCIO("negocio", "🏪"),
    ADMIN("admin", "🛡️"),
}
