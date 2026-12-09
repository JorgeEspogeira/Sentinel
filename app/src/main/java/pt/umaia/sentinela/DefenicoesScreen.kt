package pt.umaia.sentinela

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã das definições: o utilizador escolhe de quantos em quantos segundos
// os sites são verificados, e pode terminar a sessão.
@Composable
fun DefinicoesScreen(
    intervaloAtual: Int,                // valor que estava guardado
    onEscolher: (Int) -> Unit,          // chamado quando o utilizador escolhe um valor
    onSair: () -> Unit,                 // chamado ao carregar em "Terminar sessão"
    onVoltar: () -> Unit                // chamado ao carregar em Voltar
) {
    // Guarda o valor escolhido para o botão escolhido mudar logo no ecrã
    val escolhido = remember { mutableStateOf(intervaloAtual) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botão para voltar à lista, no topo do ecrã
        TextButton(onClick = onVoltar) {
            Text("‹ Voltar")
        }

        Text("Definições", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        // Cartão do intervalo de verificação
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Intervalo de verificação", fontWeight = FontWeight.Bold)
                Text("De quantos em quantos segundos os sites são verificados.", fontSize = 14.sp)

                Spacer(modifier = Modifier.height(12.dp))

                // Um botão para cada intervalo: o escolhido fica cheio, os outros só com contorno
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (valor in listOf(15, 30, 60)) {
                        if (escolhido.value == valor) {
                            Button(onClick = {}) {
                                Text("$valor s")
                            }
                        } else {
                            OutlinedButton(onClick = {
                                escolhido.value = valor
                                onEscolher(valor)
                            }) {
                                Text("$valor s")
                            }
                        }
                    }
                }
            }
        }

        // Cartão da conta: terminar a sessão
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Conta", fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(12.dp))

                // Terminar sessão: sai da conta e volta ao ecrã de login (texto a vermelho)
                OutlinedButton(
                    onClick = onSair,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                ) {
                    Text("Terminar sessão")
                }
            }
        }
    }
}