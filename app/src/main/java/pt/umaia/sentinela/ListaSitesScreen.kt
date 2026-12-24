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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import pt.umaia.sentinela.ui.theme.Aviso
import pt.umaia.sentinela.ui.theme.Offline
import pt.umaia.sentinela.ui.theme.OfflineFundo
import pt.umaia.sentinela.ui.theme.Online
import pt.umaia.sentinela.ui.theme.OnlineFundo
import pt.umaia.sentinela.ui.theme.SeloOffline
import pt.umaia.sentinela.ui.theme.TextoInfo
import java.util.UUID
// Dados de um site
data class Site(
    val nome: String,
    val url: String,
    val online: Boolean,
    val tempoMs: Int = 0,                      // tempo de resposta em milissegundos
    val historico: List<Int> = emptyList(),    // tempos das últimas medições (0 = estava offline)
    val tipo: String = "site",                 // "site", "servico" ou "dns"
    val porta: Int = 0,                        // porta TCP (só usada nos serviços)
    val info: String = "",                     // informação extra da verificação (IP do DNS ou validade do SSL)
    val id: String = UUID.randomUUID().toString()   // identifica o item enquanto a app está aberta (não se guarda)
) {
    // Só há estado depois da primeira medição. Até lá o item não está online nem offline.
    val verificado: Boolean get() = historico.isNotEmpty()
    val offline: Boolean get() = verificado && !online

    // Texto do selo, igual na lista e no detalhe
    val textoEstado: String
        get() = when {
            !verificado -> "Por verificar"
            online -> "Online · $tempoMs ms"
            else -> "Offline"
        }
}

// Cor do estado: cinzento por verificar, verde online, vermelho offline
@Composable
fun corDoEstado(site: Site): Color = when {
    !site.verificado -> MaterialTheme.colorScheme.secondary
    site.online -> Online
    else -> Offline
}

