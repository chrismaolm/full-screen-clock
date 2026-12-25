package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Centralized concentric corner radius tokens.
 * Outer card 24.dp - 8.dp padding = inner element 16.dp.
 */
object AppShapes {
    val Pill = CircleShape
    val IconContainer = RoundedCornerShape(18.dp)
    val Card = RoundedCornerShape(24.dp)
    val CardInner = RoundedCornerShape(16.dp)
    val Chip = CircleShape
    val Input = RoundedCornerShape(16.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val BottomSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val SegmentTrack = CircleShape
    val SegmentThumb = CircleShape
}

val QuietClockShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = AppShapes.CardInner,
    medium = AppShapes.Card,
    large = AppShapes.Dialog,
    extraLarge = AppShapes.BottomSheet
)
