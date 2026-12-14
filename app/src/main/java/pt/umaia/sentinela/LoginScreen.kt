package pt.umaia.sentinela

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

// Ecrã de login: entrar ou criar conta com email e palavra-passe (Firebase Authentication)
@Composable
fun LoginScreen(
    onLoginSucesso: () -> Unit          // chamada quando o login (ou a conta nova) corre bem
) {
    // O que o utilizador escreve em cada campo
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    // Texto do erro a mostrar (vazio = sem erro)
    val mensagemErro = remember { mutableStateOf("") }
    // Texto informativo a mostrar, por exemplo "email enviado" (vazio = nada)
    val mensagemInfo = remember { mutableStateOf("") }
    // true enquanto espera pela resposta do Firebase (mostra a rodinha)
    val carregando = remember { mutableStateOf(false) }

    // Ligação ao Firebase Authentication
    val auth = remember { FirebaseAuth.getInstance() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sentinela",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtítulo com o que a app faz
        Text(
            text = "Monitorização de sites",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Iniciar sessão",
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),   // teclado com @
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Palavra-passe") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),   // mostra bolinhas em vez das letras
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Mensagem de erro a vermelho, só aparece se houver erro
        if (mensagemErro.value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensagemErro.value,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        // Mensagem informativa (azul), só aparece se houver alguma
        if (mensagemInfo.value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensagemInfo.value,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Enquanto espera pelo Firebase mostra a rodinha; senão mostra os botões
        if (carregando.value) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    if (email.value.isBlank() || password.value.isBlank()) {
                        mensagemErro.value = "Preenche o email e a palavra-passe."
                    } else {
                        carregando.value = true
                        mensagemErro.value = ""
                        // Pede ao Firebase para entrar com este email e palavra-passe
                        auth.signInWithEmailAndPassword(email.value.trim(), password.value)
                            .addOnCompleteListener { task ->
                                carregando.value = false
                                if (task.isSuccessful) {
                                    onLoginSucesso()
                                } else {
                                    mensagemErro.value = "Email ou palavra-passe errados."
                                }
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entrar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    if (email.value.isBlank() || password.value.isBlank()) {
                        mensagemErro.value = "Preenche o email e a palavra-passe."
                    } else {
                        carregando.value = true
                        mensagemErro.value = ""
                        // Pede ao Firebase para criar uma conta nova
                        auth.createUserWithEmailAndPassword(email.value.trim(), password.value)
                            .addOnCompleteListener { task ->
                                carregando.value = false
                                if (task.isSuccessful) {
                                    onLoginSucesso()
                                } else {
                                    mensagemErro.value = "Não foi possível criar a conta. " +
                                            "Confirma o email e usa uma palavra-passe com pelo menos 6 caracteres."
                                }
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Criar conta")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botão só com texto: envia um email para repor a palavra-passe
            TextButton(
                onClick = {
                    if (email.value.isBlank()) {
                        mensagemInfo.value = ""
                        mensagemErro.value = "Escreve o teu email para repor a palavra-passe."
                    } else {
                        carregando.value = true
                        mensagemErro.value = ""
                        mensagemInfo.value = ""
                        auth.setLanguageCode("pt")   // email enviado em português
                        // Pede ao Firebase para enviar o email de reposição
                        auth.sendPasswordResetEmail(email.value.trim())
                            .addOnCompleteListener { task ->
                                carregando.value = false
                                if (task.isSuccessful) {
                                    mensagemInfo.value = "Se existir uma conta com este email, " +
                                            "vais receber um email para repor a palavra-passe."
                                } else {
                                    mensagemErro.value = "Não foi possível enviar o email. Confirma o endereço."
                                }
                            }
                    }
                }
            ) {
                Text("Esqueci-me da palavra-passe")
            }
        }
    }
}