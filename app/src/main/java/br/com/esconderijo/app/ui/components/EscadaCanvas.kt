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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import kotlin.math.sin

// Paleta dedicada da cena da escada (fiel à referência visual aprovada)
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

// Desbravador (chapéu, mochila, cajado, roupas)
private val ChapeuCor = Color(0xFF8F7B52)
private val ChapeuSombra = Color(0xFF655436)
private val ChapeuFaixa = Color(0xFF4D3422)
private val ChapeuLaco = Color(0xFFB3743E)
private val PeleCor = Color(0xFFF0C9A2)
private val PeleSombra = Color(0xFFD6A378)
private val CabeloCor = Color(0xFF3B281B)
private val LencoCor = Color(0xFF2D4C6E)
private val LencoLuz = Color(0xFF486F9A)
private val TunicaCor = Color(0xFFE7DAC1)
private val TunicaSombra = Color(0xFFB9A789)
private val CalcaCor = Color(0xFF4F5E3F)
private val CalcaSombra = Color(0xFF37432B)
private val BotaCor = Color(0xFF6E4728)
private val BotaSola = Color(0xFF3B2514)
private val MochilaCor = Color(0xFF4B603F)
private val MochilaLuz = Color(0xFF677E58)
private val MochilaDetalhe = Color(0xFF8D5D34)
private val RoloMochila = Color(0xFFD1B78E)
private val CantilCor = Color(0xFF4F6F82)
private val CajadoCor = Color(0xFF7B5634)
private val CajadoLuz = Color(0xFFA67B52)
private val MusgoCor = Color(0xFF54724E)
private val MusgoLuz = Color(0xFF7E9D67)
private val MusgoQuente = Color(0xFF9C8F55)

// Estado contínuo da animação da cena
private class EstadoAnimacaoCena(
    val cameraOffsetDegraus: Float, // deslocamento suave da escada (efeito escada rolante)
    val progressoPasso: Float,       // 0..1 enquanto sobe de (n-1) para n
    val subindo: Boolean,
    val faseAltar: Float,            // 0 = em pé, 0..1 = agacha -> mão na mochila -> põe pedrinha -> repouso
    val colocandoPedra: Boolean,
    val brilhoPulso: Float           // respiração ambiente sutil
)

/**
 * Cartão da escada animada (visão reduzida: 2 degraus atrás e 2 na frente).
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
    var mostrarVisaoInteira by remember { mutableStateOf(false) }

    // Animações da escada rolante + subida + colocação automática da pedra no altar
    val progressoPasso = remember { Animatable(1f) }
    val cameraStep = remember { Animatable(totalDiasLimpos.toFloat()) }
    val faseAltar = remember { Animatable(0f) }
    var emSubida by remember { mutableStateOf(false) }
    var colocandoPedra by remember { mutableStateOf(false) }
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

    // Dispara animação ao fechar check-in (token novo) ou quando o dia sobe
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
            progressoPasso.snapTo(0f)
            cameraStep.snapTo((totalDiasLimpos - 1).coerceAtLeast(0).toFloat())
            faseAltar.snapTo(0f)

            // Fase 1: um pezinho de cada vez + cajado acompanhando + escada descendo
            cameraStep.animateTo(
                targetValue = totalDiasLimpos.toFloat(),
                animationSpec = tween(durationMillis = 1550, easing = FastOutSlowInEasing)
            )
            // Em paralelo mental: progressoPasso acompanha sincronizado
            progressoPasso.snapTo(1f)
            emSubida = false

            // Fase 2 (automática nos marcos 7, 14, 30, 60, 90, 120...):
            // agacha, põe a mão na mochila, tira a pedrinha e coloca no altar
            if (ehMarcoHoje) {
                colocandoPedra = true
                faseAltar.snapTo(0f)
                faseAltar.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 2500, easing = FastOutSlowInEasing)
                )
                colocandoPedra = false
            }
        } else {
            cameraStep.snapTo(totalDiasLimpos.toFloat())
            progressoPasso.snapTo(1f)
            emSubida = false
            ultimoDiaAnimado = totalDiasLimpos
            // Se já está em um marco hoje, mantém pose contemplativa ajoelhada junto ao altar
            if (MarcosJornada.ehMarco(totalDiasLimpos) && !recaidaHoje) {
                faseAltar.snapTo(1f)
            } else {
                faseAltar.snapTo(0f)
            }
        }
    }

    // Sincroniza progressoPasso suavemente durante o movimento da câmera
    val progressoSincronizado = if (emSubida) {
        val inicio = (totalDiasLimpos - 1).coerceAtLeast(0).toFloat()
        (cameraStep.value - inicio).coerceIn(0f, 1f)
    } else {
        progressoPasso.value
    }

    val estadoCena = EstadoAnimacaoCena(
        cameraOffsetDegraus = cameraStep.value,
        progressoPasso = progressoSincronizado,
        subindo = emSubida,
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
                    .height(275.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCenaReduzida(
                        degrauAtual = totalDiasLimpos,
                        brilhoCeu = brilhoCeu,
                        recaidaHoje = recaidaHoje,
                        anim = estadoCena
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
                            "Marco de $totalDiasLimpos dias! Colocando mais uma pedra no altar..."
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
            onFechar = {
                mostrarVisaoInteira = false
                onClickMarco?.invoke(proximoMarco)
            }
        )
    }
}

/**
 * Visão inteira (zoom out) aberta ao tocar no gráfico.
 * Mostra todos os degraus subidos desde o chão (0), todos os altares e o boneco destacado.
 */
