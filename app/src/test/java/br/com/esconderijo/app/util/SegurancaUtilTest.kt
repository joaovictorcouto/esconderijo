package br.com.esconderijo.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SegurancaUtilTest {

    @Test
    fun pinHash_validaCorretoERejeitaErrado() {
        val salt = SegurancaUtil.gerarSaltBase64()
        val hash = SegurancaUtil.hashPin("1234", salt)
        assertTrue(SegurancaUtil.verificarPin("1234", salt, hash))
        assertFalse(SegurancaUtil.verificarPin("9999", salt, hash))
    }

    @Test
    fun backup_criptografaEDescriptografaComMesmaSenha() {
        val original = """{"versao":1,"motivos":"Paz e fé"}"""
        val cifrado = SegurancaUtil.criptografarBackup(original, "minha-senha-forte")
        val recuperado = SegurancaUtil.descriptografarBackup(cifrado, "minha-senha-forte")
        assertEquals(original, recuperado)
    }

    @Test(expected = Exception::class)
    fun backup_rejeitaSenhaErrada() {
        val cifrado = SegurancaUtil.criptografarBackup("{}", "senha-certa")
        SegurancaUtil.descriptografarBackup(cifrado, "senha-errada")
    }
}
