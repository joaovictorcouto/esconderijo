package br.com.esconderijo.app.data

import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import br.com.esconderijo.app.data.local.DevocionalLidoEntity
import br.com.esconderijo.app.data.local.EmergenciaEntity
import br.com.esconderijo.app.data.local.EsconderijoDatabase
import br.com.esconderijo.app.data.local.GuardiaoEntity
import br.com.esconderijo.app.data.local.MissaoDiaEntity
import br.com.esconderijo.app.data.local.PactoEntity
import br.com.esconderijo.app.data.local.RecaidaEntity
import br.com.esconderijo.app.domain.CatalogoMissoes
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class EsconderijoRepository(private val db: EsconderijoDatabase) {
    fun observarPacto(): Flow<PactoEntity?> = db.pactoDao().observar()
    suspend fun obterPacto(): PactoEntity? = db.pactoDao().obter()
    suspend fun salvarPacto(pacto: PactoEntity) = db.pactoDao().salvar(pacto)

    fun observarCheckIns(): Flow<List<CheckInEntity>> = db.checkInDao().observarTodos()
    fun observarCheckInDia(epochDay: Long): Flow<CheckInEntity?> = db.checkInDao().observarDia(epochDay)
    suspend fun salvarCheckIn(checkIn: CheckInEntity) = db.checkInDao().salvar(checkIn)
    suspend fun obterTodosCheckIns(): List<CheckInEntity> = db.checkInDao().obterTodos()

    fun observarRecaidas(): Flow<List<RecaidaEntity>> = db.recaidaDao().observarTodas()
    suspend fun registrarRecaida(recaida: RecaidaEntity) = db.recaidaDao().inserir(recaida)
    suspend fun obterTodasRecaidas(): List<RecaidaEntity> = db.recaidaDao().obterTodas()

    fun observarEmergencias(): Flow<List<EmergenciaEntity>> = db.emergenciaDao().observarTodas()
    fun observarTotalEmergenciasSuperadas(): Flow<Int> = db.emergenciaDao().observarTotalSuperadas()
    suspend fun registrarEmergencia(emergencia: EmergenciaEntity) = db.emergenciaDao().inserir(emergencia)
    suspend fun obterTodasEmergencias(): List<EmergenciaEntity> = db.emergenciaDao().obterTodas()

    fun observarMissoesDia(epochDay: Long): Flow<List<MissaoDiaEntity>> = db.missaoDao().observarDia(epochDay)
    suspend fun garantirMissoesDia(epochDay: Long) {
        if (db.missaoDao().contarDia(epochDay) == 0) {
            db.missaoDao().inserirTodas(CatalogoMissoes.gerarTresParaDia(epochDay))
        }
    }
    suspend fun atualizarMissao(id: Long, concluida: Boolean) = db.missaoDao().atualizarConcluida(id, concluida)
    suspend fun obterTodasMissoes(): List<MissaoDiaEntity> = db.missaoDao().obterTodas()

    fun observarDevocionaisLidos(): Flow<List<DevocionalLidoEntity>> = db.devocionalDao().observarLidos()
    suspend fun marcarDevocionalLido(dia: Int, epochDay: Long = LocalDate.now().toEpochDay()) {
        db.devocionalDao().marcarLido(DevocionalLidoEntity(dia = dia, dataEpochDay = epochDay))
    }
    suspend fun obterTodosDevocionaisLidos(): List<DevocionalLidoEntity> = db.devocionalDao().obterLidos()

    fun observarGuardiao(): Flow<GuardiaoEntity?> = db.guardiaoDao().observar()
    suspend fun obterGuardiao(): GuardiaoEntity? = db.guardiaoDao().obter()
    suspend fun salvarGuardiao(guardiao: GuardiaoEntity) = db.guardiaoDao().salvar(guardiao)

    fun observarConfiguracao(): Flow<ConfiguracaoEntity?> = db.configuracaoDao().observar()
    suspend fun obterConfiguracao(): ConfiguracaoEntity = db.configuracaoDao().obter() ?: ConfiguracaoEntity()
    suspend fun salvarConfiguracao(config: ConfiguracaoEntity) = db.configuracaoDao().salvar(config)

    suspend fun restaurarTudo(
        pacto: PactoEntity?,
        guardiao: GuardiaoEntity?,
        checkIns: List<CheckInEntity>,
        recaidas: List<RecaidaEntity>,
        emergencias: List<EmergenciaEntity>,
        missoes: List<MissaoDiaEntity>,
        devocionais: List<DevocionalLidoEntity>,
        config: ConfiguracaoEntity?
    ) {
        db.checkInDao().limpar()
        db.recaidaDao().limpar()
        db.emergenciaDao().limpar()
        db.missaoDao().limpar()
        db.devocionalDao().limpar()

        if (pacto != null) db.pactoDao().salvar(pacto)
        if (guardiao != null) db.guardiaoDao().salvar(guardiao)
        checkIns.forEach { db.checkInDao().salvar(it) }
        recaidas.forEach { db.recaidaDao().inserir(it) }
        emergencias.forEach { db.emergenciaDao().inserir(it) }
        if (missoes.isNotEmpty()) db.missaoDao().inserirTodas(missoes)
        devocionais.forEach { db.devocionalDao().marcarLido(it) }
        if (config != null) db.configuracaoDao().salvar(config)
    }
}
