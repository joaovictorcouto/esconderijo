package br.com.esconderijo.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.esconderijo.app.R
import br.com.esconderijo.app.domain.MarcosJornada
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// Paleta dedicada da cena da escada
private val CeuTopoEscuro = Color(0xFF061121)
private val CeuMeioEscuro = Color(0xFF0D1F37)
private val CeuBaseEscuro = Color(0xFF172D4A)
private val NevoaNuvem = Color(0xFF284160)

// Degraus passados (quentes)
private val PedraPassadaTopo = Color(0xFF9C7F58)
private val PedraPassadaTopoLuz = Color(0xFFB99A6D)
private val PedraPassadaFrente = Color(0xFF6B5337)
private val PedraPassadaLado = Color(0xFF4B3A26)

// Degrau atual (aceso em dourado quente)
private val PedraAtualTopo = Color(0xFFF3CB7A)
private val PedraAtualTopoLuz = Color(0xFFFFE5A5)
private val PedraAtualFrente = Color(0xFFC8913D)
private val PedraAtualLado = Color(0xFF8B6127)

// Degraus futuros (escuros em azul-ardósia)
private val PedraFuturaTopo = Color(0xFF314962)
private val PedraFuturaTopoLuz = Color(0xFF415E7B)
private val PedraFuturaFrente = Color(0xFF1E3044)
private val PedraFuturaLado = Color(0xFF132130)

// Chão (dia 0)
private val ChaoTopo = Color(0xFF223346)
private val ChaoFrente = Color(0xFF14212F)

// Porta de luz
private val PortaArcoPedra = Color(0xFF465F7A)
private val PortaArcoPedraLuz = Color(0xFF6D86A0)
private val PortaLuzInterna = Color(0xFFFFF4D2)
private val PortaLuzDourada = Color(0xFFF2BE63)

// Detalhes orgânicos
private val MusgoCor = Color(0xFF54724E)
private val MusgoLuz = Color(0xFF7E9D67)
private val MusgoQuente = Color(0xFF9C8F55)

private val SPRITE_IDS = intArrayOf(
    R.drawable.sprite_subida_01,
    R.drawable.sprite_subida_02,
    R.drawable.sprite_subida_03,
    R.drawable.sprite_subida_04,
    R.drawable.sprite_subida_05,
    R.drawable.sprite_subida_06,
    R.drawable.sprite_subida_07,
    R.drawable.sprite_subida_08,
    R.drawable.sprite_subida_09,
    R.drawable.sprite_subida_10,
    R.drawable.sprite_subida_11,
    R.drawable.sprite_subida_12,
    R.drawable.sprite_subida_13,
    R.drawable.sprite_subida_14,
    R.drawable.sprite_subida_15,
    R.drawable.sprite_subida_16,
    R.drawable.sprite_subida_17,
    R.drawable.sprite_subida_18,
    R.drawable.sprite_subida_19,
    R.drawable.sprite_subida_20
)

private class EstadoAnimacaoCena(
    val cameraOffsetDegraus: Float,
    val progressoSubida: Float, // 0..1 enquanto toca os 20 quadros
    val subindo: Boolean,
    val frameIndex: Int,        // 0..19
    val faseAltar: Float,       // 0..1 brilho/celebração ao colocar pedra no marco
    val colocandoPedra: Boolean,
    val brilhoPulso: Float
)

/**
 * Cartão da escada animada em camadas (visão reduzida: 2 degraus atrás e 2 na frente):
 * Fundo e porta de luz atrás -> degraus altos de pedra no meio -> sprite desbravador na frente.
 * Toque no cartão abre a visão inteira com zoom out.
 */
