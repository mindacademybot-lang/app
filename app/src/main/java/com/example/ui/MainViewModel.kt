package com.example.ui

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.InventoryRepository
import com.example.data.SpecialistEntity
import com.example.data.ToolEntity
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val application: Application,
    private val repository: InventoryRepository
) : AndroidViewModel(application) {

    val tools: StateFlow<List<ToolEntity>> = repository.allTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val specialists: StateFlow<List<SpecialistEntity>> = repository.allSpecialists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active scan code
    private val _scannedCode = MutableStateFlow<String?>(null)
    val scannedCode = _scannedCode.asStateFlow()

    // Scanned tools history list (to prevent rapid feedback loops and track session)
    private val _sessionScans = MutableStateFlow<List<String>>(emptyList())
    val sessionScans = _sessionScans.asStateFlow()

    // UI Toast or status messages
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage = _uiMessage.asStateFlow()

    // Cooldown tracker
    private var lastScanTime = 0L

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun clearScannedCode() {
        _scannedCode.value = null
    }

    /**
     * Process scanned QR or Barcode
     */
    fun onCodeScanned(code: String) {
        val now = System.currentTimeMillis()
        if (now - lastScanTime < 1000) {
            // Under 1000ms, ignore rapid scans to prevent spamming
            return
        }
        lastScanTime = now

        _scannedCode.value = code
        triggerBeepAndVibrate()

        // Append to local session log
        val currentScans = _sessionScans.value.toMutableList()
        currentScans.add(0, "${formatTime(now)}: $code")
        _sessionScans.value = currentScans.take(50) // Keep last 50
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    /**
     * Triggers cash register beep and short shake
     */
    fun triggerBeepAndVibrate() {
        viewModelScope.launch {
            try {
                // Play cashier beep using android.media.ToneGenerator
                val toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
                toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 120) // crisp 120ms beep
            } catch (e: Exception) {
                e.printStackTrace()
            }

            try {
                val context = application.applicationContext
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    val vibrator = vibratorManager?.defaultVibrator
                    vibrator?.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(80)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Tools logic
    fun addNewTool(qrId: String, name: String, category: String) {
        viewModelScope.launch {
            val existing = repository.getToolByQrId(qrId)
            if (existing != null) {
                _uiMessage.value = "الأداة كود $qrId موجودة بالفعل!"
                return@launch
            }
            repository.insertTool(
                ToolEntity(
                    qrId = qrId,
                    name = name,
                    category = category,
                    status = "Available"
                )
            )
            _uiMessage.value = "تمت إضافة الأداة بنجاح: $name"
        }
    }

    fun deleteTool(qrId: String) {
        viewModelScope.launch {
            repository.deleteToolByQrId(qrId)
            _uiMessage.value = "تم حذف الأداة بنجاح"
        }
    }

    fun checkoutTool(qrId: String, specialistName: String) {
        viewModelScope.launch {
            val success = repository.checkoutTool(qrId, specialistName)
            if (success) {
                _uiMessage.value = "تم إعارة الأداة بنجاح (Checkout)"
            } else {
                _uiMessage.value = "خطأ: لم يتم العثور على الأداة ذات الكود $qrId"
            }
        }
    }

    fun checkinTool(qrId: String) {
        viewModelScope.launch {
            val success = repository.checkinTool(qrId)
            if (success) {
                _uiMessage.value = "تم استلام وإرجاع الأداة بنجاح (Check-In)"
            } else {
                _uiMessage.value = "خطأ: لم يتم العثور على الأداة ذات الكود $qrId"
            }
        }
    }

    // Specialist logic
    fun addNewSpecialist(name: String) {
        viewModelScope.launch {
            repository.insertSpecialist(SpecialistEntity(name = name))
            _uiMessage.value = "تمت إضافة الموظف/المتخصص بنجاح"
        }
    }

    fun removeSpecialist(id: Int) {
        viewModelScope.launch {
            repository.deleteSpecialist(id)
            _uiMessage.value = "تم حذف الموظف بنجاح"
        }
    }

    fun clearLogHistory() {
        viewModelScope.launch {
            repository.clearTransactions()
            _uiMessage.value = "تم مسح سجل الحركات بالكامل"
        }
    }

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val application: Application,
        private val repository: InventoryRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
