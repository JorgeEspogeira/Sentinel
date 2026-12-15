package pt.umaia.sentinela
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
// Dados de um site
data class Site(
    val nome: String,
    val url: String,
    val online: Boolean,
    val tempoMs: Int = 0,                      // tempo de resposta em milissegundos
    val historico: List<Int> = emptyList(),    // tempos das últimas medições (0 = estava offline)
    val tipo: String = "site",                 // "site", "servico" ou "dns"
    val porta: Int = 0,                        // porta TCP (só usada nos serviços)
    val info: String = ""                      // informação extra da verificação (IP do DNS ou validade do SSL)
)

// Ecrã com a lista de sites
@Composable
fun ListaSitesScreen(
    sites: List<Site>,           // sites a mostrar
    onAdicionar: () -> Unit,     // chamada ao carregar no botão "+"
    onApagar: (Site) -> Unit,    // chamada ao carregar em "Apagar", com o site escolhido
    onAbrir: (Site) -> Unit,     // chamada ao carregar num site, para ver o detalhe
    onDefinicoes: () -> Unit     // chamada ao carregar na roda dentada
) {
    // Filtro escolhido: false = mostra todos, true = mostra só os offline
    val soOffline = remember { mutableStateOf(false) }

    // Site que o utilizador quer apagar (null = a janela de confirmação está fechada)
    val siteApagar = remember { mutableStateOf<Site?>(null) }

    // Quantos sites estão offline (para mostrar no botão)
    val totalOffline = sites.count { !it.online }

    // Lista que vai aparecer no ecrã, conforme o filtro
    val sitesMostrar = if (soOffline.value) {
        sites.filter { !it.online }       // só os offline
    } else {
        sites.sortedBy { it.online }      // todos, com os offline primeiro
    }

    // Grupos da lista: o tipo guardado e o título que aparece no ecrã
    val grupos = listOf("site" to "Sites", "servico" to "Serviços", "dns" to "DNS")

    // Box: permite pôr o botão "+" por cima da lista, no canto inferior direito
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()   // deixa espaço para a barra de baixo do telemóvel
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sentinela", fontSize = 24.sp, fontWeight = FontWeight.Bold)

                // Botão com o ícone da roda dentada, abre as definições
                IconButton(onClick = onDefinicoes) {
                    Icon(Icons.Default.Settings, contentDescription = "Definições")
                }
            }

            // Health check: resumo do estado geral (sites online, internet e última verificação)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // À esquerda: número grande com os sites online
                    // (verde se estão todos online, vermelho se há algum offline)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Estado geral", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${sites.size - totalOffline} / ${sites.size}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalOffline == 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        Text("online")
                    }

                    // À direita: internet e hora da última verificação, em letra mais pequena
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (internetOk.value) "Internet: OK" else "Sem internet",
                            color = if (internetOk.value) Color(0xFF2E7D32) else Color(0xFFC62828),   // verde ou vermelho
                            fontSize = 14.sp
                        )
                        Text("Última verificação", fontSize = 12.sp)
                        Text(
                            text = if (ultimaVerificacao.value == "") "a aguardar" else ultimaVerificacao.value,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Botões do filtro: o escolhido fica cheio (Button), o outro só com contorno (OutlinedButton)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (soOffline.value) {
                    OutlinedButton(onClick = { soOffline.value = false }) {
                        Text("Todos (${sites.size})")
                    }
                    Button(onClick = { soOffline.value = true }) {
                        Text("Só Offline ($totalOffline)")
                    }
                } else {
                    Button(onClick = { soOffline.value = false }) {
                        Text("Todos (${sites.size})")
                    }
                    OutlinedButton(onClick = { soOffline.value = true }) {
                        Text("Só Offline ($totalOffline)")
                    }
                }
            }

            // Se a lista estiver vazia, mostra uma frase em vez de um ecrã em branco
            if (sitesMostrar.isEmpty()) {
                Text(if (soOffline.value) "Nenhum site offline" else "Ainda não há sites")
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)   // espaço em baixo para o botão "+" não tapar o último site
            ) {
                // Mostra a lista dividida em grupos: Sites, Serviços e DNS
                for ((tipoGrupo, titulo) in grupos) {
                    val doGrupo = sitesMostrar.filter { it.tipo == tipoGrupo }   // só os itens deste tipo
                    // Grupos sem itens não aparecem
                    if (doGrupo.isNotEmpty()) {
                        // Cabeçalho do grupo, ex: "Serviços: 2 / 3 online"
                        item {
                            val onlineGrupo = doGrupo.count { it.online }
                            Text(
                                text = "$titulo: $onlineGrupo / ${doGrupo.size} online",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(doGrupo) { site ->
                            SiteItem(site, { siteApagar.value = it }, onAbrir)   // o caixote abre a janela de confirmação
                        }
                    }
                }
            }
        }

        // Botão redondo "+" no canto inferior direito, para adicionar um site
        FloatingActionButton(
            onClick = onAdicionar,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()   // sobe o botão para cima da barra de baixo do telemóvel
                .padding(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Adicionar site")
        }

        // Janela de confirmação: só aparece depois de carregar no caixote do lixo
        val site = siteApagar.value
        if (site != null) {
            AlertDialog(
                onDismissRequest = { siteApagar.value = null },   // tocar fora da janela fecha sem apagar
                title = { Text("Apagar este item?") },
                text = { Text("Vais apagar \"${site.nome}\". Esta ação não pode ser desfeita.") },
                confirmButton = {
                    TextButton(onClick = {
                        onApagar(site)             // apaga mesmo
                        siteApagar.value = null    // fecha a janela
                    }) {
                        Text("Apagar", color = Color(0xFFC62828))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { siteApagar.value = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

// Cartão de um site
@Composable
fun SiteItem(site: Site, onApagar: (Site) -> Unit, onAbrir: (Site) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAbrir(site) },   // carregar no cartão abre o detalhe
        // Fundo avermelhado quando o site está offline, normal quando está online
        colors = CardDefaults.cardColors(
            containerColor = if (site.online) MaterialTheme.colorScheme.surfaceContainerHighest
            else Color(0xFFFDECEA)
        )
    ) {
        // Row: os textos ficam à esquerda e o caixote do lixo à direita, em baixo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // weight(1f) = os textos ocupam o espaço que sobra
            Column(modifier = Modifier.weight(1f)) {
                // Bolinha verde ou vermelha ao lado do nome
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (site.online) Color(0xFF2E7D32) else Color(0xFFC62828),
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(site.nome, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                // Nos serviços mostra também a porta (ex: srv.exemplo.pt:22)
                Text(if (site.tipo == "servico") "${site.url}:${site.porta}" else site.url)
                // Informação extra (IP ou certificado), a vermelho se começar por "Atenção"
                if (site.info.isNotEmpty()) {
                    Text(
                        text = site.info,
                        fontSize = 12.sp,
                        color = if (site.info.startsWith("Atenção")) Color(0xFFC62828) else Color.Gray
                    )
                }
                Text(
                    text = if (site.online) "Online" else "Offline",
                    color = if (site.online) Color(0xFF2E7D32) else Color(0xFFC62828)   // verde ou vermelho
                )
            }

            // Botão com o ícone do caixote do lixo
            IconButton(onClick = { onApagar(site) }) {
                Icon(Icons.Default.Delete, contentDescription = "Apagar")
            }
        }
    }
}