package pt.umaia.sentinela

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Guarda a lista de sites no Firestore (base de dados na cloud),
// no documento do utilizador que tem a sessão iniciada: utilizadores/<id da conta>
fun guardarSites(sites: List<Site>) {
    // Sem sessão iniciada não há onde guardar
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

    // Constrói uma lista só com o nome e o url de cada site
    // (o estado e o histórico não se guardam, são medidos pela app)
    val lista = mutableListOf<Map<String, String>>()
    for (site in sites) {
        lista.add(mapOf("nome" to site.nome, "url" to site.url))
    }

    // Grava no documento do utilizador (substitui a lista anterior)
    FirebaseFirestore.getInstance()
        .collection("utilizadores")
        .document(uid)
        .set(mapOf("sites" to lista))
}

// Lê os sites do Firestore. A resposta chega pela internet, um pouco depois,
// por isso a lista é entregue na função onLidos quando estiver pronta.
fun lerSites(onLidos: (List<Site>) -> Unit) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

    FirebaseFirestore.getInstance()
        .collection("utilizadores")
        .document(uid)
        .get()
        .addOnSuccessListener { documento ->
            val lista = mutableListOf<Site>()
            // "sites" é uma lista; se o documento ainda não existir, fica vazia
            val dados = documento.get("sites") as? List<*> ?: emptyList<Any>()
            for (item in dados) {
                val mapa = item as? Map<*, *> ?: continue       // ignora entradas erradas
                val nome = mapa["nome"] as? String ?: continue
                val url = mapa["url"] as? String ?: continue
                lista.add(Site(nome, url, false))
            }
            onLidos(lista)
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