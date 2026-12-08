package com.example.geotermiamultiplatarforma

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import androidx.compose.ui.tooling.preview.Preview

val Fundo = Color(0xFF303030)
val Cartao = Color(0xFF252525)
val Verde = Color(0xFF89EEBA)
val Branco = Color(0xFFFFFFFF)
val Cinza = Color(0xFFBDBDBD)
val VerdeEscuro = Color(0xFF34443C)

@Composable
@Preview
fun App() {
    GeotermiaApp()
}

// APLICATIVO E NAVEGAÇÃO

@Composable
fun GeotermiaApp() {

    var telaAtual by remember { mutableStateOf(0) }

    MaterialTheme {

        Scaffold(
            containerColor = Fundo,

            bottomBar = {

                NavigationBar(
                    containerColor = Cartao
                ) {

                    NavigationBarItem(
                        selected = telaAtual == 0,
                        onClick = { telaAtual = 0 },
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

                    NavigationBarItem(
                        selected = telaAtual == 1,
                        onClick = { telaAtual = 1 },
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
                }
            }

        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                when (telaAtual) {

                    0 -> TelaInicial()

                    1 -> TelaMonitoramento()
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

// COMPONENTE DOS CARTÕES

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
                width = 1.dp,
                color = Verde.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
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
                .fromEpochMilliseconds(agora.toEpochMilliseconds())
                .toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())

            val dia = dataHora.dayOfMonth.toString().padStart(2, '0')
            val mes = dataHora.monthNumber.toString().padStart(2, '0')
            val ano = dataHora.year

            val hora = dataHora.hour.toString().padStart(2, '0')
            val minuto = dataHora.minute.toString().padStart(2, '0')
            val segundo = dataHora.second.toString().padStart(2, '0')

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

        // POTÊNCIA ATUAL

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

        // GRÁFICO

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

        // ATIVIDADE SÍSMICA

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

// GRÁFICO DE POTÊNCIA

@Composable
fun GraficoPotencia() {

    val valores = listOf(
        0.35f,
        0.45f,
        0.40f,
        0.60f,
        0.55f,
        0.72f,
        0.65f,
        0.82f,
        0.75f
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

        // LINHAS HORIZONTAIS

        for (i in 0..4) {

            val y = margemTopo +
                    (alturaGrafico * i / 4)

            drawLine(
                color = Cinza.copy(alpha = 0.35f),

                start = Offset(
                    margemEsquerda,
                    y
                ),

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

        // LINHA VERTICAL

        drawLine(
            color = Cinza.copy(alpha = 0.5f),

            start = Offset(
                margemEsquerda,
                margemTopo
            ),

            end = Offset(
                margemEsquerda,
                margemTopo + alturaGrafico
            ),

            strokeWidth = 1.dp.toPx()
        )

        // CONSTRUÇÃO DO GRÁFICO

        val caminho = Path()

        valores.forEachIndexed { index, valor ->

            val x = margemEsquerda +
                    (larguraGrafico * index / (valores.size - 1))

            val y = margemTopo +
                    alturaGrafico * (1f - valor)

            if (index == 0) {

                caminho.moveTo(x, y)

            } else {

                caminho.lineTo(x, y)
            }
        }

        // LINHA VERDE

        drawPath(
            path = caminho,
            color = Verde,

            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // PONTOS DO GRÁFICO

        valores.forEachIndexed { index, valor ->

            val x = margemEsquerda +
                    (larguraGrafico * index / (valores.size - 1))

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