@Composable
fun EscadaJanelaCard(
    totalDiasLimpos: Int,
    proximoMarco: Int,
    marcosAlcancados: List<Int>,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    animarSubidaToken: Int = 0,
    modifier: Modifier = Modifier,
    onClickMarco: ((Int) -> Unit)? = null
) {
    val sprites = SPRITE_IDS.map { ImageBitmap.imageResource(id = it) }
    var mostrarVisaoInteira by remember { mutableStateOf(false) }

    val progressoSubida = remember { Animatable(1f) }
    val cameraStep = remember { Animatable(totalDiasLimpos.toFloat()) }
    val faseAltar = remember { Animatable(0f) }
    var emSubida by remember { mutableStateOf(false) }
    var colocandoPedra by remember { mutableStateOf(false) }
    var usouUltimoQuadro by remember { mutableStateOf(totalDiasLimpos > 0) }
    var ultimoTokenAnimado by remember { mutableStateOf(0) }
    var ultimoDiaAnimado by remember { mutableStateOf(totalDiasLimpos) }

    val infiniteTransition = rememberInfiniteTransition(label = "ambiente_escada")
    val brilhoPulso by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulso"
    )

    LaunchedEffect(totalDiasLimpos, animarSubidaToken) {
        val deveAnimarSubida = !recaidaHoje && totalDiasLimpos > 0 && (
            (animarSubidaToken > ultimoTokenAnimado) ||
                (totalDiasLimpos > ultimoDiaAnimado)
            )
        val ehMarcoHoje = MarcosJornada.ehMarco(totalDiasLimpos)

        if (deveAnimarSubida) {
            ultimoTokenAnimado = animarSubidaToken
            ultimoDiaAnimado = totalDiasLimpos
            emSubida = true
            colocandoPedra = false
            progressoSubida.snapTo(0f)
            cameraStep.snapTo((totalDiasLimpos - 1).coerceAtLeast(0).toFloat())
            faseAltar.snapTo(0f)

            // Fase 1: toca os 20 quadros em sequência fluida em ~2 segundos,
            // movendo o boneco para cima e para a direita até ficar em pé no degrau novo.
            progressoSubida.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
            )
            emSubida = false
            usouUltimoQuadro = true

            // Fase 2: escada desce suavemente (efeito escada rolante) revelando próximos degraus.
            cameraStep.animateTo(
                targetValue = totalDiasLimpos.toFloat(),
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )

            // Fase 3 (automática nos marcos 7, 14, 30, 60, 90, 120...): coloca nova pedra no altar.
            if (ehMarcoHoje) {
                colocandoPedra = true
                faseAltar.snapTo(0f)
                faseAltar.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                )
                colocandoPedra = false
            }
        } else {
            cameraStep.snapTo(totalDiasLimpos.toFloat())
            progressoSubida.snapTo(1f)
            emSubida = false
            ultimoDiaAnimado = totalDiasLimpos
            usouUltimoQuadro = totalDiasLimpos > 0
            faseAltar.snapTo(if (MarcosJornada.ehMarco(totalDiasLimpos) && !recaidaHoje) 1f else 0f)
        }
    }

    val frameIndex = when {
        emSubida -> (progressoSubida.value * 19f).roundToInt().coerceIn(0, 19)
        recaidaHoje -> 12 // quadro 13: ajoelhado em descanso calmo, sem cair
        colocandoPedra && faseAltar.value < 0.72f -> 12 // agachado colocando a pedra
        colocandoPedra -> 18 // sorriso sereno ao finalizar o marco
        usouUltimoQuadro -> 19 // quadro 20: em pé no degrau novo
        else -> 0 // quadro 1: parado pronto para iniciar
    }

    val estadoCena = EstadoAnimacaoCena(
        cameraOffsetDegraus = cameraStep.value,
        progressoSubida = progressoSubida.value,
        subindo = emSubida,
        frameIndex = frameIndex,
        faseAltar = faseAltar.value,
        colocandoPedra = colocandoPedra,
        brilhoPulso = brilhoPulso
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { mostrarVisaoInteira = true },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.9.dp, BordaSuave)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCenaReduzida(
                        degrauAtual = totalDiasLimpos,
                        brilhoCeu = brilhoCeu,
                        recaidaHoje = recaidaHoje,
                        anim = estadoCena,
                        sprite = sprites[estadoCena.frameIndex]
                    )
                }

                // Selo discreto superior esquerdo
                Text(
                    text = if (totalDiasLimpos == 0) {
                        "Início · próximo marco: $proximoMarco dias"
                    } else {
                        "Degrau $totalDiasLimpos · próximo marco: $proximoMarco dias"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoAreia.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )

                // Indicador discreto de toque para visão inteira
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FundoNoite.copy(alpha = 0.55f),
                    border = BorderStroke(0.6.dp, DouradoFosco.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOutMap,
                            contentDescription = "Abrir visão inteira",
                            tint = DouradoSuave,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Ver toda",
                            style = MaterialTheme.typography.labelSmall,
                            color = DouradoSuave
                        )
                    }
                }
            }

            // Rodapé informativo limpo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        recaidaHoje -> "Você parou no degrau, não caiu. Seu altar continua intacto."
                        MarcosJornada.ehMarco(totalDiasLimpos) && colocandoPedra ->
                            "Marco de $totalDiasLimpos dias! Nova pedra colocada no altar."
                        marcosAlcancados.isEmpty() ->
                            "Primeiro altar no degrau 7"
                        else ->
                            "Altar: ${marcosAlcancados.size} ${if (marcosAlcancados.size == 1) "pedra" else "pedras"} · último marco ${marcosAlcancados.last()}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (recaidaHoje || MarcosJornada.ehMarco(totalDiasLimpos)) DouradoSuave else TextoNevoa,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Toque para ampliar",
                    style = MaterialTheme.typography.labelSmall,
                    color = DouradoFosco
                )
            }
        }
    }

    if (mostrarVisaoInteira) {
        EscadaVisaoInteiraDialog(
            totalDiasLimpos = totalDiasLimpos,
            marcosAlcancados = marcosAlcancados,
            brilhoCeu = brilhoCeu,
            recaidaHoje = recaidaHoje,
            brilhoPulso = brilhoPulso,
            sprite = sprites[if (recaidaHoje) 12 else if (totalDiasLimpos > 0) 19 else 0],
            onFechar = {
                mostrarVisaoInteira = false
                onClickMarco?.invoke(proximoMarco)
            }
        )
    }
}

