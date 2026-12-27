package br.com.esconderijo.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import br.com.esconderijo.app.util.GuardiaoIntents

@Composable
fun GuardiaoScreen(
    state: EsconderijoUiState,
    onSalvarGuardiao: (nome: String, telefone: String) -> Unit
) {
    val context = LocalContext.current
    var editando by remember { mutableStateOf(state.guardiao.telefone.isBlank()) }
    var nome by remember(state.guardiao.nome) { mutableStateOf(state.guardiao.nome) }
    var telefone by remember(state.guardiao.telefone) { mutableStateOf(state.guardiao.telefone) }

    val saudacaoNome = state.guardiao.nome.ifBlank { "amigo" }
    val mensagensProntas = listOf(
        "Pedir oração" to "Oi $saudacaoNome, estou passando por um dia difícil hoje. Pode orar por mim?",
        "Avisar recaída" to "Oi $saudacaoNome, hoje tive uma queda e estou recomeçando. Queria ser sincero e pedir seu apoio.",
        "Compartilhar marco" to "Oi $saudacaoNome, queria compartilhar uma alegria: cheguei a ${state.contador.totalDiasLimpos} dias nessa caminhada. Obrigado por orar comigo!"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Guardião de confiança", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Nada é enviado automaticamente. O app apenas abre o telefone ou o WhatsApp com uma mensagem pronta para você revisar.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (editando) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                border = BorderStroke(0.6.dp, BordaSuave)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                    OutlinedTextField(
                        value = telefone,
                        onValueChange = { telefone = it },
                        label = { Text("Telefone com DDD") },
                        placeholder = { Text("Ex.: 11999999999") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                    Button(
                        onClick = {
                            onSalvarGuardiao(nome, telefone)
                            if (telefone.isNotBlank()) editando = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite)
                    ) {
                        Text("Salvar guardião", color = FundoNoite)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                border = BorderStroke(0.8.dp, DouradoFosco.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = state.guardiao.nome.ifBlank { "Guardião" },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(state.guardiao.telefone, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { GuardiaoIntents.abrirLigacao(context, state.guardiao.telefone) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null)
                            Spacer(modifier = Modifier.height(1.dp))
                            Text("  Ligar", color = FundoNoite)
                        }
                        OutlinedButton(
                            onClick = { editando = true },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, BordaSuave),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Trocar", color = TextoNevoa)
                        }
                    }
                }
            }

            Text("Mensagens prontas (revisáveis)", style = MaterialTheme.typography.titleMedium)
            mensagensProntas.forEach { (titulo, texto) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                    border = BorderStroke(0.6.dp, BordaSuave)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(titulo, style = MaterialTheme.typography.titleMedium, color = DouradoSuave)
                        Text(texto, style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(
                            onClick = {
                                GuardiaoIntents.abrirMensagem(context, state.guardiao.telefone, texto)
                            },
                            border = BorderStroke(1.dp, DouradoFosco),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null, tint = DouradoSuave)
                            Text("  Abrir no WhatsApp / SMS", color = DouradoSuave)
                        }
                    }
                }
            }
        }
    }
}
