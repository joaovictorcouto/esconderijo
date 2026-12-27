package br.com.esconderijo.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraContadorTest {

    @Test
    fun semRecaidas_calculaSequenciaETotalIguais() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 100L,
            hojeEpochDay = 113L,
            diasComRecaida = emptySet()
        )
        assertEquals(14, resultado.sequenciaAtual)
        assertEquals(14, resultado.totalDiasLimpos)
        assertEquals(14, resultado.maiorSequencia)
        assertFalse(resultado.recaidaHoje)
        assertEquals(listOf(1, 7, 14), resultado.marcosAlcancados)
        assertEquals(30, resultado.proximoMarco)
        assertTrue(resultado.brilhoCeu in 0f..0.72f)
    }

    @Test
    fun comRecaidaNoMeio_totalNaoZeraEAltarPermanence() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 100L,
            hojeEpochDay = 115L,
            diasComRecaida = setOf(110L)
        )
        assertEquals(5, resultado.sequenciaAtual)
        assertEquals(15, resultado.totalDiasLimpos)
        assertEquals(10, resultado.maiorSequencia)
        assertFalse(resultado.recaidaHoje)
        assertEquals(listOf(1, 7, 14), resultado.marcosAlcancados)
    }

    @Test
    fun comRecaidaHoje_sequenciaRecomecaEm1MasTotalFica() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 100L,
            hojeEpochDay = 109L,
            diasComRecaida = setOf(109L)
        )
        assertEquals(1, resultado.sequenciaAtual)
        assertEquals(9, resultado.totalDiasLimpos)
        assertEquals(9, resultado.maiorSequencia)
        assertTrue(resultado.recaidaHoje)
        assertEquals(listOf(1, 7), resultado.marcosAlcancados)
    }

    @Test
    fun brilhoCeu_nuncaChegaACompleto() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 0L + 1L,
            hojeEpochDay = 500L,
            diasComRecaida = emptySet()
        )
        assertEquals(0.72f, resultado.brilhoCeu, 0.001f)
    }
}
