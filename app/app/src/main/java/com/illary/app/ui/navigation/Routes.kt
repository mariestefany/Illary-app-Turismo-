package com.illary.app.ui.navigation

object Routes {
    const val INICIO = "inicio"
    const val MAPA = "mapa"
    const val ITINERARIO = "itinerario"
    const val PERFIL = "perfil"
    const val AUTH = "auth"
    const val NEGOCIO = "negocio"
    const val DETALLE = "detalle/{lugarId}"
    const val HISTORIA = "historia/{lugarId}"

    fun detalle(lugarId: Int) = "detalle/$lugarId"
    fun historia(lugarId: Int) = "historia/$lugarId"
}
