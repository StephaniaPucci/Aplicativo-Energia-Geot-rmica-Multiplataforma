
package com.example.geotermiamultiplatarforma

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.status.SessionSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDateTime
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// CORES

val Fundo = Color(0xFF303030)
val Cartao = Color(0xFF252525)
val Verde = Color(0xFF89EEBA)
val Branco = Color(0xFFFFFFFF)
val Cinza = Color(0xFFBDBDBD)
val VerdeEscuro = Color(0xFF34443C)
const val URL_REDIRECIONAMENTO =
    "com.example.geotermiamultiplatarforma://confirmar-cadastro"

// APLICATIVO

@Composable
@Preview
fun App() {
    GeotermiaApp()
}

@Composable
fun GeotermiaApp() {

    val telaAtual = remember { mutableStateOf(0) }
    val telaAcesso = remember { mutableStateOf(0) }

    val usuarioAutenticado = remember {
        mutableStateOf(false)
    }

    val telaRecuperacao = remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        SupabaseConfig.client.auth.sessionStatus.collect { status ->

            if (
                status is SessionStatus.Authenticated &&
                status.source == SessionSource.External
            ) {
                telaRecuperacao.value = true
            }
        }
    }

    MaterialTheme {

        if (telaRecuperacao.value) {

            TelaRecuperarSenha(
                onSenhaAtualizada = {
                    telaRecuperacao.value = false
                    usuarioAutenticado.value = false
                    telaAcesso.value = 0
                }
            )

        } else if (!usuarioAutenticado.value) {

            when (telaAcesso.value) {

                0 -> TelaLogin(
                    onLoginSucesso = {
                        usuarioAutenticado.value = true
                    },
                    onAbrirCadastro = {
                        telaAcesso.value = 1
                    },
                    onAbrirRecuperacao = {
                        telaAcesso.value = 2
                    }
                )

                1 -> TelaCadastro(
                    onCadastroSucesso = {
                        telaAcesso.value = 0
                    }
                )

                2 -> TelaRecuperacaoEmail(
                    onVoltar = {
                        telaAcesso.value = 0
                    }
                )
            }
        } else {
            val scope = rememberCoroutineScope()
            var saindo by remember { mutableStateOf(false) }

            Scaffold(
                containerColor = Fundo,
                bottomBar = {

                    NavigationBar(
                        containerColor = Cartao
                    ) {
                        // INÍCIO
                        NavigationBarItem(
                            selected = telaAtual.value == 0,
                            onClick = {
                                telaAtual.value = 0
                            },
                            icon = {
                                Text("⌂", fontSize = 22.sp)
                            },
                            label = {
                                Text("Início")
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Verde,
                                selectedTextColor = Verde,
                                indicatorColor = VerdeEscuro,
                                unselectedIconColor = Cinza,
                                unselectedTextColor = Cinza
                            )
                        )

                        // MONITORAMENTO
                        NavigationBarItem(
                            selected = telaAtual.value == 1,
                            onClick = {
                                telaAtual.value = 1
                            },
                            icon = {
                                Text("▥", fontSize = 22.sp)
                            },
                            label = {
                                Text("Monitoramento")
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Verde,
                                selectedTextColor = Verde,
                                indicatorColor = VerdeEscuro,
                                unselectedIconColor = Cinza,
                                unselectedTextColor = Cinza
                            )
                        )

                        // SAIR
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                scope.launch {
                                    try {
                                        SupabaseConfig.client.auth.signOut()
                                        usuarioAutenticado.value = false
                                        telaAtual.value = 0
                                        telaAcesso.value = 0
                                    } catch (e: Exception) {
                                        println("Erro ao sair: ${e.message}")
                                    }
                                }
                            },
                            icon = {
                                Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("→", fontSize = 22.sp, fontWeight = FontWeight.Normal)                                }
                            },
                            label = {
                                Text("Sair")
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Verde,
                                selectedTextColor = Verde,
                                indicatorColor = VerdeEscuro,
                                unselectedIconColor = Cinza,
                                unselectedTextColor = Cinza
                            )
                        )
                    }
                }
            ) { padding ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    when (telaAtual.value) {
                        0 -> TelaInicial()
                        1 -> TelaMonitoramento()
                    }
                }
            }
        }
    }
}

