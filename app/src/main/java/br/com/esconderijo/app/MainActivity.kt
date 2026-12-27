package br.com.esconderijo.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.esconderijo.app.ui.navigation.TabRoute
import br.com.esconderijo.app.ui.theme.BordaSuave
import br.com.esconderijo.app.ui.theme.DouradoFosco
import br.com.esconderijo.app.ui.theme.EsconderijoTheme
import br.com.esconderijo.app.ui.theme.FundoNoite
import br.com.esconderijo.app.ui.theme.FundoNoiteMedio
import br.com.esconderijo.app.ui.theme.TextoNevoa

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
private fun EsconderijoShell() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = FundoNoite,
        bottomBar = {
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
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TabRoute.Hoje.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(TabRoute.Hoje.route) { PlaceholderTab("Hoje", "Salmo 91:1") }
            composable(TabRoute.Jornada.route) { PlaceholderTab("Jornada", "Sua escada e marcos") }
            composable(TabRoute.Palavra.route) { PlaceholderTab("Palavra", "Trilha de 30 dias") }
            composable(TabRoute.Guardiao.route) { PlaceholderTab("Guardião", "Pessoa de confiança") }
        }
    }
}

@Composable
private fun PlaceholderTab(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoNoite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
