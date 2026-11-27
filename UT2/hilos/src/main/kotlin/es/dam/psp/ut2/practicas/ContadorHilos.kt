package es.dam.psp.ut2.practicas

import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.time.measureTime

/**
 * Práctica 4 · El contador de la UT-1, ahora con un pool de hilos. Código de partida
 *
 * Apuntes UT-2, apartado 8 (pools, Callable, Future y colecciones concurrentes).
 * Ejecutar: primero practicas/GeneradorDatos.kt (crea datos/); después ▶ junto a `main`.
 * Para 1, 2, 4 y 8 hilos, el total de palabras debe ser siempre 4 751 024.
 *
 * Cada fichero de datos/ es una tarea (Callable) que devuelve su número de líneas y palabras
 * y, además, suma la frecuencia de cada palabra en un mapa GLOBAL compartido por todas las tareas.
 */

data class Recuento(val fichero: String, val lineas: Long, val palabras: Long)

fun contar(fichero: File, frecuencias: ConcurrentHashMap<String, Long>): Recuento {
    var totalLineas = 0L
    var totalPalabras = 0L

    fichero.forEachLine { line ->
        totalLineas +=1
        val listaPalabras = line.split(" ")
        listaPalabras.forEach { palabra ->frecuencias.merge(palabra.lowercase(), 1L, Long::plus) }
        totalPalabras += listaPalabras.size.toLong()
    }
    val recuento = Recuento(fichero.name, totalLineas, totalPalabras)
    return recuento
}

fun procesar(ficheros: List<File>, hilos: Int, frecuencias: ConcurrentHashMap<String, Long>): List<Recuento> {
    val pool = Executors.newFixedThreadPool(hilos)
    val tareas = ficheros.map{fichero -> Callable {contar(fichero, frecuencias)}}
    val total = pool.invokeAll(tareas).map { it.get() }
    pool.shutdown()
    return total
}

fun main() {
    // Ruta relativa: datos/ en la raíz del proyecto hilos (el directorio de trabajo de IntelliJ).
    val ficheros = File("datos").listFiles { f -> f.extension == "txt" }?.sortedBy { it.name }
    if (ficheros.isNullOrEmpty()) { println("Ejecuta antes GeneradorDatos.kt"); return }
    println("Núcleos: ${Runtime.getRuntime().availableProcessors()}")

    for (n in listOf(1, 2, 4, 8)) {
        val frecuencias = ConcurrentHashMap<String, Long>()
        lateinit var r: List<Recuento>           // se asigna dentro de measureTime
        val t = measureTime { r = procesar(ficheros, n, frecuencias) }
        println("Hilos: $n , tiempo: $t , total de palabras: ${r.sumOf { it.palabras }}, top 3 más repetidas: ${frecuencias.entries.sortedByDescending { it.value }.take(3)}")
    }
}
