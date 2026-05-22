package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberGrid
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberSecondary
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

@Composable
fun TerminalBanner(
    modifier: Modifier = Modifier,
    showMinimal: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "terminal_glow")
    
    // Border glow breathing pulse
    val pulseGlow = infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "terminal_indicator_pulse"
    ).value

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CyberCard)
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        CyberPrimary.copy(alpha = pulseGlow),
                        CyberSecondary.copy(alpha = pulseGlow)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(14.dp)
    ) {
        Column {
            // Retro tab headers simulating computer console window header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colored dot indicators
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CyberAlert)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CyberSecondary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CyberPrimary)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "agmnetwork_technology_terminal_v2.0",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = CyberTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Console line split division symbol
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CyberGrid)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!showMinimal) {
                // Monospace ASCII retro credit card block
                Text(
                    text = " AGMNETWORK TECHNOLOGY",
                    fontFamily = FontFamily.Monospace,
                    color = CyberSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Text(
                    text = "╔═══════════════════════════════════╗",
                    fontFamily = FontFamily.Monospace,
                    color = CyberPrimary.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    maxLines = 1
                )

                Text(
                    text = " ║  [ AGM TOOL ] - PREMIUM EDITION  ║",
                    fontFamily = FontFamily.Monospace,
                    color = CyberPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = " ║  🌐 TELEGRAM: T.me/agmnetworkxyz ║",
                    fontFamily = FontFamily.Monospace,
                    color = CyberTextPrimary,
                    fontSize = 11.sp
                )

                Text(
                    text = " ║  🛠️ CREATED BY: AGMNETWORKGAME   ║",
                    fontFamily = FontFamily.Monospace,
                    color = CyberTextPrimary,
                    fontSize = 11.sp
                )

                Text(
                    text = "╚═══════════════════════════════════╝",
                    fontFamily = FontFamily.Monospace,
                    color = CyberPrimary.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Console",
                        tint = CyberPrimary,
                        modifier = Modifier.height(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AGM SYSTEM ACTIVE • LICENSED TO USER",
                        fontFamily = FontFamily.Monospace,
                        color = CyberSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
