package br.com.esconderijo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.R
import br.com.esconderijo.app.ui.components.EscadaJanelaCard
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.SuperficieElevada
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa

val GATILHOS_PADRAO = listOf(
    "Tédio", "Estresse", "Solidão", "Cansaço", "Ansiedade",
    "Redes sociais", "Madrugada", "Tristeza", "Raiva", "Falta de sono"
)

val HORARIOS_RISCO_PADRAO = listOf(
    "Madrugada (00h–06h)",
    "Manhã (06h–12h)",
    "Tarde (12h–18h)",
    "Noite (18h–00h)"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onConcluir: (
        motivos: String,
        gatilhos: String,
        horariosRisco: String,
        planoSe: String,
        planoEntao: String,
        guardiaoNome: String,
        guardiaoTelefone: String
    ) -> Unit,
    onConfigurarTravaDepois: () -> Unit = {}
) {
    var passo by remember { mutableIntStateOf(1) }
    val totalPassos = 9

    var motivos by remember { mutableStateOf("") }
    val gatilhosSelecionados = remember { mutableStateListOf<String>() }
    var gatilhoExtra by remember { mutableStateOf("") }
    val horariosSelecionados = remember { mutableStateListOf<String>() }
    var planoSe by remember { mutableStateOf("") }
    var planoEntao by remember { mutableStateOf("") }
    var guardiaoNome by remember { mutableStateOf("") }
    var guardiaoTelefone by remember { mutableStateOf("") }
    var desejaTrava by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (passo > 1) {
                LinearProgressIndicator(
                    progress = { passo.toFloat() / totalPassos },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = DouradoFosco,
                    trackColor = SuperficieElevada
                )
                Text(
                    text = "Passo $passo de $totalPassos",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoNevoa
                )
            }

            when (passo) {
                1 -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Image(
                        painter = painterResource(id = R.drawable.logo_esconderijo),
                        contentDescription = "Logo do Esconderijo",
                        modifier = Modifier
                            .size(150.dp)
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(28.dp))
                    )
                    Text(
                        text = "Esconderijo",
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Text(
                        text = "Não é esconder o erro. É se esconder em Deus na hora da tentação.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextoNevoa,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                        border = BorderStroke(0.6.dp, BordaSuave),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Salmo 91:1",
                                style = MaterialTheme.typography.labelMedium,
                                color = DouradoFosco
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"Aquele que habita no esconderijo do Altíssimo descansará à sombra do Onipotente.\"",
                                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic)
                            )
                        }
                    }
                }

                2 -> {
                    TituloPasso("Como o Esconderijo funciona", "Simples, direto e sem sermão.")
                    ItemExplicacao("Gratuito para sempre", "Sem anúncios, sem assinatura e sem recursos escondidos.")
                    ItemExplicacao("Tudo fica no seu celular", "Sem conta, sem login e sem servidor. Seus registros não saem daqui.")
                    ItemExplicacao("Recaída não apaga sua história", "A sequência recomeça, mas o total de dias e o seu altar permanecem.")
                    ItemExplicacao("Apoio, não promessa de cura", "O app ajuda a acompanhar o hábito. Em situação de risco, ligue CVV 188.")
                }

                3 -> {
                    TituloPasso("Seu pacto", "Por que você quer mudar hoje? Suas palavras aparecerão quando a vontade apertar.")
                    OutlinedTextField(
                        value = motivos,
                        onValueChange = { motivos = it },
                        placeholder = { Text("Ex.: paz de consciência, honrar a Deus, estar inteiro para quem eu amo...") },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                }

                4 -> {
                    TituloPasso("Seus gatilhos", "Marque o que costuma despertar a vontade e acrescente outros se quiser.")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GATILHOS_PADRAO.forEach { g ->
                            val selecionado = g in gatilhosSelecionados
                            FilterChip(
                                selected = selecionado,
                                onClick = {
                                    if (selecionado) gatilhosSelecionados.remove(g)
                                    else gatilhosSelecionados.add(g)
                                },
                                label = { Text(g) },
                                colors = chipCores()
                            )
                        }
                    }
                    OutlinedTextField(
                        value = gatilhoExtra,
                        onValueChange = { gatilhoExtra = it },
                        label = { Text("Outro gatilho (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                }

                5 -> {
                    TituloPasso("Horários de risco", "Em que períodos o cuidado precisa ser maior?")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HORARIOS_RISCO_PADRAO.forEach { h ->
                            val selecionado = h in horariosSelecionados
                            FilterChip(
                                selected = selecionado,
                                onClick = {
                                    if (selecionado) horariosSelecionados.remove(h)
                                    else horariosSelecionados.add(h)
                                },
                                label = { Text(h, modifier = Modifier.padding(vertical = 6.dp)) },
                                colors = chipCores(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                6 -> {
                    TituloPasso("Seu plano se-então", "Decida antes da tempestade como você vai agir.")
                    OutlinedTextField(
                        value = planoSe,
                        onValueChange = { planoSe = it },
                        label = { Text("Se a vontade vier quando...") },
                        placeholder = { Text("Ex.: eu ficar sozinho no quarto à noite") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                    OutlinedTextField(
                        value = planoEntao,
                        onValueChange = { planoEntao = it },
                        label = { Text("Então eu vou...") },
                        placeholder = { Text("Ex.: deixar o celular na sala, orar e caminhar 5 minutos") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                }

                7 -> {
                    TituloPasso("Seu guardião (opcional)", "Uma pessoa de confiança para quem você pode ligar ou mandar mensagem revisável.")
                    OutlinedTextField(
                        value = guardiaoNome,
                        onValueChange = { guardiaoNome = it },
                        label = { Text("Nome do guardião") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                    OutlinedTextField(
                        value = guardiaoTelefone,
                        onValueChange = { guardiaoTelefone = it },
                        label = { Text("Telefone com DDD") },
                        placeholder = { Text("Ex.: 11999999999") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = campoCores()
                    )
                    Text(
                        text = "Nada é enviado automaticamente. Você sempre revisa antes de apertar enviar no seu celular.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                8 -> {
                    TituloPasso("Trava do app (opcional)", "Proteja seus registros com PIN ou biometria. Você pode ativar agora ou depois em Ajustes.")
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
                        border = BorderStroke(0.6.dp, BordaSuave),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Mais privacidade no seu aparelho",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "A trava impede que outra pessoa abra seu diário ou histórico por engano.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(
                                onClick = {
                                    desejaTrava = true
                                    passo = 9
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, DouradoFosco)
                            ) {
                                Text("Configurar trava logo ao entrar", color = DouradoSuave)
                            }
                        }
                    }
                }

                9 -> {
                    TituloPasso("Seu primeiro degrau está pronto", "Um passo de cada vez. Você não precisa vencer o resto da vida hoje — só hoje.")
                    EscadaJanelaCard(
                        totalDiasLimpos = 1,
                        proximoMarco = 7,
                        marcosAlcancados = listOf(1),
                        brilhoCeu = 0.02f,
                        recaidaHoje = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rodapé de navegação do onboarding
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (passo > 1) {
                TextButton(onClick = { passo-- }) {
                    Text("Voltar", color = TextoNevoa)
                }
            }
            if (passo == 7 || passo == 8) {
                TextButton(
                    onClick = { passo++ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Pular por agora", color = TextoNevoa)
                }
            }
            Button(
                onClick = {
                    if (passo < totalPassos) {
                        passo++
                    } else {
                        val gatilhosFinais = (gatilhosSelecionados + gatilhoExtra.trim())
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                        onConcluir(
                            motivos,
                            gatilhosFinais,
                            horariosSelecionados.joinToString(", "),
                            planoSe,
                            planoEntao,
                            guardiaoNome,
                            guardiaoTelefone
                        )
                        if (desejaTrava) onConfigurarTravaDepois()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DouradoFosco,
                    contentColor = FundoNoite
                )
            ) {
                Text(
                    text = when (passo) {
                        1 -> "Começar"
                        2 -> "Entendi"
                        9 -> "Começar o dia 1"
                        else -> "Continuar"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = FundoNoite
                )
            }
        }
    }
}

@Composable
private fun TituloPasso(titulo: String, subtitulo: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = titulo, style = MaterialTheme.typography.headlineMedium)
        Text(text = subtitulo, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ItemExplicacao(titulo: String, texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.6.dp, BordaSuave)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = DouradoSuave)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun campoCores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DouradoFosco,
    unfocusedBorderColor = BordaSuave,
    focusedTextColor = TextoAreia,
    unfocusedTextColor = TextoAreia,
    focusedLabelColor = DouradoFosco,
    unfocusedLabelColor = TextoNevoa,
    cursorColor = DouradoFosco
)

@Composable
fun chipCores() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = DouradoFosco.copy(alpha = 0.22f),
    selectedLabelColor = DouradoSuave,
    labelColor = TextoNevoa
)
