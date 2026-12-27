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
        assertEquals(listOf(7, 14), resultado.marcosAlcancados)
        assertEquals(30, resultado.proximoMarco)
        assertTrue(resultado.brilhoCeu in 0f..0.72f)
    }

    @Test
    fun comRecaidaNoMeio_totalNaoZeraEAltarPermanece() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 100L,
            hojeEpochDay = 115L,
            diasComRecaida = setOf(110L)
        )
        assertEquals(5, resultado.sequenciaAtual)
        assertEquals(15, resultado.totalDiasLimpos)
        assertEquals(10, resultado.maiorSequencia)
        assertFalse(resultado.recaidaHoje)
        assertEquals(listOf(7, 14), resultado.marcosAlcancados)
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
        assertEquals(listOf(7), resultado.marcosAlcancados)
    }

    @Test
    fun marcosEDepoisDe30Em30() {
        assertEquals(listOf(7, 14, 30, 60, 90, 120, 150), MarcosJornada.marcosAlcancados(150))
        assertEquals(180, MarcosJornada.proximoMarco(150))
        assertEquals(1, MarcosJornada.quantidadePedras(7))
        assertEquals(2, MarcosJornada.quantidadePedras(14))
        assertEquals(3, MarcosJornada.quantidadePedras(30))
        assertEquals(4, MarcosJornada.quantidadePedras(60))
        assertEquals(5, MarcosJornada.quantidadePedras(90))
        assertEquals(6, MarcosJornada.quantidadePedras(120))
        assertTrue(MarcosJornada.ehMarco(120))
        assertFalse(MarcosJornada.ehMarco(1))
        assertFalse(MarcosJornada.ehMarco(10))
    }

    @Test
    fun brilhoCeu_nuncaChegaACompleto() {
        val resultado = CalculadoraContador.calcular(
            inicioJornadaEpochDay = 1L,
            hojeEpochDay = 500L,
            diasComRecaida = emptySet()
        )
        assertEquals(0.72f, resultado.brilhoCeu, 0.001f)
    }
}
