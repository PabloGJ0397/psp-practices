import es.dam.psp.ut2.descargas.Descarga
import kotlin.concurrent.thread


fun main() {

    val descargas = listOf(
        Descarga("fotos", 100),
        Descarga("video", 2501
        ),
        Descarga("musica", 800)
    )



    val inicio = System.currentTimeMillis()

    descargas.forEach { it.start() }
    println("Descargas lanzadas")
    descargas.forEach { println("${it.name} :  ${it.state}") }
    Thread.sleep(200)
    descargas.forEach { println("${it.name} :  ${it.state}") }

    thread(isDaemon = true, name = "usuario"){
//        Thread.sleep(3000)
//        descargas[2].interrupt()
        while(true) {
            val linea = readlnOrNull()?: break
            val numero = linea.trim().toIntOrNull()

            if (numero !=null && numero in 0..descargas.size) descargas[numero].interrupt()
        }
    }

    while (descargas.any {it.isAlive}){
        Thread.sleep(500)
        println(descargas.joinToString("|"){"${it.name} : ${it.porcentaje}% :  ${it.state}" })
    }

    //descargas.forEach { it.join() }
    println("Descargas finalizadas en ${System.currentTimeMillis() - inicio}ms")
}
