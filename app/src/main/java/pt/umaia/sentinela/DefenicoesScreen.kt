package pt.umaia.sentinela

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Ecrã das definições: o utilizador escolhe de quantos em quantos segundos
// os sites são verificados.
@Composable
fun DefinicoesScreen(
    intervaloAtual: Int,                // valor que estava guardado
    onEscolher: (Int) -> Unit,          // chamado quando o utilizador escolhe um valor
    onSair: () -> Unit,                 // chamado ao carregar em "Terminar sessão"
    onVoltar: () -> Unit                // chamado ao carregar em Voltar
) {
    // Guarda o valor escolhido para o texto atualizar logo no ecrã
    val escolhido = remember { mutableStateOf(intervaloAtual) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Definições", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Verificar os sites de quantos em quantos segundos?")
        Text(text = "Intervalo atual: ${escolhido.value} segundos")

        Spacer(modifier = Modifier.height(16.dp))

        // Três botões, um para cada intervalo possível
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                escolhido.value = 15
                onEscolher(15)
            }) { Text("15 s") }

            Button(onClick = {
                escolhido.value = 30
                onEscolher(30)
            }) { Text("30 s") }

            Button(onClick = {
                escolhido.value = 60
                onEscolher(60)
            }) { Text("60 s") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onVoltar) { Text("Voltar") }

        Spacer(modifier = Modifier.height(32.dp))

        // Terminar sessão: sai da conta e volta ao ecrã de login
        OutlinedButton(onClick = onSair) { Text("Terminar sessão") }
    }
}