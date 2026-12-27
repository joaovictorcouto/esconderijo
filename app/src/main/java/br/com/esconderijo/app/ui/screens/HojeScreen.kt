package br.com.esconderijo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.data.local.MissaoDiaEntity
import br.com.esconderijo.app.ui.components.EscadaJanelaCard
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.theme.VerdePaz
import br.com.esconderijo.app.ui.theme.VinhoBorda
import br.com.esconderijo.app.ui.theme.VinhoDiscreto
import br.com.esconderijo.app.ui.theme.VinhoTexto
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import java.time.LocalTime

@Composable
fun HojeScreen(
    state: EsconderijoUiState,
    onAbrirEmergencia: () -> Unit,
    onAbrirCheckIn: () -> Unit,
    onAbrirAjustes: () -> Unit,
    onAbrirJornada: () -> Unit,
    onAlternarMissao: (MissaoDiaEntity) -> Unit
) {
    val saudacao = when (LocalTime.now().hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Topo: saudação e ajustes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = saudacao, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Um degrau de cada vez.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            IconButton(onClick = onAbrirAjustes) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Ajustes",
                    tint = TextoNevoa
                )
            }
        }

        // Botão de emergência sempre em destaque, sem vermelho dominando
        Button(
            onClick = onAbrirEmergencia,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VinhoDiscreto,
                contentColor = VinhoTexto
            ),
            border = BorderStroke(1.dp, VinhoBorda)
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "A vontade apertou? Entre no esconderijo",
                style = MaterialTheme.typography.titleMedium,
                color = VinhoTexto
            )
        }

        // Contador duplo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContadorCard(
                rotulo = "Sequência atual",
                valor = "${state.contador.sequenciaAtual}",
                detalhe = if (state.contador.sequenciaAtual == 1) "dia limpo" else "dias limpos",
                destaque = true,
                modifier = Modifier.weight(1f)
            )
            ContadorCard(
                rotulo = "Total que nunca zera",
                valor = "${state.contador.totalDiasLimpos}",
                detalhe = if (state.contador.totalDiasLimpos == 1) "degrau subido" else "degraus subidos",
                destaque = false,
                modifier = Modifier.weight(1f)
            )
        }

        // Escada animada (visão reduzida: 2 atrás e 2 na frente; toque abre visão inteira)
        EscadaJanelaCard(
            totalDiasLimpos = state.contador.totalDiasLimpos,
            proximoMarco = state.contador.proximoMarco,
            marcosAlcancados = state.contador.marcosAlcancados,
            brilhoCeu = state.contador.brilhoCeu,
            recaidaHoje = state.contador.recaidaHoje,
            animarSubidaToken = state.animarSubidaToken
        )

        // Check-in diário
        val checkInFeito = state.checkInHoje != null
        OutlinedButton(
            onClick = onAbrirCheckIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (checkInFeito) VerdePaz else DouradoFosco)
        ) {
            if (checkInFeito) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = VerdePaz,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Check-in feito hoje (ver ou editar)",
                    color = VerdePaz,
                    style = MaterialTheme.typography.labelLarge
                )
            } else {
                Text(
                    text = "Fazer check-in de hoje (30s)",
                    color = DouradoSuave,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Versículo do dia
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = state.versiculoDoDia.referencia,
                    style = MaterialTheme.typography.labelMedium,
                    color = DouradoFosco
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "\"${state.versiculoDoDia.texto}\"",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = TextoAreia
                )
            }
        }

        // Missões de hoje
        Text(
            text = "Três missões de hoje",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.missoesHoje.forEach { missao ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAlternarMissao(missao) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                    border = BorderStroke(0.6.dp, if (missao.concluida) VerdePaz.copy(alpha = 0.6f) else BordaSuave)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (missao.concluida) {
                                Icons.Outlined.CheckCircle
                            } else {
                                Icons.Outlined.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = if (missao.concluida) VerdePaz else TextoNevoa
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = missao.titulo,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (missao.concluida) TextoNevoa else TextoAreia
                            )
                            Text(
                                text = missao.descricao,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ContadorCard(
    rotulo: String,
    valor: String,
    detalhe: String,
    destaque: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.8.dp, if (destaque) DouradoFosco.copy(alpha = 0.6f) else BordaSuave)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = rotulo, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.displayMedium,
                color = if (destaque) DouradoSuave else TextoAreia
            )
            Text(text = detalhe, style = MaterialTheme.typography.labelSmall)
        }
    }
}
