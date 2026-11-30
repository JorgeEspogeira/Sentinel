package pt.umaia.sentinela

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com os detalhes de um site
@Composable
fun DetalheSiteScreen(
    site: Site,                // site a mostrar
    onVoltar: () -> Unit       // chamada ao carregar em "Voltar"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(site.nome, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(site.url)
        Text(if (site.online) "Online (${site.tempoMs} ms)" else "Offline")

        Button(onClick = onVoltar) {
            Text("Voltar")
        }

        Text("Gráfico (tempo de resposta):", fontWeight = FontWeight.Bold)

        // Canvas = uma área onde podemos desenhar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            // A barra mais alta é a medição mais lenta.
            // O .coerceAtLeast(1) evita dividir por zero quando só há medições offline.
            val maximo = (site.historico.maxOrNull() ?: 1).coerceAtLeast(1)
            val larguraBarra = size.width / 20   // cabem 20 barras (as últimas 20 medições)

            for (i in site.historico.indices) {
                // altura da barra, em proporção à medição mais lenta
                val altura = size.height * site.historico[i] / maximo
                drawRect(
                    color = Color(0xFF4F5B93),
                    topLeft = Offset(i * larguraBarra, size.height - altura),   // canto de cima à esquerda
                    size = Size(larguraBarra - 4f, altura)                       // largura e altura da barra
                )
            }
        }

        Text("Últimas medições:", fontWeight = FontWeight.Bold)

        // Uma linha por medição, da mais recente para a mais antiga
        // (0 = nessa altura o site estava offline)
        LazyColumn {
            items(site.historico.reversed()) { tempo ->
                Text(if (tempo == 0) "Offline" else "$tempo ms")
            }
        }
    }
}