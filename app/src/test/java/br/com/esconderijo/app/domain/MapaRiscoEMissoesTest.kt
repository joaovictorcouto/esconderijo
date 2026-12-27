package br.com.esconderijo.app.domain

import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.data.local.RecaidaEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class MapaRiscoEMissoesTest {

    @Test
    fun catalogoMissoes_geraTresMissoesUnicasPorDia() {
        val missoes = CatalogoMissoes.gerarTresParaDia(100L)
        assertEquals(3, missoes.size)
        assertEquals(3, missoes.map { it.codigo }.toSet().size)
    }

    @Test
    fun mapaRisco_priorizaGatilhosERecaidas() {
        val noiteMillis = LocalDateTime.of(2026, 12, 26, 23, 0)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val checkIns = listOf(
            CheckInEntity(
                dataEpochDay = LocalDate.of(2026, 12, 26).toEpochDay(),
                vontade = 8,
                humor = "Cansado",
                sono = "Ruim",
                gatilhos = "Tédio, Sozinho",
                horarioMillis = noiteMillis
            )
        )
        val recaidas = listOf(
            RecaidaEntity(
                dataEpochDay = LocalDate.of(2026, 12, 25).toEpochDay(),
                horarioMillis = noiteMillis,
                oQueAconteceu = "Rolei o feed tarde",
                gatilho = "Tédio",
                mudancaConcreta = "Deixar celular fora do quarto"
            )
        )

        val resumo = CalculadoraMapaRisco.calcular(checkIns, recaidas)
        assertEquals("Tédio", resumo.gatilhosFrequentes.first().rotulo)
        assertTrue(resumo.faixasHorarioCriticas.any { it.rotulo.startsWith("Noite") })
        assertEquals(8f, resumo.mediaVontade, 0.01f)
    }
}
