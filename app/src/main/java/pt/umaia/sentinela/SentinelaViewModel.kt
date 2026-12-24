package pt.umaia.sentinela

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Guarda o estado da app fora do ecrã.
// Quando se roda o telemóvel, o Android destrói e cria de novo a MainActivity, mas o ViewModel
// mantém-se: a lista, o histórico e o ecrã aberto não se perdem, e há só um ciclo de verificação.
class SentinelaViewModel(private val app: Application) : AndroidViewModel(app) {
    private val auth = FirebaseAuth.getInstance()

    val usuario = mutableStateOf(auth.currentUser)        // null = sem sessão iniciada
    val ecra = mutableStateOf("lista")                    // "lista", "detalhe", "definicoes" ou "adicionar"
    val idAberto = mutableStateOf("")                     // id do item que está aberto no detalhe
    val nomeNotificacao = mutableStateOf<String?>(null)   // nome do item que veio de uma notificação

    val sites = mutableStateListOf<Site>()

    // Estado da lista: "carregar" (à espera do Firestore), "pronta" ou "erro"
    val estadoLista = mutableStateOf("carregar")

    // O ciclo de verificação que está a correr (nunca há mais do que um)
    private var ciclo: Job? = null

    init {
        if (usuario.value != null) {
            carregarSites()
        }
        verificarAgora()
    }

    // Lê do Firestore os sites da conta
    fun carregarSites() {
        estadoLista.value = "carregar"
        lerSites(
            onLidos = { lidos ->
                sites.clear()
                sites.addAll(lidos)
                estadoLista.value = "pronta"
                verificarAgora()   // verifica logo, sem esperar pelo intervalo
            },
            onErro = { estadoLista.value = "erro" }
        )
    }

    // Verifica já todos os sites e depois repete, com o intervalo escolhido nas definições.
    // Cancela primeiro o ciclo anterior, para nunca haver dois ao mesmo tempo.
    fun verificarAgora() {
        ciclo?.cancel()
        // viewModelScope: o ciclo para sozinho quando a app é fechada
        ciclo = viewModelScope.launch {
            while (true) {
                verificarLista(sites, app)
                // Lê o intervalo guardado (em segundos) e converte para milissegundos
                delay(lerIntervalo(app) * 1000L)
            }
        }
    }

    // Adiciona um site e guarda a lista
    fun adicionar(site: Site) {
        // Só com a lista já carregada: guardar substitui a lista que está na conta,
        // e uma lista por carregar apagava os sites que lá estão.
        if (estadoLista.value != "pronta") return
        sites.add(site)
        guardarSites(sites)
        verificarAgora()   // verifica logo o site novo
    }

    // Apaga um site e guarda a lista
    fun apagar(id: String) {
        if (estadoLista.value != "pronta") return
        sites.removeAll { it.id == id }
        guardarSites(sites)
    }

    // Chamada depois do login: carrega os sites dessa conta
    fun entrar() {
        usuario.value = auth.currentUser
        carregarSites()
    }

    // Termina a sessão e limpa a lista, que era desta conta
    fun sair() {
        auth.signOut()
        sites.clear()
        estadoLista.value = "carregar"
        usuario.value = null
        ecra.value = "lista"   // no próximo login abre na lista
    }
}