/**
 * Visão inteira (zoom out) aberta ao tocar no gráfico.
 */
@Composable
private fun EscadaVisaoInteiraDialog(
    totalDiasLimpos: Int,
    marcosAlcancados: List<Int>,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    brilhoPulso: Float,
    sprite: ImageBitmap,
    onFechar: () -> Unit
) {
    val totalDegrausVisiveis = totalDiasLimpos + 4
    val alturaCenaDp = max(560, min(2600, totalDegrausVisiveis * 40 + 280)).dp
    val scrollState = rememberScrollState()
    var escalaZoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(totalDiasLimpos) {
        if (totalDegrausVisiveis > 14) {
            scrollState.scrollTo(0)
        }
    }

    Dialog(
        onDismissRequest = onFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CeuTopoEscuro)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val novoZoom = (escalaZoom * zoom).coerceIn(0.85f, 2.2f)
                            escalaZoom = novoZoom
                            if (novoZoom > 1.02f) {
                                panOffset += pan
                            } else {
                                panOffset = Offset.Zero
                            }
                        }
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(alturaCenaDp)
                ) {
                    drawCenaCompleta(
                        degrauAtual = totalDiasLimpos,
                        totalDegrausTopo = totalDegrausVisiveis,
                        brilhoCeu = brilhoCeu,
                        brilhoPulso = brilhoPulso,
                        zoom = escalaZoom,
                        pan = panOffset,
                        sprite = sprite
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CeuTopoEscuro.copy(alpha = 0.92f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sua jornada inteira",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextoAreia
                    )
                    Text(
                        text = "$totalDiasLimpos ${if (totalDiasLimpos == 1) "degrau subido" else "degraus subidos"} · ${marcosAlcancados.size} ${if (marcosAlcancados.size == 1) "marco" else "marcos"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DouradoSuave
                    )
                }
                IconButton(onClick = onFechar) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar visão inteira",
                        tint = TextoAreia
                    )
                }
            }
        }
    }
}

/**
 * Visão reduzida em 3 camadas:
 * 1. Fundo, estrelas, névoa e porta de luz atrás.
 * 2. Degraus altos de pedra sempre uniformes no meio (2 atrás, atual, 2 à frente) + altares.
 * 3. Sprite desbravador na frente.
 */
private fun DrawScope.drawCenaReduzida(
    degrauAtual: Int,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    anim: EstadoAnimacaoCena,
    sprite: ImageBitmap
) {
    val w = size.width
    val h = size.height

    // Camada 1: Céu, estrelas, névoa e porta de luz
    drawCeuEEstrelas(brilhoCeu, anim.brilhoPulso)
    drawNevoaAtmosferica(w, h)

    val cam = anim.cameraOffsetDegraus
    val anchorX = w * 0.40f
    val anchorY = h * 0.67f
    val dx = w * 0.165f
    val dy = -h * 0.155f // degraus altos para combinar com o movimento da escalada do sprite

    val portalPos = Offset(x = w * 0.85f, y = h * 0.27f)
    drawPortaDeLuz(
        centroBase = portalPos,
        largura = w * 0.145f,
        altura = h * 0.36f,
        pulso = anim.brilhoPulso
    )
    drawRaiosDaPorta(
        origem = Offset(portalPos.x - w * 0.02f, portalPos.y - h * 0.10f),
        destino = Offset(anchorX, anchorY),
        pulso = anim.brilhoPulso
    )

    // Camada 2: Degraus altos de pedra sempre iguais (2 atrás até 3 à frente)
    val minStep = max(0, (cam - 2.6f).toInt())
    val maxStep = (cam + 3.4f).toInt()
    val degrauDestacado = if (anim.subindo) (degrauAtual - 1).coerceAtLeast(0) else degrauAtual

    val larguraPadrao = w * 0.28f
    val profPadrao = h * 0.105f
    val espessuraAlta = h * 0.120f

    for (step in maxStep downTo minStep) {
        val rel = step - cam
        val isAtual = step == degrauDestacado || (anim.subindo && anim.progressoSubida > 0.65f && step == degrauAtual)
        val isPassado = step < degrauAtual && !isAtual
        val centroTopo = Offset(anchorX + rel * dx, anchorY + rel * dy)

        drawDegrauPedra(
            step = step,
            centroTopo = centroTopo,
            largura = if (step == 0) w * 0.36f else larguraPadrao,
            profundidade = profPadrao,
            espessura = espessuraAlta,
            tipo = when {
                step == 0 -> TipoDegrau.CHAO
                isAtual -> TipoDegrau.ATUAL
                isPassado -> TipoDegrau.PASSADO
                else -> TipoDegrau.FUTURO
            },
            pulso = anim.brilhoPulso,
            mostrarNumero = step >= 1,
            escalaTexto = 1f
        )

        if (MarcosJornada.ehMarco(step) && step <= degrauAtual) {
            val totalPedras = MarcosJornada.quantidadePedras(step)
            val pedrasVisiveis = if (step == degrauAtual && anim.colocandoPedra && anim.faseAltar < 0.55f) {
                (totalPedras - 1).coerceAtLeast(0)
            } else {
                totalPedras
            }
            val altarPos = Offset(
                x = centroTopo.x + larguraPadrao * 0.27f,
                y = centroTopo.y + profPadrao * 0.12f
            )
            drawAltarPedras(
                baseCenter = altarPos,
                quantidadePedras = pedrasVisiveis,
                escala = if (step == degrauAtual) 1.0f else 0.72f,
                destaqueTopo = step == degrauAtual && anim.faseAltar >= 0.55f,
                pulso = anim.brilhoPulso
            )
        }
    }

    // Camada 3: Sprite desbravador na frente dos degraus
    val degrauOrigem = (degrauAtual - 1).coerceAtLeast(0)
    val posOrigem = Offset(anchorX + (degrauOrigem - cam) * dx, anchorY + (degrauOrigem - cam) * dy)
    val posDestino = Offset(anchorX + (degrauAtual - cam) * dx, anchorY + (degrauAtual - cam) * dy)

    // Curva de deslocamento durante os 20 quadros para que as mãos encostem na borda do degrau novo
    val footBase = if (anim.subindo) {
        val p = anim.progressoSubida
        val moveX = when {
            p < 0.18f -> lerpFloat(0f, 0.22f, p / 0.18f)
            p < 0.62f -> lerpFloat(0.22f, 0.78f, (p - 0.18f) / 0.44f)
            else -> lerpFloat(0.78f, 1f, (p - 0.62f) / 0.38f)
        }
        val moveY = when {
            p < 0.20f -> 0f
            p < 0.66f -> lerpFloat(0f, 0.94f, (p - 0.20f) / 0.46f)
            else -> lerpFloat(0.94f, 1f, (p - 0.66f) / 0.34f)
        }
        Offset(
            x = lerpFloat(posOrigem.x, posDestino.x, moveX),
            y = lerpFloat(posOrigem.y, posDestino.y, moveY)
        )
    } else {
        Offset(
            x = posDestino.x - (if (MarcosJornada.ehMarco(degrauAtual) && !recaidaHoje) w * 0.045f else 0f),
            y = posDestino.y
        )
    }

    val breathe = if (!anim.subindo) sin(anim.brilhoPulso * PI).toFloat() * 1.5.dp.toPx() else 0f

    // Brilho dourado quente sob os pés
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PortaLuzDourada.copy(alpha = 0.24f + anim.brilhoPulso * 0.08f), Color.Transparent),
            center = footBase,
            radius = w * 0.18f
        ),
        radius = w * 0.18f,
        center = footBase
    )

    // Sombra suave de contato no degrau
    drawOval(
        color = Color.Black.copy(alpha = 0.34f),
        topLeft = Offset(footBase.x - 19.dp.toPx(), footBase.y - 3.dp.toPx()),
        size = Size(38.dp.toPx(), 7.dp.toPx())
    )

    val spriteSizePx = (h * 0.36f).roundToInt().coerceAtLeast(64)
    drawSpriteAncorado(
        sprite = sprite,
        footCenter = Offset(footBase.x, footBase.y - breathe),
        sizePx = spriteSizePx
    )

    // Explosão suave de luz ao colocar nova pedra no altar do marco
    if (anim.colocandoPedra && anim.faseAltar >= 0.50f) {
        val sp = ((anim.faseAltar - 0.50f) / 0.50f).coerceIn(0f, 1f)
        val altarAtualPos = Offset(
            x = posDestino.x + larguraPadrao * 0.27f,
            y = posDestino.y + profPadrao * 0.12f - 14.dp.toPx()
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PortaLuzInterna.copy(alpha = (1f - sp) * 0.85f), Color.Transparent),
                center = altarAtualPos,
                radius = (16f + sp * 28f).dp.toPx()
            ),
            radius = (16f + sp * 28f).dp.toPx(),
            center = altarAtualPos
        )
    }

    drawPoeiraDourada(w, h, Offset(anchorX, anchorY), anim.brilhoPulso)
}

/**
 * Visão inteira (zoom out): todos os degraus, altares permanentes e sprite destacado com halo pulsante.
 */
