package br.com.esconderijo.app.domain

import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.data.local.MissaoDiaEntity
import br.com.esconderijo.app.data.local.RecaidaEntity
import java.time.Instant
import java.time.ZoneId

data class ItemRisco(
    val rotulo: String,
    val ocorrencias: Int
)

data class MapaRiscoResumo(
    val gatilhosFrequentes: List<ItemRisco>,
    val faixasHorarioCriticas: List<ItemRisco>,
    val mediaVontade: Float,
    val totalRegistros: Int
)

object CalculadoraMapaRisco {
    fun faixaPorHora(hora: Int): String = when (hora) {
        in 0..5 -> "Madrugada (00h–06h)"
        in 6..11 -> "Manhã (06h–12h)"
        in 12..17 -> "Tarde (12h–18h)"
        else -> "Noite (18h–00h)"
    }

    fun calcular(
        checkIns: List<CheckInEntity>,
        recaidas: List<RecaidaEntity>,
        horariosPacto: List<String> = emptyList()
    ): MapaRiscoResumo {
        val gatilhosCount = mutableMapOf<String, Int>()
        val faixasCount = mutableMapOf<String, Int>()

        checkIns.forEach { ci ->
            ci.gatilhos.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { g ->
                val peso = if (ci.vontade >= 6) 2 else 1
                gatilhosCount[g] = (gatilhosCount[g] ?: 0) + peso
            }
            if (ci.vontade >= 6) {
                val hora = Instant.ofEpochMilli(ci.horarioMillis).atZone(ZoneId.systemDefault()).hour
                val faixa = faixaPorHora(hora)
                faixasCount[faixa] = (faixasCount[faixa] ?: 0) + 1
            }
        }

        recaidas.forEach { r ->
            if (r.gatilho.isNotBlank()) {
                val g = r.gatilho.trim()
                gatilhosCount[g] = (gatilhosCount[g] ?: 0) + 3
            }
            val hora = Instant.ofEpochMilli(r.horarioMillis).atZone(ZoneId.systemDefault()).hour
            val faixa = faixaPorHora(hora)
            faixasCount[faixa] = (faixasCount[faixa] ?: 0) + 2
        }

        if (faixasCount.isEmpty() && horariosPacto.isNotEmpty()) {
            horariosPacto.forEach { h ->
                faixasCount[h] = 1
            }
        }

        val media = if (checkIns.isEmpty()) 0f else checkIns.map { it.vontade }.average().toFloat()

        return MapaRiscoResumo(
            gatilhosFrequentes = gatilhosCount.entries
                .sortedByDescending { it.value }
                .take(4)
                .map { ItemRisco(it.key, it.value) },
            faixasHorarioCriticas = faixasCount.entries
                .sortedByDescending { it.value }
                .take(3)
                .map { ItemRisco(it.key, it.value) },
            mediaVontade = media,
            totalRegistros = checkIns.size + recaidas.size
        )
    }
}

object CatalogoMissoes {
    private data class ModeloMissao(val codigo: String, val titulo: String, val descricao: String)

    private val todas = listOf(
        ModeloMissao("palavra", "Ler o devocional do dia", "Separe dois minutos para a Trilha da Palavra."),
        ModeloMissao("movimento", "Mover o corpo", "Caminhe 10 minutos, alongue-se ou faça uma série leve."),
        ModeloMissao("quarto", "Celular fora do quarto", "Deixe o aparelho carregando longe da cama ao dormir."),
        ModeloMissao("guardiao", "Mandar um oi ao guardião", "Mantenha a conexão viva antes da tentação aparecer."),
        ModeloMissao("agua", "Água e pausa real", "Beba um copo de água e respire fundo longe das telas."),
        ModeloMissao("oracao", "Oração de 1 minuto", "Peça proteção e direção antes do seu horário mais difícil."),
        ModeloMissao("silencio", "10 minutos sem tela", "Fique em silêncio, leia algo físico ou converse com alguém."),
        ModeloMissao("gratidao", "Agradecer por uma coisa", "Reconheça uma bênção simples do dia de hoje."),
        ModeloMissao("ambiente", "Arrumar seu espaço", "Organize a mesa ou o quarto para reduzir a inquietação.")
    )

    fun gerarTresParaDia(epochDay: Long): List<MissaoDiaEntity> {
        val inicio = Math.floorMod(epochDay.toInt() * 3, todas.size)
        val selecionadas = (0 until 3).map { offset ->
            todas[(inicio + offset) % todas.size]
        }
        return selecionadas.map { m ->
            MissaoDiaEntity(
                dataEpochDay = epochDay,
                codigo = m.codigo,
                titulo = m.titulo,
                descricao = m.descricao,
                concluida = false
            )
        }
    }
}
