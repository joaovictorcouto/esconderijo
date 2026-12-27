package br.com.esconderijo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import kotlin.math.roundToInt

private val OPCOES_HUMOR = listOf("Em paz", "Cansado", "Ansioso", "Inquieto", "Triste", "Grato")
private val OPCOES_SONO = listOf("Bom", "Regular", "Ruim")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckInScreen(
    checkInAtual: CheckInEntity?,
    onSalvar: (vontade: Int, humor: String, sono: String, gatilhos: String, nota: String) -> Unit,
    onHojeEuCai: () -> Unit,
    onVoltar: () -> Unit
) {
    var vontade by remember { mutableFloatStateOf((checkInAtual?.vontade ?: 2).toFloat()) }
    var humor by remember { mutableStateOf(checkInAtual?.humor ?: "Em paz") }
    var sono by remember { mutableStateOf(checkInAtual?.sono ?: "Bom") }
    val gatilhosIniciais = remember {
        checkInAtual?.gatilhos?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }
    val gatilhosSelecionados = remember { mutableStateListOf(*gatilhosIniciais.toTypedArray()) }
    var nota by remember { mutableStateOf(checkInAtual?.nota ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar", tint = TextoAreia)
            }
            Text("Check-in de hoje", style = MaterialTheme.typography.headlineMedium)
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Vontade hoje", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${vontade.roundToInt()} / 10",
                    style = MaterialTheme.typography.titleMedium,
                    color = DouradoSuave
                )
            }
            Slider(
                value = vontade,
                onValueChange = { vontade = it },
                valueRange = 0f..10f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = DouradoFosco,
                    activeTrackColor = DouradoFosco,
                    inactiveTrackColor = BordaSuave
                )
            )
        }

        Text("Como está seu humor?", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OPCOES_HUMOR.forEach { h ->
                FilterChip(
                    selected = humor == h,
                    onClick = { humor = h },
                    label = { Text(h) },
                    colors = chipCores()
                )
            }
        }

        Text("Como foi o sono?", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OPCOES_SONO.forEach { s ->
                FilterChip(
                    selected = sono == s,
                    onClick = { sono = s },
                    label = { Text(s) },
                    colors = chipCores()
                )
            }
        }

        Text("O que pesou hoje?", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GATILHOS_PADRAO.forEach { g ->
                val sel = g in gatilhosSelecionados
                FilterChip(
                    selected = sel,
                    onClick = { if (sel) gatilhosSelecionados.remove(g) else gatilhosSelecionados.add(g) },
                    label = { Text(g) },
                    colors = chipCores()
                )
            }
        }

        OutlinedTextField(
            value = nota,
            onValueChange = { nota = it },
            label = { Text("Observação rápida (opcional)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = {
                onSalvar(
                    vontade.roundToInt(),
                    humor,
                    sono,
                    gatilhosSelecionados.joinToString(", "),
                    nota
                )
                onVoltar()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite),
            border = BorderStroke(0.dp, DouradoFosco)
        ) {
            Text("Fechar o dia em paz", color = FundoNoite, style = MaterialTheme.typography.labelLarge)
        }

        TextButton(
            onClick = onHojeEuCai,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Hoje eu caí", color = TextoNevoa)
        }
    }
}