@Composable
private fun EscadaVisaoInteiraDialog(
    totalDiasLimpos: Int,
    marcosAlcancados: List<Int>,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    brilhoPulso: Float,
    onFechar: () -> Unit
) {
    val totalDegrausVisiveis = totalDiasLimpos + 4
    val alturaCenaDp = max(560, min(2600, totalDegrausVisiveis * 40 + 280)).dp
    val scrollState = rememberScrollState()
    var escalaZoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    // Rola inicialmente para centralizar perto do topo/boneco quando a jornada é longa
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
                        recaidaHoje = recaidaHoje,
                        brilhoPulso = brilhoPulso,
                        zoom = escalaZoom,
                        pan = panOffset
                    )
                }
            }

            // Barra superior translúcida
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
 * Desenho da visão reduzida: 2 degraus atrás e 2 degraus à frente.
 * No degrau atual (largo), o boneco desbravador está em destaque e, nos marcos,
 * ergue o altar tirando a pedrinha de dentro da mochila.
 */
private fun DrawScope.drawCenaReduzida(
    degrauAtual: Int,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    anim: EstadoAnimacaoCena
) {
    val w = size.width
    val h = size.height

    // 1. Céu noturno com clareamento gradual e estrelas sutis
    drawCeuEEstrelas(brilhoCeu, anim.brilhoPulso)

    // 2. Nuvens/névoa atmosférica suave atrás da escada
    drawNevoaAtmosferica(w, h)

    // Centro visual do degrau atual (ancorado no meio-inferior esquerdo, como na referência)
    val cam = anim.cameraOffsetDegraus
    val anchorX = w * 0.40f
    val anchorY = h * 0.67f
    val dx = w * 0.148f
    val dy = -h * 0.138f

    // Determina quais degraus renderizar: 2 atrás até 3 à frente (para suavidade durante escada rolante)
    val minStep = max(0, (cam - 2.6f).toInt())
    val maxStep = (cam + 3.4f).toInt()

    // 3. Porta de luz no canto superior direito (alinhada ao prolongamento da escada)
    val portalPos = Offset(
        x = w * 0.84f,
        y = h * 0.28f
    )
    drawPortaDeLuz(
        centroBase = portalPos,
        largura = w * 0.145f,
        altura = h * 0.36f,
        pulso = anim.brilhoPulso
    )

    // 4. Raios suaves vindos da porta de luz em direção ao degrau atual
    drawRaiosDaPorta(
        origem = Offset(portalPos.x - w * 0.02f, portalPos.y - h * 0.10f),
        destino = Offset(anchorX, anchorY),
        pulso = anim.brilhoPulso
    )

    // 5. Desenha os degraus de trás (topo) para a frente (base) ou de baixo para cima?
    // Como os degraus sobem para a direita, desenhar de cima para baixo faz os mais próximos
    // sobreporem corretamente os de trás!
    for (step in maxStep downTo minStep) {
        val rel = step - cam
        val isAtual = step == degrauAtual
        val isPassado = step < degrauAtual
        val centroTopo = Offset(anchorX + rel * dx, anchorY + rel * dy)

        val largura = when {
            step == 0 -> w * 0.40f
            isAtual -> w * 0.34f // plataforma larga para o desbravador e o altar
            else -> w * 0.20f
        }
        val profundidade = if (isAtual) h * 0.125f else h * 0.088f
        val espessura = if (isAtual) h * 0.090f else h * 0.068f

        drawDegrauPedra(
            step = step,
            centroTopo = centroTopo,
            largura = largura,
            profundidade = profundidade,
            espessura = espessura,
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

        // Se este degrau for um marco já alcançado (e não é o momento em que a pedra está na mão)
        if (MarcosJornada.ehMarco(step) && step <= degrauAtual) {
            val totalPedras = MarcosJornada.quantidadePedras(step)
            val pedrasVisiveis = if (step == degrauAtual && anim.colocandoPedra && anim.faseAltar < 0.72f) {
                (totalPedras - 1).coerceAtLeast(0)
            } else {
                totalPedras
            }
            val altarPos = Offset(
                x = centroTopo.x + largura * 0.26f,
                y = centroTopo.y + profundidade * 0.12f
            )
            drawAltarPedras(
                baseCenter = altarPos,
                quantidadePedras = pedrasVisiveis,
                escala = if (isAtual) 1.05f else 0.72f,
                destaqueTopo = step == degrauAtual && anim.faseAltar >= 0.72f,
                pulso = anim.brilhoPulso
            )
        }
    }

    // 6. Posição articulada do desbravador
    val degrauOrigem = (degrauAtual - 1).coerceAtLeast(0)
    val t = if (anim.subindo) anim.progressoPasso else 1f
    val posOrigem = Offset(anchorX + (degrauOrigem - cam) * dx, anchorY + (degrauOrigem - cam) * dy)
    val posDestino = Offset(anchorX + (degrauAtual - cam) * dx, anchorY + (degrauAtual - cam) * dy)

    // Arco suave de subida ao dar o passo
    val arcLift = if (anim.subindo) sin(t * PI).toFloat() * h * 0.055f else 0f
    val footBase = Offset(
        x = lerpFloat(posOrigem.x, posDestino.x, t) - (if (MarcosJornada.ehMarco(degrauAtual) && !recaidaHoje) w * 0.032f else 0f),
        y = lerpFloat(posOrigem.y, posDestino.y, t) - arcLift
    )

    // Brilho dourado quente sob os pés no degrau atual
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PortaLuzDourada.copy(alpha = 0.24f + anim.brilhoPulso * 0.08f), Color.Transparent),
            center = footBase,
            radius = w * 0.18f
        ),
        radius = w * 0.18f,
        center = footBase
    )

    // Posição do altar atual (para a mão estender a pedrinha até lá)
    val altarAtualPos = Offset(
        x = posDestino.x + w * 0.34f * 0.26f,
        y = posDestino.y + h * 0.125f * 0.12f
    )
    val qtdPedrasAtual = MarcosJornada.quantidadePedras(degrauAtual)
    val ehMarco = MarcosJornada.ehMarco(degrauAtual)

    drawDesbravador(
        peBase = footBase,
        escala = (h / 275f).coerceIn(0.85f, 1.35f) * 1.05f,
        recaidaSentado = recaidaHoje,
        subindo = anim.subindo,
        progressoPasso = t,
        faseAltar = if (ehMarco && !recaidaHoje) anim.faseAltar else 0f,
        colocandoPedra = ehMarco && anim.colocandoPedra,
        altarAlvo = altarAtualPos,
        pedraTopoIndice = (qtdPedrasAtual - 1).coerceAtLeast(0),
        brilhoPulso = anim.brilhoPulso
    )

    // 7. Partículas douradas flutuantes sutis em torno da cena
    drawPoeiraDourada(w, h, Offset(anchorX, anchorY), anim.brilhoPulso)
}

