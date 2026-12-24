package pt.umaia.sentinela.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Cores base da Sentinela (azul-escuro em vez do lilás de origem)
val AzulEscuro = Color(0xFF1E3A5F)      // cor principal no modo claro (botões, botão escolhido)
val CinzaAzulado = Color(0xFF546E7A)    // cor secundária no modo claro
val CartaoClaro = Color(0xFFE8EEF4)     // fundo dos cartões no modo claro
val AzulSuave = Color(0xFFD6E4F0)       // fundo do botão redondo "+" e do filtro escolhido

val AzulClaro = Color(0xFF90CAF9)       // cor principal no modo escuro
val CinzaClaro = Color(0xFFB0BEC5)      // cor secundária no modo escuro
val FundoEscuro = Color(0xFF0F1720)     // fundo da app no modo escuro
val CartaoEscuro = Color(0xFF1B2733)    // fundo dos cartões no modo escuro
val AzulProfundo = Color(0xFF27425E)    // contentores azuis no modo escuro

// Cores de estado. Mudam consoante o modo (claro/escuro) para terem sempre bom contraste.
@Composable
private fun modoEscuro(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

val Online: Color
    @Composable get() = if (modoEscuro()) Color(0xFF81C784) else Color(0xFF2E7D32)      // verde: online / tudo bem

val Offline: Color
    @Composable get() = if (modoEscuro()) Color(0xFFEF9A9A) else Color(0xFFC62828)      // vermelho: offline / erro

val Aviso: Color
    @Composable get() = if (modoEscuro()) Color(0xFFFFB74D) else Color(0xFFEF6C00)      // laranja: alguns itens offline

val OfflineFundo: Color
    @Composable get() = if (modoEscuro()) Color(0xFF3A2223) else Color(0xFFFDECEA)      // fundo dos cartões offline

val OnlineFundo: Color
    @Composable get() = if (modoEscuro()) Color(0xFF1F3A2A) else Color(0xFFE6F2E7)      // fundo do selo "Online"

val SeloOffline: Color
    @Composable get() = if (modoEscuro()) FundoEscuro else Color.White                  // fundo do selo "Offline" e "Por verificar"

val TextoInfo: Color
    @Composable get() = if (modoEscuro()) Color(0xFFB0BEC5) else Color(0xFF37474F)      // informação extra (certificado, IP)
