package pt.umaia.sentinela

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

// Mostra uma notificação a avisar que um site deixou de responder
fun mostrarNotificacao(context: Context, nomeSite: String) {
    // A partir do Android 13 o utilizador tem de dar permissão.
    // Se não deu, não mostramos nada.
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    // O gestor é quem mostra as notificações
    val gestor = context.getSystemService(NotificationManager::class.java)

    // Desde o Android 8 toda a notificação tem de pertencer a um "canal"
    val canal = NotificationChannel(
        "alertas_sites",                          // identificador do canal
        "Alertas dos sites",                      // nome que o utilizador vê nas definições
        NotificationManager.IMPORTANCE_HIGH       // aparece no ecrã com som
    )
    gestor.createNotificationChannel(canal)

    // O que acontece ao tocar na notificação: abre a app (MainActivity)
    // e leva o nome do item, para a app abrir logo o detalhe dele
    val abrirApp = Intent(context, MainActivity::class.java)
    abrirApp.putExtra("nome", nomeSite)
    abrirApp.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)   // reutiliza a app já aberta
    // PendingIntent = "intenção guardada" que o Android executa mais tarde, quando se toca na notificação.
    // O número (hashCode) é diferente para cada item, para cada notificação abrir o item certo.
    val aoTocar = PendingIntent.getActivity(
        context,
        nomeSite.hashCode(),
        abrirApp,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // Constrói a notificação: ícone, título e texto
    val notificacao = Notification.Builder(context, "alertas_sites")
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("Site offline")
        .setContentText(nomeSite + " deixou de responder")
        .setContentIntent(aoTocar)      // ao tocar, abre a app no detalhe do item
        .setAutoCancel(true)            // a notificação desaparece depois de tocar nela
        .build()

    // O número identifica a notificação. Cada site tem o seu,
    // assim duas notificações de sites diferentes não se substituem.
    gestor.notify(nomeSite.hashCode(), notificacao)
}