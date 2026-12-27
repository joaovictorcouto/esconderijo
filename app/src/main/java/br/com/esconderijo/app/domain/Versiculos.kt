package br.com.esconderijo.app.domain

data class Versiculo(
    val referencia: String,
    val texto: String,
    val categoria: String
)

/**
 * Versiculos centrais do Esconderijo, curtos e com referencia.
 * A traducao definitiva sera revisada antes da publicacao.
 */
object VersiculosCentrais {
    val todos = listOf(
        Versiculo("Salmo 91:1", "Aquele que habita no esconderijo do Altíssimo descansará à sombra do Onipotente.", "Identidade"),
        Versiculo("Salmo 91:4", "Cobrir-te-á com as suas penas, e debaixo das suas asas estarás seguro.", "Identidade"),
        Versiculo("Gênesis 28:12", "E sonhou: eis posta na terra uma escada cujo topo atingia o céu.", "Subida"),
        Versiculo("Provérbios 4:18", "A vereda dos justos é como a luz da aurora, que vai brilhando mais e mais até ser dia perfeito.", "Subida"),
        Versiculo("1 Samuel 7:12", "Até aqui nos ajudou o Senhor.", "Subida"),
        Versiculo("Salmo 16:1", "Guarda-me, ó Deus, porque em ti me refugio.", "Emergência"),
        Versiculo("1 Coríntios 10:13", "Deus é fiel e não permitirá que sejais tentados além das vossas forças; antes, com a tentação dará também o escape.", "Emergência"),
        Versiculo("Tiago 4:7", "Sujeitai-vos, pois, a Deus; resisti ao diabo, e ele fugirá de vós.", "Emergência"),
        Versiculo("2 Timóteo 2:22", "Foge também das paixões da mocidade; segue a justiça, a fé, o amor e a paz.", "Emergência"),
        Versiculo("Hebreus 4:15-16", "Acheguemo-nos com confiança ao trono da graça, para que recebamos misericórdia e achemos graça, a fim de sermos socorridos no momento oportuno.", "Emergência"),
        Versiculo("Provérbios 4:23", "Sobre tudo o que se deve guardar, guarda o teu coração, porque dele procedem as saídas da vida.", "Coração"),
        Versiculo("Salmo 51:10", "Cria em mim, ó Deus, um coração puro e renova em mim um espírito reto.", "Coração"),
        Versiculo("Ezequiel 36:26", "Dar-vos-ei um coração novo e porei dentro de vós um espírito novo.", "Coração"),
        Versiculo("Mateus 5:8", "Bem-aventurados os limpos de coração, porque verão a Deus.", "Coração"),
        Versiculo("Jó 31:1", "Fiz aliança com os meus olhos; como, pois, os fixaria numa jovem?", "Coração"),
        Versiculo("1 João 1:9", "Se confessarmos os nossos pecados, ele é fiel e justo para nos perdoar os pecados e nos purificar de toda injustiça.", "Recomeço"),
        Versiculo("Lamentações 3:22-23", "As misericórdias do Senhor são a causa de não sermos consumidos; renovam-se cada manhã.", "Recomeço"),
        Versiculo("Isaías 41:10", "Não temas, porque eu sou contigo; não te assombres, porque eu sou o teu Deus; eu te fortaleço e te ajudo.", "Recomeço"),
        Versiculo("Mateus 6:34", "Não vos inquieteis, pois, pelo dia de amanhã; basta a cada dia o seu mal.", "Dia a dia"),
        Versiculo("Filipenses 4:13", "Tudo posso naquele que me fortalece.", "Dia a dia"),
        Versiculo("Romanos 12:2", "Transformai-vos pela renovação da vossa mente.", "Dia a dia"),
        Versiculo("Gálatas 5:16", "Andai no Espírito e jamais satisfareis à concupiscência da carne.", "Dia a dia"),
        Versiculo("Salmo 119:9", "De que maneira poderá o jovem guardar puro o seu caminho? Observando-o segundo a tua palavra.", "Dia a dia"),
        Versiculo("Salmo 119:11", "Guardo no coração as tuas palavras, para não pecar contra ti.", "Dia a dia")
    )

    val emergencia = todos.filter { it.categoria == "Emergência" }

    fun versiculoDoDia(epochDay: Long): Versiculo {
        val index = Math.floorMod(epochDay.toInt(), todos.size)
        return todos[index]
    }
}
