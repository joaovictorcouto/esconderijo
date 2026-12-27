package br.com.esconderijo.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.domain.MarcosJornada
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoEscudo
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.PedraBege
import br.com.esconderijo.app.ui.theme.PedraLuz
import br.com.esconderijo.app.ui.theme.PedraSombra
import br.com.esconderijo.app.ui.theme.PortaLuz
import br.com.esconderijo.app.ui.theme.PortaLuzCentro
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa

/**
 * Escada diagonal com degraus de pedra, porta de luz em arco no topo,
 * bonequinho animado e altar de pedras nos marcos de 1, 7, 14, 30, 60, 90 e 180 dias.
 */
@Composable
fun EscadaJanelaCard(
    totalDiasLimpos: Int,
    proximoMarco: Int,
    marcosAlcancados: List<Int>,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    modifier: Modifier = Modifier,
    onClickMarco: (Int) -> Unit = {}
) {
    var animarEntrada by remember { mutableStateOf(false) }
    LaunchedEffect(totalDiasLimpos) {
        animarEntrada = true
    }

    val progressoDegrau by animateFloatAsState(
        targetValue = if (animarEntrada) 1f else 0f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "degrau"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClickMarco(proximoMarco) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = androidx.compose.foundation.BorderStroke(0.8.dp, BordaSuave)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Céu noturno que clareia suavemente com o total (nunca por completo)
                    val topoCeu = lerp(FundoNoite, Color(0xFF334A5B), brilhoCeu)
                    val baseCeu = lerp(FundoEscudo, Color(0xFF3F5565), brilhoCeu * 0.8f)
                    drawRect(
                        brush = Brush.verticalGradient(colors = listOf(topoCeu, baseCeu))
                    )

                    // Halos sutis da porta de luz no topo direito
                    val portaCx = w * 0.78f
                    val portaCy = h * 0.34f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PortaLuz.copy(alpha = 0.28f + brilhoCeu * 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(portaCx, portaCy),
                            radius = w * 0.34f
                        ),
                        radius = w * 0.34f,
                        center = Offset(portaCx, portaCy)
                    )

                    // Porta em arco de luz quente
                    val portaW = w * 0.13f
                    val portaH = h * 0.34f
                    val archLeft = portaCx - portaW / 2f
                    val archTop = portaCy - portaH * 0.42f
                    val archPath = Path().apply {
                        moveTo(archLeft, archTop + portaH)
                        lineTo(archLeft, archTop + portaW / 2f)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(
                                archLeft,
                                archTop,
                                archLeft + portaW,
                                archTop + portaW
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 180f,
                            forceMoveTo = false
                        )
                        lineTo(archLeft + portaW, archTop + portaH)
                        close()
                    }
                    drawPath(
                        path = archPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(PortaLuzCentro, PortaLuz)
                        )
                    )
                    drawPath(
                        path = archPath,
                        color = DouradoFosco.copy(alpha = 0.55f),
                        style = Stroke(width = 1.6.dp.toPx())
                    )

                    // Janela de 5 degraus de pedra em diagonal
                    val totalDegrausJanela = 5
                    val startX = w * 0.12f
                    val endX = w * 0.70f
                    val startY = h * 0.82f
                    val endY = h * 0.46f
                    val stepW = w * 0.14f
                    val stepH = h * 0.065f

                    for (i in 0 until totalDegrausJanela) {
                        val t = i.toFloat() / (totalDegrausJanela - 1)
                        val cx = startX + (endX - startX) * t
                        val cy = startY + (endY - startY) * t

                        // Sombra inferior do degrau
                        drawRoundRect(
                            color = PedraSombra.copy(alpha = 0.7f),
                            topLeft = Offset(cx - stepW / 2f + 2f, cy + stepH * 0.25f),
                            size = Size(stepW, stepH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        // Topo iluminado de pedra bege
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(PedraLuz, PedraBege)
                            ),
                            topLeft = Offset(cx - stepW / 2f, cy),
                            size = Size(stepW, stepH * 0.78f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        // Borda dourada sutil no degrau onde a pessoa está
                        if (i == 2) {
                            drawRoundRect(
                                color = DouradoFosco.copy(alpha = 0.75f),
                                topLeft = Offset(cx - stepW / 2f, cy),
                                size = Size(stepW, stepH * 0.78f),
                                cornerRadius = CornerRadius(6f, 6f),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }

                    // Altar de pedras permanente à esquerda inferior (1 pedra por marco atingido)
                    val qtdPedrasAltar = marcosAlcancados.size
                    val altarBaseX = w * 0.14f
                    val altarBaseY = h * 0.89f
                    for (p in 0 until qtdPedrasAltar) {
                        val coluna = p % 2
                        val nivel = p / 2
                        val pedraX = altarBaseX + coluna * (18.dp.toPx()) - nivel * (2.dp.toPx())
                        val pedraY = altarBaseY - nivel * (9.dp.toPx())
                        drawRoundRect(
                            color = if (p == qtdPedrasAltar - 1) DouradoFosco else PedraBege.copy(alpha = 0.85f),
                            topLeft = Offset(pedraX, pedraY - 8.dp.toPx()),
                            size = Size(16.dp.toPx(), 8.dp.toPx()),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }

                    // Bonequinho subindo suavemente do degrau anterior ao atual (ou sentado em recaída)
                    val prevIdx = 1
                    val currIdx = 2
                    val tPrev = prevIdx.toFloat() / (totalDegrausJanela - 1)
                    val tCurr = currIdx.toFloat() / (totalDegrausJanela - 1)
                    val tAnim = if (recaidaHoje) tCurr else (tPrev + (tCurr - tPrev) * progressoDegrau)
                    val personX = startX + (endX - startX) * tAnim
                    val personFootY = startY + (endY - startY) * tAnim - 2.dp.toPx()

                    drawBonequinho(
                        footCenter = Offset(personX, personFootY),
                        sentado = recaidaHoje,
                        cor = TextoAreia,
                        destaque = DouradoSuave
                    )
                }

                // Selo discreto no canto superior esquerdo
                Text(
                    text = "Degrau $totalDiasLimpos · próximo marco: $proximoMarco dias",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoAreia.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            // Linha de pedras de altar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (recaidaHoje) {
                        "Você parou no degrau, não caiu. Seu altar continua intacto."
                    } else {
                        "Altar: ${marcosAlcancados.size} de ${MarcosJornada.DIAS.size} pedras"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (recaidaHoje) DouradoSuave else TextoNevoa
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "Ver marcos",
                    style = MaterialTheme.typography.labelMedium,
                    color = DouradoFosco
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBonequinho(
    footCenter: Offset,
    sentado: Boolean,
    cor: Color,
    destaque: Color
) {
    val headRadius = 5.2.dp.toPx()
    val strokeW = 2.6.dp.toPx()
    if (sentado) {
        val hip = Offset(footCenter.x, footCenter.y - 6.dp.toPx())
        val shoulder = Offset(footCenter.x - 1.dp.toPx(), footCenter.y - 19.dp.toPx())
        val headCenter = Offset(footCenter.x + 1.dp.toPx(), footCenter.y - 26.dp.toPx())

        drawLine(cor, hip, shoulder, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(cor, hip, Offset(footCenter.x + 9.dp.toPx(), footCenter.y - 5.dp.toPx()), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(cor, Offset(footCenter.x + 9.dp.toPx(), footCenter.y - 5.dp.toPx()), Offset(footCenter.x + 10.dp.toPx(), footCenter.y), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawCircle(destaque, radius = headRadius, center = headCenter)
    } else {
        val hip = Offset(footCenter.x, footCenter.y - 13.dp.toPx())
        val shoulder = Offset(footCenter.x + 2.dp.toPx(), footCenter.y - 26.dp.toPx())
        val headCenter = Offset(footCenter.x + 3.dp.toPx(), footCenter.y - 34.dp.toPx())

        // Pernas em passo
        drawLine(cor, hip, Offset(footCenter.x - 6.dp.toPx(), footCenter.y), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(cor, hip, Offset(footCenter.x + 6.dp.toPx(), footCenter.y - 1.dp.toPx()), strokeWidth = strokeW, cap = StrokeCap.Round)
        // Tronco
        drawLine(cor, hip, shoulder, strokeWidth = strokeW, cap = StrokeCap.Round)
        // Braços
        drawLine(cor, shoulder, Offset(footCenter.x + 9.dp.toPx(), footCenter.y - 18.dp.toPx()), strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
        drawLine(cor, shoulder, Offset(footCenter.x - 5.dp.toPx(), footCenter.y - 19.dp.toPx()), strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
        // Cabeça
        drawCircle(destaque, radius = headRadius, center = headCenter)
    }
}
