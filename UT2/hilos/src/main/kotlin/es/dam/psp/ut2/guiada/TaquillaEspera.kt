package es.dam.psp.ut2.guiada

/**
 * Práctica guiada · Reto C. Taquilla con devoluciones y lista de espera.
 *
 * Apuntes UT-2, apartados 2 (interrupt), 6.1 (synchronized) y 7.1 (wait() y notifyAll()).
 * No se ejecuta sola: la prueba VerificadorEspera.kt (misma carpeta, guiada/).
 * Debe cumplir el contrato de TaquillaConEspera (Taquilla.kt).
 */
class TaquillaEspera(override val aforo: Int) : TaquillaConEspera {

    // Único cerrojo y monitor de wait()/notifyAll(). Es Object porque Any no ofrece esos métodos.
    private val cerrojo = Object()

    // asientos[i] es el cliente que ocupa el asiento i, o null si está libre.
    private val asientos = arrayOfNulls<String>(aforo)
    private var vendidos = 0
    private var caja = 0L
    // Hilos que están dentro de esperarEntrada sin haber terminado.
    private var esperando = 0

    override fun comprar(cliente: String, n: Int): List<Int> = synchronized(cerrojo) {
        // Todo o nada. Los asientos libres que corresponden a quienes esperan no se venden aquí.
        if (n <= 0 || n > aforo - vendidos - esperando) {
            emptyList()
        } else {
            val asignados = (0 until aforo).filter { asientos[it] == null }.take(n)
            asignados.forEach { asientos[it] = cliente }
            vendidos += asignados.size
            caja += asignados.size * PRECIO
            asignados
        }
    }

    override fun vendidas(): Int = synchronized(cerrojo) { vendidos }

    override fun recaudado(): Long = synchronized(cerrojo) { caja }

    override fun devolver(cliente: String, asiento: Int): Boolean = synchronized(cerrojo) {
        if (asiento !in 0 until aforo || asientos[asiento] != cliente) {
            false
        } else {
            asientos[asiento] = null
            vendidos--
            caja -= PRECIO
            // Despierta a todos; cada uno vuelve a comprobar su condición en el while.
            cerrojo.notifyAll()
            true
        }
    }

    override fun esperarEntrada(cliente: String): Int? = synchronized(cerrojo) {
        esperando++
        try {
            // while, no if: otro hilo despertado puede haberse llevado el asiento.
            while (vendidos == aforo) cerrojo.wait()
            val asiento = asientos.indexOfFirst { it == null }
            asientos[asiento] = cliente
            vendidos++
            caja += PRECIO
            asiento
        } catch (e: InterruptedException) {
            // Se conserva la marca de interrupción para quien haya llamado.
            Thread.currentThread().interrupt()
            null
        } finally {
            esperando--
        }
    }
}
