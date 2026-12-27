package br.com.esconderijo.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.esconderijo.app.ui.navigation.AppRoute
import br.com.esconderijo.app.ui.navigation.TabRoute
import br.com.esconderijo.app.ui.screens.AjustesScreen
import br.com.esconderijo.app.ui.screens.CheckInScreen
import br.com.esconderijo.app.ui.screens.EditarPactoScreen
import br.com.esconderijo.app.ui.screens.EmergenciaScreen
import br.com.esconderijo.app.ui.screens.GuardiaoScreen
import br.com.esconderijo.app.ui.screens.HojeScreen
import br.com.esconderijo.app.ui.screens.JornadaScreen
import br.com.esconderijo.app.ui.screens.OnboardingScreen
import br.com.esconderijo.app.ui.screens.PalavraScreen
import br.com.esconderijo.app.ui.screens.ProtecaoDnsScreen
import br.com.esconderijo.app.ui.screens.RecaidaScreen
import br.com.esconderijo.app.ui.screens.TravaScreen
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.EsconderijoTheme
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.FundoNoiteMedio
import br.com.esconderijo.app.ui.theme.TextoNevoa
import br.com.esconderijo.app.ui.viewmodel.EsconderijoViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EsconderijoTheme {
                EsconderijoShell()
            }
        }
    }
}

@Composable
private fun EsconderijoShell(viewModel: EsconderijoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var desbloqueado by remember { mutableStateOf(false) }

    if (state.carregando) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FundoNoite),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = DouradoFosco)
        }
        return
    }

    if (state.config.travaAtiva && !desbloqueado && state.config.pinHash.isNotBlank()) {
        TravaScreen(
            config = state.config,
            onDesbloqueado = { desbloqueado = true }
        )
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = TabRoute.items.any { it.route == currentRoute }
    val rotaInicial = if (state.pacto.onboardingConcluido) TabRoute.Hoje.route else AppRoute.ONBOARDING

    Scaffold(
        containerColor = FundoNoite,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = BordaSuave.copy(alpha = 0.5f), thickness = 0.5.dp)
                    NavigationBar(
                        containerColor = FundoNoiteMedio,
                        tonalElevation = 0.dp
                    ) {
                        TabRoute.items.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DouradoFosco,
                                    selectedTextColor = DouradoFosco,
                                    unselectedIconColor = TextoNevoa,
                                    unselectedTextColor = TextoNevoa,
                                    indicatorColor = DouradoFosco.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = rotaInicial,
            modifier = Modifier.padding(padding)
        ) {
            composable(AppRoute.ONBOARDING) {
                OnboardingScreen(
                    onConcluir = { motivos, gatilhos, horarios, se, entao, gNome, gTel ->
                        viewModel.concluirOnboarding(motivos, gatilhos, horarios, se, entao, gNome, gTel) {
                            navController.navigate(TabRoute.Hoje.route) {
                                popUpTo(AppRoute.ONBOARDING) { inclusive = true }
                            }
                        }
                    },
                    onConfigurarTravaDepois = {
                        navController.navigate(AppRoute.AJUSTES)
                    }
                )
            }
            composable(TabRoute.Hoje.route) {
                HojeScreen(
                    state = state,
                    onAbrirEmergencia = { navController.navigate(AppRoute.EMERGENCIA) },
                    onAbrirCheckIn = { navController.navigate(AppRoute.CHECKIN) },
                    onAbrirAjustes = { navController.navigate(AppRoute.AJUSTES) },
                    onAbrirJornada = { navController.navigate(TabRoute.Jornada.route) },
                    onAlternarMissao = { viewModel.alternarMissao(it) }
                )
            }
            composable(TabRoute.Jornada.route) {
                JornadaScreen(state = state)
            }
            composable(TabRoute.Palavra.route) {
                PalavraScreen(
                    state = state,
                    onMarcarLido = { viewModel.marcarDevocionalLido(it) }
                )
            }
            composable(TabRoute.Guardiao.route) {
                GuardiaoScreen(
                    state = state,
                    onSalvarGuardiao = { nome, tel -> viewModel.salvarGuardiao(nome, tel) }
                )
            }
            composable(AppRoute.EMERGENCIA) {
                EmergenciaScreen(
                    state = state,
                    onVontadePassou = { duracao ->
                        viewModel.registrarEmergencia(superada = true, duracaoSegundos = duracao)
                        navController.popBackStack()
                    },
                    onHojeEuCai = {
                        navController.navigate(AppRoute.RECAIDA)
                    },
                    onVoltar = { navController.popBackStack() }
                )
            }
            composable(AppRoute.CHECKIN) {
                CheckInScreen(
                    checkInAtual = state.checkInHoje,
                    onSalvar = { v, h, s, g, n -> viewModel.salvarCheckIn(v, h, s, g, n) },
                    onHojeEuCai = { navController.navigate(AppRoute.RECAIDA) },
                    onVoltar = { navController.popBackStack() }
                )
            }
            composable(AppRoute.RECAIDA) {
                RecaidaScreen(
                    state = state,
                    onRecomecarHoje = { antes, gatilho, mudanca ->
                        viewModel.registrarRecaida(antes, gatilho, mudanca)
                        navController.navigate(TabRoute.Hoje.route) {
                            popUpTo(TabRoute.Hoje.route) { inclusive = true }
                        }
                    },
                    onVoltar = { navController.popBackStack() }
                )
            }
            composable(AppRoute.AJUSTES) {
                AjustesScreen(
                    state = state,
                    onSalvarConfig = { viewModel.salvarConfiguracao(it) },
                    onAbrirEditarPacto = { navController.navigate(AppRoute.EDITAR_PACTO) },
                    onAbrirProtecaoDns = { navController.navigate(AppRoute.PROTECAO_DNS) },
                    onVoltar = { navController.popBackStack() }
                )
            }
            composable(AppRoute.PROTECAO_DNS) {
                ProtecaoDnsScreen(onVoltar = { navController.popBackStack() })
            }
            composable(AppRoute.EDITAR_PACTO) {
                EditarPactoScreen(
                    pactoAtual = state.pacto,
                    onSalvar = { viewModel.salvarPacto(it) },
                    onVoltar = { navController.popBackStack() }
                )
            }
        }
    }
}
