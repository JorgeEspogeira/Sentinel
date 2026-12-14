package pt.umaia.sentinela

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.mutableStateOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.net.InetSocketAddress
import java.net.Socket
import java.net.InetAddress

// Estado geral da verificação, para o health check no ecrã da lista.
// São "mutableStateOf": quando mudam, o ecrã atualiza sozinho.
val internetOk = mutableStateOf(true)          // o telemóvel tem internet?
val ultimaVerificacao = mutableStateOf("")     // hora da última verificação (ex: 17:32:05)

// Verifica se um site está online. Devolve true (online) ou false (offline).
fun verificarSite(urlOriginal: String): Boolean {
    // Se o utilizador escreveu só "www.google.pt", acrescenta https://
    var url = urlOriginal
    if (!url.startsWith("http")) {
        url = "https://" + url
    }

    try {
        val ligacao = URL(url).openConnection() as HttpURLConnection
        ligacao.connectTimeout = 5000   // espera no máximo 5 segundos
        ligacao.readTimeout = 5000
        val codigo = ligacao.responseCode   // 200 = OK, 404 = não encontrado, etc.
        ligacao.disconnect()
        return codigo in 200..399           // de 200 a 399 conta como online
    } catch (e: Exception) {
        return false                        // qualquer erro = offline
    }
}

// Verifica se um serviço está a funcionar: tenta abrir uma ligação TCP
// ao servidor e à porta (ex: SSH 22, RDP 3389, MariaDB 3306).
// Se a ligação abrir, o serviço está online.
fun verificarServico(servidor: String, porta: Int): Boolean {
    val socket = Socket()
    try {
        socket.connect(InetSocketAddress(servidor, porta), 5000)   // espera no máximo 5 segundos
        return true
    } catch (e: Exception) {
        return false                        // não ligou (porta fechada, servidor desligado, etc.) = offline
    } finally {
        socket.close()                      // fecha sempre a ligação no fim
    }
}

// Verifica se um nome de domínio (DNS) resolve para um endereço IP.
// Ex: "www.google.pt" -> 142.250.x.x. Se não resolver, está offline.
fun verificarDns(nome: String): Boolean {
    try {
        InetAddress.getByName(nome)         // pergunta ao DNS qual é o IP deste nome
        return true
    } catch (e: Exception) {
        return false                        // o nome não existe ou o DNS não respondeu = offline
    }
}

// Escolhe a verificação certa conforme o tipo do item
fun verificar(site: Site): Boolean {
    return when (site.tipo) {
        "servico" -> verificarServico(site.url, site.porta)   // no serviço, o campo url guarda o servidor
        "dns" -> verificarDns(site.url)                         // no DNS, o campo url guarda o nome
        else -> verificarSite(site.url)                         // "site" (e os antigos sem tipo)
    }
}

// Verifica todos os sites uma vez e mede o tempo que cada um demora a responder
// (tem de ser chamada dentro de uma Thread)
// O context é preciso para mostrar a notificação
fun verificarLista(sites: MutableList<Site>, context: Context) {
    // Guarda se há internet, para o health check mostrar
    val ligado = temInternet(context)
    internetOk.value = ligado

    // Se o telemóvel não tem internet, não verifica nada.
    // Assim os sites não ficam todos Offline só porque estamos sem rede.
    if (!ligado) {
        return
    }

    for (i in sites.indices) {
        // se entretanto apagaste um site, a lista ficou mais pequena
        if (i < sites.size) {
            val estavaOnline = sites[i].online        // como estava antes desta verificação
            val inicio = System.currentTimeMillis()   // hora antes do pedido
            val online = verificar(sites[i])                 // site, serviço ou DNS, conforme o tipo
            val tempo = (System.currentTimeMillis() - inicio).toInt()   // hora depois menos hora antes
            if (i < sites.size) {
                // se estava online e agora está offline, avisa o utilizador
                if (estavaOnline && !online) {
                    mostrarNotificacao(context, sites[i].nome)
                }
                // se estiver offline guardamos 0, se estiver online guardamos o tempo
                val tempoGuardar = if (online) tempo else 0
                // junta a medição nova ao histórico e fica só com as últimas 20
                val novoHistorico = (sites[i].historico + tempoGuardar).takeLast(20)
                sites[i] = sites[i].copy(online = online, tempoMs = tempo, historico = novoHistorico)
            }
        }
    }

    // Guarda a hora a que acabou esta verificação (horas:minutos:segundos)
    ultimaVerificacao.value = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
}

// Verifica todos os sites uma vez
fun verificarTodos(sites: MutableList<Site>, context: Context) {
    // Thread = tarefa em paralelo. O Android não deixa usar a internet
    // na tarefa principal (bloqueava o ecrã), por isso usamos outra.
    Thread {
        verificarLista(sites, context)
    }.start()
}

// Verifica todos os sites e repete, esperando o intervalo escolhido nas definições
fun verificarSempre(sites: MutableList<Site>, context: Context) {
    Thread {
        while (true) {
            verificarLista(sites, context)
            // Lê o intervalo guardado (em segundos) e converte para milissegundos
            val segundos = lerIntervalo(context)
            Thread.sleep(segundos * 1000L)
        }
    }.start()
}

// Verifica se o telemóvel tem ligação à internet.
// Devolve true se há rede e o Android confirmou que ela chega mesmo à internet.
fun temInternet(context: Context): Boolean {
    val gestor = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val rede = gestor.activeNetwork ?: return false                       // sem rede ativa
    val capacidades = gestor.getNetworkCapabilities(rede) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}