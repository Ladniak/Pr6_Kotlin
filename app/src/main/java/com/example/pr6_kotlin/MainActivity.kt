package com.example.pr6_kotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {

    var pNomShlif by remember { mutableStateOf("22") }
    var kvPolir by remember { mutableStateOf("0.23") }
    var tgCirSaw by remember { mutableStateOf("1.57") }

    var eta by remember { mutableStateOf("0.92") }
    var cosphi by remember { mutableStateOf("0.9") }
    var voltage by remember { mutableStateOf("0.38") }   // кВ!
    var count by remember { mutableStateOf("4") }

    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        OutlinedTextField(value = pNomShlif, onValueChange = { pNomShlif = it },
            label = { Text("Pн (Шліфувальний), кВт") })

        OutlinedTextField(value = kvPolir, onValueChange = { kvPolir = it },
            label = { Text("Kv (Полірувальний)") })

        OutlinedTextField(value = tgCirSaw, onValueChange = { tgCirSaw = it },
            label = { Text("tgφ (Циркулярна пила)") })

        OutlinedTextField(value = eta, onValueChange = { eta = it }, label = { Text("ηн") })
        OutlinedTextField(value = cosphi, onValueChange = { cosphi = it }, label = { Text("cosφ") })
        OutlinedTextField(value = voltage, onValueChange = { voltage = it }, label = { Text("Uн (кВ)") })
        OutlinedTextField(value = count, onValueChange = { count = it }, label = { Text("Кількість n") })

        Button(onClick = {
            try {
                val Pn = pNomShlif.toDouble()
                val Kv = kvPolir.toDouble()
                val tg = tgCirSaw.toDouble()
                val n = count.toDouble()
                val etaN = eta.toDouble()
                val cos = cosphi.toDouble()

                // ✔ Перетворюємо 0.38 кВ → 380 В
                val U = voltage.toDouble() * 1000

                val Psum = n * Pn
                val Ip = LoadCalc.calcIp(Pn, n, U, etaN, cos)

                val Pe = LoadCalc.calcActive(Psum, Kv, 1.25)
                val Qe = LoadCalc.calcReactive(Psum, Kv, tg)
                val Se = sqrt(Pe*Pe + Qe*Qe)

                result = """
                    ΣPн = ${format(Psum)} кВт
                    Ip = ${format(Ip)} А

                    Pp = ${format(Pe)} кВт
                    Qp = ${format(Qe)} квар
                    S = ${format(Se)} кВА
                """.trimIndent()

            } catch (e: Exception) {
                result = "Помилка вводу! Перевірте числові значення."
            }
        }) {
            Text("Розрахувати")
        }

        Text("Результат:", style = MaterialTheme.typography.titleMedium)
        Text(result)
    }
}

fun format(v: Double) = "%.2f".format(v)

object LoadCalc {

    fun calcIp(Pn: Double, n: Double, U: Double, eta: Double, cos: Double): Double {
        if (U == 0.0 || eta == 0.0 || cos == 0.0) return 0.0
        return (n * Pn * 1000) / (sqrt(3.0) * U * eta * cos)
    }

    fun calcActive(PnSum: Double, Kv: Double, Kp: Double): Double {
        return Kp * Kv * PnSum
    }

    fun calcReactive(PnSum: Double, Kv: Double, tg: Double): Double {
        return Kv * PnSum * tg
    }
}
