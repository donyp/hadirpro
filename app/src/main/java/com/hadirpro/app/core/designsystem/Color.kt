package com.hadirpro.app.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Mode Tokens (DESIGN.md Section 2.1)
val LightPrimary = Color(0xFF2563EB)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDBEAFE)
val LightOnPrimaryContainer = Color(0xFF1E3A8A)
val LightSecondary = Color(0xFF0F172A)
val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOutline = Color(0xFFCBD5E1)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// Dark Mode Tokens (DESIGN.md Section 2.2)
val DarkPrimary = Color(0xFF60A5FA)
val DarkOnPrimary = Color(0xFF0F172A)
val DarkPrimaryContainer = Color(0xFF1E3A8A)
val DarkOnPrimaryContainer = Color(0xFFDBEAFE)
val DarkSecondary = Color(0xFFE2E8F0)
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF131C31)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkOutline = Color(0xFF334155)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

@Immutable
data class HadirProSemanticColors(
    val success: Color,
    val onSuccessContainer: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarningContainer: Color,
    val warningContainer: Color,
    val danger: Color,
    val onDangerContainer: Color,
    val dangerContainer: Color,
    val info: Color,
    val onInfoContainer: Color,
    val infoContainer: Color
)

val LightSemanticColors = HadirProSemanticColors(
    success = Color(0xFF15803D),
    onSuccessContainer = Color(0xFF14532D),
    successContainer = Color(0xFFDCFCE7),
    warning = Color(0xFFB45309),
    onWarningContainer = Color(0xFF78350F),
    warningContainer = Color(0xFFFEF3C7),
    danger = Color(0xFFB91C1C),
    onDangerContainer = Color(0xFF7F1D1D),
    dangerContainer = Color(0xFFFEE2E2),
    info = Color(0xFF0369A1),
    onInfoContainer = Color(0xFF0C4A6E),
    infoContainer = Color(0xFFE0F2FE)
)

val DarkSemanticColors = HadirProSemanticColors(
    success = Color(0xFF4ADE80),
    onSuccessContainer = Color(0xFFDCFCE7),
    successContainer = Color(0xFF14532D),
    warning = Color(0xFFFBBF24),
    onWarningContainer = Color(0xFFFEF3C7),
    warningContainer = Color(0xFF78350F),
    danger = Color(0xFFF87171),
    onDangerContainer = Color(0xFFFEE2E2),
    dangerContainer = Color(0xFF7F1D1D),
    info = Color(0xFF38BDF8),
    onInfoContainer = Color(0xFFE0F2FE),
    infoContainer = Color(0xFF0C4A6E)
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }
