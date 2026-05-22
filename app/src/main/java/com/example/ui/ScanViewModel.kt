package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ScanRecord
import com.example.data.ScanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

sealed interface AuthState {
    object Idle : AuthState
    object LoadingServer : AuthState
    data class Authorized(val userId: String) : AuthState
    data class InvalidId(val errorMsg: String) : AuthState
}

sealed interface ScanStatus {
    object Idle : ScanStatus
    data class Scanning(val secondsRemaining: Int) : ScanStatus
    data class ResultReady(val latestRecord: ScanRecord) : ScanStatus
}

class ScanViewModel(private val repository: ScanRepository) : ViewModel() {

    private val _showVipNotice = MutableStateFlow<Boolean>(true)
    val showVipNotice: StateFlow<Boolean> = _showVipNotice.asStateFlow()

    fun dismissVipNotice() {
        _showVipNotice.value = false
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _scanStatus = MutableStateFlow<ScanStatus>(ScanStatus.Idle)
    val scanStatus: StateFlow<ScanStatus> = _scanStatus.asStateFlow()

    private val _currentScanningRoom = MutableStateFlow<String>("")
    val currentScanningRoom: StateFlow<String> = _currentScanningRoom.asStateFlow()

    private val _currentScanningPercentage = MutableStateFlow<Float>(0f)
    val currentScanningPercentage: StateFlow<Float> = _currentScanningPercentage.asStateFlow()

    private val _savedRecordCount = MutableStateFlow<Int>(0)
    val savedRecordCount: StateFlow<Int> = _savedRecordCount.asStateFlow()

    // Reactive flow of historical database stats
    val allHistoryRecords: StateFlow<List<ScanRecord>> = repository.allRecordsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var scanJob: Job? = null

    private val rooms = listOf(
        "Nhà kho",
        "Phòng họp",
        "Phòng giám đốc",
        "Phòng trò chuyện",
        "Phòng giám sát",
        "Văn phòng",
        "Phòng nhân sự",
        "Phòng tài vụ"
    )

    fun login(userIdInput: String) {
        val trimmed = userIdInput.trim()
        if (trimmed == "/stop") {
            _authState.value = AuthState.Idle
            _scanStatus.value = ScanStatus.Idle
            stopActiveScan()
            return
        }

        if (trimmed.all { it.isDigit() } && trimmed.length >= 6) {
            viewModelScope.launch {
                _authState.value = AuthState.LoadingServer
                // Simulate deep system connection check (5 seconds loading bar from python script context)
                delay(4000)
                _authState.value = AuthState.Authorized(trimmed)
            }
        } else {
            _authState.value = AuthState.InvalidId("ID không hợp lệ. Vui lòng nhập ID gồm ít nhất 6 chữ số.")
        }
    }

    fun startContinuousScanning(userId: String) {
        stopActiveScan()
        scanJob = viewModelScope.launch {
            while (true) {
                // Select a dynamic random room
                val randomRoom = rooms[Random.nextInt(rooms.size)]
                _currentScanningRoom.value = randomRoom
                
                // Sweep/scan simulator decrementing from 60 seconds
                for (remainingSecs in 60 downTo 1) {
                    _scanStatus.value = ScanStatus.Scanning(remainingSecs)
                    // Synthesize continuous noise / telemetry changes for visuals:
                    _currentScanningPercentage.value = Random.nextFloat() * 100f
                    delay(1000)
                }

                // Scan Completed: Generate result and commit to Room Database
                val finalWinPct = Random.nextFloat() * 100f
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val timestampStr = sdf.format(Date())
                val recordSignature = "SIG-" + Random.nextInt(100000, 999999)

                val newRecord = ScanRecord(
                    userId = userId,
                    room = randomRoom,
                    winPercentage = finalWinPct,
                    timestamp = timestampStr,
                    rawConfigSignature = recordSignature
                )

                // Persist securely offline in room database
                repository.saveScanRecord(newRecord)
                _scanStatus.value = ScanStatus.ResultReady(newRecord)

                // Wait 4 seconds for display of success alert and then resume next telemetry sweep
                delay(4000)
            }
        }
    }

    fun stopActiveScan() {
        scanJob?.cancel()
        scanJob = null
        _scanStatus.value = ScanStatus.Idle
    }

    fun logOut() {
        stopActiveScan()
        _authState.value = AuthState.Idle
    }

    fun deleteHistoryRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun triggerSimulatedQuickScan(userId: String) {
        viewModelScope.launch {
            val randomRoom = rooms[Random.nextInt(rooms.size)]
            val finalWinPct = Random.nextFloat() * 100f
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val timestampStr = sdf.format(Date())
            val recordSignature = "SIG-" + Random.nextInt(100000, 999999)

            val fastRecord = ScanRecord(
                userId = userId,
                room = randomRoom,
                winPercentage = finalWinPct,
                timestamp = timestampStr,
                rawConfigSignature = recordSignature
            )
            repository.saveScanRecord(fastRecord)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveScan()
    }
}
