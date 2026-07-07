package com.tsrp.bank.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tsrp.bank.viewmodel.AppLanguage
import com.tsrp.bank.viewmodel.ThemeMode
import java.util.Locale

// ── Color schemes ──────────────────────────────────────────────────────────
private val LightColors = lightColorScheme(
    primary = Navy800,
    onPrimary = Color.White,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,

    secondary = Gold500,
    onSecondary = Color.Black,
    secondaryContainer = Gold100,
    onSecondaryContainer = Navy900,

    tertiary = Navy500,
    onTertiary = Color.White,

    background = NeutralLightBg,
    onBackground = NeutralLightOnSurface,
    surface = NeutralLightSurface,
    onSurface = NeutralLightOnSurface,
    surfaceVariant = NeutralLightSurfaceVariant,
    onSurfaceVariant = NeutralLightOnSurfaceVariant,
    outline = NeutralLightOutline,

    error = ErrorLight,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Navy500,
    onPrimary = Color.White,
    primaryContainer = Navy800,
    onPrimaryContainer = NeutralDarkOnSurface,

    secondary = Gold400,
    onSecondary = Color.Black,
    secondaryContainer = Gold700,
    onSecondaryContainer = Color.White,

    tertiary = Navy500,
    onTertiary = Color.White,

    background = NeutralDarkBg,
    onBackground = NeutralDarkOnSurface,
    surface = NeutralDarkSurface,
    onSurface = NeutralDarkOnSurface,
    surfaceVariant = NeutralDarkSurfaceVariant,
    onSurfaceVariant = NeutralDarkOnSurfaceVariant,
    outline = NeutralDarkOutline,

    error = ErrorDark,
    onError = Color.Black,
)

// ── Public composable ──────────────────────────────────────────────────────
@Composable
fun TSRPBankTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    // Apply locale / RTL
    val context = LocalContext.current
    SideEffect {
        applyLocale(context, language)
    }

    val colors = if (useDark) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !useDark
                isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = TSRPBankTypography,
        shapes = TSRPBankShapes,
        content = content
    )
}

private fun applyLocale(context: android.content.Context, language: AppLanguage) {
    val tag = if (language == AppLanguage.AR) "ar" else "en"
    val locale = Locale(tag)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        config.setLayoutDirection(locale)
    }
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}