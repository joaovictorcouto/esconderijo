package br.com.esconderijo.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.SuperficieCard
import br.com.esconderijo.app.ui.theme.TextoAreia
import br.com.esconderijo.app.util.GuardiaoIntents

@Composable
fun ProtecaoDnsScreen(onVoltar: () -> Unit) {
    val context = LocalContext.current

    fun copiar(valor: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("DNS privado", valor))
        Toast.makeText(context, "Endereço copiado", Toast.LENGTH_SHORT).show()
    }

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
            Text("Proteção com DNS privado", style = MaterialTheme.typography.headlineMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuperficieCard),
            border = BorderStroke(0.6.dp, BordaSuave)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Aviso honesto", style = MaterialTheme.typography.labelMedium, color = DouradoFosco)
                Text(
                    text = "Nenhum filtro é uma prisão. O DNS privado com filtro familiar bloqueia gratuitamente a maioria dos sites adultos conhecidos e cria atrito e tempo para a vontade passar.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        PassoDns("1. Abra as configurações de rede", "Toque no botão abaixo para ir direto às configurações de Rede e Internet do seu Android.")
        PassoDns("2. Toque em DNS privado", "Em alguns aparelhos (como Xiaomi/POCO), fica em Conexão e compartilhamento → DNS privado.")
        PassoDns("3. Escolha \"Nome do host do provedor\"", "Cole um dos endereços gratuitos abaixo e toque em Salvar.")

        CardDns(
            nome = "Cloudflare Família (recomendado)",
            host = "family.cloudflare-dns.com",
            detalhe = "Bloqueia malware e conteúdo adulto em qualquer navegador.",
            onCopiar = { copiar("family.cloudflare-dns.com") }
        )
        CardDns(
            nome = "CleanBrowsing Família",
            host = "adult-filter-dns.cleanbrowsing.org",
            detalhe = "Alternativa gratuita focada em filtro de sites adultos.",
            onCopiar = { copiar("adult-filter-dns.cleanbrowsing.org") }
        )

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = { GuardiaoIntents.abrirConfiguracoesRede(context) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite)
        ) {
            Text("Abrir configurações do Android", color = FundoNoite, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PassoDns(titulo: String, texto: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.6.dp, BordaSuave)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = DouradoSuave)
            Text(texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CardDns(nome: String, host: String, detalhe: String, onCopiar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SuperficieCard),
        border = BorderStroke(0.8.dp, DouradoFosco.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(nome, style = MaterialTheme.typography.titleMedium)
            Text(host, style = MaterialTheme.typography.bodyLarge, color = DouradoSuave)
            Text(detalhe, style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = onCopiar,
                border = BorderStroke(1.dp, DouradoFosco),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = DouradoSuave)
                Text("  Copiar endereço", color = DouradoSuave)
            }
        }
    }
}