// TELA INICIAL

@Composable
fun TelaInicial() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "SISTEMA DE ENERGIA",
            color = Verde,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "GEOTÉRMICA",
            color = Branco,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Monitoramento de energia limpa e sustentável",
            color = Cinza,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        CartaoInformacao(
            titulo = "Potência gerada",
            valor = "250 kW",
            descricao = "Valor demonstrativo",
            simbolo = "⚡"
        )

        Spacer(modifier = Modifier.height(15.dp))

        CartaoInformacao(
            titulo = "Estado do sistema",
            valor = "Operacional",
            descricao = "Sistema funcionando normalmente",
            simbolo = "✓"
        )

        Spacer(modifier = Modifier.height(15.dp))

        CartaoInformacao(
            titulo = "Atividade sísmica",
            valor = "Normal",
            descricao = "Sem alertas na simulação",
            simbolo = "⌁"
        )

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Cartao
            ),
            shape = RoundedCornerShape(14.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Nossa Missão",
                    color = Verde,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Promover a utilização da energia geotérmica " +
                            "como alternativa sustentável, contribuindo " +
                            "para a redução do uso de combustíveis fósseis.",
                    color = Branco,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ENERGIA LIMPA • FUTURO SUSTENTÁVEL",
            color = Verde,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))
    }
}

// CARTÕES INFORMATIVOS

