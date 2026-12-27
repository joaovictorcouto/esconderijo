package br.com.esconderijo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsconderijoColorScheme = darkColorScheme(
    primary = DouradoFosco,
    onPrimary = FundoNoite,
    primaryContainer = DouradoEscuro,
    onPrimaryContainer = TextoAreia,
    secondary = PedraBege,
    onSecondary = FundoNoite,
    secondaryContainer = SuperficieElevada,
    onSecondaryContainer = TextoAreia,
    tertiary = PortaLuz,
    onTertiary = FundoNoite,
    background = FundoNoite,
    onBackground = TextoAreia,
    surface = SuperficieCard,
    onSurface = TextoAreia,
    surfaceVariant = SuperficieElevada,
    onSurfaceVariant = TextoNevoa,
    outline = BordaSuave,
    outlineVariant = Color(0xFF283947),
    error = VinhoBorda,
    onError = VinhoTexto,
    errorContainer = VinhoDiscreto,
    onErrorContainer = VinhoTexto
)

@Composable
fun EsconderijoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsconderijoColorScheme,
        typography = EsconderijoTypography,
        content = content
    )
}
