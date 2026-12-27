package br.com.esconderijo.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.domain.VersiculosCentrais
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.PortaLuz
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.theme.VerdePaz
import br.com.esconderijo.app.ui.theme.VerdePazFundo
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import br.com.esconderijo.app.util.GuardiaoIntents
import kotlinx.coroutines.delay

@Composable
fun EmergenciaScreen(
    state: EsconderijoUiState,
    onVontadePassou: (duracaoSegundos: Int) -> Unit,
    onHojeEuCai: () -> Unit,
    onVoltar: () -> Unit
) {
    val context = LocalContext.current
    var segundosRestantes by remember { mutableIntStateOf(90) }
    var segundosDecorridos by remember { mutableIntStateOf(0) }
    var indiceVersiculo by remember { mutableIntStateOf(0) }
    val versiculos = VersiculosCentrais.emergencia
    val versiculoAtual = versiculos[indiceVersiculo % versiculos.size]

    LaunchedEffect(Unit) {
        while (segundosRestantes > 0) {
            delay(1000)
            segundosRestantes--
            segundosDecorridos++
        }
    }

    // Ciclo de respiração: 4s inspira, 2s segura, 4s solta (10s por ciclo)
    val fase = segundosDecorridos % 10
    val (textoRespiracao, alvoEscala) = when {
        segundosRestantes == 0 -> "Respire em paz" to 0.72f
        fase < 4 -> "Inspire devagar" to 1.0f
        fase < 6 -> "Segure um pouco" to 1.0f
        else -> "Solte o ar devagar" to 0.52f
    }
    val escala by animateFloatAsState(
        targetValue = alvoEscala,
        animationSpec = tween(durationMillis = if (fase in 4..5) 600 else 3600, easing = FastOutSlowInEasing),
        label = "respiracao"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("No esconderijo", style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = onVoltar) {
                Icon(Icons.Outlined.Close, contentDescription = "Fechar", tint = TextoNevoa)
            }
        }

        // Respiração guiada (~90s)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.8.dp, BordaSuave)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 22.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val raioMax = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(PortaLuz.copy(alpha = 0.25f), Color.Transparent)
                            ),
                            radius = raioMax * escala
                        )
                        drawCircle(
                            color = DouradoFosco.copy(alpha = 0.28f),
                            radius = raioMax * 0.82f * escala
                        )
                        drawCircle(
                            color = DouradoSuave.copy(alpha = 0.72f),
                            radius = raioMax * 0.42f * escala
                        )
                    }
                    Text(
                        text = if (segundosRestantes > 0) "${segundosRestantes}s" else "Feito",
                        style = MaterialTheme.typography.titleLarge,
                        color = FundoNoite
                    )
                }
                Text(
                    text = textoRespiracao,
                    style = MaterialTheme.typography.titleMedium,
                    color = DouradoSuave
                )
                if (segundosRestantes > 0) {
                    TextButton(onClick = { segundosRestantes = 0 }) {
                        Text("Pular respiração", color = TextoNevoa)
                    }
                }
            }
        }

        // Motivos da pessoa
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Seus motivos", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                Text(
                    text = state.pacto.motivos.ifBlank {
                        "Você começou esta jornada por paz, liberdade e comunhão com Deus."
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Plano se-então
        if (state.pacto.planoSe.isNotBlank() || state.pacto.planoEntao.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                border = BorderStroke(0.6.dp, BordaSuave)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Seu plano se-então", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                    if (state.pacto.planoSe.isNotBlank()) {
                        Text("Se: ${state.pacto.planoSe}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (state.pacto.planoEntao.isNotBlank()) {
                        Text("Então: ${state.pacto.planoEntao}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        // Versículo e botão de trocar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(versiculoAtual.referencia, style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                    TextButton(onClick = { indiceVersiculo++ }) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = TextoNevoa,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Trocar", color = TextoNevoa)
                    }
                }
                Text(
                    text = "\"${versiculoAtual.texto}\"",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic)
                )
            }
        }

        // Oração guiada
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Oração guiada", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                Text(
                    text = "Senhor, estou sentindo a vontade agora. Eu me escondo em Ti. Me dá clareza para sair deste lugar, força para atravessar estes minutos e paz para escolher o que edifica. Em nome de Jesus, amém.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoAreia
                )
            }
        }

        // Chamar guardião
        if (state.guardiao.telefone.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    val msg = "Oi${if (state.guardiao.nome.isNotBlank()) " ${state.guardiao.nome}" else ""}, estou passando por um momento difícil agora. Pode orar por mim ou conversar um pouco?"
                    GuardiaoIntents.abrirMensagem(context, state.guardiao.telefone, msg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DouradoFosco)
            ) {
                Icon(Icons.Outlined.Phone, contentDescription = null, tint = DouradoSuave, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chamar ${state.guardiao.nome.ifBlank { "meu guardião" }}",
                    color = DouradoSuave
                )
            }
        }

        // Botão de vitória
        Button(
            onClick = { onVontadePassou(segundosDecorridos.coerceAtLeast(1)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePazFundo, contentColor = TextoAreia),
            border = BorderStroke(1.dp, VerdePaz)
        ) {
            Text("A vontade passou", style = MaterialTheme.typography.titleMedium, color = TextoAreia)
        }

        // Link discreto para recaída
        TextButton(
            onClick = onHojeEuCai,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "Hoje eu caí",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoNevoa,
                textAlign = TextAlign.Center
            )
        }
    }
}
