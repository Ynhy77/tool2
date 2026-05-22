package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary

@Composable
fun AgmLogo(
    modifier: Modifier = Modifier,
    mainColor: Color = Color.White,
    accentColor: Color = Color(0xFFE11D48), // Cyber Red/Crimson matching logo
    showSubtitle: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .width(240.dp)
                .height(60.dp)
        ) {
            val width = size.width
            val height = size.height
            
            val letterSpacing = 12f * density
            val letterWidth = (width - 2 * letterSpacing) / 3
            
            // ----------------- LETTER A -----------------
            val aLeft = 0f
            val aRight = letterWidth
            val aTop = 0f
            val aBottom = height
            
            // Outer geometric structure of A
            val aPath = Path().apply {
                moveTo(aLeft, aBottom)
                lineTo(aLeft + letterWidth * 0.45f, aTop)
                lineTo(aLeft + letterWidth * 0.55f, aTop)
                lineTo(aRight, aBottom)
                lineTo(aRight - letterWidth * 0.22f, aBottom)
                lineTo(aLeft + letterWidth * 0.5f, aTop + height * 0.35f)
                lineTo(aLeft + letterWidth * 0.22f, aBottom)
                close()
            }
            drawPath(aPath, color = mainColor)
            
            // Inner vibrant red neon triangle structure
            val aInnerPath = Path().apply {
                moveTo(aLeft + letterWidth * 0.32f, aBottom)
                lineTo(aLeft + letterWidth * 0.5f, aTop + height * 0.48f)
                lineTo(aLeft + letterWidth * 0.68f, aBottom)
                close()
            }
            drawPath(aInnerPath, color = accentColor)
            
            // ----------------- LETTER G -----------------
            val gLeft = letterWidth + letterSpacing
            val gRight = gLeft + letterWidth
            val gTop = 0f
            val gBottom = height
            
            // Geometric G structure
            val gPath = Path().apply {
                moveTo(gRight, gTop + height * 0.42f)
                lineTo(gLeft + letterWidth * 0.35f, gTop)
                lineTo(gLeft, gTop + height * 0.35f)
                lineTo(gLeft, gBottom - height * 0.35f)
                lineTo(gLeft + letterWidth * 0.35f, gBottom)
                lineTo(gRight, gBottom)
                lineTo(gRight, gBottom - height * 0.22f)
                lineTo(gLeft + letterWidth * 0.35f, gBottom - height * 0.22f)
                lineTo(gLeft + letterWidth * 0.22f, gBottom - height * 0.35f)
                lineTo(gLeft + letterWidth * 0.22f, gTop + height * 0.35f)
                lineTo(gLeft + letterWidth * 0.35f, gTop + height * 0.22f)
                lineTo(gRight - letterWidth * 0.15f, gTop + height * 0.22f)
                lineTo(gRight - letterWidth * 0.15f, gTop + height * 0.42f)
                close()
            }
            drawPath(gPath, color = mainColor)
            
            // Horizontal bar of G
            val gBarPath = Path().apply {
                moveTo(gLeft + letterWidth * 0.42f, gTop + height * 0.42f)
                lineTo(gRight, gTop + height * 0.42f)
                lineTo(gRight, gTop + height * 0.58f)
                lineTo(gLeft + letterWidth * 0.42f, gTop + height * 0.58f)
                close()
            }
            drawPath(gBarPath, color = mainColor)
            
            // ----------------- LETTER M -----------------
            val mLeft = gRight + letterSpacing
            val mRight = mLeft + letterWidth
            val mTop = 0f
            val mBottom = height
            
            // Left leg of M
            val mLeftLegPath = Path().apply {
                moveTo(mLeft, mBottom)
                lineTo(mLeft, mTop)
                lineTo(mLeft + letterWidth * 0.22f, mTop)
                lineTo(mLeft + letterWidth * 0.22f, mBottom)
                close()
            }
            drawPath(mLeftLegPath, color = mainColor)
            
            // Right leg of M
            val mRightLegPath = Path().apply {
                moveTo(mRight - letterWidth * 0.22f, mBottom)
                lineTo(mRight - letterWidth * 0.22f, mTop)
                lineTo(mRight, mTop)
                lineTo(mRight, mBottom)
                close()
            }
            drawPath(mRightLegPath, color = mainColor)
            
            // Center vibrant Red V-notch
            val mRedVPath = Path().apply {
                moveTo(mLeft + letterWidth * 0.15f, mTop)
                lineTo(mLeft + letterWidth * 0.5f, mTop + height * 0.58f)
                lineTo(mRight - letterWidth * 0.15f, mTop)
                lineTo(mRight - letterWidth * 0.35f, mTop)
                lineTo(mLeft + letterWidth * 0.5f, mTop + height * 0.26f)
                lineTo(mLeft + letterWidth * 0.35f, mTop)
                close()
            }
            drawPath(mRedVPath, color = accentColor)
        }
        
        if (showSubtitle) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.width(240.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Left thin line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(accentColor)
                )
                
                Text(
                    text = " T O O L ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = mainColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                
                // Right thin line
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(accentColor)
                )
            }
        }
    }
}
