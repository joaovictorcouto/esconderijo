package br.com.esconderijo.app.domain

data class DevocionalDia(
    val dia: Int,
    val titulo: String,
    val referencia: String,
    val versiculo: String,
    val reflexao: String,
    val oracao: String,
    val provisorio: Boolean = true
)

/**
 * Estrutura da Trilha da Palavra de 30 dias.
 * ATENÇÃO: textos marcados como provisórios aguardam revisão e aprovação final de Victor.
 */
object TrilhaPalavra {
    private val temas = listOf(
        "Um lugar seguro",
        "Debaixo das asas",
        "A escada apoiada na terra",
        "Luz que clareia aos poucos",
        "Até aqui o Senhor ajudou",
        "Refúgio no momento difícil",
        "Existe sempre uma saída",
        "Firmar os pés em Deus",
        "Fugir do que te prende",
        "Socorro no tempo oportuno",
        "Guardar o coração",
        "Coração novo e limpo",
        "Promessa de renovação",
        "Olhar que busca paz",
        "Aliança com os olhos",
        "Recomeçar sem vergonha",
        "Misericórdia cada manhã",
        "Não temas, Eu te ajudo",
        "Um dia de cada vez",
        "Força que vem de fora",
        "Mente renovada",
        "Caminhar no Espírito",
        "Guardar a Palavra dentro",
        "Descanso no meio da luta",
        "Verdade que liberta",
        "Pequenos passos constantes",
        "Pedras que contam história",
        "Não caminhar sozinho",
        "O que realmente importa",
        "Seguir subindo em paz"
    )

    val dias: List<DevocionalDia> = (1..30).map { dia ->
        val versiculo = VersiculosCentrais.todos[(dia - 1) % VersiculosCentrais.todos.size]
        val titulo = temas[dia - 1]
        DevocionalDia(
            dia = dia,
            titulo = titulo,
            referencia = versiculo.referencia,
            versiculo = versiculo.texto,
            reflexao = "[Texto provisório aguardando aprovação de Victor] Hoje o convite é simples: pare por dois minutos diante de ${versiculo.referencia}. Não tente resolver o resto da vida de uma vez. Observe o que está pesando hoje, entregue isso a Deus com honestidade e escolha o próximo passo concreto.",
            oracao = "Senhor, me ensina a descansar em Ti hoje. Guarda os meus olhos, a minha mente e as minhas escolhas. Dá-me coragem para pedir ajuda quando precisar e paz para seguir um degrau de cada vez. Em nome de Jesus, amém.",
            provisorio = true
        )
    }

    fun diaLiberadoAtual(inicioJornadaEpochDay: Long, hojeEpochDay: Long): Int {
        if (inicioJornadaEpochDay <= 0L) return 1
        val decorrido = (hojeEpochDay - inicioJornadaEpochDay).toInt() + 1
        return decorrido.coerceIn(1, 30)
    }
}
