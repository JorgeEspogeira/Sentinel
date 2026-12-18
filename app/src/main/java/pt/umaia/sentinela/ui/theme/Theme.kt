package pt.umaia.sentinela.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AzulClaro,
    onPrimary = Color(0xFF0B2239),
    primaryContainer = AzulProfundo,
    onPrimaryContainer = AzulSuave,
    secondary = CinzaClaro,
    onSecondary = Color(0xFF0F1720),
    secondaryContainer = AzulProfundo,       // fundo do filtro escolhido
    onSecondaryContainer = AzulSuave,
    tertiary = CinzaClaro,
    background = FundoEscuro,
    onBackground = Color(0xFFE6EDF3),
    surface = FundoEscuro,
    onSurface = Color(0xFFE6EDF3),
    onSurfaceVariant = CinzaClaro,
    surfaceContainerHighest = CartaoEscuro   // cor de fundo dos Card
)

private val LightColorScheme = lightColorScheme(
    primary = AzulEscuro,
    secondary = CinzaAzulado,
    tertiary = CinzaAzulado,
    background = Color(0xFFF9FAFB),
    surface = Color(0xFFF9FAFB),
    surfaceContainerHighest = CartaoClaro,   // cor de fundo dos Card
    primaryContainer = AzulSuave,            // fundo do botão redondo "+"
    onPrimaryContainer = AzulEscuro,         // cor do "+"
    secondaryContainer = AzulSuave,          // fundo do filtro escolhido
    onSecondaryContainer = AzulEscuro        // texto do filtro escolhido
)

// Cantos arredondados usados em toda a app
private val FormasSentinela = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SentinelaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),   // segue o modo claro/escuro do telemóvel
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = FormasSentinela
    ) {
        // Surface pinta o fundo e define a cor do texto (clara no modo escuro, escura no claro)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}
