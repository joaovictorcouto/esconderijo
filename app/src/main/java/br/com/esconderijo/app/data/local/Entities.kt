package br.com.esconderijo.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "pacto")
data class PactoEntity(
    @PrimaryKey val id: Int = 1,
    val motivos: String = "",
    val gatilhos: String = "",
    val horariosRisco: String = "",
    val planoSe: String = "",
    val planoEntao: String = "",
    val onboardingConcluido: Boolean = false,
    val inicioJornadaEpochDay: Long = 0L,
    val criadoEmMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "checkins")
data class CheckInEntity(
    @PrimaryKey val dataEpochDay: Long,
    val vontade: Int,
    val humor: String,
    val sono: String,
    val gatilhos: String,
    val nota: String = "",
    val horarioMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recaidas")
data class RecaidaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dataEpochDay: Long,
    val horarioMillis: Long = System.currentTimeMillis(),
    val oQueAconteceu: String,
    val gatilho: String,
    val mudancaConcreta: String
)

@Entity(tableName = "emergencias")
data class EmergenciaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dataEpochDay: Long,
    val horarioMillis: Long = System.currentTimeMillis(),
    val superada: Boolean,
    val duracaoSegundos: Int
)

@Entity(
    tableName = "missoes_dia",
    indices = [Index(value = ["dataEpochDay", "codigo"], unique = true)]
)
data class MissaoDiaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dataEpochDay: Long,
    val codigo: String,
    val titulo: String,
    val descricao: String,
    val concluida: Boolean = false
)

@Entity(tableName = "devocionais_lidos")
data class DevocionalLidoEntity(
    @PrimaryKey val dia: Int,
    val dataEpochDay: Long
)

@Entity(tableName = "guardiao")
data class GuardiaoEntity(
    @PrimaryKey val id: Int = 1,
    val nome: String = "",
    val telefone: String = ""
)

@Entity(tableName = "configuracao")
data class ConfiguracaoEntity(
    @PrimaryKey val id: Int = 1,
    val notifCheckInAtiva: Boolean = true,
    val notifCheckInHora: Int = 21,
    val notifCheckInMinuto: Int = 0,
    val notifVersiculoAtiva: Boolean = true,
    val notifVersiculoHora: Int = 7,
    val notifVersiculoMinuto: Int = 30,
    val notifRiscoAtiva: Boolean = true,
    val travaAtiva: Boolean = false,
    val travaBiometria: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = ""
)
