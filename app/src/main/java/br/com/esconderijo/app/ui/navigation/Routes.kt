package br.com.esconderijo.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.ui.graphics.vector.ImageVector

sealed class TabRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Hoje : TabRoute("hoje", "Hoje", Icons.Outlined.Home)
    data object Jornada : TabRoute("jornada", "Jornada", Icons.Outlined.Timeline)
    data object Palavra : TabRoute("palavra", "Palavra", Icons.AutoMirrored.Outlined.MenuBook)
    data object Guardiao : TabRoute("guardiao", "Guardião", Icons.Outlined.PeopleOutline)

    companion object {
        val items = listOf(Hoje, Jornada, Palavra, Guardiao)
    }
}

object AppRoute {
    const val ONBOARDING = "onboarding"
    const val EMERGENCIA = "emergencia"
    const val CHECKIN = "checkin"
    const val RECAIDA = "recaida"
    const val AJUSTES = "ajustes"
    const val PROTECAO_DNS = "protecao_dns"
    const val EDITAR_PACTO = "editar_pacto"
}
