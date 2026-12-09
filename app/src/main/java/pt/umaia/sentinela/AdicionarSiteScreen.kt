package pt.umaia.sentinela

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã para adicionar um site novo
@Composable
fun AdicionarSiteScreen(
    onGuardar: (String, String) -> Unit,   // chamada ao guardar, com o nome e o URL
    onCancelar: () -> Unit                 // chamada ao cancelar
) {
    // O que o utilizador escreve em cada campo. Começam vazios.
    val nome = remember { mutableStateOf("") }
    val url = remember { mutableStateOf("") }
    // Fica true quando se carrega em Guardar com algum campo vazio, para mostrar o aviso
    val erro = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Novo site", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        // Campo de texto: mostra nome.value e, a cada letra escrita,
        // guarda o texto novo (it) em nome.value
        OutlinedTextField(
            value = nome.value,
            onValueChange = { nome.value = it },
            label = { Text("Nome") },
            singleLine = true,                  // só uma linha (o Enter não abre linha nova)
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = url.value,
            onValueChange = { url.value = it },
            label = { Text("URL (ex: www.google.pt)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Ajuda por baixo do campo do URL
        Text("Se não escreveres https://, a app acrescenta-o sozinha.", fontSize = 12.sp)

        // Aviso a vermelho se faltar o nome ou o URL
        if (erro.value) {
            Text("Preenche o nome e o URL.", color = Color(0xFFC62828))
        }

        // Botões lado a lado: Cancelar (só contorno) e Guardar (cheio)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier.weight(1f)   // os dois botões ficam com a mesma largura
            ) {
                Text("Cancelar")
            }

            Button(
                onClick = {
                    // Só guarda se os dois campos tiverem texto; senão mostra o aviso
                    if (nome.value.isNotBlank() && url.value.isNotBlank()) {
                        onGuardar(nome.value, url.value)
                    } else {
                        erro.value = true
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Guardar")
            }
        }
    }
}