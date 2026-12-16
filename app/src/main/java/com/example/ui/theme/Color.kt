package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Obsidian Arcade / Focus Studio Dark Palette
val ObsidianBg = Color(0xFF090E1A)
val ObsidianSurface = Color(0xFF111827)
val ObsidianSurfaceHigh = Color(0xFF192236)
val ObsidianSurfaceElevated = Color(0xFF212D45)
val ObsidianBorder = Color(0xFF2A3854)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

val NeonCyan = Color(0xFF06B6D4)
val NeonEmerald = Color(0xFF10B981)
val NeonAmber = Color(0xFFF59E0B)
val NeonViolet = Color(0xFF8B5CF6)
val NeonRose = Color(0xFFF43F5E)
val NeonBlue = Color(0xFF3B82F6)
val NeonLime = Color(0xFF84CC16)
val NeonOrange = Color(0xFFF97316)

val SuccessGreen = Color(0xFF22C55E)
val DangerRed = Color(0xFFEF4444)

data class SubjectColorOption(
  val id: String,
  val name: String,
  val hex: Long,
) {
  val color: Color get() = Color(hex)
}

val SubjectColorPalette =
  listOf(
    SubjectColorOption("cyan", "Ciano Neon", 0xFF06B6D4),
    SubjectColorOption("emerald", "Esmeralda", 0xFF10B981),
    SubjectColorOption("amber", "Âmbar Ouro", 0xFFF59E0B),
    SubjectColorOption("violet", "Violeta", 0xFF8B5CF6),
    SubjectColorOption("rose", "Rosa Coral", 0xFFF43F5E),
    SubjectColorOption("blue", "Azul Elétrico", 0xFF3B82F6),
    SubjectColorOption("lime", "Lima", 0xFF84CC16),
    SubjectColorOption("orange", "Laranja", 0xFFF97316),
  )
