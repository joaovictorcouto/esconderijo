package br.com.esconderijo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.domain.MarcosJornada
import br.com.esconderijo.app.ui.components.EscadaJanelaCard
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.PedraBege
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.SuperficieElevada
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.theme.VerdePaz
import br.com.esconderijo.app.ui.theme.VinhoBorda
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun JornadaScreen(state: EsconderijoUiState) {
    val recaidaDays = state.recaidas.map { it.dataEpochDay }.toSet()
    val checkInDays = state.checkIns.map { it.dataEpochDay }.toSet()
    val inicio = if (state.pacto.inicioJornadaEpochDay > 0L) state.pacto.inicioJornadaEpochDay else state.hojeEpochDay
    val formatter = DateTimeFormatter.ofPattern("dd/MM")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Jornada", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Até aqui nos ajudou o Senhor — 1 Samuel 7:12",
            style = MaterialTheme.typography.bodyMedium,
            color = DouradoFosco
        )

        EscadaJanelaCard(
            totalDiasLimpos = state.contador.totalDiasLimpos,
            proximoMarco = state.contador.proximoMarco,
            marcosAlcancados = state.contador.marcosAlcancados,
            brilhoCeu = state.contador.brilhoCeu,
            recaidaHoje = state.contador.recaidaHoje,
            animarSubidaToken = state.animarSubidaToken
        )

        // Recordes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniRecorde("Maior sequência", "${state.contador.maiorSequencia}d", Modifier.weight(1f))
            MiniRecorde("Total limpo", "${state.contador.totalDiasLimpos}d", Modifier.weight(1f))
            MiniRecorde("Vitórias", "${state.emergenciasSuperadas}", Modifier.weight(1f))
        }

        // Altar completo de pedras / marcos
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Altar de pedras (marcos permanentes)", style = MaterialTheme.typography.titleMedium)
                MarcosJornada.DIAS.forEach { marco ->
                    val alcancado = state.contador.totalDiasLimpos >= marco
                    val progresso = (state.contador.totalDiasLimpos.toFloat() / marco).coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$marco dias",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (alcancado) DouradoSuave else TextoNevoa
                            )
                            Text(
                                text = if (alcancado) "Pedra colocada" else "Faltam ${marco - state.contador.totalDiasLimpos}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (alcancado) VerdePaz else TextoNevoa
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progresso },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (alcancado) DouradoFosco else PedraBege.copy(alpha = 0.6f),
                            trackColor = SuperficieElevada
                        )
                    }
                }
            }
        }

        // Calendário dos últimos 28 dias
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Últimos 28 dias", style = MaterialTheme.typography.titleMedium)
                val dias = (27 downTo 0).map { state.hojeEpochDay - it }
                dias.chunked(7).forEach { semana ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        semana.forEach { d ->
                            val cor = when {
                                d < inicio -> SuperficieElevada.copy(alpha = 0.4f)
                                d in recaidaDays -> VinhoBorda
                                d in checkInDays -> VerdePaz
                                else -> PedraBege.copy(alpha = 0.55f)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(cor)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = LocalDate.ofEpochDay(d).dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextoNevoa
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Legenda("Check-in", VerdePaz)
                    Legenda("Limpo", PedraBege.copy(alpha = 0.55f))
                    Legenda("Recaída", VinhoBorda)
                }
            }
        }

        // Mapa de risco
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Mapa de risco", style = MaterialTheme.typography.titleMedium)
                if (state.mapaRisco.gatilhosFrequentes.isEmpty() && state.mapaRisco.faixasHorarioCriticas.isEmpty()) {
                    Text(
                        text = "Conforme você fizer check-ins, mostraremos aqui os horários e gatilhos que mais pesam.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    if (state.mapaRisco.faixasHorarioCriticas.isNotEmpty()) {
                        Text("Horários de atenção", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                        state.mapaRisco.faixasHorarioCriticas.forEach { item ->
                            Text("• ${item.rotulo}", style = MaterialTheme.typography.bodyMedium, color = TextoAreia)
                        }
                    }
                    if (state.mapaRisco.gatilhosFrequentes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Gatilhos mais frequentes", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                        state.mapaRisco.gatilhosFrequentes.forEach { item ->
                            Text("• ${item.rotulo}", style = MaterialTheme.typography.bodyMedium, color = TextoAreia)
                        }
                    }
                    if (state.checkIns.isNotEmpty()) {
                        Text(
                            text = "Média de vontade nos check-ins: ${"%.1f".format(state.mapaRisco.mediaVontade)} / 10",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextoNevoa
                        )
                    }
                }
            }
        }

        // Histórico recente de check-ins
        if (state.checkIns.isNotEmpty()) {
            Text("Check-ins recentes", style = MaterialTheme.typography.titleMedium)
            state.checkIns.take(5).forEach { ci ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                    border = BorderStroke(0.6.dp, BordaSuave)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = LocalDate.ofEpochDay(ci.dataEpochDay).format(formatter) + " · ${ci.humor}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Sono: ${ci.sono}" + if (ci.gatilhos.isNotBlank()) " · ${ci.gatilhos}" else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(
                            text = "${ci.vontade}/10",
                            style = MaterialTheme.typography.titleMedium,
                            color = DouradoSuave
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MiniRecorde(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.6.dp, BordaSuave)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = valor, style = MaterialTheme.typography.titleLarge, color = DouradoSuave)
            Text(text = rotulo, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Legenda(rotulo: String, cor: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(cor))
        Text(rotulo, style = MaterialTheme.typography.labelSmall)
    }
}
