package es.dam.psp.ut2.guiada

/**
 * Práctica guiada · Reto B. Versión corregida de TaquillaIA (misma carpeta, guiada/).
 *
 * Apuntes UT-2, apartados 5 (condición de carrera) y 6.1 (synchronized, atómicas y cerrojos).
 * No se ejecuta sola: cambia la línea `fabrica` de Verificador.kt a ::TaquillaSegura y ejecuta
 * Verificador.kt. Debe cumplir el contrato de Taquilla.kt.
 */
class TaquillaSegura(override val aforo: Int) : Taquilla {

    // Único cerrojo: asientos, vendidos y caja solo se leen y escriben teniéndolo.
    private val cerrojo = Any()

    // asientos[i] es el cliente que ocupa el asiento i, o null si está libre.
    private val asientos = arrayOfNulls<String>(aforo)
    private var vendidos = 0
    private var caja = 0L

    override fun comprar(cliente: String, n: Int): List<Int> = synchronized(cerrojo) {
        // Todo o nada: se decide antes de tocar ningún asiento.
        if (n <= 0 || n > aforo - vendidos) {
            emptyList()
        } else {
            val asignados = (0 until aforo).filter { asientos[it] == null }.take(n)
            asignados.forEach { asientos[it] = cliente }
            // Se suma lo asignado, no lo pedido.
            vendidos += asignados.size
            caja += asignados.size * PRECIO
            asignados
        }
    }

    override fun vendidas(): Int = synchronized(cerrojo) { vendidos }

    override fun recaudado(): Long = synchronized(cerrojo) { caja }
}
