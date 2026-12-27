package br.com.esconderijo.app.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.DouradoSuave
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.VinhoBorda
import br.com.esconderijo.app.util.SegurancaUtil

@Composable
fun TravaScreen(
    config: ConfiguracaoEntity,
    onDesbloqueado: () -> Unit
) {
    val context = LocalContext.current
    var pinDigitado by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    fun abrirBiometria() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onDesbloqueado()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Desbloquear Esconderijo")
            .setNegativeButtonText("Usar PIN")
            .build()
        prompt.authenticate(info)
    }

    val biometriaDisponivel = remember(context) {
        val bm = BiometricManager.from(context)
        bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoNoite)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Esconderijo", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Digite seu PIN para entrar", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = pinDigitado,
            onValueChange = {
                if (it.length <= 6 && it.all(Char::isDigit)) {
                    pinDigitado = it
                    erro = ""
                }
            },
            label = { Text("PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = campoCores()
        )
        if (erro.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(erro, color = VinhoBorda, style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (SegurancaUtil.verificarPin(pinDigitado, config.pinSalt, config.pinHash)) {
                    onDesbloqueado()
                } else {
                    erro = "PIN incorreto."
                    pinDigitado = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DouradoFosco, contentColor = FundoNoite)
        ) {
            Text("Entrar", color = FundoNoite)
        }

        if (config.travaBiometria && biometriaDisponivel) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { abrirBiometria() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DouradoFosco)
            ) {
                Text("Usar biometria", color = DouradoSuave)
            }
        }
    }
}
