
package com.example.geotermiamultiplatarforma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

@Composable
fun TelaRecuperacaoEmail(
    onVoltar: () -> Unit
) {
    var emailDigitado by remember { mutableStateOf("") }
    var senhaAtual by remember { mutableStateOf("") }
    var novaSenha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }

    var mensagem by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var sucesso by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val fundo = Color(0xFF303030)
    val verde = Color(0xFF89EEBA)
    val cinza = Color(0xFFBDBDBD)
    val vermelho = Color(0xFFFF8A80)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fundo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (sucesso) "Senha alterada!" else "Alterar senha",
            color = verde,
            fontSize = 25.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!sucesso) {
            OutlinedTextField(
                value = emailDigitado,
                onValueChange = {
                    emailDigitado = it
                    mensagem = ""
                },
                label = { Text("E-mail") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = senhaAtual,
                onValueChange = {
                    senhaAtual = it
                    mensagem = ""
                },
                label = { Text("Senha atual") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = novaSenha,
                onValueChange = {
                    novaSenha = it
                    mensagem = ""
                },
                label = { Text("Nova senha") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmarSenha,
                onValueChange = {
                    confirmarSenha = it
                    mensagem = ""
                },
                label = { Text("Confirmar nova senha") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val email = emailDigitado.trim()

                    when {
                        email.isBlank() ||
                                senhaAtual.isBlank() ||
                                novaSenha.isBlank() ||
                                confirmarSenha.isBlank() -> {
                            mensagem = "Preencha todos os campos."
                        }

                        !email.matches(
                            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                        ) -> {
                            mensagem = "Digite um endereço de e-mail válido."
                        }
                        novaSenha.length < 6 -> {
                            mensagem = "A nova senha deve ter pelo menos 6 caracteres."
                        }

                        novaSenha != confirmarSenha -> {
                            mensagem = "As novas senhas não coincidem."
                        }

                        novaSenha == senhaAtual -> {
                            mensagem = "A nova senha deve ser diferente da atual."
                        }

                        else -> {
                            scope.launch {
                                carregando = true
                                mensagem = ""

                                try {
                                    // Confirma a identidade do usuário.
                                    try {
                                        val enderecoEmail = emailDigitado.trim()

                                        SupabaseConfig.client.auth.signInWith(Email) {
                                            this.email = enderecoEmail
                                            this.password = senhaAtual
                                        }
                                    } catch (e: Exception) {
                                        throw Exception("AUTH:${e.message}")
                                    }

                                    // Altera a senha.
                                    try {
                                        SupabaseConfig.client.auth.updateUser {
                                            password = novaSenha
                                        }
                                    } catch (e: Exception) {
                                        throw Exception("UPDATE:${e.message}")
                                    }

                                    sucesso = true
                                    mensagem = "Senha alterada com sucesso!"

                                    senhaAtual = ""
                                    novaSenha = ""
                                    confirmarSenha = ""

                                } catch (e: Exception) {
                                    val erro = e.message.orEmpty()
                                    val detalhe = erro.substringAfter(":").trim()

                                    mensagem = when {
                                        erro.startsWith("AUTH:") -> {
                                            when {
                                                detalhe.contains(
                                                    "invalid_credentials",
                                                    ignoreCase = true
                                                ) -> "E-mail ou senha atual incorretos."

                                                detalhe.contains(
                                                    "network",
                                                    ignoreCase = true
                                                ) || detalhe.contains(
                                                    "timeout",
                                                    ignoreCase = true
                                                ) -> "Falha de conexão. Verifique sua internet."

                                                else -> "Não foi possível confirmar seus dados. Confira o e-mail e a senha atual."
                                            }
                                        }

                                        erro.startsWith("UPDATE:") -> {
                                            when {
                                                detalhe.contains(
                                                    "weak_password",
                                                    ignoreCase = true
                                                ) -> "A nova senha não atende aos requisitos de segurança."

                                                detalhe.contains(
                                                    "network",
                                                    ignoreCase = true
                                                ) || detalhe.contains(
                                                    "timeout",
                                                    ignoreCase = true
                                                ) -> "Falha de conexão ao alterar a senha. Tente novamente."

                                                else -> "Não foi possível alterar a senha. Tente novamente."
                                            }
                                        }

                                        else -> "Ocorreu um erro inesperado. Tente novamente."
                                    }
                                } finally {
                                    carregando = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !carregando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = Color.Black
                )
            ) {
                if (carregando) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text("Alterar senha")
                }
            }
        }

        if (mensagem.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = mensagem,
                color = if (sucesso) verde else vermelho,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(onClick = onVoltar) {
            Text(
                text = if (sucesso) "Voltar ao login" else "Voltar",
                color = verde
            )
        }
    }
}
