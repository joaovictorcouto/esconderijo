package br.com.esconderijo.app.util

import br.com.esconderijo.app.data.EsconderijoRepository
import br.com.esconderijo.app.data.local.CheckInEntity
import br.com.esconderijo.app.data.local.ConfiguracaoEntity
import br.com.esconderijo.app.data.local.DevocionalLidoEntity
import br.com.esconderijo.app.data.local.EmergenciaEntity
import br.com.esconderijo.app.data.local.GuardiaoEntity
import br.com.esconderijo.app.data.local.MissaoDiaEntity
import br.com.esconderijo.app.data.local.PactoEntity
import br.com.esconderijo.app.data.local.RecaidaEntity
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    suspend fun exportarCriptografado(repo: EsconderijoRepository, senha: String): ByteArray {
        val root = JSONObject()
        root.put("versao", 1)

        repo.obterPacto()?.let { p ->
            root.put(
                "pacto",
                JSONObject().apply {
                    put("motivos", p.motivos)
                    put("gatilhos", p.gatilhos)
                    put("horariosRisco", p.horariosRisco)
                    put("planoSe", p.planoSe)
                    put("planoEntao", p.planoEntao)
                    put("onboardingConcluido", p.onboardingConcluido)
                    put("inicioJornadaEpochDay", p.inicioJornadaEpochDay)
                    put("criadoEmMillis", p.criadoEmMillis)
                }
            )
        }

        repo.obterGuardiao()?.let { g ->
            root.put("guardiao", JSONObject().put("nome", g.nome).put("telefone", g.telefone))
        }

        val config = repo.obterConfiguracao()
        root.put(
            "config",
            JSONObject().apply {
                put("notifCheckInAtiva", config.notifCheckInAtiva)
                put("notifCheckInHora", config.notifCheckInHora)
                put("notifCheckInMinuto", config.notifCheckInMinuto)
                put("notifVersiculoAtiva", config.notifVersiculoAtiva)
                put("notifVersiculoHora", config.notifVersiculoHora)
                put("notifVersiculoMinuto", config.notifVersiculoMinuto)
                put("notifRiscoAtiva", config.notifRiscoAtiva)
            }
        )

        root.put(
            "checkIns",
            JSONArray().apply {
                repo.obterTodosCheckIns().forEach { ci ->
                    put(
                        JSONObject().apply {
                            put("dataEpochDay", ci.dataEpochDay)
                            put("vontade", ci.vontade)
                            put("humor", ci.humor)
                            put("sono", ci.sono)
                            put("gatilhos", ci.gatilhos)
                            put("nota", ci.nota)
                            put("horarioMillis", ci.horarioMillis)
                        }
                    )
                }
            }
        )

        root.put(
            "recaidas",
            JSONArray().apply {
                repo.obterTodasRecaidas().forEach { r ->
                    put(
                        JSONObject().apply {
                            put("dataEpochDay", r.dataEpochDay)
                            put("horarioMillis", r.horarioMillis)
                            put("oQueAconteceu", r.oQueAconteceu)
                            put("gatilho", r.gatilho)
                            put("mudancaConcreta", r.mudancaConcreta)
                        }
                    )
                }
            }
        )

        root.put(
            "emergencias",
            JSONArray().apply {
                repo.obterTodasEmergencias().forEach { e ->
                    put(
                        JSONObject().apply {
                            put("dataEpochDay", e.dataEpochDay)
                            put("horarioMillis", e.horarioMillis)
                            put("superada", e.superada)
                            put("duracaoSegundos", e.duracaoSegundos)
                        }
                    )
                }
            }
        )

        root.put(
            "missoes",
            JSONArray().apply {
                repo.obterTodasMissoes().forEach { m ->
                    put(
                        JSONObject().apply {
                            put("dataEpochDay", m.dataEpochDay)
                            put("codigo", m.codigo)
                            put("titulo", m.titulo)
                            put("descricao", m.descricao)
                            put("concluida", m.concluida)
                        }
                    )
                }
            }
        )

        root.put(
            "devocionais",
            JSONArray().apply {
                repo.obterTodosDevocionaisLidos().forEach { d ->
                    put(JSONObject().put("dia", d.dia).put("dataEpochDay", d.dataEpochDay))
                }
            }
        )

        return SegurancaUtil.criptografarBackup(root.toString(), senha)
    }

    suspend fun importarCriptografado(repo: EsconderijoRepository, dados: ByteArray, senha: String) {
        val json = JSONObject(SegurancaUtil.descriptografarBackup(dados, senha))
        val pacto = json.optJSONObject("pacto")?.let { p ->
            PactoEntity(
                id = 1,
                motivos = p.optString("motivos"),
                gatilhos = p.optString("gatilhos"),
                horariosRisco = p.optString("horariosRisco"),
                planoSe = p.optString("planoSe"),
                planoEntao = p.optString("planoEntao"),
                onboardingConcluido = p.optBoolean("onboardingConcluido", true),
                inicioJornadaEpochDay = p.optLong("inicioJornadaEpochDay"),
                criadoEmMillis = p.optLong("criadoEmMillis", System.currentTimeMillis())
            )
        }
        val guardiao = json.optJSONObject("guardiao")?.let { g ->
            GuardiaoEntity(id = 1, nome = g.optString("nome"), telefone = g.optString("telefone"))
        }
        val configAtual = repo.obterConfiguracao()
        val config = json.optJSONObject("config")?.let { c ->
            configAtual.copy(
                notifCheckInAtiva = c.optBoolean("notifCheckInAtiva", true),
                notifCheckInHora = c.optInt("notifCheckInHora", 21),
                notifCheckInMinuto = c.optInt("notifCheckInMinuto", 0),
                notifVersiculoAtiva = c.optBoolean("notifVersiculoAtiva", true),
                notifVersiculoHora = c.optInt("notifVersiculoHora", 7),
                notifVersiculoMinuto = c.optInt("notifVersiculoMinuto", 30),
                notifRiscoAtiva = c.optBoolean("notifRiscoAtiva", true)
            )
        }
        val checkIns = mutableListOf<CheckInEntity>()
        json.optJSONArray("checkIns")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                checkIns.add(
                    CheckInEntity(
                        dataEpochDay = o.getLong("dataEpochDay"),
                        vontade = o.getInt("vontade"),
                        humor = o.optString("humor"),
                        sono = o.optString("sono"),
                        gatilhos = o.optString("gatilhos"),
                        nota = o.optString("nota"),
                        horarioMillis = o.optLong("horarioMillis", System.currentTimeMillis())
                    )
                )
            }
        }
        val recaidas = mutableListOf<RecaidaEntity>()
        json.optJSONArray("recaidas")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                recaidas.add(
                    RecaidaEntity(
                        dataEpochDay = o.getLong("dataEpochDay"),
                        horarioMillis = o.optLong("horarioMillis", System.currentTimeMillis()),
                        oQueAconteceu = o.optString("oQueAconteceu"),
                        gatilho = o.optString("gatilho"),
                        mudancaConcreta = o.optString("mudancaConcreta")
                    )
                )
            }
        }
        val emergencias = mutableListOf<EmergenciaEntity>()
        json.optJSONArray("emergencias")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                emergencias.add(
                    EmergenciaEntity(
                        dataEpochDay = o.getLong("dataEpochDay"),
                        horarioMillis = o.optLong("horarioMillis", System.currentTimeMillis()),
                        superada = o.optBoolean("superada", true),
                        duracaoSegundos = o.optInt("duracaoSegundos", 0)
                    )
                )
            }
        }
        val missoes = mutableListOf<MissaoDiaEntity>()
        json.optJSONArray("missoes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                missoes.add(
                    MissaoDiaEntity(
                        dataEpochDay = o.getLong("dataEpochDay"),
                        codigo = o.optString("codigo"),
                        titulo = o.optString("titulo"),
                        descricao = o.optString("descricao"),
                        concluida = o.optBoolean("concluida", false)
                    )
                )
            }
        }
        val devocionais = mutableListOf<DevocionalLidoEntity>()
        json.optJSONArray("devocionais")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                devocionais.add(DevocionalLidoEntity(o.getInt("dia"), o.getLong("dataEpochDay")))
            }
        }

        repo.restaurarTudo(pacto, guardiao, checkIns, recaidas, emergencias, missoes, devocionais, config)
    }
}
