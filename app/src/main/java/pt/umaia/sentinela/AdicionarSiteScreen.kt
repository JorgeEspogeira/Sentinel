package pt.umaia.sentinela

import pt.umaia.sentinela.ui.theme.Offline
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã para adicionar um site, serviço ou DNS novo
@Composable
fun AdicionarSiteScreen(
    onGuardar: (String, String, String, Int) -> Unit,   // chamada ao guardar, com o nome, o URL, o tipo e a porta
    onCancelar: () -> Unit                 // chamada ao cancelar
) {
    // O que o utilizador escreve em cada campo. Começam vazios.
    // rememberSaveable: o texto não se perde ao rodar o telemóvel
    val nome = rememberSaveable { mutableStateOf("") }
    val url = rememberSaveable { mutableStateOf("") }
    // Tipo escolhido ("site", "servico" ou "dns") e porta (só para serviços)
    val tipo = rememberSaveable { mutableStateOf("site") }
    val porta = rememberSaveable { mutableStateOf("") }
    // Fica true quando se carrega em Guardar com algum campo vazio, para mostrar o aviso
    val erro = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botão para voltar à lista, no topo do ecrã (igual ao do detalhe e das definições)
        TextButton(onClick = onCancelar) {
            Text("‹ Voltar", color = MaterialTheme.colorScheme.primary)
        }

        Text(
            "Novo item", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Botões para escolher o tipo: o escolhido fica cheio (Button), os outros só com contorno
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BotaoTipo("Site", tipo.value == "site", Modifier.weight(1f)) { tipo.value = "site" }
            BotaoTipo("Serviço", tipo.value == "servico", Modifier.weight(1f)) { tipo.value = "servico" }
            BotaoTipo("DNS", tipo.value == "dns", Modifier.weight(1f)) { tipo.value = "dns" }
        }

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
            // O texto do campo muda conforme o tipo escolhido
            label = {
                when (tipo.value) {
                    "servico" -> Text("Servidor (ex: srv.exemplo.pt ou 192.168.1.10)")
                    "dns" -> Text("Domínio (ex: exemplo.pt)")
                    else -> Text("URL (ex: www.google.pt)")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Campo da porta: só aparece quando o tipo é Serviço
        if (tipo.value == "servico") {
            OutlinedTextField(
                value = porta.value,
                onValueChange = { porta.value = it },
                label = { Text("Porta (ex: 22, 443, 3306)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),   // teclado só com números
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Ajuda por baixo dos campos, conforme o tipo
        when (tipo.value) {
            "servico" -> Text("A app tenta ligar-se a esta porta. Se ligar, está online.", fontSize = 12.sp)
            "dns" -> Text("A app confirma que este nome tem um endereço IP.", fontSize = 12.sp)
            else -> Text("Se não escreveres https://, a app acrescenta-o sozinha.", fontSize = 12.sp)
        }

        // Aviso a vermelho se faltar algum campo (ou a porta não for válida)
        if (erro.value) {
            if (tipo.value == "servico") {
                Text("Preenche o nome, o servidor e uma porta de 1 a 65535.", color = Offline)
            } else {
                Text("Preenche o nome e o URL.", color = Offline)
            }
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
                    // Converte a porta para número (fica null se não for um número)
                    val numeroPorta = porta.value.toIntOrNull()
                    // A porta só conta nos serviços: tem de existir e estar entre 1 e 65535
                    val portaOk = tipo.value != "servico" || (numeroPorta != null && numeroPorta in 1..65535)
                    // Só guarda se os campos tiverem texto; senão mostra o aviso
                    if (nome.value.isNotBlank() && url.value.isNotBlank() && portaOk) {
                        onGuardar(nome.value, url.value.trim(), tipo.value, numeroPorta ?: 0)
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

// Botão para escolher um tipo: cheio se estiver escolhido, só com contorno se não estiver
@Composable
fun BotaoTipo(texto: String, escolhido: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (escolhido) {
        Button(onClick = onClick, modifier = modifier) { Text(texto) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(texto) }
    }
}