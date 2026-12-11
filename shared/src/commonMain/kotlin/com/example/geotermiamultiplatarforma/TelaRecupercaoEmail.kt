package com.example.geotermiamultiplatarforma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import io.github.jan.supabase.auth.auth

@Composable
fun TelaRecuperacaoEmail(
    onVoltar: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recuperar senha",
            color = Verde,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Insira seu e-mail cadastrado para receber o link de recuperação.",
            color = Color.White
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    mensagem = ""

                    val emailDigitado = email.trim()

                    if (emailDigitado.isBlank()) {
                        mensagem = "Digite seu e-mail."
                        return@launch
                    }

                    if (!emailDigitado.matches(
                            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                        )
                    ) {
                        mensagem = "Digite um endereço de e-mail válido."
                        return@launch
                    }

                    carregando = true

                    try {
                        SupabaseConfig.client.auth.resetPasswordForEmail(
                            email = emailDigitado,
                            redirectUrl = URL_REDIRECIONAMENTO
                        )

                        mensagem =
                            "Se houver uma conta cadastrada com esse e-mail, você receberá as instruções de recuperação."

                    } catch (e: Exception) {
                        mensagem = "Não foi possível solicitar a recuperação. Verifique sua conexão e tente novamente."
                    } finally {
                        carregando = false
                    }
                }
            },
            enabled = !carregando
        ) {
            Text(if (carregando) "Enviando..." else "Recuperar senha")
        }
        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = {
                onVoltar()
            }
        ) {
            Text(
                text = "Voltar à tela de login",
                color = Verde
            )
        }
    }
}