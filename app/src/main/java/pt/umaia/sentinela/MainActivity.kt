package pt.umaia.sentinela

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import pt.umaia.sentinela.ui.theme.SentinelaTheme

class MainActivity : ComponentActivity() {
    // Nome do item que veio da notificação (null = a app não foi aberta por uma notificação)
    private val nomeNotificacao = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()   // barras do sistema transparentes, com ícones claros ou escuros conforme o modo

        // Se a app foi aberta ao tocar numa notificação, guarda o nome do item
        nomeNotificacao.value = intent.getStringExtra("nome")

        // O Context é preciso para aceder ao armazenamento e às notificações
        val context = this

        // A partir do Android 13 é preciso pedir ao utilizador
        // permissão para mostrar notificações
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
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
                val auth = remember { FirebaseAuth.getInstance() }
                val usuarioAtual = remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
                val ecra = remember { mutableStateOf("lista") }
                val siteAberto = remember { mutableStateOf(0) }   // posição do site que está aberto no detalhe

                // A lista começa vazia; os sites são carregados do Firestore depois do login
                val sites = remember {
                    val lista = mutableStateListOf<Site>()
                    verificarSempre(lista, context)   // verifica ao abrir e repete com o intervalo das definições
                    lista
                }

                // Sempre que o utilizador muda (login), carrega os sites dessa conta do Firestore
                LaunchedEffect(usuarioAtual.value) {
                    if (usuarioAtual.value != null) {
                        lerSites { lidos ->
                            sites.clear()
                            sites.addAll(lidos)
                            verificarTodos(sites, context)   // verifica logo, sem esperar pelo intervalo
                        }
                    }
                }

                // Se veio de uma notificação, abre o detalhe desse item.
                // Repete quando a lista muda, porque os sites chegam do Firestore um pouco depois.
                LaunchedEffect(nomeNotificacao.value, sites.size) {
                    val nome = nomeNotificacao.value
                    if (nome != null) {
                        val posicao = sites.indexOfFirst { it.nome == nome }   // -1 se ainda não está na lista
                        if (posicao >= 0) {
                            siteAberto.value = posicao
                            ecra.value = "detalhe"
                            nomeNotificacao.value = null   // já foi tratado
                        }
                    }
                }

                if (usuarioAtual.value == null) {
                    LoginScreen(
                        onLoginSucesso = {
                            usuarioAtual.value = auth.currentUser
                        }
                    )
                } else {
                    if (ecra.value == "lista") {
                        ListaSitesScreen(
                            sites = sites,
                            onAdicionar = { ecra.value = "adicionar" },
                            onAbrir = { site ->
                                siteAberto.value = sites.indexOf(site)   // guarda qual foi escolhido
                                ecra.value = "detalhe"
                            },
                            onDefinicoes = { ecra.value = "definicoes" },
                        )
                    } else if (ecra.value == "detalhe") {
                        DetalheSiteScreen(
                            site = sites[siteAberto.value],
                            onApagar = { site ->
                                sites.remove(site)
                                guardarSites(sites)   // guarda a lista sem o site apagado
                                ecra.value = "lista"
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
                            onSair = {
                                auth.signOut()
                                sites.clear()            // a lista era desta conta; limpa ao sair
                                usuarioAtual.value = null
                                ecra.value = "lista"   // no próximo login abre na lista
                            },
                            onVoltar = { ecra.value = "lista" }
                        )
                    } else {
                        AdicionarSiteScreen(
                            onGuardar = { nome, url, tipo, porta ->
                                sites.add(Site(nome, url, false, tipo = tipo, porta = porta))
                                guardarSites(sites)            // guarda a lista com o site novo
                                verificarTodos(sites, context) // verifica logo o site novo
                                ecra.value = "lista"
                            },
                            onCancelar = { ecra.value = "lista" }
                        )
                    }
                }
            }
        }
    }

    // Chamada quando a app já estava aberta e se tocou numa notificação
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        nomeNotificacao.value = intent.getStringExtra("nome")
    }
}