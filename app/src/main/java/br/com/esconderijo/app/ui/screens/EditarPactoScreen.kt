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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.data.local.PactoEntity
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.TextoAreia

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditarPactoScreen(
    pactoAtual: PactoEntity,
    onSalvar: (PactoEntity) -> Unit,
    onVoltar: () -> Unit
) {
    var motivos by remember { mutableStateOf(pactoAtual.motivos) }
    val gatilhosIniciais = remember {
        pactoAtual.gatilhos.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val gatilhosSelecionados = remember { mutableStateListOf(*gatilhosIniciais.toTypedArray()) }
    val horariosIniciais = remember {
        pactoAtual.horariosRisco.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val horariosSelecionados = remember { mutableStateListOf(*horariosIniciais.toTypedArray()) }
    var planoSe by remember { mutableStateOf(pactoAtual.planoSe) }
    var planoEntao by remember { mutableStateOf(pactoAtual.planoEntao) }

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
            Text("Editar pacto e plano", style = MaterialTheme.typography.headlineMedium)
        }

        OutlinedTextField(
            value = motivos,
            onValueChange = { motivos = it },
            label = { Text("Seus motivos") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        Text("Seus gatilhos", style = MaterialTheme.typography.titleMedium)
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

        Text("Horários de risco", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HORARIOS_RISCO_PADRAO.forEach { h ->
                val sel = h in horariosSelecionados
                FilterChip(
                    selected = sel,
                    onClick = { if (sel) horariosSelecionados.remove(h) else horariosSelecionados.add(h) },
                    label = { Text(h) },
                    colors = chipCores(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        OutlinedTextField(
            value = planoSe,
            onValueChange = { planoSe = it },
            label = { Text("Se a vontade vier quando...") },
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        OutlinedTextField(
            value = planoEntao,
            onValueChange = { planoEntao = it },
            label = { Text("Então eu vou...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )

        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = {
                onSalvar(
                    pactoAtual.copy(
                        motivos = motivos.trim(),
                        gatilhos = gatilhosSelecionados.joinToString(", "),
                        horariosRisco = horariosSelecionados.joinToString(", "),
                        planoSe = planoSe.trim(),
                        planoEntao = planoEntao.trim()
                    )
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
            Text("Salvar pacto", color = FundoNoite, style = MaterialTheme.typography.labelLarge)
        }
    }
}