/**
 * Desenho da visão inteira (zoom out): todos os degraus subidos desde o chão (0),
 * todos os altares permanentes e o boneco destacado com halo pulsante.
 */
private fun DrawScope.drawCenaCompleta(
    degrauAtual: Int,
    totalDegrausTopo: Int,
    brilhoCeu: Float,
    recaidaHoje: Boolean,
    brilhoPulso: Float,
    zoom: Float,
    pan: Offset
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

    // Curva suave em S sutil para mostrar muitos degraus com charme e leitura limpa
    fun posDegrau(step: Int): Offset {
        val t = step.toFloat() / totalIntervalos
        val onda = sin(t * PI * 1.35 + 0.4).toFloat() * amplitudeX * 0.55f
        val drift = (t - 0.5f) * w * 0.22f * zoom
        return Offset(
            x = centerX + onda + drift,
            y = baseY - step * passoY
        )
    }

    // Porta de luz no topo acima do último degrau futuro
    val topoPos = posDegrau(totalDegrausTopo)
    drawPortaDeLuz(
        centroBase = Offset(topoPos.x, topoPos.y - 12.dp.toPx()),
        largura = (54.dp.toPx() * zoom).coerceIn(38f, 90f),
        altura = (82.dp.toPx() * zoom).coerceIn(58f, 130f),
        pulso = brilhoPulso
    )

    val stepWidthBase = (w * 0.28f * zoom).coerceIn(72f, 220f)
    val stepDepthBase = (20.dp.toPx() * zoom).coerceIn(10f, 36f)
    val stepHeightBase = (16.dp.toPx() * zoom).coerceIn(8f, 26f)

    for (step in totalDegrausTopo downTo 0) {
        val p = posDegrau(step)
        val isAtual = step == degrauAtual
        val isPassado = step < degrauAtual
        val wDegrau = if (isAtual) stepWidthBase * 1.28f else if (step == 0) stepWidthBase * 1.35f else stepWidthBase

        drawDegrauPedra(
            step = step,
            centroTopo = p,
            largura = wDegrau,
            profundidade = stepDepthBase * (if (isAtual) 1.22f else 1f),
            espessura = stepHeightBase * (if (isAtual) 1.15f else 1f),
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

    // Boneco pequeno destacado com beacon/halo dourado pulsante para ser encontrado de imediato
    val posAtual = posDegrau(degrauAtual)
    val raioBeacon = (34.dp.toPx() + brilhoPulso * 12.dp.toPx()) * zoom.coerceIn(0.8f, 1.4f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PortaLuzDourada.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(posAtual.x, posAtual.y - 16.dp.toPx() * zoom),
            radius = raioBeacon
        ),
        radius = raioBeacon,
        center = Offset(posAtual.x, posAtual.y - 16.dp.toPx() * zoom)
    )
    drawCircle(
        color = DouradoSuave.copy(alpha = 0.55f - brilhoPulso * 0.28f),
        radius = (20.dp.toPx() + brilhoPulso * 14.dp.toPx()) * zoom,
        center = Offset(posAtual.x, posAtual.y - 16.dp.toPx() * zoom),
        style = Stroke(width = 1.6.dp.toPx())
    )

    drawDesbravador(
        peBase = Offset(
            posAtual.x - (if (MarcosJornada.ehMarco(degrauAtual)) stepWidthBase * 0.12f else 0f),
            posAtual.y
        ),
        escala = (0.58f * zoom).coerceIn(0.44f, 0.95f),
        recaidaSentado = recaidaHoje,
        subindo = false,
        progressoPasso = 1f,
        faseAltar = if (MarcosJornada.ehMarco(degrauAtual) && !recaidaHoje) 1f else 0f,
        colocandoPedra = false,
        altarAlvo = Offset(posAtual.x + stepWidthBase * 0.28f, posAtual.y),
        pedraTopoIndice = (MarcosJornada.quantidadePedras(degrauAtual) - 1).coerceAtLeast(0),
        brilhoPulso = brilhoPulso
    )

    drawPoeiraDourada(w, h, posAtual, brilhoPulso)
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

    // Halo externo quente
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

    // Moldura de pedra em arco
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

    // Vão interno de luz quente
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

    // Pequenos ramos de musgo no topo do arco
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

    // Vértices do losango/plataforma em perspectiva
    val tl = Offset(centroTopo.x - halfW + skewX, centroTopo.y - halfD)
    val tr = Offset(centroTopo.x + halfW + skewX, centroTopo.y - halfD)
    val br = Offset(centroTopo.x + halfW - skewX * 0.45f, centroTopo.y + halfD)
    val bl = Offset(centroTopo.x - halfW - skewX * 0.45f, centroTopo.y + halfD)

    // Face frontal vertical (textura de pedra esculpida)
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

    // Face lateral direita (profundidade 3D)
    val sidePath = Path().apply {
        moveTo(br.x, br.y)
        lineTo(tr.x, tr.y)
        lineTo(tr.x, tr.y + espessura)
        lineTo(br.x, br.y + espessura)
        close()
    }
    drawPath(path = sidePath, color = sideColor)

    // Face superior da laje de pedra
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

    // Ranhuras/fissuras sutis de textura na pedra (sem parecer bloco liso)
    val fissuraColor = Color.Black.copy(alpha = if (tipo == TipoDegrau.FUTURO) 0.25f else 0.14f)
    val f1x = lerpFloat(bl.x, br.x, 0.28f)
    drawLine(fissuraColor, Offset(f1x, bl.y + 1f), Offset(f1x + 4f, bl.y + espessura * 0.65f), strokeWidth = 1.dp.toPx())
    val f2x = lerpFloat(bl.x, br.x, 0.72f)
    drawLine(fissuraColor, Offset(f2x, bl.y + espessura * 0.2f), Offset(f2x - 3f, bl.y + espessura * 0.9f), strokeWidth = 0.9.dp.toPx())
    drawLine(fissuraColor, Offset(lerpFloat(tl.x, bl.x, 0.45f), lerpFloat(tl.y, bl.y, 0.45f)), Offset(lerpFloat(tl.x, br.x, 0.35f), lerpFloat(tl.y, br.y, 0.35f)), strokeWidth = 0.8.dp.toPx())

    // Borda superior iluminada
    drawLine(edgeHighlight, bl, br, strokeWidth = if (tipo == TipoDegrau.ATUAL) 1.8.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round)
    drawLine(edgeHighlight.copy(alpha = 0.55f), tl, bl, strokeWidth = 0.9.dp.toPx())

    // Tufos discretos de musgo nas quinas (identidade viva da referência)
    if (tipo != TipoDegrau.FUTURO || step % 2 == 0) {
        val corMusgo = if (tipo == TipoDegrau.ATUAL) MusgoQuente else MusgoCor
        drawCircle(corMusgo.copy(alpha = 0.72f), radius = 2.6.dp.toPx(), center = Offset(bl.x + 6.dp.toPx(), bl.y + 1.dp.toPx()))
        drawCircle(MusgoLuz.copy(alpha = 0.55f), radius = 1.8.dp.toPx(), center = Offset(br.x - 8.dp.toPx(), br.y + 1.dp.toPx()))
    }

    // Número minimalista e discreto gravado na face frontal do degrau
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

/**
 * Altar de pedras empilhadas (como Abraão erguia altares ao Senhor).
 * Cresce uma pedra a cada marco: 7->1, 14->2, 30->3, 60->4, 90->5, 120->6...
 */
private fun DrawScope.drawAltarPedras(
    baseCenter: Offset,
    quantidadePedras: Int,
    escala: Float,
    destaqueTopo: Boolean,
    pulso: Float
) {
    if (quantidadePedras <= 0) return

    // Halo sutil quando o altar acabou de receber uma pedra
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

    // Pedrinhas decorativas soltas ao pé do altar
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

/**
 * Boneco desbravador vetorial articulado em camadas:
 * chapéu de aba larga com laço, cabeça e cabelo, lenço, túnica, mochila com rolo e cantil,
 * cajado de madeira, braços e pernas articulados com botas.
 *
 * Sem boneco de palitinho!
 */
private fun DrawScope.drawDesbravador(
    peBase: Offset,
    escala: Float,
    recaidaSentado: Boolean,
    subindo: Boolean,
    progressoPasso: Float,
    faseAltar: Float,
    colocandoPedra: Boolean,
    altarAlvo: Offset,
    pedraTopoIndice: Int,
    brilhoPulso: Float
) {
    // Sombra suave no degrau abaixo dos pés
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(peBase.x - 16.dp.toPx() * escala, peBase.y - 3.dp.toPx() * escala),
        size = Size(32.dp.toPx() * escala, 7.dp.toPx() * escala)
    )

    // Pose agachada (marco/altar ou descanso em recaída)
    val crouch = when {
        recaidaSentado -> 0.85f
        faseAltar > 0f && !colocandoPedra -> 0.82f
        colocandoPedra -> when {
            faseAltar < 0.22f -> lerpFloat(0f, 0.86f, faseAltar / 0.22f)
            else -> 0.86f
        }
        else -> 0f
    }

    // Ciclo de passo natural (um pezinho de cada vez)
    val stride = if (subindo) sin(progressoPasso * PI * 2).toFloat() else 0f
    val stepLift = if (subindo) max(0f, sin(progressoPasso * PI * 2).toFloat()) * 8f else 0f
    val breath = if (!subindo) sin(brilhoPulso * PI).toFloat() * 1.1f else 0f

    // Inclinação do tronco: para frente ao subir ou ao se inclinar para o altar
    val torsoLeanDeg = when {
        recaidaSentado -> 8f
        crouch > 0f -> 26f * crouch
        subindo -> 12f + absSin(progressoPasso * PI) * 8f
        else -> 3f
    }

    // Geometria articulada relativa ao pé (escala base 1.0 ≈ 58dp de altura)
    val u = 1.dp.toPx() * escala
    val hipY = peBase.y - (21f - crouch * 8.5f) * u - breath * u
    val hipX = peBase.x - (crouch * 4f) * u
    val hip = Offset(hipX, hipY)

    // 1. Perna traseira + bota
    val backFootX = hipX - (if (recaidaSentado) -6f else (5f + stride * 7f)) * u
    val backFootY = peBase.y - (if (subindo) max(0f, -stride) * 7f else 0f) * u
    drawPernaEBota(
        quadril = hip,
        pe = Offset(backFootX, backFootY),
        corCalca = CalcaSombra,
        corBota = Color(0xFF52341C),
        dobrarJoelho = crouch > 0.2f || recaidaSentado,
        u = u
    )

    // 2. Cajado de madeira (atrás/ao lado do corpo, acompanhando a passada)
    val staffAngleDeg = when {
        crouch > 0.2f -> -24f
        subindo -> -16f + stride * 8f
        else -> -12f
    }
    rotate(degrees = staffAngleDeg, pivot = Offset(hipX - 10f * u, peBase.y - 1f * u)) {
        drawLine(
            color = CajadoCor,
            start = Offset(hipX - 10f * u, peBase.y - 1f * u),
            end = Offset(hipX - 10f * u, hipY - 34f * u),
            strokeWidth = 3.2f * u,
            cap = StrokeCap.Round
        )
        drawLine(
            color = CajadoLuz.copy(alpha = 0.6f),
            start = Offset(hipX - 10.6f * u, peBase.y - 6f * u),
            end = Offset(hipX - 10.6f * u, hipY - 32f * u),
            strokeWidth = 1.1f * u,
            cap = StrokeCap.Round
        )
    }

    // 3. Perna dianteira + bota
    val frontFootX = hipX + (if (recaidaSentado) 11f else (4f + stride * 7f)) * u
    val frontFootY = peBase.y - (if (subindo) stepLift else 0f) * u
    drawPernaEBota(
        quadril = hip,
        pe = Offset(frontFootX, frontFootY),
        corCalca = CalcaCor,
        corBota = BotaCor,
        dobrarJoelho = crouch > 0.2f || recaidaSentado,
        u = u
    )

    // Corpo superior inclinado em torno do quadril
    rotate(degrees = torsoLeanDeg, pivot = hip) {
        val torsoTopY = hipY - 18f * u

        // 4. Mochila de desbravador (nunca é tirada!)
        val packLeft = hipX - 22f * u
        val packTop = torsoTopY - 2f * u
        val packW = 14.5f * u
        val packH = 19f * u

        // Rolo de dormir bege em cima da mochila
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFE3CEA8), RoloMochila, Color(0xFF9C8460))),
            topLeft = Offset(packLeft - 1f * u, packTop - 5f * u),
            size = Size(packW + 1.5f * u, 6.2f * u),
            cornerRadius = CornerRadius(3f * u, 3f * u)
        )
        // Corpo da mochila verde-oliva
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(MochilaLuz, MochilaCor),
                start = Offset(packLeft, packTop),
                end = Offset(packLeft + packW, packTop + packH)
            ),
            topLeft = Offset(packLeft, packTop),
            size = Size(packW, packH),
            cornerRadius = CornerRadius(4.2f * u, 4.2f * u)
        )
        // Bolso frontal + fivelas de couro
        drawRoundRect(
            color = Color(0xFF3E5233),
            topLeft = Offset(packLeft + 1.5f * u, packTop + 8.5f * u),
            size = Size(packW - 4.5f * u, 7.5f * u),
            cornerRadius = CornerRadius(2.2f * u, 2.2f * u)
        )
        drawLine(MochilaDetalhe, Offset(packLeft + 4f * u, packTop + 2f * u), Offset(packLeft + 4f * u, packTop + 14f * u), strokeWidth = 1.6f * u)
        drawLine(MochilaDetalhe, Offset(packLeft + 9.5f * u, packTop + 2f * u), Offset(packLeft + 9.5f * u, packTop + 14f * u), strokeWidth = 1.6f * u)
        // Cantil azulado preso na lateral da mochila
        drawRoundRect(
            color = CantilCor,
            topLeft = Offset(packLeft + packW - 3.5f * u, packTop + 10f * u),
            size = Size(4.8f * u, 6.8f * u),
            cornerRadius = CornerRadius(2.4f * u, 2.4f * u)
        )

        // 5. Tronco / túnica creme com sombra
        val tunicaPath = Path().apply {
            moveTo(hipX - 8f * u, torsoTopY + 1f * u)
            lineTo(hipX + 8.5f * u, torsoTopY + 1f * u)
            lineTo(hipX + 9.5f * u, hipY + 2f * u)
            lineTo(hipX - 8.5f * u, hipY + 2f * u)
            close()
        }
        drawPath(
            path = tunicaPath,
            brush = Brush.horizontalGradient(
                colors = listOf(TunicaSombra, TunicaCor, Color(0xFFF6EEDB)),
                startX = hipX - 8.5f * u,
                endX = hipX + 9.5f * u
            )
        )
        // Cinto de couro
        drawRect(
            color = ChapeuFaixa,
            topLeft = Offset(hipX - 8.5f * u, hipY - 2f * u),
            size = Size(18f * u, 2.8f * u)
        )
        // Alça da mochila atravessando o ombro
        drawLine(
            color = MochilaDetalhe,
            start = Offset(hipX - 5f * u, torsoTopY + 2f * u),
            end = Offset(hipX + 3f * u, hipY - 2f * u),
            strokeWidth = 2.6f * u,
            cap = StrokeCap.Round
        )

        // 6. Lenço azul-noite no pescoço com pontinha esvoaçante
        val sway = sin(brilhoPulso * PI * 2).toFloat() * 1.8f * u
        val lencoPath = Path().apply {
            moveTo(hipX - 8f * u, torsoTopY + 1f * u)
            lineTo(hipX - 15f * u, torsoTopY + 5f * u + sway)
            lineTo(hipX - 12f * u, torsoTopY + 9f * u + sway)
            lineTo(hipX - 5f * u, torsoTopY + 5f * u)
            close()
        }
        drawPath(path = lencoPath, color = LencoCor)
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = listOf(LencoCor, LencoLuz)),
            topLeft = Offset(hipX - 8f * u, torsoTopY - 2.5f * u),
            size = Size(16f * u, 5.2f * u),
            cornerRadius = CornerRadius(2.6f * u, 2.6f * u)
        )

        // 7. Cabeça (perfil acolhedor olhando para a frente/altar)
        val headCenter = Offset(hipX + 2.5f * u, torsoTopY - 9.5f * u)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF7DAB9), PeleCor, PeleSombra),
                center = Offset(headCenter.x + 3f * u, headCenter.y - 2f * u),
                radius = 9.5f * u
            ),
            radius = 8.4f * u,
            center = headCenter
        )
        // Cabelo castanho aparecendo sob a aba do chapéu
        drawOval(
            color = CabeloCor,
            topLeft = Offset(headCenter.x - 8.2f * u, headCenter.y - 6.5f * u),
            size = Size(12.5f * u, 8.5f * u)
        )
        // Olho discreto e calmo olhando adiante
        drawCircle(Color(0xFF2B1C12), radius = 1.05f * u, center = Offset(headCenter.x + 4.8f * u, headCenter.y - 0.5f * u))
        // Brilho quente de recorte na bochecha (rim light da porta/altar)
        drawArc(
            color = PortaLuzInterna.copy(alpha = 0.55f),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(headCenter.x - 8.4f * u, headCenter.y - 8.4f * u),
            size = Size(16.8f * u, 16.8f * u),
            style = Stroke(width = 1.1f * u)
        )

        // 8. Chapéu desbravador de aba larga com faixa e laço
        val hatBaseY = headCenter.y - 4.2f * u
        // Laço traseiro
        drawOval(
            color = ChapeuLaco,
            topLeft = Offset(headCenter.x - 12f * u, hatBaseY - 4.8f * u + sway * 0.4f),
            size = Size(6.5f * u, 3.2f * u)
        )
        // Aba larga curvada
        val abaPath = Path().apply {
            moveTo(headCenter.x - 14.5f * u, hatBaseY + 1.5f * u)
            quadraticTo(headCenter.x + 1f * u, hatBaseY - 2.6f * u, headCenter.x + 16.5f * u, hatBaseY + 2.2f * u)
            quadraticTo(headCenter.x + 1f * u, hatBaseY + 4.8f * u, headCenter.x - 14.5f * u, hatBaseY + 1.5f * u)
            close()
        }
        drawPath(
            path = abaPath,
            brush = Brush.horizontalGradient(colors = listOf(ChapeuSombra, ChapeuCor, Color(0xFFB5A073)))
        )
        // Copa cônica arredondada do chapéu
        val copaPath = Path().apply {
            moveTo(headCenter.x - 9.5f * u, hatBaseY + 0.5f * u)
            lineTo(headCenter.x - 5.2f * u, hatBaseY - 12f * u)
            quadraticTo(headCenter.x + 0.5f * u, hatBaseY - 14f * u, headCenter.x + 5.8f * u, hatBaseY - 11.5f * u)
            lineTo(headCenter.x + 9.2f * u, hatBaseY + 0.5f * u)
            close()
        }
        drawPath(
            path = copaPath,
            brush = Brush.horizontalGradient(colors = listOf(ChapeuSombra, ChapeuCor, Color(0xFFA89266)))
        )
        // Faixa de couro do chapéu
        drawRoundRect(
            color = ChapeuFaixa,
            topLeft = Offset(headCenter.x - 8.8f * u, hatBaseY - 3.6f * u),
            size = Size(17.5f * u, 2.7f * u),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
        )

        // 9. Braço dianteiro articulado:
        //    - Caminhando: acompanha o passo
        //    - No marco (faseAltar): põe a mão DENTRO da mochila (0.22..0.46),
        //      tira a pedrinha (0.46..0.72) e coloca sobre o altar!
        val shoulder = Offset(hipX + 2f * u, torsoTopY + 5f * u)
        val maoPos = when {
            colocandoPedra && faseAltar in 0.22f..0.46f -> {
                val p = (faseAltar - 0.22f) / 0.24f
                Offset(
                    lerpFloat(shoulder.x + 10f * u, packLeft + packW * 0.45f, p),
                    lerpFloat(shoulder.y + 8f * u, packTop + packH * 0.35f, p)
                )
            }
            colocandoPedra && faseAltar in 0.46f..0.74f -> {
                val p = (faseAltar - 0.46f) / 0.28f
                val arcoY = sin(p * PI).toFloat() * (-10f * u)
                Offset(
                    lerpFloat(packLeft + packW * 0.45f, shoulder.x + 20f * u, p),
                    lerpFloat(packTop + packH * 0.35f, shoulder.y + 11f * u, p) + arcoY
                )
            }
            faseAltar >= 0.74f && !recaidaSentado -> {
                Offset(shoulder.x + 19f * u, shoulder.y + 12f * u)
            }
            recaidaSentado -> Offset(shoulder.x + 10f * u, shoulder.y + 12f * u)
            subindo -> Offset(shoulder.x + (5f - stride * 7f) * u, shoulder.y + 11f * u)
            else -> Offset(shoulder.x + 6f * u, shoulder.y + 12f * u)
        }
        val cotovelo = Offset(
            lerpFloat(shoulder.x, maoPos.x, 0.5f) - 2f * u,
            lerpFloat(shoulder.y, maoPos.y, 0.5f) + 3.5f * u
        )
        drawLine(TunicaCor, shoulder, cotovelo, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
        drawLine(TunicaSombra, cotovelo, maoPos, strokeWidth = 4.6f * u, cap = StrokeCap.Round)
        drawCircle(PeleCor, radius = 2.6f * u, center = maoPos)

        // Pedrinha brilhante na mão enquanto sai da mochila até pousar no altar
        if (colocandoPedra && faseAltar in 0.44f..0.74f) {
            drawOval(
                brush = Brush.verticalGradient(colors = listOf(PortaLuzInterna, DouradoFosco)),
                topLeft = Offset(maoPos.x - 4f * u, maoPos.y - 2.6f * u),
                size = Size(8f * u, 5.2f * u)
            )
            drawCircle(
                color = PortaLuzDourada.copy(alpha = 0.45f),
                radius = 7.5f * u,
                center = maoPos
            )
        }
    }

    // Explosão sutil de luz quando a pedrinha encosta no altar
    if (colocandoPedra && faseAltar >= 0.72f) {
        val sp = ((faseAltar - 0.72f) / 0.28f).coerceIn(0f, 1f)
        val alpha = (1f - sp) * 0.85f
        val yAltarTopo = altarAlvo.y - (pedraTopoIndice * 5.2f * u) - 6f * u
        val centroLuz = Offset(altarAlvo.x, yAltarTopo)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PortaLuzInterna.copy(alpha = alpha), Color.Transparent),
                center = centroLuz,
                radius = (12f + sp * 22f) * u
            ),
            radius = (12f + sp * 22f) * u,
            center = centroLuz
        )
    }
}

