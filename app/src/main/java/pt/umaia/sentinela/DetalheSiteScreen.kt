package pt.umaia.sentinela

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.sentinela.ui.theme.Aviso
import pt.umaia.sentinela.ui.theme.Offline
import pt.umaia.sentinela.ui.theme.OfflineFundo
import pt.umaia.sentinela.ui.theme.Online
import pt.umaia.sentinela.ui.theme.OnlineFundo
import pt.umaia.sentinela.ui.theme.SeloOffline

// Ecrã com os detalhes de um site
@Composable
fun DetalheSiteScreen(
    site: Site,                // site a mostrar
    onApagar: (Site) -> Unit,  // chamada quando o utilizador confirma que quer apagar
    onVoltar: () -> Unit       // chamada ao carregar em "Voltar"
) {
    // true enquanto a janela de confirmação está aberta
    val aConfirmar = remember { mutableStateOf(false) }

    // Cores usadas neste ecrã (as mesmas da lista)
    val verde = Online
    val vermelho = Offline
    val corEstado = corDoEstado(site)

    // Estatísticas das medições (os 0 são medições offline e não contam para os tempos)
    val tempos = site.historico.filter { it > 0 }
    val media = if (tempos.isEmpty()) 0 else tempos.sum() / tempos.size
    val maisRapido = tempos.minOrNull() ?: 0
    val maisLento = tempos.maxOrNull() ?: 0
    val uptime = if (site.historico.isEmpty()) 100
    else site.historico.count { it > 0 } * 100 / site.historico.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Topo do ecrã: "Voltar" à esquerda e o caixote do lixo à direita
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onVoltar) {
                Text("‹ Voltar", color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { aConfirmar.value = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Apagar", tint = vermelho)
            }
        }

        // Janela de confirmação: só aparece depois de carregar no caixote do lixo
        if (aConfirmar.value) {
            AlertDialog(
                onDismissRequest = { aConfirmar.value = false },   // tocar fora fecha sem apagar
                title = { Text("Apagar este item?") },
                text = { Text("Vais apagar \"${site.nome}\". Esta ação não pode ser desfeita.") },
                confirmButton = {
                    TextButton(onClick = {
                        aConfirmar.value = false
                        onApagar(site)
                    }) { Text("Apagar", color = vermelho) }
                },
                dismissButton = {
                    TextButton(onClick = { aConfirmar.value = false }) { Text("Cancelar") }
                }
            )
        }

        // Cartão com o estado do site (fundo rosado se estiver offline, como na lista)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (site.offline) OfflineFundo
                else MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            // Barra colorida à esquerda, como nos cartões da lista
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(corEstado)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    Text(site.nome, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (site.tipo == "servico") "${site.url}:${site.porta}" else site.url,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    // Selo com o estado atual
                    Box(
                        modifier = Modifier
                            .background(
                                if (site.online) OnlineFundo else SeloOffline,
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = site.textoEstado,
                            color = corEstado,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quatro cartões pequenos com as estatísticas (um traço enquanto não há medições)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniEstatistica("Média", if (site.verificado) "$media ms" else "–", Modifier.weight(1f))
            MiniEstatistica("Mais rápido", if (site.verificado) "$maisRapido ms" else "–", Modifier.weight(1f))
            MiniEstatistica("Mais lento", if (site.verificado) "$maisLento ms" else "–", Modifier.weight(1f))
            MiniEstatistica(
                "Uptime", if (site.verificado) "$uptime%" else "–", Modifier.weight(1f),
                cor = when {
                    !site.verificado -> Color.Unspecified
                    uptime >= 99 -> verde
                    uptime >= 50 -> Aviso
                    else -> vermelho
                }
            )
        }

        // Cartão com o gráfico dos tempos de resposta
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Tempo de resposta (últimas 20)", fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(12.dp))

                GraficoTempos(
                    historico = site.historico,
                    media = media,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )

                // Legenda da linha tracejada
                if (media > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "- - -  média: $media ms",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Text("Últimas medições", fontWeight = FontWeight.SemiBold)

        // Uma linha por medição, da mais recente para a mais antiga
        // (0 = nessa altura o site estava offline)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(site.historico.reversed()) { tempo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (tempo == 0) vermelho else verde, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (tempo == 0) "Offline" else "$tempo ms",
                        color = if (tempo == 0) vermelho else Color.Unspecified
                    )
                }
            }
        }
    }
}

// Cartão pequeno com um título e um valor (usado nas estatísticas)
@Composable
fun MiniEstatistica(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier,
    cor: Color = Color.Unspecified
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(titulo, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
            Text(valor, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = cor, maxLines = 1)
        }
    }
}

// Gráfico de barras arredondadas com uma linha tracejada na média
@Composable
fun GraficoTempos(historico: List<Int>, media: Int, modifier: Modifier = Modifier) {
    val corBarra = MaterialTheme.colorScheme.primary
    val vermelho = Offline
    val corLinha = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        // A barra mais alta é a medição mais lenta.
        // O .coerceAtLeast(1) evita dividir por zero quando só há medições offline.
        val maximo = (historico.maxOrNull() ?: 1).coerceAtLeast(1)
        val total = 20                                  // cabem 20 barras
        val espaco = 4.dp.toPx()
        val largura = (size.width - espaco * (total - 1)) / total
        val canto = CornerRadius(largura / 3)

        // Alinha as medições à direita, como na barra de uptime
        val ultimas = historico.takeLast(total)
        val primeira = total - ultimas.size

        for (i in ultimas.indices) {
            val x = (primeira + i) * (largura + espaco)
            if (ultimas[i] == 0) {
                // Offline: barra vermelha pequena, para se ver que o site esteve em baixo
                drawRoundRect(
                    color = vermelho,
                    topLeft = Offset(x, size.height - 6.dp.toPx()),
                    size = Size(largura, 6.dp.toPx()),
                    cornerRadius = canto
                )
            } else {
                // Online: altura da barra em proporção à medição mais lenta
                val altura = (size.height * ultimas[i] / maximo).coerceAtLeast(6.dp.toPx())
                drawRoundRect(
                    color = corBarra,
                    topLeft = Offset(x, size.height - altura),
                    size = Size(largura, altura),
                    cornerRadius = canto
                )
            }
        }

        // Linha tracejada na média
        if (media > 0) {
            val y = size.height - size.height * media / maximo
            drawLine(
                color = corLinha,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )
        }
    }
}
