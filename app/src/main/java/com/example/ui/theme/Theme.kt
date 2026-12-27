package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class FinancialColors(
    val expense: Color,
    val expenseContainer: Color,
    val income: Color,
    val incomeContainer: Color,
    val warning: Color,
    val warningContainer: Color
)

private val LightFinancialColors = FinancialColors(
    expense = ExpenseCoral,
    expenseContainer = ExpenseCoralContainer,
    income = IncomeJade,
    incomeContainer = IncomeJadeContainer,
    warning = WarningAmber,
    warningContainer = WarningAmberContainer
)

private val DarkFinancialColors = FinancialColors(
    expense = Color(0xFFFF8A80),
    expenseContainer = Color(0xFF471B17),
    income = Color(0xFF5DD8A8),
    incomeContainer = Color(0xFF0B3B28),
    warning = Color(0xFFFCD34D),
    warningContainer = Color(0xFF452E05)
)

val LocalFinancialColors = staticCompositionLocalOf { LightFinancialColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = SaffronSecondary,
    onSecondary = OnSaffronSecondary,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = SlateTertiary,
    onTertiary = OnSlateTertiary,
    tertiaryContainer = SlateTertiaryContainer,
    onTertiaryContainer = OnSlateTertiaryContainer,
    background = IvoryBackground,
    onBackground = CharcoalOnSurface,
    surface = WarmSurface,
    onSurface = CharcoalOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFBF8),
    surfaceContainer = Color(0xFFF4F1EA),
    surfaceContainerHigh = Color(0xFFEEEAE1),
    surfaceContainerHighest = Color(0xFFE7E2D7),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = ExpenseCoralContainer,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDarkPrimary,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = OnEmeraldDarkContainer,
    secondary = SaffronDarkSecondary,
    onSecondary = OnSaffronDarkSecondary,
    secondaryContainer = SaffronDarkContainer,
    onSecondaryContainer = OnSaffronDarkContainer,
    tertiary = Color(0xFF7FD0F2),
    onTertiary = Color(0xFF003547),
    background = ForestDarkBackground,
    onBackground = ForestDarkOnSurface,
    surface = ForestDarkSurface,
    onSurface = ForestDarkOnSurface,
    surfaceVariant = ForestDarkSurfaceHigh,
    onSurfaceVariant = ForestDarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0B110E),
    surfaceContainerLow = Color(0xFF141D19),
    surfaceContainer = Color(0xFF19241F),
    surfaceContainerHigh = Color(0xFF202D27),
    surfaceContainerHighest = Color(0xFF283730),
    outline = ForestDarkOutline,
    outlineVariant = ForestDarkOutlineVariant,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4A0D0A)
)

val KharchaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KharchaBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val financialColors = if (darkTheme) DarkFinancialColors else LightFinancialColors

    CompositionLocalProvider(LocalFinancialColors provides financialColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KharchaTypography,
            shapes = KharchaShapes,
            content = content
        )
    }
}
