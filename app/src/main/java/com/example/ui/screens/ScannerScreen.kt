package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import android.content.Intent
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.AgmLogo
import com.example.ui.components.VipNoticeDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScanRecord
import com.example.ui.ScanStatus
import com.example.ui.ScanViewModel
import com.example.ui.components.SonarRadarCanvas
import com.example.ui.theme.CyberAlert
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberGrid
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberSecondary
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberWarning

@Composable
fun ScannerScreen(
    userId: String,
    viewModel: ScanViewModel,
    modifier: Modifier = Modifier
) {
    val scanStatus by viewModel.scanStatus.collectAsState()
    val historyLogs by viewModel.allHistoryRecords.collectAsState()
    val showVipNotice by viewModel.showVipNotice.collectAsState()
    val context = LocalContext.current
    
    val currentRoom by viewModel.currentScanningRoom.collectAsState()
    val interimPercent by viewModel.currentScanningPercentage.collectAsState()

    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Start auto scanning on layout entering
    LaunchedEffect(userId) {
        viewModel.startContinuousScanning(userId)
    }

    // Helper color generator based on Success rating
    fun getRatingColor(percentage: Float): Color {
        return when {
            percentage >= 75f -> CyberSecondary // Bright neon green
            percentage >= 40f -> CyberWarning   // Bright yellow
            else -> CyberAlert                 // Alert red
        }
    }

    // Helper text description for success status
    fun getRatingText(percentage: Float): String {
        return when {
            percentage >= 75f -> "TỐT / HIGH SUCCESS"
            percentage >= 40f -> "ỔN ĐỊNH / NORMAL"
            else -> "NGUY HIỂM / LOW CHANCE"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
        // Sophisticated Dark Header / App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stylish Icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberPrimary.copy(alpha = 0.1f))
                        .border(1.dp, CyberPrimary.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberPrimary,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Column {
                    Text(
                        text = "AGM NETWORK",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "TECHNOLOGY SOLUTIONS",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextSecondary,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Server Live Status Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(CyberSecondary.copy(alpha = 0.12f))
                    .border(1.dp, CyberSecondary.copy(alpha = 0.2f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Pulsing dot
                val infiniteTransition = rememberInfiniteTransition(label = "pulse_live")
                val dotAlpha = infiniteTransition.animateFloat(
                    initialValue = 0.4f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "live_dot_alpha"
                ).value

                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(CyberSecondary.copy(alpha = dotAlpha))
                )

                Text(
                    text = "SERVER LIVE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Stylized AGM logo display on ScannerScreen
        AgmLogo(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            showSubtitle = false
        )

        // Active Operator layout strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberCard.copy(alpha = 0.4f))
                .border(1.dp, CyberGrid, RoundedCornerShape(14.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ACTIVE OPERATOR",
                    fontSize = 8.sp,
                    color = CyberTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "ID: $userId",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "STATUS",
                        fontSize = 8.sp,
                        color = CyberTextSecondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Authorized Access",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberTextPrimary
                    )
                }

                IconButton(
                    onClick = { viewModel.logOut() },
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberAlert.copy(alpha = 0.08f))
                        .border(1.dp, CyberAlert.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .size(32.dp)
                        .testTag("logout_icon_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Log Out",
                        tint = CyberAlert,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large high-impact layout divider for radar module
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CyberCard)
                .border(1.dp, CyberGrid, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            val pulsingIsActive = when (scanStatus) {
                is ScanStatus.Scanning -> true
                else -> false
            }
            // Continuous Radar sweeping Canvas layer
            SonarRadarCanvas(isScanning = pulsingIsActive)

            // Overlaid telemetry visual markers
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SYS_RADAR: CONNECTED",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = CyberSecondary.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "FREQ: 2.45 GHz",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = CyberPrimary.copy(alpha = 0.7f)
                    )
                }

                // If currently scanning countdown, display inside radar overlay
                when (val statusObj = scanStatus) {
                    is ScanStatus.Scanning -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "⏳ ĐANG QUÉT: ${statusObj.secondsRemaining}s",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = CyberPrimary,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "PHÒNG: $currentRoom",
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    is ScanStatus.ResultReady -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberSecondary.copy(alpha = 0.15f))
                                .border(1.dp, CyberSecondary, RoundedCornerShape(8.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "🎉 KẾT QUẢ ĐÃ SẴN SÀNG!",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    else -> {}
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "AZIMUTH: 312°",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = CyberTextSecondary
                    )
                    Text(
                        text = "RANGE: AUTO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Result Board Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("scan_result_board_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberCard),
            border = borderStroke(scanStatus)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                when (val statusObj = scanStatus) {
                    is ScanStatus.Scanning -> {
                        Text(
                            text = "🔄 ĐANG LIÊN KẾT TÍN HIỆU...",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberPrimary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Phòng 🌐: $currentRoom",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                color = CyberTextPrimary
                            )
                            Text(
                                text = "Tỷ lệ: ${interimPercent.toString().take(5)}%",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                color = CyberTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            color = CyberPrimary,
                            trackColor = CyberGrid,
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }

                    is ScanStatus.ResultReady -> {
                        val record = statusObj.latestRecord
                        val pctColor = getRatingColor(record.winPercentage)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "📊 KẾT QUẢ QUÉT:",
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Phòng 🌐: ${record.room}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberTextPrimary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${record.winPercentage.toString().take(5)}%",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = pctColor
                                )
                                Text(
                                    text = getRatingText(record.winPercentage),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pctColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "🕒 Thời gian: ${record.timestamp}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = CyberTextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val shareText = "🌐 AGM NETWORK TECHNOLOGY\n" +
                                        "📌 Phòng phân tích: ${record.room}\n" +
                                        "📊 Tỷ lệ thành công: ${String.format("%.2f", record.winPercentage)}% (${getRatingText(record.winPercentage)})\n" +
                                        "🕒 Thời gian: ${record.timestamp}\n" +
                                        "🛡️ Chữ ký: ${record.rawConfigSignature}\n" +
                                        "--- Cung cấp bởi AGM Tool VIP ---"
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Chia sẻ kết quả")
                                    context.startActivity(shareIntent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary, contentColor = CyberBg),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(30.dp).testTag("share_active_result_button"),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CHIA SẺ KẾT QUẢ",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "MÁY QUÉT ĐANG CHỜ PHÂN TÍCH",
                            fontFamily = FontFamily.Monospace,
                            color = CyberTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // System Logs block matching Sophisticated Dark design
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(102.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(1.dp, CyberGrid, RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "[SYSTEM LOGS - SYNCED]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextSecondary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "> ID $userId GRANTED ACCESS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = CyberSecondary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Text(
                        text = "> INITIALIZING SERVER DATA... DONE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = CyberPrimary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val scanningText = when (val statusObj = scanStatus) {
                        is ScanStatus.Scanning -> "> ANALYZING ROOM: ${currentRoom.uppercase()} [SCANNING - ${interimPercent.toInt()}%]"
                        is ScanStatus.ResultReady -> "> ANALYZING ROOM: ${statusObj.latestRecord.room.uppercase()} [SUCCESS]"
                        else -> {
                            val lastRoom = historyLogs.firstOrNull()?.room?.uppercase() ?: "NONE"
                            "> ANALYZING ROOM: $lastRoom [IDLE]"
                        }
                    }
                    Text(
                        text = scanningText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (scanStatus is ScanStatus.Scanning) CyberWarning else CyberTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "v. AGM_2.0_KT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = CyberTextSecondary
                    )
                    Text(
                        text = if (historyLogs.isNotEmpty()) historyLogs.first().timestamp else "2026-05-22 15:58:19",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        color = CyberTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // History list & statistics metrics panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📁 LỊCH SỬ TÍN HIỆU (${historyLogs.size})",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = CyberTextPrimary,
                fontWeight = FontWeight.Bold
            )

            if (historyLogs.isNotEmpty()) {
                Text(
                    text = "XÓA LỊCH SỬ",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = CyberAlert,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { showClearConfirmDialog = true }
                        .padding(4.dp)
                        .testTag("clear_history_trigger_label")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Fast manual bypass and statistics summary grid mapping Room DB
        if (historyLogs.isNotEmpty()) {
            val avgSuccess = historyLogs.map { it.winPercentage }.average().toFloat()
            val peakSuccess = historyLogs.maxOfOrNull { it.winPercentage } ?: 0f

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Average Scan Weight Column Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCard)
                        .border(0.5.dp, CyberGrid, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("T.Bình Quốc Tế", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = CyberTextSecondary)
                        Text("${avgSuccess.toString().take(5)}%", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = getRatingColor(avgSuccess))
                    }
                }

                // Peak Metric Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCard)
                        .border(0.5.dp, CyberGrid, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("Tỉ lệ Cao Nhất", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = CyberTextSecondary)
                        Text("${peakSuccess.toString().take(5)}%", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = getRatingColor(peakSuccess))
                    }
                }
            }
        }

        // Lazy lists rendering sqlite scans
        if (historyLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberCard)
                    .border(0.5.dp, CyberGrid, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Empty",
                        tint = CyberPrimary.copy(alpha = 0.5f),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Chưa có dữ liệu lịch sử quét.\nKết quả tự động sẽ lưu tại đây.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = CyberTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("scans_lazy_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(historyLogs, key = { it.id }) { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CyberCard)
                            .border(0.5.dp, CyberGrid, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(getRatingColor(log.winPercentage))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = log.room,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Thời gian: ${log.timestamp}",
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextSecondary,
                                fontSize = 10.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${log.winPercentage.toString().take(5)}%",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = getRatingColor(log.winPercentage)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    val shareText = "🌐 AGM NETWORK TECHNOLOGY\n" +
                                        "📌 Phòng phân tích: ${log.room}\n" +
                                        "📊 Tỷ lệ thành công: ${String.format("%.2f", log.winPercentage)}% (${getRatingText(log.winPercentage)})\n" +
                                        "🕒 Thời gian: ${log.timestamp}\n" +
                                        "🛡️ Chữ ký: ${log.rawConfigSignature}\n" +
                                        "--- Cung cấp bởi AGM Tool VIP ---"
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Chia sẻ kết quả")
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("share_log_${log.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share Row",
                                    tint = CyberPrimary.copy(alpha = 0.8f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { viewModel.deleteHistoryRecord(log.id) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("delete_log_${log.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Row",
                                    tint = CyberAlert.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom manual trigger action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.triggerSimulatedQuickScan(userId) },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = CyberPrimary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("manual_quick_scan_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "QUÉT KHẨN CẤP",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Confirmation dialog overlay
    if (showClearConfirmDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showClearConfirmDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CyberBg)
                    .border(1.dp, CyberAlert, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = CyberAlert,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "XÓA TOÀN BỘ LỊCH SỬ?",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CyberAlert,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "VUI LÒNG XÁC NHẬN: Hành động xóa toàn bộ cơ sở dữ liệu lịch sử quét AGM Network hoàn toàn không thể khôi phục.",
                        fontFamily = FontFamily.Monospace,
                        color = CyberTextPrimary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { showClearConfirmDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGrid),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("HỦY BỎ", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = CyberTextPrimary)
                        }
                        Button(
                            onClick = {
                                viewModel.clearAllHistory()
                                showClearConfirmDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberAlert),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).testTag("confirm_clear_database_button")
                        ) {
                            Text("DỌN DẸP", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }

    }

    if (showVipNotice) {
        VipNoticeDialog(onDismiss = { viewModel.dismissVipNotice() })
    }
}
}

// Border color changer according to scan status
@Composable
private fun borderStroke(status: ScanStatus): androidx.compose.foundation.BorderStroke {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_border")
    val alphaColor = infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_trigger"
    ).value

    return when (status) {
        is ScanStatus.Scanning -> androidx.compose.foundation.BorderStroke(1.dp, CyberPrimary.copy(alpha = alphaColor))
        is ScanStatus.ResultReady -> androidx.compose.foundation.BorderStroke(1.5.dp, CyberSecondary)
        else -> androidx.compose.foundation.BorderStroke(1.dp, CyberGrid)
    }
}
