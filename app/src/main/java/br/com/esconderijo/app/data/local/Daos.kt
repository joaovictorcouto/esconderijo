package br.com.esconderijo.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PactoDao {
    @Query("SELECT * FROM pacto WHERE id = 1")
    fun observar(): Flow<PactoEntity?>

    @Query("SELECT * FROM pacto WHERE id = 1")
    suspend fun obter(): PactoEntity?

    @Upsert
    suspend fun salvar(pacto: PactoEntity)
}

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins ORDER BY dataEpochDay DESC")
    fun observarTodos(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM checkins ORDER BY dataEpochDay DESC")
    suspend fun obterTodos(): List<CheckInEntity>

    @Query("SELECT * FROM checkins WHERE dataEpochDay = :epochDay")
    fun observarDia(epochDay: Long): Flow<CheckInEntity?>

    @Upsert
    suspend fun salvar(checkIn: CheckInEntity)

    @Query("DELETE FROM checkins")
    suspend fun limpar()
}

@Dao
interface RecaidaDao {
    @Query("SELECT * FROM recaidas ORDER BY horarioMillis DESC")
    fun observarTodas(): Flow<List<RecaidaEntity>>

    @Query("SELECT * FROM recaidas ORDER BY horarioMillis DESC")
    suspend fun obterTodas(): List<RecaidaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(recaida: RecaidaEntity): Long

    @Query("DELETE FROM recaidas")
    suspend fun limpar()
}

@Dao
interface EmergenciaDao {
    @Query("SELECT * FROM emergencias ORDER BY horarioMillis DESC")
    fun observarTodas(): Flow<List<EmergenciaEntity>>

    @Query("SELECT * FROM emergencias ORDER BY horarioMillis DESC")
    suspend fun obterTodas(): List<EmergenciaEntity>

    @Query("SELECT COUNT(*) FROM emergencias WHERE superada = 1")
    fun observarTotalSuperadas(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(emergencia: EmergenciaEntity): Long

    @Query("DELETE FROM emergencias")
    suspend fun limpar()
}

@Dao
interface MissaoDao {
    @Query("SELECT * FROM missoes_dia WHERE dataEpochDay = :epochDay ORDER BY id ASC")
    fun observarDia(epochDay: Long): Flow<List<MissaoDiaEntity>>

    @Query("SELECT * FROM missoes_dia ORDER BY dataEpochDay DESC, id ASC")
    suspend fun obterTodas(): List<MissaoDiaEntity>

    @Query("SELECT COUNT(*) FROM missoes_dia WHERE dataEpochDay = :epochDay")
    suspend fun contarDia(epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirTodas(missoes: List<MissaoDiaEntity>)

    @Query("UPDATE missoes_dia SET concluida = :concluida WHERE id = :id")
    suspend fun atualizarConcluida(id: Long, concluida: Boolean)

    @Query("DELETE FROM missoes_dia")
    suspend fun limpar()
}

@Dao
interface DevocionalDao {
    @Query("SELECT * FROM devocionais_lidos ORDER BY dia ASC")
    fun observarLidos(): Flow<List<DevocionalLidoEntity>>

    @Query("SELECT * FROM devocionais_lidos ORDER BY dia ASC")
    suspend fun obterLidos(): List<DevocionalLidoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun marcarLido(item: DevocionalLidoEntity)

    @Query("DELETE FROM devocionais_lidos")
    suspend fun limpar()
}

@Dao
interface GuardiaoDao {
    @Query("SELECT * FROM guardiao WHERE id = 1")
    fun observar(): Flow<GuardiaoEntity?>

    @Query("SELECT * FROM guardiao WHERE id = 1")
    suspend fun obter(): GuardiaoEntity?

    @Upsert
    suspend fun salvar(guardiao: GuardiaoEntity)
}

@Dao
interface ConfiguracaoDao {
    @Query("SELECT * FROM configuracao WHERE id = 1")
    fun observar(): Flow<ConfiguracaoEntity?>

    @Query("SELECT * FROM configuracao WHERE id = 1")
    suspend fun obter(): ConfiguracaoEntity?

    @Upsert
    suspend fun salvar(config: ConfiguracaoEntity)
}