@Composable
fun CartaoInformacao(
    titulo: String,
    valor: String,
    descricao: String,
    simbolo: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Verde.copy(alpha = 0.45f),
                RoundedCornerShape(14.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Cartao
        ),
        shape = RoundedCornerShape(14.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = simbolo,
                color = Verde,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    color = Cinza,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = valor,
                    color = Branco,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = descricao,
                    color = Verde,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// RELÓGIO DO DISPOSITIVO

@Composable
fun RelogioDispositivo() {

    var horario by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        while (true) {

            val agora = kotlin.time.Clock.System.now()

            val dataHora = kotlinx.datetime.Instant
                .fromEpochMilliseconds(
                    agora.toEpochMilliseconds()
                )
                .toLocalDateTime(
                    kotlinx.datetime.TimeZone.currentSystemDefault()
                )

            val dia = dataHora.dayOfMonth
                .toString().padStart(2, '0')

            val mes = dataHora.monthNumber
                .toString().padStart(2, '0')

            val ano = dataHora.year

            val hora = dataHora.hour
                .toString().padStart(2, '0')

            val minuto = dataHora.minute
                .toString().padStart(2, '0')

            val segundo = dataHora.second
                .toString().padStart(2, '0')

            horario = "$dia/$mes/$ano - $hora:$minuto:$segundo"

            delay(1000)
        }
    }

    Text(
        text = horario,
        color = Branco,
        fontSize = 14.sp
    )
}

// TELA DE MONITORAMENTO

@Composable
fun TelaMonitoramento() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "Monitoramento",
            color = Branco,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Acompanhamento do sistema geotérmico",
            color = Cinza,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        RelogioDispositivo()

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Cartao
            ),
            shape = RoundedCornerShape(14.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Potência atual",
                    color = Cinza,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "250 kW",
                    color = Verde,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Dado demonstrativo",
                    color = Cinza,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Cartao
            ),
            shape = RoundedCornerShape(14.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Geração de energia",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Variação ilustrativa da potência",
                    color = Cinza,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                GraficoPotencia()

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Período demonstrativo",
                    color = Cinza,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Cartao
            ),
            shape = RoundedCornerShape(14.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Atividade Sísmica",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "●",
                        color = Verde,
                        fontSize = 22.sp
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {

                        Text(
                            text = "Nível normal",
                            color = Verde,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Indicador ilustrativo da atividade sísmica",
                            color = Cinza,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// GRÁFICO

@Composable
fun GraficoPotencia() {

    val valores = listOf(
        0.35f, 0.45f, 0.40f,
        0.60f, 0.55f, 0.72f,
        0.65f, 0.82f, 0.75f
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {

        val margemEsquerda = 12.dp.toPx()
        val margemDireita = 12.dp.toPx()
        val margemTopo = 12.dp.toPx()
        val margemBaixo = 12.dp.toPx()

        val larguraGrafico =
            size.width - margemEsquerda - margemDireita

        val alturaGrafico =
            size.height - margemTopo - margemBaixo

        for (i in 0..4) {

            val y = margemTopo +
                    alturaGrafico * i / 4

            drawLine(
                color = Cinza.copy(alpha = 0.35f),
                start = Offset(margemEsquerda, y),
                end = Offset(
                    margemEsquerda + larguraGrafico,
                    y
                ),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(
                        6.dp.toPx(),
                        4.dp.toPx()
                    )
                )
            )
        }

        drawLine(
            color = Cinza.copy(alpha = 0.5f),
            start = Offset(margemEsquerda, margemTopo),
            end = Offset(
                margemEsquerda,
                margemTopo + alturaGrafico
            ),
            strokeWidth = 1.dp.toPx()
        )

        val caminho = Path()

        valores.forEachIndexed { index, valor ->

            val x = margemEsquerda +
                    larguraGrafico * index / (valores.size - 1)

            val y = margemTopo +
                    alturaGrafico * (1f - valor)

            if (index == 0) {
                caminho.moveTo(x, y)
            } else {
                caminho.lineTo(x, y)
            }
        }

        drawPath(
            path = caminho,
            color = Verde,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        valores.forEachIndexed { index, valor ->

            val x = margemEsquerda +
                    larguraGrafico * index / (valores.size - 1)

            val y = margemTopo +
                    alturaGrafico * (1f - valor)

            drawCircle(
                color = Verde,
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

// TELA DE LOGIN

@Composable
fun TelaLogin(
    onLoginSucesso: () -> Unit,
    onAbrirCadastro: () -> Unit,
    onAbrirRecuperacao: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }

    var tentativas by remember { mutableStateOf(0) }
    var carregando by remember { mutableStateOf(false) }
    var bloqueado by remember { mutableStateOf(false) }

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
            text = "SISTEMA DE ENERGIA GEOTÉRMICA",
            color = Verde,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Acesso ao sistema",
            color = Branco,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it },
            label = { Text("Senha") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                if (bloqueado || carregando) {
                    return@Button
                }

                if (email.isBlank() || senha.isBlank()) {

                    mensagem = "Preencha o e-mail e a senha."

                } else {

                    scope.launch {

                        carregando = true
                        mensagem = ""

                        try {

                            SupabaseConfig.client.auth.signInWith(Email) {
                                this.email = email.trim()
                                password = senha
                            }

                            tentativas = 0
                            mensagem = ""
                            onLoginSucesso()

                        } catch (e: Exception) {

                            tentativas++

                            if (tentativas >= 5) {

                                bloqueado = true
                                mensagem =
                                    "Limite de 5 tentativas atingido. Aguarde 1 minuto."

                                delay(60_000)

                                tentativas = 0
                                bloqueado = false

                                mensagem =
                                    "Você já pode tentar novamente."

                            } else {

                                mensagem =
                                    "E-mail ou senha inválidos. Tentativa $tentativas de 5."
                            }

                        } finally {
                            carregando = false
                        }
                    }
                }
            },
            enabled = !bloqueado && !carregando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (carregando) "Verificando..." else "Entrar"
            )
        }

        if (mensagem.isNotEmpty()) {

            Text(
                text = mensagem,
                color = Verde,
                modifier = Modifier.padding(top = 12.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onAbrirCadastro,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Criar conta")
        }

        TextButton(
            onClick = onAbrirRecuperacao,
            modifier = Modifier.align(Alignment.End)
        ) {

            Text(
                text = "Esqueci minha senha",
                color = Verde
            )
        }
    }
}

// TELA DE CADASTRO


@Composable

fun TelaCadastro(
    onCadastroSucesso: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var emailCadastro by remember { mutableStateOf("") }
    var senhaCadastro by remember { mutableStateOf("") }
    var mensagemCadastro by remember { mutableStateOf("") }
    var cadastroConcluido by remember { mutableStateOf(false) }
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
            text = "Criar conta",
            color = Branco,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                mensagemCadastro = ""
                cadastroConcluido = false
            },
            label = { Text("Nome completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = emailCadastro,
            onValueChange = {
                emailCadastro = it
                mensagemCadastro = ""
                cadastroConcluido = false
            },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = senhaCadastro,
            onValueChange = {
                senhaCadastro = it
                mensagemCadastro = ""
                cadastroConcluido = false
            },
            label = { Text("Senha") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val emailDigitado = emailCadastro.trim()

                when {
                    nome.isBlank() ->
                        mensagemCadastro = "Digite seu nome."

                    emailDigitado.isBlank() ->
                        mensagemCadastro = "Digite seu e-mail."

                    !emailDigitado.matches(
                        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                    ) ->
                        mensagemCadastro = "E-mail inválido. Verifique o endereço."

                    senhaCadastro.isBlank() ->
                        mensagemCadastro = "Digite sua senha."

                    senhaCadastro.length < 6 ->
                        mensagemCadastro = "A senha deve ter pelo menos 6 caracteres."

                    else -> {
                        scope.launch {
                            carregando = true
                            cadastroConcluido = false
                            mensagemCadastro = "Realizando cadastro..."

                            try {
                                val resultado = SupabaseConfig.client.auth.signUpWith(
                                    Email,
                                    redirectUrl = URL_REDIRECIONAMENTO
                                ) {
                                    email = emailDigitado
                                    password = senhaCadastro

                                    data = kotlinx.serialization.json.buildJsonObject {
                                        put(
                                            "full_name",
                                            kotlinx.serialization.json.JsonPrimitive(
                                                nome.trim()
                                            )
                                        )
                                    }
                                }

                                val sessao = SupabaseConfig.client.auth.currentSessionOrNull()

                                if (sessao != null) {
                                    cadastroConcluido = true
                                    mensagemCadastro =
                                        "Cadastro realizado com sucesso!\n\nVocê já pode entrar na sua conta."
                                } else {
                                    mensagemCadastro =
                                        "O cadastro foi enviado, mas não foi possível confirmar a sessão. Tente entrar novamente."
                                }

                            } catch (e: Exception) {
                                mensagemCadastro =
                                    "Não foi possível realizar o cadastro: ${e.message ?: "Erro desconhecido."}"
                            } finally {
                                carregando = false
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !carregando
        ) {
            Text(
                if (carregando) "Cadastrando..." else "Criar conta"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (mensagemCadastro.isNotBlank()) {
            Text(
                text = mensagemCadastro,
                color = if (cadastroConcluido) {
                    Color(0xFF89EEBA)
                } else {
                    Color.White
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        TextButton(
            onClick = onCadastroSucesso
        ) {
            Text(
                text = "Voltar à tela de login",
                color = Verde
            )
        }
    }
}



// TELA PARA CADASTRAR NOVA SENHA

@Composable
fun TelaRecuperarSenha(
    onSenhaAtualizada: () -> Unit
) {

    var novaSenha by remember { mutableStateOf("") }
    var confirmarSenha by remember { mutableStateOf("") }
    var mensagemCadastro by remember { mutableStateOf("") }
    var mensagem by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Recuperar senha",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = novaSenha,
            onValueChange = { novaSenha = it },
            label = { Text("Nova senha") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmarSenha,
            onValueChange = { confirmarSenha = it },
            label = { Text("Confirmar nova senha") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                when {

                    novaSenha.isBlank() ||
                            confirmarSenha.isBlank() -> {

                        mensagem = "Preencha os dois campos."
                    }

                    novaSenha.length < 6 -> {

                        mensagem =
                            "A senha deve ter pelo menos 6 caracteres."
                    }

                    novaSenha != confirmarSenha -> {

                        mensagem = "As senhas não coincidem."
                    }

                    else -> {

                        carregando = true
                        mensagem = ""

                        scope.launch {

                            try {

                                SupabaseConfig.client.auth.updateUser {
                                    password = novaSenha
                                }

                                mensagem =
                                    "Senha atualizada com sucesso!"

                                onSenhaAtualizada()

                            } catch (e: Exception) {
                                mensagemCadastro = "ERRO SUPABASE: ${e.message}"
                            } finally {
                                carregando = false
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !carregando
        ) {

            Text(
                if (carregando) "Salvando..." else "Salvar nova senha"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = mensagem,
            color = Branco,
            textAlign = TextAlign.Center
        )
    }
}
