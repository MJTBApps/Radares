package es.mjtbapps.radares

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Pantalla que explica la app y el Premium. Sale sola al abrir la app en tres momentos
 * (una vez cada uno): la primera vez, cuando quedan 2 días de prueba y al terminar la prueba.
 */
object Bienvenida {
    const val INICIO = 1
    const val ACABA = 2
    const val TERMINADA = 3

    /** La que toca enseñar ahora (o 0). Con Premium no sale nunca. */
    fun pendiente(ajustes: Ajustes): Int {
        if (ajustes.premium) return 0
        val dias = ajustes.diasDePruebaRestantes
        val toca = if (dias == 0) TERMINADA else if (dias <= 2) ACABA else INICIO
        return if (ajustes.bienvenidaMostrada < toca) toca else 0
    }
}

@Composable
fun PantallaBienvenida(
    etapa: Int,
    dias: Int,
    ofertas: List<Tienda.Oferta>,
    comprar: (Tienda.Oferta) -> Unit,
    cerrar: () -> Unit,
) {
    Dialog(onDismissRequest = cerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(if (etapa == Bienvenida.INICIO) "🚗" else "★", fontSize = 44.sp,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 24.dp))
                Text(
                    when (etapa) {
                        Bienvenida.INICIO -> "Bienvenido a Chivato Radar"
                        Bienvenida.ACABA -> if (dias == 1) "Queda 1 día de prueba" else "Quedan $dias días de prueba"
                        else -> "La prueba ha terminado"
                    },
                    fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp,
                )
                Gris(
                    when (etapa) {
                        Bienvenida.INICIO -> "Te avisa de los radares fijos y de tramo que tienes delante. Durante ${Ajustes.DIAS_PRUEBA} días tienes todo el Premium gratis para que lo pruebes en el coche, sin pagar nada y sin dar ninguna tarjeta."
                        Bienvenida.ACABA -> "Después, los avisos seguirán funcionando gratis por el altavoz del móvil, pero perderás esto:"
                        else -> "Los avisos siguen funcionando gratis por el altavoz del móvil. Con Premium vuelves a tener:"
                    }
                )
                Punto("🔊", "Los avisos, por los altavoces del coche",
                    "Entra como una llamada: el coche pausa o baja la música y lo dice por sus altavoces, aunque uses su navegador o su radio. Sin Android Auto y sin cambiar de fuente.")
                Punto("📍", "Se pone en marcha sola",
                    "Detecta que vas en coche y empieza a vigilar sin que tengas que abrir la app. Al aparcar se apaga sola.")
                Punto("🚫", "Sin anuncios", "Ni el anuncio al abrir ni el de abajo.")
                Punto("✓", "Gratis siempre",
                    "Los avisos de radares fijos y de tramo por el altavoz del móvil no se pagan nunca.")

                if (etapa != Bienvenida.INICIO) ofertas.forEach { o ->
                    Button(onClick = { comprar(o) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Text("${o.titulo} · ${o.precio}")
                    }
                }
                if (etapa == Bienvenida.INICIO) {
                    Button(onClick = cerrar, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Text("Empezar a probarlo gratis")
                    }
                } else {
                    TextButton(onClick = cerrar, modifier = Modifier.fillMaxWidth()) { Text("Ahora no") }
                }
            }
        }
    }
}

@Composable
private fun Punto(icono: String, titulo: String, texto: String) {
    Row {
        Text(icono, fontSize = 22.sp, modifier = Modifier.width(40.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Gris(texto)
        }
    }
}

@Composable
private fun Gris(texto: String) {
    Text(texto, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
}
