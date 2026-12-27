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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.domain.TrilhaPalavra
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.theme.VerdePaz
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState

@Composable
fun PalavraScreen(
    state: EsconderijoUiState,
    onMarcarLido: (Int) -> Unit
) {
    val diaMaximoLiberado = TrilhaPalavra.diaLiberadoAtual(
        state.pacto.inicioJornadaEpochDay,
        state.hojeEpochDay
    )
    val lidos = state.devocionaisLidos.map { it.dia }.toSet()
    var diaSelecionado by remember(diaMaximoLiberado) { mutableIntStateOf(diaMaximoLiberado) }
    val devocional = TrilhaPalavra.dias.first { it.dia == diaSelecionado }
    val jaLido = devocional.dia in lidos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Trilha da Palavra", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Dia $diaMaximoLiberado de 30 · um devocional curto por dia",
            style = MaterialTheme.typography.bodyMedium
        )

        // Devocional selecionado
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.8.dp, DouradoFosco.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIA ${devocional.dia} DE 30",
                        style = MaterialTheme.typography.labelMedium,
                        color = DouradoFosco
                    )
                    if (devocional.provisorio) {
                        Text(
                            text = "Texto provisório",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextoNevoa
                        )
                    }
                }
                Text(devocional.titulo, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "\"${devocional.versiculo}\" (${devocional.referencia})",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = DouradoSuave
                )
                Text(devocional.reflexao, style = MaterialTheme.typography.bodyLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Oração", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                    Text(devocional.oracao, style = MaterialTheme.typography.bodyMedium, color = TextoAreia)
                }

                Button(
                    onClick = { onMarcarLido(devocional.dia) },
                    enabled = !jaLido,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (jaLido) VerdePaz.copy(alpha = 0.25f) else DouradoFosco,
                        contentColor = if (jaLido) VerdePaz else FundoNoite,
                        disabledContainerColor = VerdePaz.copy(alpha = 0.2f),
                        disabledContentColor = VerdePaz
                    )
                ) {
                    Text(if (jaLido) "Devocional lido" else "Marcar como lido")
                }
            }
        }

        // Lista de dias (futuros ficam fechados)
        Text("Dias da trilha", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TrilhaPalavra.dias.forEach { d ->
                val liberado = d.dia <= diaMaximoLiberado
                val lido = d.dia in lidos
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = liberado) { diaSelecionado = d.dia },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (d.dia == diaSelecionado) SuperficieCard else SuperficieCard.copy(alpha = 0.65f)
                    ),
                    border = BorderStroke(
                        0.6.dp,
                        if (d.dia == diaSelecionado) DouradoFosco else BordaSuave
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dia ${d.dia} · ${d.titulo}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (liberado) TextoAreia else TextoNevoa
                            )
                            Text(
                                text = d.referencia,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextoNevoa
                            )
                        }
                        when {
                            lido -> Icon(Icons.Outlined.CheckCircle, contentDescription = "Lido", tint = VerdePaz)
                            !liberado -> Icon(Icons.Outlined.Lock, contentDescription = "Fechado", tint = TextoNevoa)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