// Ecrã com a lista de sites
@Composable
fun ListaSitesScreen(
    sites: List<Site>,           // sites a mostrar
    estadoLista: String,         // "carregar", "pronta" ou "erro" (não foi possível ler do Firestore)
    onTentarDeNovo: () -> Unit,  // chamada ao carregar em "Tentar de novo", se houve erro
    onAdicionar: () -> Unit,     // chamada ao carregar no botão "+"
    onAbrir: (Site) -> Unit,     // chamada ao carregar num site, para ver o detalhe
    onDefinicoes: () -> Unit     // chamada ao carregar na roda dentada
) {
    // Filtro escolhido: false = mostra todos, true = mostra só os offline
    val soOffline = remember { mutableStateOf(false) }

    // Texto escrito na pesquisa (vazio = sem pesquisa)
    val pesquisa = remember { mutableStateOf("") }

    // Se o campo de pesquisa está aberto (abre ao carregar na lupa)
    val pesquisaAberta = remember { mutableStateOf(false) }
    val focoPesquisa = remember { FocusRequester() }
    val teclado = LocalSoftwareKeyboardController.current
    LaunchedEffect(pesquisaAberta.value) {
        if (pesquisaAberta.value) {
            focoPesquisa.requestFocus()   // põe o cursor no campo
            teclado?.show()               // e abre o teclado
        }
    }

    // Quantos sites estão offline (para mostrar no botão) e quantos ainda não foram verificados
    val totalOffline = sites.count { it.offline }
    val porVerificar = sites.count { !it.verificado }

    // Lista que vai aparecer no ecrã, conforme o filtro e a pesquisa
    val termo = pesquisa.value.trim()
    val sitesMostrar = (if (soOffline.value) {
        sites.filter { it.offline }       // só os offline
    } else {
        sites.sortedBy { !it.offline }    // todos, com os offline primeiro
    }).filter {
        // A pesquisa procura no nome, no endereço e na informação extra (sem distinguir maiúsculas)
        termo.isEmpty() ||
            it.nome.contains(termo, ignoreCase = true) ||
            it.url.contains(termo, ignoreCase = true) ||
            it.info.contains(termo, ignoreCase = true)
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
                Column {
                    Text(
                        "Sentinela",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Monitorização de sites e serviços",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Botão com o ícone da roda dentada, abre as definições
                IconButton(onClick = onDefinicoes) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Definições",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Health check: resumo do estado geral com um indicador circular
            val totalOnline = sites.size - totalOffline - porVerificar
            // Verde se está tudo online, laranja se a maioria está, vermelho se a maioria está em baixo.
            // Cinzento se não há nada offline mas ainda faltam itens por verificar.
            val corSaude = when {
                sites.isEmpty() -> MaterialTheme.colorScheme.secondary
                totalOffline == 0 && porVerificar > 0 -> MaterialTheme.colorScheme.secondary
                totalOffline == 0 -> Online
                totalOnline >= totalOffline -> Aviso
                else -> Offline
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // À esquerda: anel de progresso com "online / total" no centro
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp)) {
                        CircularProgressIndicator(
                            progress = { if (sites.isEmpty()) 0f else totalOnline.toFloat() / sites.size },
                            modifier = Modifier.size(88.dp),
                            color = corSaude,
                            trackColor = corSaude.copy(alpha = 0.18f),
                            strokeWidth = 9.dp,
                            gapSize = 0.dp
                        )
                        Text(
                            // Um traço em vez de 0 enquanto nada foi verificado
                            text = (if (sites.isNotEmpty() && porVerificar == sites.size) "–" else "$totalOnline") +
                                "/${sites.size}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = corSaude
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // À direita: resumo em palavras, internet e hora da última verificação
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Estado geral", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = when {
                                estadoLista == "carregar" -> "A carregar"
                                estadoLista == "erro" -> "Lista por carregar"
                                sites.isEmpty() -> "Sem itens para vigiar"
                                totalOffline == 0 && porVerificar == 1 -> "1 item por verificar"
                                totalOffline == 0 && porVerificar > 1 -> "$porVerificar itens por verificar"
                                totalOffline == 0 -> "Tudo a funcionar"
                                totalOffline == 1 -> "1 item offline"
                                else -> "$totalOffline itens offline"
                            },
                            color = corSaude,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(if (internetOk.value) Online else Offline, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (internetOk.value) "Internet: OK" else "Sem internet",
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = "Última verificação: " +
                                (if (ultimaVerificacao.value == "") "a aguardar" else ultimaVerificacao.value),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Filtro: o escolhido fica destacado
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !soOffline.value,
                    onClick = { soOffline.value = false },
                    label = { Text("Todos (${sites.size})") }
                )
                FilterChip(
                    selected = soOffline.value,
                    onClick = { soOffline.value = true },
                    label = { Text("Só Offline ($totalOffline)") }
                )

                // Lupa à direita dos filtros: abre o campo de pesquisa (só quando há itens)
                if (sites.isNotEmpty() && !pesquisaAberta.value) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { pesquisaAberta.value = true }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Pesquisar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Campo de pesquisa (só aparece depois de carregar na lupa)
            if (sites.isNotEmpty() && pesquisaAberta.value) {
                OutlinedTextField(
                    value = pesquisa.value,
                    onValueChange = { pesquisa.value = it },
                    placeholder = { Text("Pesquisar por nome ou endereço") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        // O X limpa a pesquisa e fecha o campo
                        IconButton(onClick = {
                            pesquisa.value = ""
                            pesquisaAberta.value = false
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar pesquisa")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focoPesquisa)
                )
            }

            // Enquanto a lista não chega do Firestore, ou se a leitura falhou, diz o que se passa.
            // Uma lista vazia aqui parecia que os itens tinham desaparecido.
            if (estadoLista != "pronta") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (estadoLista == "carregar") {
                        CircularProgressIndicator()
                        Text("A carregar a tua lista", color = MaterialTheme.colorScheme.secondary)
                    } else {
                        Text(
                            "Não foi possível carregar a lista",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Os teus itens continuam guardados na conta. Verifica a ligação à internet.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Button(onClick = onTentarDeNovo) { Text("Tentar de novo") }
                    }
                }
            } else if (sitesMostrar.isEmpty()) {
                // Se a lista estiver vazia, mostra um ícone e uma frase em vez de um ecrã em branco.
                // O visto verde só aparece se já estiver tudo verificado.
                val tudoBem = soOffline.value && porVerificar == 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (tudoBem) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = if (tudoBem) Online else MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        when {
                            termo.isNotEmpty() -> "Sem resultados"
                            soOffline.value -> "Nenhum item offline"
                            else -> "Ainda não há itens"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        when {
                            termo.isNotEmpty() -> "Nenhum item corresponde a \"$termo\"."
                            tudoBem -> "Está tudo a funcionar."
                            soOffline.value -> "Ainda há itens por verificar."
                            else -> "Carrega no + para adicionar um site, serviço ou DNS."
                        },
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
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
                        // Cabeçalho do grupo, ex: "Serviços: 2 / 3 online" (ou "Serviços: 3 por verificar")
                        item {
                            val onlineGrupo = doGrupo.count { it.online }
                            Text(
                                text = if (doGrupo.none { it.verificado }) "$titulo: ${doGrupo.size} por verificar"
                                else "$titulo: $onlineGrupo / ${doGrupo.size} online",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                            )
                        }
                        items(doGrupo) { site ->
                            SiteItem(site, onAbrir)
                        }
                    }
                }
            }
        }

        // Botão redondo "+" no canto inferior direito, para adicionar um site.
        // Só aparece com a lista carregada, para não se guardar por cima dos itens da conta.
        if (estadoLista == "pronta") {
            FloatingActionButton(
                onClick = onAdicionar,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()   // sobe o botão para cima da barra de baixo do telemóvel
                    .padding(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar site")
            }
        }
    }
}

// Cartão de um site
@Composable
fun SiteItem(site: Site, onAbrir: (Site) -> Unit) {
    val corEstado = corDoEstado(site)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAbrir(site) },   // carregar no cartão abre o detalhe
        shape = RoundedCornerShape(16.dp),
        // Fundo avermelhado quando o site está offline, normal nos outros casos
        colors = CardDefaults.cardColors(
            containerColor = if (site.offline) OfflineFundo
            else MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        // Barra de cor à esquerda (verde, vermelha ou cinzenta), depois os textos e o caixote do lixo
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
                    .padding(14.dp)
            ) {
                Text(site.nome, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                // Nos serviços mostra também a porta (ex: srv.exemplo.pt:22)
                Text(
                    text = if (site.tipo == "servico") "${site.url}:${site.porta}" else site.url,
                    color = MaterialTheme.colorScheme.secondary
                )
                // Informação extra (IP ou certificado), a vermelho se começar por "Atenção"
                if (site.info.isNotEmpty()) {
                    Text(
                        text = site.info,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (site.info.startsWith("Atenção")) Offline else TextoInfo
                    )
                }
                // Barra de uptime: uma barrinha por medição (verde = online, vermelha = offline)
                if (site.historico.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BarraUptime(
                            historico = site.historico,
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        // Percentagem de medições em que o item estava online
                        val uptime = site.historico.count { it > 0 } * 100 / site.historico.size
                        Text(
                            text = "$uptime%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = corEstado
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Selo com o estado
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (site.online) OnlineFundo else SeloOffline)
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = site.textoEstado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = corEstado
                        )
                    }
                }
            }
        }
    }
}

// Barra com as últimas 20 medições, a mais recente à direita.
// Medição online = verde, offline (0) = vermelho, ainda sem medição = cinzento claro.
@Composable
fun BarraUptime(historico: List<Int>, modifier: Modifier = Modifier) {
    val verde = Online
    val vermelho = Offline
    val vazio = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
    Canvas(modifier = modifier) {
        val total = 20                                   // número de barrinhas
        val espaco = 3.dp.toPx()                         // espaço entre barrinhas
        val largura = (size.width - espaco * (total - 1)) / total
        val ultimas = historico.takeLast(total)
        val primeira = total - ultimas.size              // as barrinhas sem medição ficam à esquerda
        for (i in 0 until total) {
            val cor = when {
                i < primeira -> vazio
                ultimas[i - primeira] > 0 -> verde
                else -> vermelho
            }
            drawRoundRect(
                color = cor,
                topLeft = Offset(i * (largura + espaco), 0f),
                size = Size(largura, size.height),
                cornerRadius = CornerRadius(largura / 2)
            )
        }
    }
}
