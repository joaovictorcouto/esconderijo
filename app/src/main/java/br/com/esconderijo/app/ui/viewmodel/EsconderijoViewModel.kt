package br.com.esconderijo.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.esconderijo.app.EsconderijoApp
import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import br.com.esconderijo.app.data.local.DevocionalLidoEntity
import br.com.esconderijo.app.data.local.EmergenciaEntity
import br.com.esconderijo.app.data.local.GuardiaoEntity
import br.com.esconderijo.app.data.local.MissaoDiaEntity
import br.com.esconderijo.app.data.local.PactoEntity
import br.com.esconderijo.app.data.local.RecaidaEntity
import br.com.esconderijo.app.domain.CalculadoraContador
import br.com.esconderijo.app.domain.CalculadoraMapaRisco
import br.com.esconderijo.app.domain.MapaRiscoResumo
import br.com.esconderijo.app.domain.ResumoContador
import br.com.esconderijo.app.domain.Versiculo
import br.com.esconderijo.app.domain.VersiculosCentrais
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EsconderijoUiState(
    val carregando: Boolean = true,
    val hojeEpochDay: Long = LocalDate.now().toEpochDay(),
    val pacto: PactoEntity = PactoEntity(),
    val guardiao: GuardiaoEntity = GuardiaoEntity(),
    val config: ConfiguracaoEntity = ConfiguracaoEntity(),
    val checkIns: List<CheckInEntity> = emptyList(),
    val checkInHoje: CheckInEntity? = null,
    val recaidas: List<RecaidaEntity> = emptyList(),
    val emergenciasSuperadas: Int = 0,
    val missoesHoje: List<MissaoDiaEntity> = emptyList(),
    val devocionaisLidos: List<DevocionalLidoEntity> = emptyList(),
    val contador: ResumoContador = CalculadoraContador.calcular(0L, 0L, emptySet()),
    val mapaRisco: MapaRiscoResumo = MapaRiscoResumo(emptyList(), emptyList(), 0f, 0),
    val versiculoDoDia: Versiculo = VersiculosCentrais.todos.first(),
    val animarSubidaToken: Int = 0
)

class EsconderijoViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as EsconderijoApp).repository
    private val hojeEpochDay = LocalDate.now().toEpochDay()
    private val _animarSubidaToken = kotlinx.coroutines.flow.MutableStateFlow(0)

    init {
        viewModelScope.launch {
            repo.garantirMissoesDia(hojeEpochDay)
        }
    }

    private val baseDadosFlow = combine(
        repo.observarPacto(),
        repo.observarCheckIns(),
        repo.observarRecaidas(),
        repo.observarTotalEmergenciasSuperadas()
    ) { pacto, checkIns, recaidas, emergencias ->
        Quad(pacto, checkIns, recaidas, emergencias)
    }

    private val suporteFlow = combine(
        repo.observarMissoesDia(hojeEpochDay),
        repo.observarDevocionaisLidos(),
        repo.observarGuardiao(),
        repo.observarConfiguracao()
    ) { missoes, devocionais, guardiao, config ->
        Quad(missoes, devocionais, guardiao, config)
    }

    val uiState: StateFlow<EsconderijoUiState> = combine(baseDadosFlow, suporteFlow, _animarSubidaToken) { base, sup, animToken ->
        val pacto = base.a ?: PactoEntity()
        val checkIns = base.b
        val recaidas = base.c
        val emergencias = base.d
        val diasRecaida = recaidas.map { it.dataEpochDay }.toSet()
        val inicio = if (pacto.inicioJornadaEpochDay > 0L) pacto.inicioJornadaEpochDay else hojeEpochDay
        val contador = if (pacto.onboardingConcluido) {
            CalculadoraContador.calcular(inicio, hojeEpochDay, diasRecaida)
        } else {
            CalculadoraContador.calcular(0L, 0L, emptySet())
        }
        val horariosPacto = pacto.horariosRisco.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val mapaRisco = CalculadoraMapaRisco.calcular(checkIns, recaidas, horariosPacto)

        EsconderijoUiState(
            carregando = false,
            hojeEpochDay = hojeEpochDay,
            pacto = pacto,
            guardiao = sup.c ?: GuardiaoEntity(),
            config = sup.d ?: ConfiguracaoEntity(),
            checkIns = checkIns,
            checkInHoje = checkIns.firstOrNull { it.dataEpochDay == hojeEpochDay },
            recaidas = recaidas,
            emergenciasSuperadas = emergencias,
            missoesHoje = sup.a,
            devocionaisLidos = sup.b,
            contador = contador,
            mapaRisco = mapaRisco,
            versiculoDoDia = VersiculosCentrais.versiculoDoDia(hojeEpochDay),
            animarSubidaToken = animToken
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EsconderijoUiState()
    )

    fun salvarPacto(pacto: PactoEntity) {
        viewModelScope.launch {
            repo.salvarPacto(pacto)
        }
    }

    fun concluirOnboarding(
        motivos: String,
        gatilhos: String,
        horariosRisco: String,
        planoSe: String,
        planoEntao: String,
        guardiaoNome: String,
        guardiaoTelefone: String,
        onConcluido: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.salvarPacto(
                PactoEntity(
                    id = 1,
                    motivos = motivos.trim(),
                    gatilhos = gatilhos.trim(),
                    horariosRisco = horariosRisco.trim(),
                    planoSe = planoSe.trim(),
                    planoEntao = planoEntao.trim(),
                    onboardingConcluido = true,
                    inicioJornadaEpochDay = hojeEpochDay
                )
            )
            if (guardiaoNome.isNotBlank() || guardiaoTelefone.isNotBlank()) {
                repo.salvarGuardiao(
                    GuardiaoEntity(
                        id = 1,
                        nome = guardiaoNome.trim(),
                        telefone = guardiaoTelefone.trim()
                    )
                )
            }
            repo.garantirMissoesDia(hojeEpochDay)
            onConcluido()
        }
    }

    fun alternarMissao(missao: MissaoDiaEntity) {
        viewModelScope.launch {
            repo.atualizarMissao(missao.id, !missao.concluida)
        }
    }

    fun salvarCheckIn(vontade: Int, humor: String, sono: String, gatilhos: String, nota: String) {
        viewModelScope.launch {
            repo.salvarCheckIn(
                CheckInEntity(
                    dataEpochDay = hojeEpochDay,
                    vontade = vontade,
                    humor = humor,
                    sono = sono,
                    gatilhos = gatilhos,
                    nota = nota.trim()
                )
            )
            _animarSubidaToken.value += 1
        }
    }

    fun registrarRecaida(oQueAconteceu: String, gatilho: String, mudancaConcreta: String) {
        viewModelScope.launch {
            repo.registrarRecaida(
                RecaidaEntity(
                    dataEpochDay = hojeEpochDay,
                    oQueAconteceu = oQueAconteceu.trim(),
                    gatilho = gatilho.trim(),
                    mudancaConcreta = mudancaConcreta.trim()
                )
            )
        }
    }

    fun registrarEmergencia(superada: Boolean, duracaoSegundos: Int) {
        viewModelScope.launch {
            repo.registrarEmergencia(
                EmergenciaEntity(
                    dataEpochDay = hojeEpochDay,
                    superada = superada,
                    duracaoSegundos = duracaoSegundos
                )
            )
        }
    }

    fun marcarDevocionalLido(dia: Int) {
        viewModelScope.launch {
            repo.marcarDevocionalLido(dia, hojeEpochDay)
        }
    }

    fun salvarGuardiao(nome: String, telefone: String) {
        viewModelScope.launch {
            repo.salvarGuardiao(GuardiaoEntity(id = 1, nome = nome.trim(), telefone = telefone.trim()))
        }
    }

    fun salvarConfiguracao(config: ConfiguracaoEntity) {
        viewModelScope.launch {
            repo.salvarConfiguracao(config)
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
