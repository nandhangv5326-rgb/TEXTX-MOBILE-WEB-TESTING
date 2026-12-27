package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ====================================================================
// TestPilot QA Official Brand Palette (Source of Truth)
// ====================================================================
// Navy #0F172A (backgrounds), deep navy #111B2E (cards),
// electric cyan #22D3EE and blue #3B82F6 (primary/accent gradient),
// white text, slate #94A3B8 for secondary text.
// Success #10B981, warning #F59E0B, error #EF4444.
// ====================================================================

val BrandNavy = Color(0xFF0F172A)           // Primary canvas background
val BrandDeepNavy = Color(0xFF111B2E)       // Cards and elevated surfaces
val BrandSurfaceSubtle = Color(0xFF1E293B)   // Inner containers & inputs
val BrandCardBorder = Color(0xFF1E293B)     // Subtle slate card border
val BrandCardBorderHighlight = Color(0xFF22D3EE).copy(alpha = 0.35f) // Cyan glow

val BrandCyan = Color(0xFF22D3EE)           // Electric cyan #22D3EE
val BrandBlue = Color(0xFF3B82F6)           // Electric blue #3B82F6
val BrandCyanSurface = Color(0xFF22D3EE).copy(alpha = 0.12f)
val BrandBlueSurface = Color(0xFF3B82F6).copy(alpha = 0.12f)

val BrandWhite = Color(0xFFFFFFFF)          // Primary text
val BrandOffWhite = Color(0xFFF8FAFC)       // Highlight text
val BrandSlate = Color(0xFF94A3B8)          // Secondary text
val BrandSlateDark = Color(0xFF64748B)      // Muted labels & borders

val BrandSuccess = Color(0xFF10B981)        // #10B981
val BrandSuccessBg = Color(0xFF10B981).copy(alpha = 0.15f)
val BrandWarning = Color(0xFFF59E0B)        // #F59E0B
val BrandWarningBg = Color(0xFFF59E0B).copy(alpha = 0.15f)
val BrandError = Color(0xFFEF4444)          // #EF4444
val BrandErrorBg = Color(0xFFEF4444).copy(alpha = 0.15f)
val BrandInfo = Color(0xFF3B82F6)
val BrandInfoBg = Color(0xFF3B82F6).copy(alpha = 0.15f)

// Gradient for primary buttons (Cyan to Blue)
val PrimaryGradientStart = BrandCyan
val PrimaryGradientEnd = BrandBlue

// ====================================================================
// Themed Mappings for Components & Backward Compatibility
// ====================================================================
val PureWhite = BrandDeepNavy
val WorkspaceBg = BrandNavy
val CardBg = BrandDeepNavy
val CardBorder = BrandCardBorder
val CardBorderSubtle = BrandCardBorder
val CardBorderHighlight = BrandCardBorderHighlight

// Primary Accent Aliases -> Cyan & Blue (replaces old pink/lavender)
val SoftPink = BrandCyan
val SoftPinkLight = BrandCyan.copy(alpha = 0.4f)
val SoftPinkDark = BrandCyan
val SoftPinkSurface = BrandCyanSurface
val SoftPinkBorder = BrandCardBorderHighlight

val LightLavender = BrandBlue
val LavenderLight = BrandBlue.copy(alpha = 0.4f)
val LavenderDark = BrandBlue
val LavenderSurface = BrandBlueSurface
val LavenderBorder = BrandBlue.copy(alpha = 0.3f)

val PinkLavenderGradientStart = BrandCyan
val PinkLavenderGradientEnd = BrandBlue

// Typography Tokens
val DarkNavy = BrandWhite
val SlateGrey = BrandSlate
val SlateMuted = BrandSlate
val SlateLight = BrandSlateDark

// Sidebar Tokens
val SidebarBg = BrandNavy
val SidebarBorder = BrandCardBorder
val SidebarItemHover = BrandCyanSurface
val SidebarItemSelected = BrandCyanSurface
val SidebarItemText = BrandWhite

// Status Tokens
val StatusSuccess = BrandSuccess
val StatusSuccessBg = BrandSuccessBg
val StatusError = BrandError
val StatusErrorBg = BrandErrorBg
val StatusWarning = BrandWarning
val StatusWarningBg = BrandWarningBg
val StatusInfo = BrandInfo
val StatusInfoBg = BrandInfoBg

// Aliases
val TextDark = BrandWhite
val TextMuted = BrandSlate
val TextLight = BrandSlateDark
val TextWhite = BrandWhite
val LightWorkspaceBg = BrandNavy
val LightCardSurface = BrandDeepNavy
val LightSurfaceSubtle = BrandSurfaceSubtle
val LightBorder = BrandCardBorder
val LightBorderSubtle = BrandCardBorder

val BluePrimary = BrandCyan
val BlueLight = BrandBlue
val BlueDark = BrandBlue
val BlueSurface = BrandCyanSurface
val BlueCyan = BrandCyan

val NavyDark = BrandNavy
val NavySidebar = BrandNavy
val NavySurface = BrandDeepNavy
val NavyBorder = BrandCardBorder
val NavyHover = BrandCyanSurface

val CyberBlack = BrandNavy
val CyberDarkObsidian = BrandDeepNavy
val CyberCardBg = BrandDeepNavy
val CyberGlassBg = BrandDeepNavy
val CyberGlassBorder = BrandCardBorderHighlight
val CyberBorderSubtle = BrandCardBorder
val CyberGoldPrimary = BrandCyan
val CyberGoldLight = BrandCyan
val CyberGoldDark = BrandCyan
val CyberGoldGlow = BrandCyanSurface
val CyberGoldSurface = BrandCyanSurface
val CyberNeonPink = BrandCyan
val CyberNeonPinkLight = BrandCyan
val CyberNeonPinkDark = BrandCyan
val CyberNeonPinkGlow = BrandCyanSurface
val CyberNeonPinkSurface = BrandCyanSurface
val CyberViolet = BrandBlue
val CyberCyan = BrandCyan
