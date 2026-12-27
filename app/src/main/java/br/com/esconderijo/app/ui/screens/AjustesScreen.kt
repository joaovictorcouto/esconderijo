package br.com.esconderijo.app.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.BuildConfig
import br.com.esconderijo.app.EsconderijoApp
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import br.com.esconderijo.app.notifications.NotificacoesScheduler
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.viewmodel.EsconderijoUiState
import br.com.esconderijo.app.util.BackupManager
import br.com.esconderijo.app.util.GuardiaoIntents
import br.com.esconderijo.app.util.SegurancaUtil
import kotlinx.coroutines.launch

@Composable
fun AjustesScreen(
    state: EsconderijoUiState,
    onSalvarConfig: (ConfiguracaoEntity) -> Unit,
    onAbrirEditarPacto: () -> Unit,
    onAbrirProtecaoDns: () -> Unit,
    onVoltar: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = (context.applicationContext as EsconderijoApp).repository

    var mostrarDialogPin by remember { mutableStateOf(false) }
    var mostrarDialogExportar by remember { mutableStateOf(false) }
    var mostrarDialogImportar by remember { mutableStateOf(false) }
    var senhaBackupTemp by remember { mutableStateOf("") }

    val permissaoNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        if (concedida) {
            NotificacoesScheduler.agendarTudo(context, state.config, state.pacto.horariosRisco)
            Toast.makeText(context, "Lembretes discretos ativados", Toast.LENGTH_SHORT).show()
        }
    }

    val exportarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null && senhaBackupTemp.isNotBlank()) {
            scope.launch {
                runCatching {
                    val bytes = BackupManager.exportarCriptografado(repo, senhaBackupTemp)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                }.onSuccess {
                    Toast.makeText(context, "Backup criptografado salvo!", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, "Erro ao exportar backup.", Toast.LENGTH_SHORT).show()
                }
                senhaBackupTemp = ""
            }
        }
    }

    val importarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && senhaBackupTemp.isNotBlank()) {
            scope.launch {
                runCatching {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: error("Arquivo vazio")
                    BackupManager.importarCriptografado(repo, bytes, senhaBackupTemp)
                }.onSuccess {
                    Toast.makeText(context, "Backup restaurado!", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, "Senha incorreta ou arquivo inválido.", Toast.LENGTH_SHORT).show()
                }
                senhaBackupTemp = ""
            }
        }
    }

    fun atualizarNotif(nova: ConfiguracaoEntity) {
        onSalvarConfig(nova)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissaoNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificacoesScheduler.agendarTudo(context, nova, state.pacto.horariosRisco)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar", tint = TextoAreia)
            }
            Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
        }

        // Atalhos principais
        LinhaAjuste("Editar pacto e plano se-então", "Motivos, gatilhos e horários", onAbrirEditarPacto)
        LinhaAjuste("Proteção (DNS privado)", "Guia passo a passo com filtro familiar gratuito", onAbrirProtecaoDns)

        // Notificações discretas
        Text("Notificações discretas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "As notificações nunca nomeiam o assunto do aplicativo.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoNevoa
                )
                LinhaSwitch(
                    titulo = "Lembrete do check-in (${"%02d:%02d".format(state.config.notifCheckInHora, state.config.notifCheckInMinuto)})",
                    checked = state.config.notifCheckInAtiva,
                    onChange = { atualizarNotif(state.config.copy(notifCheckInAtiva = it)) }
                )
                LinhaSwitch(
                    titulo = "Leitura da manhã (${"%02d:%02d".format(state.config.notifVersiculoHora, state.config.notifVersiculoMinuto)})",
                    checked = state.config.notifVersiculoAtiva,
                    onChange = { atualizarNotif(state.config.copy(notifVersiculoAtiva = it)) }
                )
                LinhaSwitch(
                    titulo = "Pausa antes do horário de risco",
                    checked = state.config.notifRiscoAtiva,
                    onChange = { atualizarNotif(state.config.copy(notifRiscoAtiva = it)) }
                )
            }
        }

        // Trava do app
        Text("Trava do aplicativo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinhaSwitch(
                    titulo = "Exigir PIN ao abrir",
                    checked = state.config.travaAtiva,
                    onChange = { ligar ->
                        if (ligar) {
                            mostrarDialogPin = true
                        } else {
                            onSalvarConfig(state.config.copy(travaAtiva = false, travaBiometria = false))
                        }
                    }
                )
                if (state.config.travaAtiva) {
                    LinhaSwitch(
                        titulo = "Permitir biometria",
                        checked = state.config.travaBiometria,
                        onChange = { onSalvarConfig(state.config.copy(travaBiometria = it)) }
                    )
                    TextButton(onClick = { mostrarDialogPin = true }) {
                        Text("Trocar PIN", color = DouradoSuave)
                    }
                }
            }
        }

        // Backup criptografado
        Text("Backup criptografado", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { mostrarDialogExportar = true },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, DouradoFosco),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Exportar", color = DouradoSuave)
            }
            OutlinedButton(
                onClick = { mostrarDialogImportar = true },
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, BordaSuave),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Importar", color = TextoAreia)
            }
        }

        // Privacidade
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Privacidade", style = MaterialTheme.typography.titleMedium, color = DouradoFosco)
                Text(
                    text = "Tudo fica exclusivamente neste celular. O Esconderijo não tem conta, não tem servidor, não mostra anúncios e não envia nenhum dado para fora do aparelho.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Sobre e CVV 188
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sobre o Esconderijo · v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Apoio e acompanhamento de hábito com base na fé cristã. Não promete cura nem substitui acompanhamento médico ou psicológico.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { GuardiaoIntents.abrirLigacao(context, "188") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite)
                ) {
                    Text("Precisa conversar agora? CVV 188", color = FundoNoite)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    if (mostrarDialogPin) {
        var novoPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { mostrarDialogPin = false },
            containerColor = SuperficieCard,
            title = { Text("Definir PIN (4 a 6 dígitos)") },
            text = {
                OutlinedTextField(
                    value = novoPin,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) novoPin = it },
                    label = { Text("Novo PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = campoCores()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (novoPin.length >= 4) {
                            val salt = SegurancaUtil.gerarSaltBase64()
                            val hash = SegurancaUtil.hashPin(novoPin, salt)
                            onSalvarConfig(
                                state.config.copy(travaAtiva = true, pinSalt = salt, pinHash = hash)
                            )
                            mostrarDialogPin = false
                        }
                    }
                ) { Text("Salvar", color = DouradoFosco) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogPin = false }) { Text("Cancelar", color = TextoNevoa) }
            }
        )
    }

    if (mostrarDialogExportar || mostrarDialogImportar) {
        val ehExportar = mostrarDialogExportar
        var senha by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                mostrarDialogExportar = false
                mostrarDialogImportar = false
            },
            containerColor = SuperficieCard,
            title = { Text(if (ehExportar) "Senha do backup" else "Senha para restaurar") },
            text = {
                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    label = { Text("Senha (mín. 4 caracteres)") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = campoCores()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (senha.length >= 4) {
                            senhaBackupTemp = senha
                            mostrarDialogExportar = false
                            mostrarDialogImportar = false
                            if (ehExportar) {
                                exportarLauncher.launch("esconderijo-backup.enc")
                            } else {
                                importarLauncher.launch(arrayOf("*/*"))
                            }
                        }
                    }
                ) { Text("Continuar", color = DouradoFosco) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogExportar = false
                        mostrarDialogImportar = false
                    }
                ) { Text("Cancelar", color = TextoNevoa) }
            }
        )
    }
}

@Composable
private fun LinhaAjuste(titulo: String, subtitulo: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.6.dp, BordaSuave)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextoNevoa)
        }
    }
}

@Composable
private fun LinhaSwitch(titulo: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(titulo, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = FundoNoite,
                checkedTrackColor = DouradoFosco
            )
        )
    }
}
