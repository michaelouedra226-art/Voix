package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CryptoManager
import com.example.data.VoiceCharacter
import com.example.data.VoiceData
import com.example.data.VoxPrefs
import com.example.data.api.AudioConfig
import com.example.data.api.GeminiTtsApi
import com.example.data.api.GeminiTtsRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.ResponseFormat
import com.example.data.api.SpeechConfig
import com.example.data.database.TtsDatabase
import com.example.data.database.TtsHistoryItem
import com.example.data.repository.TtsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class VoxViewModel(
    application: Application,
    private val repository: TtsRepository
) : AndroidViewModel(application) {

    // Preferences & Configuration States
    private val _apiKey = MutableStateFlow(repository.prefs.apiKey)
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _textInput = MutableStateFlow(repository.prefs.lastText)
    val textInput: StateFlow<String> = _textInput.asStateFlow()

    private val _selectedVoiceName = MutableStateFlow(repository.prefs.selectedVoice)
    val selectedVoiceName: StateFlow<String> = _selectedVoiceName.asStateFlow()

    private val _pitch = MutableStateFlow(repository.prefs.pitch)
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _speed = MutableStateFlow(repository.prefs.speed)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    private val _stylePrompt = MutableStateFlow(repository.prefs.stylePrompt)
    val stylePrompt: StateFlow<String> = _stylePrompt.asStateFlow()

    // Screen States
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationError = MutableStateFlow<String?>(null)
    val generationError: StateFlow<String?> = _generationError.asStateFlow()

    // History Flow (reactive Room update)
    val historyItems: StateFlow<List<TtsHistoryItem>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Playback States
    private var mediaPlayer: MediaPlayer? = null
    private var progressTrackerJob: Job? = null

    private val _playingItemId = MutableStateFlow<Int?>(null)
    val playingItemId: StateFlow<Int?> = _playingItemId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // 0.0f to 1.0f
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _currentPositionText = MutableStateFlow("00:00")
    val currentPositionText: StateFlow<String> = _currentPositionText.asStateFlow()

    private val _totalDurationText = MutableStateFlow("00:00")
    val totalDurationText: StateFlow<String> = _totalDurationText.asStateFlow()

    init {
        // Initialize with default state
        ensureLocalAudioFilesExist()
    }

    // Update settings in memory and persist
    fun updateApiKey(key: String) {
        _apiKey.value = key
        repository.prefs.apiKey = key
    }

    fun updateTextInput(text: String) {
        _textInput.value = text
        repository.prefs.lastText = text
    }

    fun updateSelectedVoice(voiceName: String) {
        _selectedVoiceName.value = voiceName
        repository.prefs.selectedVoice = voiceName
    }

    fun updatePitch(value: Float) {
        _pitch.value = value
        repository.prefs.pitch = value
    }

    fun updateSpeed(value: Float) {
        _speed.value = value
        repository.prefs.speed = value
    }

    fun updateStylePrompt(text: String) {
        _stylePrompt.value = text
        repository.prefs.stylePrompt = text
    }

    fun clearApiKey() {
        _apiKey.value = ""
        repository.prefs.clearApiKey()
    }

    fun clearGenerationError() {
        _generationError.value = null
    }

    // TTS Audio Generation
    fun generateSpeech() {
        val currentKey = apiKey.value.trim()
        if (currentKey.isEmpty()) {
            _generationError.value = "Clé API absente. Saisissez votre clé Gemini dans les paramètres."
            return
        }

        val textToGenerate = textInput.value.trim()
        if (textToGenerate.isEmpty()) {
            _generationError.value = "Le texte de saisie ne peut pas être vide."
            return
        }

        if (textToGenerate.length > 5000) {
            _generationError.value = "Texte trop long (maximum 5000 caractères)."
            return
        }

        _isGenerating.value = true
        _generationError.value = null

        viewModelScope.launch {
            try {
                // Incorporate style prompt into dynamic inputs if requested, but keep tags literal
                // According to the endpoint schema, we can send text directly
                val requestInput = textToGenerate

                val speechConfig = listOf(SpeechConfig(voice = _selectedVoiceName.value))
                val audioConfig = AudioConfig(pitch = _pitch.value, speed = _speed.value)
                val request = GeminiTtsRequest(
                    input = requestInput,
                    generation_config = GenerationConfig(
                        speech_config = speechConfig,
                        audio_config = audioConfig
                    )
                )

                val response = withContext(Dispatchers.IO) {
                    GeminiTtsApi.service.generateSpeech(
                        apiKey = currentKey,
                        request = request
                    )
                }

                val base64Audio = response.getAudioBase64()
                if (base64Audio.isNullOrEmpty()) {
                    throw IOException("Réponse API invalide : aucun contenu audio reçu.")
                }

                // Process Audio (Decode Base64 PCM -> Add 44-byte WAV header -> Save File)
                val pcmBytes = Base64.decode(base64Audio, Base64.DEFAULT)
                val wavBytes = addWavHeader(pcmBytes, sampleRate = 24000)

                // Calculate exact duration mathematically (24kHz, 16-bit Mono = 48000 bytes/sec)
                val dataSize = pcmBytes.size
                val durationMs = (dataSize.toLong() * 1000L) / 48000L

                // Save WAV to app private internal storage
                val filename = "tts_${System.currentTimeMillis()}.wav"
                val file = File(getApplication<Application>().filesDir, filename)
                withContext(Dispatchers.IO) {
                    FileOutputStream(file).use { fos ->
                        fos.write(wavBytes)
                    }
                }

                // Insert into Room history
                val voiceChar = VoiceData.voices.find { it.name == _selectedVoiceName.value }
                    ?: VoiceCharacter(_selectedVoiceName.value, "Neutre", "Voix personnalisée")

                val historyItem = TtsHistoryItem(
                    text = textToGenerate,
                    voiceName = _selectedVoiceName.value,
                    voiceGender = voiceChar.gender,
                    pitch = _pitch.value,
                    speed = _speed.value,
                    filePath = file.absolutePath,
                    durationMs = durationMs
                )

                repository.insertHistoryItem(historyItem)

                _isGenerating.value = false
            } catch (e: retrofit2.HttpException) {
                e.printStackTrace()
                val message = when (e.code()) {
                    400 -> "Erreur 400 : Paramètres de requête incorrects ou incompatibles."
                    401, 403 -> "Clé API incorrecte ou non autorisée. Vérifiez votre clé Gemini."
                    429 -> "Quota d'API dépassé. Veuillez patienter avant de réessayer."
                    else -> "Erreur API (${e.code()}) : ${e.message()}"
                }
                _generationError.value = message
                _isGenerating.value = false
            } catch (e: Exception) {
                e.printStackTrace()
                _generationError.value = "Une erreur est survenue : ${e.localizedMessage ?: "Veuillez vérifier votre connexion."}"
                _isGenerating.value = false
            }
        }
    }

    // Delete history item
    fun deleteHistoryItem(item: TtsHistoryItem) {
        viewModelScope.launch {
            // Stop if playing
            if (_playingItemId.value == item.id) {
                stopAudio()
            }
            // Delete local file
            val file = File(item.filePath)
            if (file.exists()) {
                file.delete()
            }
            // Delete database record
            repository.delete(item)
        }
    }

    // Clear all history
    fun clearAllHistory() {
        viewModelScope.launch {
            stopAudio()
            val items = historyItems.value
            withContext(Dispatchers.IO) {
                items.forEach { item ->
                    val file = File(item.filePath)
                    if (file.exists()) file.delete()
                }
            }
            repository.clearHistory()
        }
    }

    // Media Player Control
    fun togglePlayPause(item: TtsHistoryItem) {
        if (_playingItemId.value == item.id) {
            if (_isPlaying.value) {
                pauseAudio()
            } else {
                resumeAudio()
            }
        } else {
            playAudio(item)
        }
    }

    private fun playAudio(item: TtsHistoryItem) {
        stopAudio()

        val file = File(item.filePath)
        if (!file.exists()) {
            _generationError.value = "Le fichier audio n'existe plus localement."
            return
        }

        try {
            _playingItemId.value = item.id
            _totalDurationText.value = formatMs(item.durationMs)

            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    handlePlaybackCompletion()
                }
                start()
            }
            _isPlaying.value = true
            startProgressTracker()
        } catch (e: Exception) {
            e.printStackTrace()
            _generationError.value = "Impossible de lire l'audio : ${e.message}"
            stopAudio()
        }
    }

    private fun pauseAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isPlaying.value = false
            }
        }
    }

    private fun resumeAudio() {
        mediaPlayer?.let {
            it.start()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    fun seekTo(progressPercent: Float) {
        mediaPlayer?.let { player ->
            val duration = player.duration
            if (duration > 0) {
                val seekPosition = (duration * progressPercent).toInt()
                player.seekTo(seekPosition)
                _playbackProgress.value = progressPercent
                _currentPositionText.value = formatMs(seekPosition.toLong())
            }
        }
    }

    fun stopAudio() {
        progressTrackerJob?.cancel()
        progressTrackerJob = null
        
        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {}
            it.release()
        }
        mediaPlayer = null
        _isPlaying.value = false
        _playingItemId.value = null
        _playbackProgress.value = 0f
        _currentPositionText.value = "00:00"
    }

    private fun handlePlaybackCompletion() {
        _isPlaying.value = false
        _playbackProgress.value = 1.0f
        _playingItemId.value = null
        progressTrackerJob?.cancel()
        _currentPositionText.value = _totalDurationText.value
    }

    private fun startProgressTracker() {
        progressTrackerJob?.cancel()
        progressTrackerJob = viewModelScope.launch {
            while (_isPlaying.value) {
                mediaPlayer?.let { player ->
                    try {
                        val current = player.currentPosition
                        val duration = player.duration
                        if (duration > 0) {
                            _playbackProgress.value = current.toFloat() / duration.toFloat()
                            _currentPositionText.value = formatMs(current.toLong())
                        }
                    } catch (e: Exception) {}
                }
                delay(100)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }

    // Helper functions
    private fun formatMs(ms: Long): String {
        val totalSecs = ms / 1000
        val mins = totalSecs / 60
        val secs = totalSecs % 60
        return String.format("%02d:%02d", mins, secs)
    }

    private fun addWavHeader(pcmBytes: ByteArray, sampleRate: Int = 24000, bitsPerSample: Int = 16, channels: Int = 1): ByteArray {
        val totalSize = 36 + pcmBytes.size
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8

        val header = ByteArray(44)
        // RIFF header
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        
        header[4] = (totalSize and 0xff).toByte()
        header[5] = ((totalSize shr 8) and 0xff).toByte()
        header[6] = ((totalSize shr 16) and 0xff).toByte()
        header[7] = ((totalSize shr 24) and 0xff).toByte()
        
        // WAVE format
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        
        // fmt subchunk
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        
        // Subchunk1Size (16 for PCM)
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        
        // AudioFormat: 1 for PCM
        header[20] = 1
        header[21] = 0
        
        // NumChannels: Mono (1)
        header[22] = channels.toByte()
        header[23] = 0
        
        // SampleRate: 24000
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        
        // ByteRate
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        
        // BlockAlign
        header[32] = blockAlign.toByte()
        header[33] = 0
        
        // BitsPerSample: 16
        header[34] = bitsPerSample.toByte()
        header[35] = 0
        
        // data subchunk
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        
        // Subchunk2Size (data size)
        val dataSize = pcmBytes.size
        header[40] = (dataSize and 0xff).toByte()
        header[41] = ((dataSize shr 8) and 0xff).toByte()
        header[42] = ((dataSize shr 16) and 0xff).toByte()
        header[43] = ((dataSize shr 24) and 0xff).toByte()

        return header + pcmBytes
    }

    private fun ensureLocalAudioFilesExist() {
        // Quick housekeeping: verify history references exist in files, otherwise clean them up
        viewModelScope.launch(Dispatchers.IO) {
            val items = repository.allHistory.stateIn(viewModelScope).value
            items.forEach { item ->
                val f = File(item.filePath)
                if (!f.exists()) {
                    repository.delete(item)
                }
            }
        }
    }
}

class VoxViewModelFactory(
    private val application: Application,
    private val repository: TtsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoxViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VoxViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