private fun DrawScope.drawCenaCompleta(
    degrauAtual: Int,
    totalDegrausTopo: Int,
    brilhoCeu: Float,
    brilhoPulso: Float,
    zoom: Float,
    pan: Offset,
    sprite: ImageBitmap
) {
    val w = size.width
    val h = size.height

    drawCeuEEstrelas(brilhoCeu, brilhoPulso)
    drawNevoaAtmosferica(w, h)

    val paddingBase = 110.dp.toPx()
    val paddingTopo = 155.dp.toPx()
    val espacoVertical = (h - paddingBase - paddingTopo).coerceAtLeast(200f)
    val totalIntervalos = max(1, totalDegrausTopo)
    val passoY = (espacoVertical / totalIntervalos) * zoom
    val amplitudeX = (w * 0.24f) * zoom

    val centerX = w * 0.50f + pan.x
    val baseY = h - paddingBase + pan.y

    fun posDegrau(step: Int): Offset {
        val t = step.toFloat() / totalIntervalos
        val onda = sin(t * PI * 1.35 + 0.4).toFloat() * amplitudeX * 0.55f
        val drift = (t - 0.5f) * w * 0.22f * zoom
        return Offset(
            x = centerX + onda + drift,
            y = baseY - step * passoY
        )
    }

    val topoPos = posDegrau(totalDegrausTopo)
    drawPortaDeLuz(
        centroBase = Offset(topoPos.x, topoPos.y - 12.dp.toPx()),
        largura = (54.dp.toPx() * zoom).coerceIn(38f, 90f),
        altura = (82.dp.toPx() * zoom).coerceIn(58f, 130f),
        pulso = brilhoPulso
    )

    val stepWidthBase = (w * 0.28f * zoom).coerceIn(72f, 220f)
    val stepDepthBase = (20.dp.toPx() * zoom).coerceIn(10f, 36f)
    val stepHeightBase = (18.dp.toPx() * zoom).coerceIn(10f, 28f)

    for (step in totalDegrausTopo downTo 0) {
        val p = posDegrau(step)
        val isAtual = step == degrauAtual
        val isPassado = step < degrauAtual
        val wDegrau = if (step == 0) stepWidthBase * 1.25f else stepWidthBase

        drawDegrauPedra(
            step = step,
            centroTopo = p,
            largura = wDegrau,
            profundidade = stepDepthBase,
            espessura = stepHeightBase,
            tipo = when {
                step == 0 -> TipoDegrau.CHAO
                isAtual -> TipoDegrau.ATUAL
                isPassado -> TipoDegrau.PASSADO
                else -> TipoDegrau.FUTURO
            },
            pulso = brilhoPulso,
            mostrarNumero = step >= 1,
            escalaTexto = (0.78f * zoom).coerceIn(0.6f, 1.0f)
        )

        if (MarcosJornada.ehMarco(step) && step <= degrauAtual) {
            val qtd = MarcosJornada.quantidadePedras(step)
            drawAltarPedras(
                baseCenter = Offset(p.x + wDegrau * 0.28f, p.y + stepDepthBase * 0.08f),
                quantidadePedras = qtd,
                escala = (0.68f * zoom).coerceIn(0.45f, 1.0f),
                destaqueTopo = step == degrauAtual,
                pulso = brilhoPulso
            )
        }
    }

    val posAtual = posDegrau(degrauAtual)
    val raioBeacon = (34.dp.toPx() + brilhoPulso * 12.dp.toPx()) * zoom.coerceIn(0.8f, 1.4f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PortaLuzDourada.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(posAtual.x, posAtual.y - 18.dp.toPx() * zoom),
            radius = raioBeacon
        ),
        radius = raioBeacon,
        center = Offset(posAtual.x, posAtual.y - 18.dp.toPx() * zoom)
    )
    drawCircle(
        color = DouradoSuave.copy(alpha = 0.55f - brilhoPulso * 0.28f),
        radius = (20.dp.toPx() + brilhoPulso * 14.dp.toPx()) * zoom,
        center = Offset(posAtual.x, posAtual.y - 18.dp.toPx() * zoom),
        style = Stroke(width = 1.6.dp.toPx())
    )

    val spriteSizePx = (58.dp.toPx() * zoom).roundToInt().coerceIn(42, 110)
    drawSpriteAncorado(
        sprite = sprite,
        footCenter = Offset(
            posAtual.x - (if (MarcosJornada.ehMarco(degrauAtual)) stepWidthBase * 0.14f else 0f),
            posAtual.y
        ),
        sizePx = spriteSizePx
    )

    drawPoeiraDourada(w, h, posAtual, brilhoPulso)
}

private fun DrawScope.drawSpriteAncorado(
    sprite: ImageBitmap,
    footCenter: Offset,
    sizePx: Int
) {
    // Os PNGs 256x256 têm margem inferior de ~12px (≈4.7% da altura)
    val margemInferior = sizePx * 0.047f
    val dstLeft = (footCenter.x - sizePx / 2f).roundToInt()
    val dstTop = (footCenter.y - sizePx + margemInferior).roundToInt()
    drawImage(
        image = sprite,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(sprite.width, sprite.height),
        dstOffset = IntOffset(dstLeft, dstTop),
        dstSize = IntSize(sizePx, sizePx)
    )
}

