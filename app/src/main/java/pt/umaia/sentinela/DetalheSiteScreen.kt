package pt.umaia.sentinela

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
    // Cores usadas neste ecrã (as mesmas da lista)
    val verde = Color(0xFF2E7D32)
    val vermelho = Color(0xFFC62828)
    // Cor principal da app (azul-escuro), usada nas barras do gráfico
    val corBarra = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botão para voltar à lista, no topo do ecrã
        TextButton(onClick = onVoltar) {
            Text("‹ Voltar")
        }

        // Cartão com o estado do site (fundo rosado se estiver offline, como na lista)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (site.online) MaterialTheme.colorScheme.surfaceContainerHighest
                else Color(0xFFFDECEA)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Bolinha verde ou vermelha ao lado do nome
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(if (site.online) verde else vermelho, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(site.nome, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text(site.url)
                Text(
                    text = if (site.online) "Online · ${site.tempoMs} ms" else "Offline",
                    color = if (site.online) verde else vermelho,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Cartão com o gráfico dos tempos de resposta
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tempo de resposta (últimas 20)", fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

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
                        if (site.historico[i] == 0) {
                            // Offline: barra vermelha pequena, para se ver que o site esteve em baixo
                            drawRect(
                                color = vermelho,
                                topLeft = Offset(i * larguraBarra, size.height - 6f),
                                size = Size(larguraBarra - 4f, 6f)
                            )
                        } else {
                            // Online: altura da barra em proporção à medição mais lenta
                            val altura = size.height * site.historico[i] / maximo
                            drawRect(
                                color = corBarra,
                                topLeft = Offset(i * larguraBarra, size.height - altura),   // canto de cima à esquerda
                                size = Size(larguraBarra - 4f, altura)                       // largura e altura da barra
                            )
                        }
                    }
                }
            }
        }

        Text("Últimas medições:", fontWeight = FontWeight.Bold)

        // Uma linha por medição, da mais recente para a mais antiga
        // (0 = nessa altura o site estava offline)
        LazyColumn {
            items(site.historico.reversed()) { tempo ->
                Text(
                    text = if (tempo == 0) "Offline" else "$tempo ms",
                    color = if (tempo == 0) vermelho else Color.Unspecified   // Offline a vermelho
                )
            }
        }
    }
}