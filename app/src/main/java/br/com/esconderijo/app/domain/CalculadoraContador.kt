package br.com.esconderijo.app.domain

object MarcosJornada {
    val DIAS = listOf(1, 7, 14, 30, 60, 90, 180)

    fun proximoMarco(totalDias: Int): Int {
        return DIAS.firstOrNull { it > totalDias } ?: ((totalDias / 30 + 1) * 30)
    }

    fun marcosAlcancados(totalDias: Int): List<Int> {
        return DIAS.filter { totalDias >= it }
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
 * - Os marcos de altar (1, 7, 14, 30, 60, 90, 180) usam o total e nunca sao desfeitos.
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
                proximoMarco = MarcosJornada.DIAS.first(),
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

        // Em caso de recaida hoje, o usuario recomeca no dia 1 (acolhimento)
        // enquanto o bonequinho fica sentado no degrau atual e o total permanece intacto.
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
