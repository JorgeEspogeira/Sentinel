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
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection

// Estado geral da verificação, para o health check no ecrã da lista.
// São "mutableStateOf": quando mudam, o ecrã atualiza sozinho.
val internetOk = mutableStateOf(true)          // o telemóvel tem internet?
val ultimaVerificacao = mutableStateOf("")     // hora da última verificação (ex: 17:32:05)

// Resultado de uma verificação: se está online e uma informação extra
// (ex: "IP: 142.250.1.1" no DNS, ou os dias que faltam ao certificado SSL)
data class Resultado(val online: Boolean, val info: String = "")

// Verifica se um site está online. Nos sites https vê também quando expira o certificado SSL.
fun verificarSite(urlOriginal: String): Resultado {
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
        // Se for https, lê a data de validade do certificado SSL do site
        var info = ""
        if (ligacao is HttpsURLConnection) {
            val certificado = ligacao.serverCertificates[0] as X509Certificate
            // diferença entre a data de fim e agora, convertida de milissegundos para dias
            val dias = ((certificado.notAfter.time - System.currentTimeMillis()) / (1000L * 60 * 60 * 24)).toInt()
            info = if (dias < 15) "Atenção: certificado SSL expira em $dias dias" else "Certificado SSL: faltam $dias dias"
        }
        ligacao.disconnect()
        return Resultado(codigo in 200..399, info)   // de 200 a 399 conta como online
    } catch (e: Exception) {
        return Resultado(false)             // qualquer erro = offline
    }
}

// Verifica se um serviço está a funcionar: tenta abrir uma ligação TCP
// ao servidor e à porta (ex: SSH 22, RDP 3389, MariaDB 3306).
// Se a ligação abrir, o serviço está online.
fun verificarServico(servidor: String, porta: Int): Resultado {
    val socket = Socket()
    try {
        socket.connect(InetSocketAddress(servidor, porta), 5000)   // espera no máximo 5 segundos
        return Resultado(true)
    } catch (e: Exception) {
        return Resultado(false)             // não ligou (porta fechada, servidor desligado, etc.) = offline
    } finally {
        socket.close()                      // fecha sempre a ligação no fim
    }
}

// Verifica se um nome de domínio (DNS) resolve para um endereço IP.
// Ex: "www.google.pt" -> 142.250.x.x. Se não resolver, está offline.
fun verificarDns(nome: String): Resultado {
    try {
        val endereco = InetAddress.getByName(nome)   // pergunta ao DNS qual é o IP deste nome
        return Resultado(true, "IP: " + endereco.hostAddress)
    } catch (e: Exception) {
        return Resultado(false)             // o nome não existe ou o DNS não respondeu = offline
    }
}

// Escolhe a verificação certa conforme o tipo do item
fun verificar(site: Site): Resultado {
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
            val resultado = verificar(sites[i])              // site, serviço ou DNS, conforme o tipo
            val online = resultado.online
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
                sites[i] = sites[i].copy(online = online, tempoMs = tempo, historico = novoHistorico, info = resultado.info)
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