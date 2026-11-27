package es.dam.psp.ut2.practicas

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.time.measureTime

/**
 * Práctica 2 · Banco concurrente. Código de partida.
 *
 * Apuntes UT-2, apartados 5 (condición de carrera), 6.1 (synchronized y ReentrantLock) y
 * 6.2 (interbloqueo y volcado de hilos).
 * Ejecutar: ▶ junto a `main`. Muestra el total inicial, el final y el tiempo. Si haces una
 * función por versión, elige cuál usar con un argumento del programa
 * (Run > Edit Configurations > Program arguments) y léelo en `main(args: Array<String>)`.
 *
 * 10 cuentas con 1000 € cada una. 8 hilos hacen transferencias aleatorias entre ellas.
 * El dinero total (10 000 €) debe mantenerse siempre: las transferencias solo lo mueven.
 * Sigue los apartados del enunciado: este código tiene un defecto de concurrencia a propósito.
 */

class Cuenta(val id: Int, var saldo: Long) {
    val lock = ReentrantLock()
}

class Banco(nCuentas: Int, saldoInicial: Long) {
    val cuentas = List(nCuentas) { Cuenta(it, saldoInicial) }

    fun transferir(origen: Cuenta, destino: Cuenta, cantidad: Long) {
        if (origen.saldo >= cantidad) {
            origen.saldo -= cantidad
            destino.saldo += cantidad
        }
    }

    fun transferirAnidado(origen: Cuenta, destino: Cuenta, cantidad: Long) {

        synchronized(origen) {
            if (origen.saldo >= cantidad) {
                origen.saldo -= cantidad
                synchronized(destino) {
                    destino.saldo += cantidad
                }
            }
        }

    }

    fun transferirOrdenado(origen: Cuenta, destino: Cuenta, cantidad: Long) {
        val primero: Cuenta
        val segundo: Cuenta
        if (origen.id < destino.id) {
            primero = origen
            segundo = destino
        } else {
            primero = destino
            segundo = origen
        }
        synchronized(primero) {
            synchronized(segundo) {
                if (origen.saldo >= cantidad) {
                    origen.saldo -= cantidad
                    destino.saldo += cantidad
                }
            }
        }
    }

    fun transferirReintentando(origen: Cuenta, destino: Cuenta, cantidad: Long) {
        var transferenciaCompletada: Boolean = false

        while (!transferenciaCompletada) {
            origen.lock.lock()
            try {
                if (destino.lock.tryLock()) {
                    try {
                        if (origen.saldo >= cantidad) {
                            origen.saldo -= cantidad
                            destino.saldo += cantidad

                        }
                        transferenciaCompletada = true
                    } finally {
                        destino.lock.unlock()
                    }

                }

            } finally {
                origen.lock.unlock()
            }
        }
    }


    fun total(): Long = cuentas.sumOf { it.saldo }
}

const val HILOS_BANCO = 8
const val OPERACIONES = 200_000

fun main() {
    val banco = Banco(10, 1000)
    println("Total inicial: ${banco.total()} €")

    val tiempo = measureTime {
        List(HILOS_BANCO) {
            thread {
                repeat(OPERACIONES) {
                    val o = banco.cuentas.random()
                    var d = banco.cuentas.random()
                    while (d === o) d = banco.cuentas.random()   // origen y destino distintos
                    banco.transferirOrdenado(o, d, Random.nextLong(1, 50))
                }
            }
        }.forEach { it.join() }
    }

    println("Total final:   ${banco.total()} €   (tiempo: $tiempo)")
}