private enum class TipoDegrau { CHAO, PASSADO, ATUAL, FUTURO }

private fun DrawScope.drawCeuEEstrelas(brilhoCeu: Float, pulso: Float) {
    val topo = lerp(CeuTopoEscuro, Color(0xFF1A2F4B), brilhoCeu)
    val meio = lerp(CeuMeioEscuro, Color(0xFF284364), brilhoCeu)
    val base = lerp(CeuBaseEscuro, Color(0xFF365578), brilhoCeu * 0.85f)
    drawRect(brush = Brush.verticalGradient(colors = listOf(topo, meio, base)))

    val w = size.width
    val h = size.height
    val estrelas = listOf(
        Triple(0.08f, 0.14f, 1.5f), Triple(0.18f, 0.28f, 1.2f), Triple(0.24f, 0.09f, 1.8f),
        Triple(0.35f, 0.20f, 1.1f), Triple(0.46f, 0.12f, 2.0f), Triple(0.55f, 0.27f, 1.3f),
        Triple(0.64f, 0.15f, 1.6f), Triple(0.12f, 0.42f, 1.0f), Triple(0.29f, 0.36f, 1.4f),
        Triple(0.41f, 0.31f, 1.1f), Triple(0.92f, 0.18f, 1.4f), Triple(0.73f, 0.08f, 1.2f)
    )
    estrelas.forEachIndexed { idx, (fx, fy, r) ->
        val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(pulso * PI * 2 + idx * 1.1).toFloat())
        drawCircle(
            color = (if (idx % 3 == 0) PortaLuzInterna else Color(0xFFCBDDF2)).copy(alpha = twinkle * 0.72f),
            radius = r.dp.toPx(),
            center = Offset(w * fx, h * fy)
        )
    }
}

private fun DrawScope.drawNevoaAtmosferica(w: Float, h: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NevoaNuvem.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(w * 0.16f, h * 0.76f),
            radius = w * 0.42f
        ),
        radius = w * 0.42f,
        center = Offset(w * 0.16f, h * 0.76f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(NevoaNuvem.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(w * 0.85f, h * 0.74f),
            radius = w * 0.38f
        ),
        radius = w * 0.38f,
        center = Offset(w * 0.85f, h * 0.74f)
    )
}

private fun DrawScope.drawPortaDeLuz(
    centroBase: Offset,
    largura: Float,
    altura: Float,
    pulso: Float
) {
    val cx = centroBase.x
    val bottomY = centroBase.y
    val topY = bottomY - altura
    val halfW = largura / 2f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                PortaLuzDourada.copy(alpha = 0.42f + pulso * 0.14f),
                PortaLuzDourada.copy(alpha = 0.12f),
                Color.Transparent
            ),
            center = Offset(cx, bottomY - altura * 0.52f),
            radius = altura * 1.15f
        ),
        radius = altura * 1.15f,
        center = Offset(cx, bottomY - altura * 0.52f)
    )

    val outerW = halfW * 1.32f
    val outerTop = topY - halfW * 0.32f
    val molduraPath = Path().apply {
        moveTo(cx - outerW, bottomY)
        lineTo(cx - outerW, outerTop + outerW)
        arcTo(
            rect = Rect(cx - outerW, outerTop, cx + outerW, outerTop + outerW * 2f),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        lineTo(cx + outerW, bottomY)
        close()
    }
    drawPath(
        path = molduraPath,
        brush = Brush.verticalGradient(colors = listOf(PortaArcoPedraLuz, PortaArcoPedra, Color(0xFF283A4E)))
    )
    drawPath(
        path = molduraPath,
        color = DouradoFosco.copy(alpha = 0.35f),
        style = Stroke(width = 1.2.dp.toPx())
    )

    val innerPath = Path().apply {
        moveTo(cx - halfW, bottomY)
        lineTo(cx - halfW, topY + halfW)
        arcTo(
            rect = Rect(cx - halfW, topY, cx + halfW, topY + halfW * 2f),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        lineTo(cx + halfW, bottomY)
        close()
    }
    drawPath(
        path = innerPath,
        brush = Brush.verticalGradient(colors = listOf(PortaLuzInterna, Color(0xFFFDE59D), PortaLuzDourada))
    )

    drawCircle(MusgoCor.copy(alpha = 0.85f), radius = 3.5.dp.toPx(), center = Offset(cx - outerW * 0.65f, outerTop + outerW * 0.45f))
    drawCircle(MusgoLuz.copy(alpha = 0.78f), radius = 2.6.dp.toPx(), center = Offset(cx + outerW * 0.68f, outerTop + outerW * 0.62f))
    drawCircle(MusgoCor.copy(alpha = 0.8f), radius = 2.8.dp.toPx(), center = Offset(cx - outerW * 0.92f, bottomY - altura * 0.3f))
}

private fun DrawScope.drawRaiosDaPorta(origem: Offset, destino: Offset, pulso: Float) {
    val path = Path().apply {
        moveTo(origem.x - 10.dp.toPx(), origem.y)
        lineTo(origem.x + 14.dp.toPx(), origem.y + 18.dp.toPx())
        lineTo(destino.x + 48.dp.toPx(), destino.y + 8.dp.toPx())
        lineTo(destino.x - 56.dp.toPx(), destino.y - 6.dp.toPx())
        close()
    }
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(
                PortaLuzDourada.copy(alpha = 0.14f + pulso * 0.05f),
                PortaLuzDourada.copy(alpha = 0.03f),
                Color.Transparent
            ),
            start = origem,
            end = destino
        )
    )
}

