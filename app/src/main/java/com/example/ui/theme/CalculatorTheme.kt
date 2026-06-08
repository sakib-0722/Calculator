package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class PremiumTheme(
    val name: String,
    val backgroundGradient: List<Color>,
    var isDark: Boolean,
    val scaffoldBg: Color,
    val displayBg: Color,
    val keypadBg: Color,
    
    // Buttons
    val numberBtnBg: Color,
    val numberBtnText: Color,
    
    val operatorBtnBg: Color,
    val operatorBtnText: Color,
    
    val actionBtnBg: Color, // AC, Back, Paren
    val actionBtnText: Color,
    
    val equalsBtnBg: Color,
    val equalsBtnText: Color,
    
    // Display
    val expressionColor: Color,
    val resultColor: Color,
    val glassBorderColor: Color
)

object CalculatorThemes {
    val Cyberpunk = PremiumTheme(
        name = "Cyberpunk",
        backgroundGradient = listOf(Color(0xFF0F051D), Color(0xFF240935)),
        isDark = true,
        scaffoldBg = Color(0xFF0F051D),
        displayBg = Color(0x33FFFE00), // Semi transparent custom
        keypadBg = Color(0xFF140D26),
        numberBtnBg = Color(0xFF281E43),
        numberBtnText = Color(0xFF39FF14), // Neon green text
        operatorBtnBg = Color(0xFFFF007F), // Neon magenta
        operatorBtnText = Color(0xFFFFFFFF),
        actionBtnBg = Color(0xFF00FFFF), // Cyan
        actionBtnText = Color(0xFF0F051D),
        equalsBtnBg = Color(0xFFFFE100), // Yellow
        equalsBtnText = Color(0xFF0F051D),
        expressionColor = Color(0xFF00FFFF),
        resultColor = Color(0xFFFFFE00),
        glassBorderColor = Color(0x66FF007F)
    )

    val SunsetBoulevard = PremiumTheme(
        name = "Sunset Boulevard",
        backgroundGradient = listOf(Color(0xFFFF5F6D), Color(0xFFFFC371)),
        isDark = false,
        scaffoldBg = Color(0xFFFF5F6D),
        displayBg = Color(0x22FFFFFF),
        keypadBg = Color(0x99FFFFFF),
        numberBtnBg = Color(0xCCFFFFFF),
        numberBtnText = Color(0xFF8E2DE2),
        operatorBtnBg = Color(0xFFFF5F6D),
        operatorBtnText = Color(0xFFFFFFFF),
        actionBtnBg = Color(0xFFFE8C00),
        actionBtnText = Color(0xFFFFFFFF),
        equalsBtnBg = Color(0xFF4A00E0),
        equalsBtnText = Color(0xFFFFFFFF),
        expressionColor = Color(0xFF4A00E0),
        resultColor = Color(0xFFE22D68),
        glassBorderColor = Color(0x44FFFFFF)
    )

    val NeonNight = PremiumTheme(
        name = "Neon Night",
        backgroundGradient = listOf(Color(0xFF000000), Color(0xFF0B192C)),
        isDark = true,
        scaffoldBg = Color(0xFF000000),
        displayBg = Color(0x221F3A60),
        keypadBg = Color(0xFF141E30),
        numberBtnBg = Color(0xFF1F4068),
        numberBtnText = Color(0xFFE3FDFD),
        operatorBtnBg = Color(0xFFFF007F),
        operatorBtnText = Color(0xFFFFFFFF),
        actionBtnBg = Color(0xFF00D2FC),
        actionBtnText = Color(0xFF141E30),
        equalsBtnBg = Color(0xFF00FF87),
        equalsBtnText = Color(0xFF000000),
        expressionColor = Color(0xFF00D2FC),
        resultColor = Color(0xFF00FF87),
        glassBorderColor = Color(0x4400FF87)
    )

    val FreshMint = PremiumTheme(
        name = "Fresh Mint",
        backgroundGradient = listOf(Color(0xFF11998E), Color(0xFF38EF7D)),
        isDark = true,
        scaffoldBg = Color(0xFF11998E),
        displayBg = Color(0x22055047),
        keypadBg = Color(0xAAFFFFFF),
        numberBtnBg = Color(0xE6FFFFFF),
        numberBtnText = Color(0xFF11998E),
        operatorBtnBg = Color(0xFF11998E),
        operatorBtnText = Color(0xFFFFFFFF),
        actionBtnBg = Color(0xFF1F5F5B),
        actionBtnText = Color(0xFFFFFFFF),
        equalsBtnBg = Color(0xFF1D975F),
        equalsBtnText = Color(0xFFFFFFFF),
        expressionColor = Color(0xFF1F3F3E),
        resultColor = Color(0xFF0D5233),
        glassBorderColor = Color(0x33FFFFFF)
    )

    val LavenderDream = PremiumTheme(
        name = "Lavender Dream",
        backgroundGradient = listOf(Color(0xFF8A2387), Color(0xFFE94057)),
        isDark = true,
        scaffoldBg = Color(0xFF8A2387),
        displayBg = Color(0x22FFFFFF),
        keypadBg = Color(0xCC3A1C40),
        numberBtnBg = Color(0xCC5E2E69),
        numberBtnText = Color(0xFFECC2FF),
        operatorBtnBg = Color(0xFFF27121),
        operatorBtnText = Color(0xFFFFFFFF),
        actionBtnBg = Color(0xFFE94057),
        actionBtnText = Color(0xFFFFFFFF),
        equalsBtnBg = Color(0xFFECC2FF),
        equalsBtnText = Color(0xFF3A1C40),
        expressionColor = Color(0xFFECC2FF),
        resultColor = Color(0xFFFFA5B7),
        glassBorderColor = Color(0x44FFFFFF)
    )

    val RetroTerminal = PremiumTheme(
        name = "Retro Amber",
        backgroundGradient = listOf(Color(0xFF151515), Color(0xFF0A0A0A)),
        isDark = true,
        scaffoldBg = Color(0xFF151515),
        displayBg = Color(0xFF251A00),
        keypadBg = Color(0xFF1F1500),
        numberBtnBg = Color(0xFF332200),
        numberBtnText = Color(0xFFFFB000), // Amber
        operatorBtnBg = Color(0xFF4D3300),
        operatorBtnText = Color(0xFFFFA000),
        actionBtnBg = Color(0xFF1F1500),
        actionBtnText = Color(0xFFFFB000),
        equalsBtnBg = Color(0xFFFFB000),
        equalsBtnText = Color(0xFF111111),
        expressionColor = Color(0xA1FFB000),
        resultColor = Color(0xFFFFB000),
        glassBorderColor = Color(0x99FFB000)
    )

    val allThemes = listOf(
        Cyberpunk,
        SunsetBoulevard,
        NeonNight,
        FreshMint,
        LavenderDream,
        RetroTerminal
    )
}
