package es.dam.psp.ut2.descargas

import kotlin.random.Random
import kotlin.random.nextLong

class Descarga(nombre: String, val tamnoMb: Int) : Thread(nombre) {

    @Volatile
    var descargados = 0
        private set

    val porcentaje: Int
        get() = descargados * 100 / tamnoMb

    override fun run() {
        try {

            while (descargados < tamnoMb) {
                sleep(Random.nextLong(100, 301))
                descargados++
            }
        }
        catch (e: Exception) {
            println("Descarga interrumpida: $name")
        }
    }
}