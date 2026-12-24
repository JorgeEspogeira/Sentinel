package pt.umaia.sentinela

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Guarda a lista de sites no Firestore (base de dados na cloud),
// no documento do utilizador que tem a sessão iniciada: utilizadores/<id da conta>
fun guardarSites(sites: List<Site>) {
    // Sem sessão iniciada não há onde guardar
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

    // Constrói uma lista com o nome, url, tipo e porta de cada site
    // (o estado e o histórico não se guardam, são medidos pela app)
    val lista = mutableListOf<Map<String, Any>>()
    for (site in sites) {
        lista.add(mapOf("nome" to site.nome, "url" to site.url, "tipo" to site.tipo, "porta" to site.porta))
    }

    // Grava no documento do utilizador (substitui a lista anterior)
    FirebaseFirestore.getInstance()
        .collection("utilizadores")
        .document(uid)
        .set(mapOf("sites" to lista))
}

// Lê os sites do Firestore. A resposta chega pela internet, um pouco depois,
// por isso a lista é entregue na função onLidos quando estiver pronta.
// Se a leitura falhar (ex: sem internet), é chamada a função onErro.
fun lerSites(onLidos: (List<Site>) -> Unit, onErro: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid ?: return

    FirebaseFirestore.getInstance()
        .collection("utilizadores")
        .document(uid)
        .get()
        .addOnSuccessListener { documento ->
            // Se entretanto se mudou de conta, esta lista já não interessa
            if (auth.currentUser?.uid != uid) return@addOnSuccessListener

            val lista = mutableListOf<Site>()
            // "sites" é uma lista; se o documento ainda não existir, fica vazia
            val dados = documento.get("sites") as? List<*> ?: emptyList<Any>()
            for (item in dados) {
                val mapa = item as? Map<*, *> ?: continue       // ignora entradas erradas
                val nome = mapa["nome"] as? String ?: continue
                val url = mapa["url"] as? String ?: continue
                val tipo = mapa["tipo"] as? String ?: "site"            // sites antigos não têm tipo: ficam "site"
                val porta = (mapa["porta"] as? Long)?.toInt() ?: 0      // o Firestore devolve os números como Long
                lista.add(Site(nome, url, false, tipo = tipo, porta = porta))
            }
            onLidos(lista)
        }
        .addOnFailureListener {
            if (auth.currentUser?.uid == uid) onErro()
        }
}

// Guarda o intervalo da verificação (em segundos) nas preferências
fun guardarIntervalo(context: Context, segundos: Int) {
    val preferencias = context.getSharedPreferences("sentinela", Context.MODE_PRIVATE)
    preferencias.edit().putInt("intervalo", segundos).apply()
}

// Lê o intervalo guardado; se ainda não houver nenhum, usa 30 segundos
fun lerIntervalo(context: Context): Int {
    val preferencias = context.getSharedPreferences("sentinela", Context.MODE_PRIVATE)
    return preferencias.getInt("intervalo", 30)
}
// Guarda o tema escolhido: "sistema", "claro" ou "escuro"
fun guardarTema(context: Context, tema: String) {
    val preferencias = context.getSharedPreferences("sentinela", Context.MODE_PRIVATE)
    preferencias.edit().putString("tema", tema).apply()
}

// Lê o tema guardado; se ainda não houver nenhum, segue o telemóvel ("sistema")
fun lerTema(context: Context): String {
    val preferencias = context.getSharedPreferences("sentinela", Context.MODE_PRIVATE)
    return preferencias.getString("tema", "sistema") ?: "sistema"
}
