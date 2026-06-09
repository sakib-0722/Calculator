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
    val iOSGlassmorphism = PremiumTheme(
        name = "iOS Glassmorphism",
        // Dark gradient similar to iOS Control Center (dark navy to deep purple)
        backgroundGradient = listOf(
            Color(0xFF030712), // Very dark slate/navy
            Color(0xFF0D0E1F), // Deep space navy
            Color(0xFF1E112A)  // Dark violet accent
        ),
        isDark = true,
        scaffoldBg = Color(0xFF030712),
        displayBg = Color(0x1AFFFFFF), // Semi-transparent white (alpha ~0.1)
        keypadBg = Color(0x12FFFFFF),  // Semi-transparent overlay (alpha ~0.07)
        
        numberBtnBg = Color(0x1AFFFFFF),   // frosted white glass (alpha 0.1)
        numberBtnText = Color(0xFFFFFFFF),  // Pure white text
        
        operatorBtnBg = Color(0x40FFFFFF), // slightly higher opacity (alpha 0.25)
        operatorBtnText = Color(0xFFFFFFFF),
        
        actionBtnBg = Color(0x2BFFFFFF),   // aux action glass (alpha 0.17)
        actionBtnText = Color(0xFFFFFFFF),
        
        equalsBtnBg = Color(0x59FFFFFF),   // most opaque white glass (alpha 0.35)
        equalsBtnText = Color(0xFFFFFFFF),
        
        expressionColor = Color(0xFFFFFFFF), // Pure white
        resultColor = Color(0xFFFFFFFF),     // Pure white
        glassBorderColor = Color(0x33FFFFFF)  // subtle white border (alpha ~0.2)
    )

    val allThemes = listOf(
        iOSGlassmorphism
    )
}