private fun DrawScope.drawPernaEBota(
    quadril: Offset,
    pe: Offset,
    corCalca: Color,
    corBota: Color,
    dobrarJoelho: Boolean,
    u: Float
) {
    val joelho = Offset(
        x = lerpFloat(quadril.x, pe.x, 0.5f) + (if (dobrarJoelho) 6f * u else 2.5f * u),
        y = lerpFloat(quadril.y, pe.y, 0.52f)
    )
    drawLine(corCalca, quadril, joelho, strokeWidth = 5.8f * u, cap = StrokeCap.Round)
    drawLine(corCalca, joelho, Offset(pe.x, pe.y - 3f * u), strokeWidth = 5.2f * u, cap = StrokeCap.Round)

    // Bota de couro com sola
    drawRoundRect(
        color = corBota,
        topLeft = Offset(pe.x - 4.2f * u, pe.y - 5.2f * u),
        size = Size(10.5f * u, 5.2f * u),
        cornerRadius = CornerRadius(2.4f * u, 2.4f * u)
    )
    drawLine(
        color = BotaSola,
        start = Offset(pe.x - 3.8f * u, pe.y - 0.3f * u),
        end = Offset(pe.x + 6f * u, pe.y - 0.3f * u),
        strokeWidth = 1.6f * u,
        cap = StrokeCap.Round
    )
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
private fun absSin(v: Double): Float = kotlin.math.abs(sin(v)).toFloat()