private fun DrawScope.drawDegrauPedra(
    step: Int,
    centroTopo: Offset,
    largura: Float,
    profundidade: Float,
    espessura: Float,
    tipo: TipoDegrau,
    pulso: Float,
    mostrarNumero: Boolean,
    escalaTexto: Float
) {
    val topColor: Color
    val topLuz: Color
    val frontColor: Color
    val sideColor: Color
    val edgeHighlight: Color
    val numColor: Color

    when (tipo) {
        TipoDegrau.CHAO -> {
            topColor = ChaoTopo; topLuz = Color(0xFF2B4158)
            frontColor = ChaoFrente; sideColor = Color(0xFF0E1823)
            edgeHighlight = Color(0xFF426080).copy(alpha = 0.45f)
            numColor = Color.Transparent
        }
        TipoDegrau.PASSADO -> {
            topColor = PedraPassadaTopo; topLuz = PedraPassadaTopoLuz
            frontColor = PedraPassadaFrente; sideColor = PedraPassadaLado
            edgeHighlight = Color(0xFFD9BE91).copy(alpha = 0.45f)
            numColor = Color(0xFF3E2D1A).copy(alpha = 0.55f)
        }
        TipoDegrau.ATUAL -> {
            topColor = PedraAtualTopo; topLuz = PedraAtualTopoLuz
            frontColor = PedraAtualFrente; sideColor = PedraAtualLado
            edgeHighlight = PortaLuzInterna.copy(alpha = 0.72f + pulso * 0.18f)
            numColor = Color(0xFF6B4716).copy(alpha = 0.62f)
        }
        TipoDegrau.FUTURO -> {
            topColor = PedraFuturaTopo; topLuz = PedraFuturaTopoLuz
            frontColor = PedraFuturaFrente; sideColor = PedraFuturaLado
            edgeHighlight = Color(0xFF7FA0BF).copy(alpha = 0.25f)
            numColor = Color(0xFF9EB7CF).copy(alpha = 0.30f)
        }
    }

    val halfW = largura / 2f
    val skewX = profundidade * 0.48f
    val halfD = profundidade / 2f

    val tl = Offset(centroTopo.x - halfW + skewX, centroTopo.y - halfD)
    val tr = Offset(centroTopo.x + halfW + skewX, centroTopo.y - halfD)
    val br = Offset(centroTopo.x + halfW - skewX * 0.45f, centroTopo.y + halfD)
    val bl = Offset(centroTopo.x - halfW - skewX * 0.45f, centroTopo.y + halfD)

    val frontPath = Path().apply {
        moveTo(bl.x, bl.y)
        lineTo(br.x, br.y)
        lineTo(br.x, br.y + espessura)
        lineTo(bl.x, bl.y + espessura)
        close()
    }
    drawPath(
        path = frontPath,
        brush = Brush.verticalGradient(
            colors = listOf(frontColor, sideColor),
            startY = bl.y,
            endY = bl.y + espessura
        )
    )

    val sidePath = Path().apply {
        moveTo(br.x, br.y)
        lineTo(tr.x, tr.y)
        lineTo(tr.x, tr.y + espessura)
        lineTo(br.x, br.y + espessura)
        close()
    }
    drawPath(path = sidePath, color = sideColor)

    val topPath = Path().apply {
        moveTo(tl.x, tl.y)
        lineTo(tr.x, tr.y)
        lineTo(br.x, br.y)
        lineTo(bl.x, bl.y)
        close()
    }
    drawPath(
        path = topPath,
        brush = Brush.linearGradient(
            colors = listOf(topLuz, topColor),
            start = tl,
            end = br
        )
    )

    val fissuraColor = Color.Black.copy(alpha = if (tipo == TipoDegrau.FUTURO) 0.25f else 0.14f)
    val f1x = lerpFloat(bl.x, br.x, 0.28f)
    drawLine(fissuraColor, Offset(f1x, bl.y + 1f), Offset(f1x + 4f, bl.y + espessura * 0.65f), strokeWidth = 1.dp.toPx())
    val f2x = lerpFloat(bl.x, br.x, 0.72f)
    drawLine(fissuraColor, Offset(f2x, bl.y + espessura * 0.2f), Offset(f2x - 3f, bl.y + espessura * 0.9f), strokeWidth = 0.9.dp.toPx())

    drawLine(edgeHighlight, bl, br, strokeWidth = if (tipo == TipoDegrau.ATUAL) 1.8.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round)
    drawLine(edgeHighlight.copy(alpha = 0.55f), tl, bl, strokeWidth = 0.9.dp.toPx())

    if (tipo != TipoDegrau.FUTURO || step % 2 == 0) {
        val corMusgo = if (tipo == TipoDegrau.ATUAL) MusgoQuente else MusgoCor
        drawCircle(corMusgo.copy(alpha = 0.72f), radius = 2.6.dp.toPx(), center = Offset(bl.x + 6.dp.toPx(), bl.y + 1.dp.toPx()))
        drawCircle(MusgoLuz.copy(alpha = 0.55f), radius = 1.8.dp.toPx(), center = Offset(br.x - 8.dp.toPx(), br.y + 1.dp.toPx()))
    }

    if (mostrarNumero && numColor.alpha > 0f) {
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = numColor.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 9.5.dp.toPx() * escalaTexto
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val numX = lerpFloat(bl.x, br.x, 0.5f)
        val numY = bl.y + espessura * 0.66f
        drawContext.canvas.nativeCanvas.drawText(step.toString(), numX, numY, textPaint)
    }
}

