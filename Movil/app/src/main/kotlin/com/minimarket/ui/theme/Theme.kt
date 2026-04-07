package com.minimarket.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// =============================================
// THEME - Colores del minimarket
// Patrón simple del .md: MaterialTheme wrapper
// =============================================

// Colores principales del minimarket
val VerdePrimario = Color(0xFF2E7D32)
val VerdeClaro    = Color(0xFF66BB6A)
val NaranjaAcento = Color(0xFFFF8F00)
val Blanco        = Color(0xFFFFFFFF)
val GrisClaro     = Color(0xFFF5F5F5)

// Esquema de colores claro
private val EsquemaClaro = lightColorScheme(
    primary          = VerdePrimario,
    onPrimary        = Blanco,
    secondary        = VerdeClaro,
    onSecondary      = Blanco,
    tertiary         = NaranjaAcento,
    background       = GrisClaro,
    surface          = Blanco,
    onBackground     = Color(0xFF1C1B1F),
    onSurface        = Color(0xFF1C1B1F)
)

// Función que aplica el tema - patrón del .md: envuelve todo en MaterialTheme
@Composable
fun MiniMarketTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        content     = content
    )
}
