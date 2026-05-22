package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import com.example.ui.AuthState
import com.example.ui.ScanViewModel
import com.example.ui.components.AgmLogo
import com.example.ui.components.TerminalBanner
import com.example.ui.components.VipNoticeDialog
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberGrid
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberSecondary
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberWarning
import kotlin.math.sin

@Composable
fun LoginScreen(
    viewModel: ScanViewModel,
    modifier: Modifier = Modifier
) {
    var userIdInput by remember { mutableStateOf("") }
    val authState by viewModel.authState.collectAsState()
    val showVipNotice by viewModel.showVipNotice.collectAsState()
    val uriHandler = LocalUriHandler.current

    val infiniteTransition = rememberInfiniteTransition(label = "login_anim")
    val gridPhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "grid_flow"
    ).value

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
    ) {
        // Futuristic grid wallpaper overlay using Canvas
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 40.dp.toPx()
            val yOffset = sin(gridPhase) * 15f
            
            // Draw horizontal lines with high-tech glowing dark lines
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = CyberGrid.copy(alpha = 0.35f),
                    start = Offset(0f, y + yOffset),
                    end = Offset(size.width, y + yOffset),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }
            
            // Draw vertical lines
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = CyberGrid.copy(alpha = 0.35f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
        }

        // Main content column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // Newly added stylish AGM Logo (drawn procedurally)
            AgmLogo(modifier = Modifier.padding(bottom = 20.dp))

            // Brand banner terminal module
            TerminalBanner()

            Spacer(modifier = Modifier.height(24.dp))

            // Subtitle header console instructions
            Text(
                text = "ACCESS SYSTEM INITIALIZATION CODE",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = CyberTextSecondary,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // If login process is active / server connecting loading state
            if (authState is AuthState.LoadingServer) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberCard)
                        .border(1.5.dp, CyberPrimary, RoundedCornerShape(16.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = CyberSecondary,
                            strokeWidth = 4.dp,
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("login_progress_spinner")
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "🕒 Đang tải dữ liệu máy chủ...",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberSecondary,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "HỆ THỐNG ĐANG LIÊN KẾT DATACENTER AGM NETWORK",
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Connection input module
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberCard)
                        .border(1.dp, CyberGrid, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🆔 NHẬP ID MÁY CHỦ:",
                        fontFamily = FontFamily.Monospace,
                        color = CyberPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // TextField ID
                    OutlinedTextField(
                        value = userIdInput,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() } || it == "/stop") {
                                userIdInput = it
                            }
                        },
                        label = {
                            Text(
                                "Mã ID Người Dùng (ID) ...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = CyberTextPrimary
                        ),
                        placeholder = { Text("Ví dụ: 128901", fontFamily = FontFamily.Monospace) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = CyberGrid,
                            focusedLabelColor = CyberPrimary,
                            unfocusedLabelColor = CyberTextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("userid_input_field"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (authState is AuthState.InvalidId) {
                        Text(
                            text = (authState as AuthState.InvalidId).errorMsg,
                            fontFamily = FontFamily.Monospace,
                            color = CyberAlert,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Button QUÉT MÁY CHỦ
                    Button(
                        onClick = { viewModel.login(userIdInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberPrimary,
                            contentColor = CyberBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "QUÉT & THIẾT LẬP MÁY CHỦ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowRight,
                                contentDescription = "",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer access request authorization details from python's string references
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberWarning.copy(alpha = 0.08f))
                    .border(1.dp, CyberWarning.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Alert",
                        tint = CyberWarning,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "YÊU CẦU CẤP QUYỀN TRUY CẬP",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberWarning,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nếu ID của bạn không có trong hệ thống, xin vui lòng bấm liên hệ hỗ trợ Telegram để đăng ký máy chủ.",
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextPrimary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Clickable Telegram links mimicking python script guidance
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberPrimary.copy(alpha = 0.15f))
                                .border(0.5.dp, CyberPrimary, RoundedCornerShape(4.dp))
                                .clickable { uriHandler.openUri("https://t.me/Linh28901") }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "💬 Liên hệ: Telegram Linh28901",
                                fontFamily = FontFamily.Monospace,
                                color = CyberPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CopyRight simple string
            Text(
                text = "© 2026 AGM NETWORK. All scan signals powered by machine learning algorithms.",
                fontFamily = FontFamily.Monospace,
                color = CyberTextSecondary,
                fontSize = 9.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        }

        if (showVipNotice) {
            VipNoticeDialog(onDismiss = { viewModel.dismissVipNotice() })
        }
    }
}
