package br.com.esconderijo.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import br.com.esconderijo.app.MainActivity
import br.com.esconderijo.app.R
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Notificacoes locais e discretas.
 * Regra absoluta: nunca nomeiam o assunto do aplicativo.
 */
object NotificacoesScheduler {
    private const val CANAL_ID = "esconderijo_lembretes"
    private const val WORK_CHECKIN = "lembrete_checkin"
    private const val WORK_VERSICULO = "lembrete_versiculo"
    private const val WORK_RISCO = "lembrete_pausa"

    fun criarCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_ID,
            "Lembretes diários",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos discretos no horário escolhido por você."
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(canal)
    }

    fun agendarTudo(context: Context, config: ConfiguracaoEntity, horariosRisco: String) {
        criarCanal(context)
        val wm = WorkManager.getInstance(context)

        if (config.notifCheckInAtiva) {
            agendarDiario(
                wm = wm,
                nome = WORK_CHECKIN,
                hora = config.notifCheckInHora,
                minuto = config.notifCheckInMinuto,
                titulo = "Hora de fechar o dia",
                mensagem = "Separe 30 segundos para seu registro de hoje."
            )
        } else {
            wm.cancelUniqueWork(WORK_CHECKIN)
        }

        if (config.notifVersiculoAtiva) {
            agendarDiario(
                wm = wm,
                nome = WORK_VERSICULO,
                hora = config.notifVersiculoHora,
                minuto = config.notifVersiculoMinuto,
                titulo = "Leitura da manhã",
                mensagem = "Uma palavra curta para começar o dia com paz."
            )
        } else {
            wm.cancelUniqueWork(WORK_VERSICULO)
        }

        if (config.notifRiscoAtiva && horariosRisco.isNotBlank()) {
            val horaAlerta = when {
                horariosRisco.contains("Madrugada") -> 23
                horariosRisco.contains("Noite") -> 18
                horariosRisco.contains("Tarde") -> 12
                else -> 7
            }
            agendarDiario(
                wm = wm,
                nome = WORK_RISCO,
                hora = horaAlerta,
                minuto = 0,
                titulo = "Pausa breve",
                mensagem = "Respire fundo e lembre do que importa para você hoje."
            )
        } else {
            wm.cancelUniqueWork(WORK_RISCO)
        }
    }

    private fun agendarDiario(
        wm: WorkManager,
        nome: String,
        hora: Int,
        minuto: Int,
        titulo: String,
        mensagem: String
    ) {
        val agora = LocalDateTime.now()
        var alvo = agora.withHour(hora.coerceIn(0, 23)).withMinute(minuto.coerceIn(0, 59)).withSecond(0)
        if (!alvo.isAfter(agora)) {
            alvo = alvo.plusDays(1)
        }
        val atrasoMin = Duration.between(agora, alvo).toMinutes().coerceAtLeast(1)
        val req = PeriodicWorkRequestBuilder<LembreteDiscretoWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(atrasoMin, TimeUnit.MINUTES)
            .setInputData(
                workDataOf(
                    "titulo" to titulo,
                    "mensagem" to mensagem,
                    "id" to nome.hashCode()
                )
            )
            .build()
        wm.enqueueUniquePeriodicWork(nome, ExistingPeriodicWorkPolicy.UPDATE, req)
    }

    fun exibirNotificacao(context: Context, id: Int, titulo: String, mensagem: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val ok = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!ok) return
        }
        criarCanal(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titulo)
            .setContentText(mensagem)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context).notify(id, notif)
    }
}

class LembreteDiscretoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val titulo = inputData.getString("titulo") ?: "Lembrete diário"
        val mensagem = inputData.getString("mensagem") ?: "Reserve um minuto para você hoje."
        val id = inputData.getInt("id", 1001)
        NotificacoesScheduler.exibirNotificacao(applicationContext, id, titulo, mensagem)
        return Result.success()
    }
}
