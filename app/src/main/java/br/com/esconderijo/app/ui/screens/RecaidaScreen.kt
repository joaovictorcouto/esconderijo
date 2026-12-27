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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import br.com.esconderijo.app.util.GuardiaoIntents

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecaidaScreen(
    state: EsconderijoUiState,
    onRecomecarHoje: (oQueAconteceu: String, gatilho: String, mudancaConcreta: String) -> Unit,
    onVoltar: () -> Unit
) {
    val context = LocalContext.current
    var oQueAconteceu by remember { mutableStateOf("") }
    var gatilho by remember { mutableStateOf("") }
    var mudancaConcreta by remember { mutableStateOf("") }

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
            Text("Recomeçar sem vergonha", style = MaterialTheme.typography.headlineMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1 João 1:9", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                Text(
                    text = "\"Se confessarmos os nossos pecados, ele é fiel e justo para nos perdoar os pecados e nos purificar de toda injustiça.\"",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic)
                )
                Text(
                    text = "A sequência volta a 1, mas o seu total (${state.contador.totalDiasLimpos} dias) e as pedras do seu altar ficam intactos.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        OutlinedTextField(
            value = oQueAconteceu,
            onValueChange = { oQueAconteceu = it },
            label = { Text("O que aconteceu antes?") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        Text("Gatilho principal", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GATILHOS_PADRAO.forEach { g ->
                FilterChip(
                    selected = gatilho == g,
                    onClick = { gatilho = g },
                    label = { Text(g) },
                    colors = chipCores()
                )
            }
        }

        OutlinedTextField(
            value = mudancaConcreta,
            onValueChange = { mudancaConcreta = it },
            label = { Text("Uma mudança concreta para a próxima vez") },
            placeholder = { Text("Ex.: deixar o celular na sala às 22h") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = { onRecomecarHoje(oQueAconteceu, gatilho, mudancaConcreta) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite)
        ) {
            Text("Recomeçar hoje", color = FundoNoite, style = MaterialTheme.typography.labelLarge)
        }

        if (state.guardiao.telefone.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    val msg = "Oi${if (state.guardiao.nome.isNotBlank()) " ${state.guardiao.nome}" else ""}, hoje tive uma queda e estou recomeçando. Pode orar por mim?"
                    GuardiaoIntents.abrirMensagem(context, state.guardiao.telefone, msg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DouradoFosco)
            ) {
                Text("Avisar meu guardião", color = DouradoSuave)
            }
        }
    }
}
