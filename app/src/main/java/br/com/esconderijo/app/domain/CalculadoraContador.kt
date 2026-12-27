package br.com.esconderijo.app.domain

object MarcosJornada {
    val FIXOS = listOf(7, 14, 30, 60, 90)
    val DIAS = listOf(7, 14, 30, 60, 90, 120, 150, 180)

    fun ehMarco(dia: Int): Boolean {
        if (dia <= 0) return false
        return dia in FIXOS || (dia > 90 && dia % 30 == 0)
    }

    /**
     * Quantidade de pedras no altar daquele marco:
     * 7 -> 1, 14 -> 2, 30 -> 3, 60 -> 4, 90 -> 5, 120 -> 6, ... (+1 a cada 30 dias).
     */
    fun quantidadePedras(marco: Int): Int {
        return when {
            marco < 7 -> 0
            marco == 7 -> 1
            marco == 14 -> 2
            marco == 30 -> 3
            marco == 60 -> 4
            marco == 90 -> 5
            marco > 90 -> 5 + ((marco - 90) / 30)
            else -> 0
        }
    }

    fun proximoMarco(totalDias: Int): Int {
        val fixo = FIXOS.firstOrNull { it > totalDias }
        if (fixo != null) return fixo
        return ((totalDias / 30) + 1) * 30
    }

    fun marcosAlcancados(totalDias: Int): List<Int> {
        if (totalDias < 7) return emptyList()
        val lista = FIXOS.filter { it <= totalDias }.toMutableList()
        var m = 120
        while (m <= totalDias) {
            lista.add(m)
            m += 30
        }
        return lista
    }
}

data class ResumoContador(
    val sequenciaAtual: Int,
    val totalDiasLimpos: Int,
    val maiorSequencia: Int,
    val recaidaHoje: Boolean,
    val proximoMarco: Int,
    val marcosAlcancados: List<Int>,
    val brilhoCeu: Float
)

/**
 * Calcula o contador duplo da jornada.
 * - O total de dias limpos nunca zera em caso de recaida.
 * - Os marcos de altar (7, 14, 30, 60, 90 e de 30 em 30) usam o total e nunca sao desfeitos.
 * - O ceu clareia progressivamente ate um limite suave (nunca por completo).
 */
object CalculadoraContador {
    fun calcular(
        inicioJornadaEpochDay: Long,
        hojeEpochDay: Long,
        diasComRecaida: Set<Long>
    ): ResumoContador {
        if (inicioJornadaEpochDay <= 0L || hojeEpochDay < inicioJornadaEpochDay) {
            return ResumoContador(
                sequenciaAtual = 0,
                totalDiasLimpos = 0,
                maiorSequencia = 0,
                recaidaHoje = false,
                proximoMarco = MarcosJornada.FIXOS.first(),
                marcosAlcancados = emptyList(),
                brilhoCeu = 0f
            )
        }

        val recaidasNoPeriodo = diasComRecaida.filter { it in inicioJornadaEpochDay..hojeEpochDay }.toSet()
        val recaidaHoje = hojeEpochDay in recaidasNoPeriodo

        var totalLimpos = 0
        var runAtual = 0
        var maiorRun = 0

        var dia = inicioJornadaEpochDay
        while (dia <= hojeEpochDay) {
            if (dia in recaidasNoPeriodo) {
                runAtual = 0
            } else {
                totalLimpos++
                runAtual++
                if (runAtual > maiorRun) {
                    maiorRun = runAtual
                }
            }
            dia++
        }

        val sequenciaExibida = if (recaidaHoje) 1 else runAtual.coerceAtLeast(1)
        val totalExibido = totalLimpos.coerceAtLeast(if (recaidaHoje) 0 else 1)

        // Clareamento suave do ceu: cresce com o total, mas estaciona em 0.72 (nunca completo)
        val brilho = (totalExibido.toFloat() / 180f).coerceIn(0f, 1f) * 0.72f

        return ResumoContador(
            sequenciaAtual = sequenciaExibida,
            totalDiasLimpos = totalExibido,
            maiorSequencia = maiorRun.coerceAtLeast(if (recaidaHoje) 0 else 1),
            recaidaHoje = recaidaHoje,
            proximoMarco = MarcosJornada.proximoMarco(totalExibido),
            marcosAlcancados = MarcosJornada.marcosAlcancados(totalExibido),
            brilhoCeu = brilho
        )
    }
}
