package br.com.esconderijo.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import java.net.URLEncoder

object GuardiaoIntents {
    fun abrirLigacao(context: Context, telefone: String) {
        val limpo = telefone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$limpo")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun abrirMensagem(context: Context, telefone: String, mensagem: String) {
        val digitos = telefone.filter { it.isDigit() }
        val numeroComDdi = when {
            digitos.startsWith("55") && digitos.length >= 12 -> digitos
            digitos.length >= 10 -> "55$digitos"
            else -> digitos
        }
        val textoCodificado = URLEncoder.encode(mensagem, "UTF-8")
        val waIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/$numeroComDdi?text=$textoCodificado")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$numeroComDdi")).apply {
            putExtra("sms_body", mensagem)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(waIntent) }
            .onFailure { runCatching { context.startActivity(smsIntent) } }
    }

    fun abrirConfiguracoesRede(context: Context) {
        val wireless = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val geral = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(wireless) }
            .onFailure { runCatching { context.startActivity(geral) } }
    }
}
