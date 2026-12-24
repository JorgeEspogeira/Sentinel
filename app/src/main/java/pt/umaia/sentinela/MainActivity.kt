package pt.umaia.sentinela

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import pt.umaia.sentinela.ui.theme.SentinelaTheme

class MainActivity : ComponentActivity() {
    // Estado da app: mantém-se quando o ecrã é recriado (ex: ao rodar o telemóvel)
    private val estado: SentinelaViewModel by viewModels()

    // Pede as permissões. Depois da resposta verifica de novo, porque
    // sem a permissão da rede local os equipamentos internos apareciam Offline.
    private val pedirPermissoes = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { estado.verificarAgora() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()   // barras do sistema transparentes, com ícones claros ou escuros conforme o modo

        // O Context é preciso para aceder às preferências
        val context = this

        // Só quando a app abre, e não de cada vez que o ecrã é recriado
        if (savedInstanceState == null) {
            // Se a app foi aberta ao tocar numa notificação, guarda o nome do item
            estado.nomeNotificacao.value = intent.getStringExtra("nome")

            val permissoes = mutableListOf<String>()
            // A partir do Android 13 é preciso pedir permissão para mostrar notificações
            if (Build.VERSION.SDK_INT >= 33) {
                permissoes.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            // A partir do Android 17 também para chegar a equipamentos da rede local (ex: 192.168.1.10)
            if (Build.VERSION.SDK_INT >= 37) {
                permissoes.add(Manifest.permission.ACCESS_LOCAL_NETWORK)
            }
            if (permissoes.isNotEmpty()) {
                pedirPermissoes.launch(permissoes.toTypedArray())
            }
        }

        setContent {
            // Tema escolhido nas definições: "sistema", "claro" ou "escuro"
            val tema = remember { mutableStateOf(lerTema(context)) }
            val escuro = when (tema.value) {
                "claro" -> false
                "escuro" -> true
                else -> isSystemInDarkTheme()
            }
            // Ajusta as cores dos ícones da barra de estado ao tema escolhido
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { escuro },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { escuro }
                )
            }

            SentinelaTheme(darkTheme = escuro) {
                val sites = estado.sites
                val ecra = estado.ecra

                // Se veio de uma notificação, abre o detalhe desse item.
                // Repete quando a lista muda, porque os sites chegam do Firestore um pouco depois.
                LaunchedEffect(estado.nomeNotificacao.value, sites.size) {
                    val nome = estado.nomeNotificacao.value
                    val item = sites.find { it.nome == nome }   // null se ainda não está na lista
                    if (item != null) {
                        estado.idAberto.value = item.id
                        ecra.value = "detalhe"
                        estado.nomeNotificacao.value = null   // já foi tratado
                    }
                }

                // Botão ou gesto "voltar" do Android: regressa à lista em vez de sair da app.
                // Na própria lista fica desligado, e aí o Android sai da app como é normal.
                BackHandler(enabled = estado.usuario.value != null && ecra.value != "lista") {
                    ecra.value = "lista"
                }

                // Item aberto no detalhe (null se já não existe)
                val siteAberto = sites.find { it.id == estado.idAberto.value }

                if (estado.usuario.value == null) {
                    LoginScreen(
                        onLoginSucesso = { estado.entrar() }
                    )
                } else if (ecra.value == "detalhe" && siteAberto != null) {
                    DetalheSiteScreen(
                        site = siteAberto,
                        onApagar = { site ->
                            ecra.value = "lista"
                            estado.apagar(site.id)
                        },
                        onVoltar = { ecra.value = "lista" }
                    )
                } else if (ecra.value == "definicoes") {
                    DefinicoesScreen(
                        intervaloAtual = lerIntervalo(context),                       // valor guardado
                        onEscolher = { segundos -> guardarIntervalo(context, segundos) },
                        temaAtual = tema.value,
                        onEscolherTema = { novo ->
                            tema.value = novo
                            guardarTema(context, novo)
                        },
                        onSair = { estado.sair() },
                        onVoltar = { ecra.value = "lista" }
                    )
                } else if (ecra.value == "adicionar") {
                    AdicionarSiteScreen(
                        onGuardar = { nome, url, tipo, porta ->
                            estado.adicionar(Site(nome, url, false, tipo = tipo, porta = porta))
                            ecra.value = "lista"
                        },
                        onCancelar = { ecra.value = "lista" }
                    )
                } else {
                    ListaSitesScreen(
                        sites = sites,
                        estadoLista = estado.estadoLista.value,
                        onTentarDeNovo = { estado.carregarSites() },
                        onAdicionar = { ecra.value = "adicionar" },
                        onAbrir = { site ->
                            estado.idAberto.value = site.id   // guarda qual foi escolhido
                            ecra.value = "detalhe"
                        },
                        onDefinicoes = { ecra.value = "definicoes" },
                    )
                }
            }
        }
    }

    // Chamada quando a app já estava aberta e se tocou numa notificação
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        estado.nomeNotificacao.value = intent.getStringExtra("nome")
    }
}