private fun DrawScope.drawAltarPedras(
    baseCenter: Offset,
    quantidadePedras: Int,
    escala: Float,
    destaqueTopo: Boolean,
    pulso: Float
) {
    if (quantidadePedras <= 0) return

    if (destaqueTopo) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PortaLuzDourada.copy(alpha = 0.34f + pulso * 0.14f), Color.Transparent),
                center = Offset(baseCenter.x, baseCenter.y - 8.dp.toPx() * escala),
                radius = 24.dp.toPx() * escala
            ),
            radius = 24.dp.toPx() * escala,
            center = Offset(baseCenter.x, baseCenter.y - 8.dp.toPx() * escala)
        )
    }

    drawOval(
        color = Color(0xFF7D6B52),
        topLeft = Offset(baseCenter.x - 12.dp.toPx() * escala, baseCenter.y - 1.dp.toPx() * escala),
        size = Size(5.dp.toPx() * escala, 3.dp.toPx() * escala)
    )
    drawOval(
        color = Color(0xFF9C896C),
        topLeft = Offset(baseCenter.x + 8.dp.toPx() * escala, baseCenter.y - 1.5.dp.toPx() * escala),
        size = Size(4.5.dp.toPx() * escala, 2.8.dp.toPx() * escala)
    )

    var yAtual = baseCenter.y
    val mostrar = min(quantidadePedras, 8)
    for (i in 0 until mostrar) {
        val ratio = 1f - (i.toFloat() / max(5, mostrar) * 0.56f)
        val pW = (20.dp.toPx() * ratio) * escala
        val pH = (6.8.dp.toPx() * (0.94f - i * 0.04f)) * escala
        val isTopo = i == mostrar - 1

        val topCol = if (isTopo && destaqueTopo) PortaLuzInterna else Color(0xFFBBA98E)
        val botCol = if (isTopo && destaqueTopo) DouradoFosco else Color(0xFF6B5D49)

        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(topCol, botCol)),
            topLeft = Offset(baseCenter.x - pW / 2f, yAtual - pH),
            size = Size(pW, pH),
            cornerRadius = CornerRadius(pH * 0.5f, pH * 0.5f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = if (isTopo && destaqueTopo) 0.55f else 0.18f),
            topLeft = Offset(baseCenter.x - pW * 0.36f, yAtual - pH + 1f),
            size = Size(pW * 0.65f, pH * 0.35f),
            cornerRadius = CornerRadius(pH * 0.25f, pH * 0.25f)
        )
        yAtual -= pH * 0.78f
    }
}

private fun DrawScope.drawPoeiraDourada(w: Float, h: Float, foco: Offset, pulso: Float) {
    val pontos = listOf(
        Offset(foco.x - 48.dp.toPx(), foco.y - 18.dp.toPx()),
        Offset(foco.x + 56.dp.toPx(), foco.y - 34.dp.toPx()),
        Offset(foco.x + 22.dp.toPx(), foco.y - 68.dp.toPx()),
        Offset(w * 0.72f, h * 0.36f),
        Offset(w * 0.19f, h * 0.62f),
        Offset(w * 0.60f, h * 0.80f)
    )
    pontos.forEachIndexed { idx, p ->
        val dy = sin(pulso * PI * 2 + idx).toFloat() * 5.dp.toPx()
        val alpha = 0.25f + 0.45f * (0.5f + 0.5f * cos(pulso * PI * 2 + idx * 1.3).toFloat())
        drawCircle(
            color = PortaLuzInterna.copy(alpha = alpha),
            radius = (if (idx % 2 == 0) 1.8f else 1.2f).dp.toPx(),
            center = Offset(p.x, p.y + dy)
        )
    }
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t
