package br.com.esconderijo.app.util

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Criptografia local para trava por PIN e backup em arquivo com senha da pessoa.
 * Usa apenas APIs padrao do Java/Android (PBKDF2WithHmacSHA256 + AES/GCM/NoPadding).
 */
object SegurancaUtil {
    private const val ITERACOES = 100_000
    private const val TAM_CHAVE_BITS = 256
    private const val TAM_IV = 12
    private const val TAM_SALT = 16
    private const val TAM_TAG_BITS = 128

    fun gerarSaltBase64(): String {
        val salt = ByteArray(TAM_SALT)
        SecureRandom().nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val salt = Base64.getDecoder().decode(saltBase64)
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERACOES, TAM_CHAVE_BITS)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun verificarPin(pin: String, saltBase64: String, hashEsperado: String): Boolean {
        if (saltBase64.isBlank() || hashEsperado.isBlank()) return false
        return hashPin(pin, saltBase64) == hashEsperado
    }

    fun criptografarBackup(jsonPlain: String, senha: String): ByteArray {
        val salt = ByteArray(TAM_SALT).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(TAM_IV).also { SecureRandom().nextBytes(it) }
        val key = derivarChave(senha, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAM_TAG_BITS, iv))
        val cifrado = cipher.doFinal(jsonPlain.toByteArray(Charsets.UTF_8))
        return byteArrayOf(1) + salt + iv + cifrado
    }

    fun descriptografarBackup(dados: ByteArray, senha: String): String {
        require(dados.size > 1 + TAM_SALT + TAM_IV) { "Arquivo de backup inválido." }
        require(dados[0] == 1.toByte()) { "Versão de backup não suportada." }
        val salt = dados.copyOfRange(1, 1 + TAM_SALT)
        val iv = dados.copyOfRange(1 + TAM_SALT, 1 + TAM_SALT + TAM_IV)
        val cifrado = dados.copyOfRange(1 + TAM_SALT + TAM_IV, dados.size)
        val key = derivarChave(senha, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAM_TAG_BITS, iv))
        return String(cipher.doFinal(cifrado), Charsets.UTF_8)
    }

    private fun derivarChave(senha: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(senha.toCharArray(), salt, ITERACOES, TAM_CHAVE_BITS)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES")
    }
}
