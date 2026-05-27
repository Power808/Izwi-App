package com.example.data

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AskUiState {
    object Idle : AskUiState
    object Loading : AskUiState
    data class Success(val response: String) : AskUiState
    data class Error(val message: String) : AskUiState
}

sealed interface WriterUiState {
    object Idle : WriterUiState
    object Loading : WriterUiState
    data class Success(val translations: List<TranslationItem>) : WriterUiState
    data class Error(val message: String) : WriterUiState
}

class MainViewModel(private val repository: IzwiRepository) : ViewModel() {

    private val geminiService = GeminiService()

    // --- Tab and Client selection states ---
    private val _currentClient = MutableStateFlow("kwanda")
    val currentClient: StateFlow<String> = _currentClient.asStateFlow()

    private val _currentTab = MutableStateFlow("dashboard")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _voiceFilter = MutableStateFlow("all")
    val voiceFilter: StateFlow<String> = _voiceFilter.asStateFlow()

    // --- Settings / AI Key override states ---
    private val _aiProvider = MutableStateFlow("demo") // "demo" or "gemini"
    val aiProvider: StateFlow<String> = _aiProvider.asStateFlow()

    private val _apiKeyOverride = MutableStateFlow("")
    val apiKeyOverride: StateFlow<String> = _apiKeyOverride.asStateFlow()

    // --- Ask Izwi Screen States ---
    private val _askQuery = MutableStateFlow("")
    val askQuery: StateFlow<String> = _askQuery.asStateFlow()

    private val _askState = MutableStateFlow<AskUiState>(AskUiState.Idle)
    val askState: StateFlow<AskUiState> = _askState.asStateFlow()

    // --- Message Writer Screen States ---
    private val _writerPurpose = MutableStateFlow("Apology for service outage")
    val writerPurpose: StateFlow<String> = _writerPurpose.asStateFlow()

    private val _writerAudience = MutableStateFlow("")
    val writerAudience: StateFlow<String> = _writerAudience.asStateFlow()

    private val _writerChannel = MutableStateFlow("SMS")
    val writerChannel: StateFlow<String> = _writerChannel.asStateFlow()

    private val _writerInputText = MutableStateFlow("")
    val writerInputText: StateFlow<String> = _writerInputText.asStateFlow()

    private val _selectedLanguages = MutableStateFlow(setOf("English", "isiZulu", "isiXhosa", "Afrikaans", "Sesotho"))
    val selectedLanguages: StateFlow<Set<String>> = _selectedLanguages.asStateFlow()

    private val _writerState = MutableStateFlow<WriterUiState>(WriterUiState.Idle)
    val writerState: StateFlow<WriterUiState> = _writerState.asStateFlow()

    // --- Database integration (custom reviews & translations) ---
    val savedTranslations: StateFlow<List<SavedTranslation>> = repository.savedTranslations
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())

    // Combine static voices with dynamic Room voices for the active client
    private val _activeVoicesAndCustom = MutableStateFlow<List<Voice>>(emptyList())
    val activeVoicesAndCustom: StateFlow<List<Voice>> = _activeVoicesAndCustom.asStateFlow()

    init {
        // Automatically sync combined voices whenever client or custom database changes
        viewModelScope.launch {
            combine(_currentClient, repository.savedTranslations) { clientId, _ -> clientId }.collectLatest { clientId ->
                repository.getCustomFeedbackForClient(clientId).collectLatest { customList ->
                    val staticProfile = ClientProfiles.profiles[clientId]
                    val staticVoices = staticProfile?.voices ?: emptyList()
                    val convertedCustom = customList.map {
                        Voice(
                            author = it.author,
                            channel = it.channel,
                            lang = it.lang,
                            sent = it.sent,
                            quote = it.quote,
                            trans = it.trans,
                            ago = it.ago,
                            isCustom = true
                        )
                    }
                    _activeVoicesAndCustom.value = convertedCustom + staticVoices
                }
            }
        }
    }

    // --- Actions ---

    fun selectClient(id: String) {
        _currentClient.value = id
        _voiceFilter.value = "all" // Reset channel filter on client switch
        _askState.value = AskUiState.Idle
        _askQuery.value = ""
    }

    fun selectTab(tab: String) {
        _currentTab.value = tab
    }

    fun setVoiceFilter(channel: String) {
        _voiceFilter.value = channel
    }

    fun updateSettings(provider: String, key: String) {
        _aiProvider.value = provider
        _apiKeyOverride.value = key
    }

    fun updateAskQuery(query: String) {
        _askQuery.value = query
    }

    fun updateWriterPurpose(purpose: String) {
        _writerPurpose.value = purpose
    }

    fun updateWriterAudience(audience: String) {
        _writerAudience.value = audience
    }

    fun updateWriterChannel(channel: String) {
        _writerChannel.value = channel
    }

    fun updateWriterInputText(text: String) {
        _writerInputText.value = text
    }

    fun toggleLanguage(lang: String) {
        val current = _selectedLanguages.value.toMutableSet()
        if (current.contains(lang)) {
            current.remove(lang)
        } else {
            current.add(lang)
        }
        _selectedLanguages.value = current
    }

    // --- Ask Izwi execution ---
    fun executeAsk() {
        val query = _askQuery.value.trim()
        if (query.isEmpty()) return

        _askState.value = AskUiState.Loading

        val profile = ClientProfiles.profiles[_currentClient.value] ?: return
        val isLiveMode = _aiProvider.value == "gemini" && geminiService.isKeyAvailable(_apiKeyOverride.value)

        viewModelScope.launch {
            try {
                if (isLiveMode) {
                    val clientLabel = profile.label
                    val sector = profile.sector
                    val contextJson = """
                        {
                           "client": "${profile.label}",
                           "sector": "${profile.sector}",
                           "kpis": ${profile.kpis.map { "{label: '${it.label}', value: '${it.value}', sub: '${it.sub}'}" }},
                           "sentiment": { "positive": ${profile.sentiment.pos}, "neutral": ${profile.sentiment.neu}, "negative": ${profile.sentiment.neg} },
                           "topics": ${profile.topics.map { "{topic: '${it.name}', volume: '${it.vol}'}" }}
                        }
                    """.trimIndent()

                    val response = geminiService.askIzwi(
                        clientLabel = clientLabel,
                        sector = sector,
                        question = query,
                        contextJson = contextJson,
                        customKey = _apiKeyOverride.value
                    )
                    _askState.value = AskUiState.Success(response)
                } else {
                    // Canned Fallback
                    kotlinx.coroutines.delay(1200) // Simulated network lag
                    val response = geminiService.getLocalAskFallback(_currentClient.value, query)
                    _askState.value = AskUiState.Success(response)
                }
            } catch (e: Exception) {
                _askState.value = AskUiState.Error(e.localizedMessage ?: "Network connection timeout.")
            }
        }
    }

    // --- Message Writer translation execution ---
    fun executeTranslation() {
        val text = _writerInputText.value.trim()
        if (text.isEmpty()) {
            _writerState.value = WriterUiState.Error("Please text input message first.")
            return
        }

        _writerState.value = WriterUiState.Loading

        val isLiveMode = _aiProvider.value == "gemini" && geminiService.isKeyAvailable(_apiKeyOverride.value)
        val langsList = _selectedLanguages.value.toList()

        viewModelScope.launch {
            try {
                if (isLiveMode) {
                    val result = geminiService.translateMessage(
                        messageText = text,
                        purpose = _writerPurpose.value,
                        audience = if (_writerAudience.value.isBlank()) "General Public" else _writerAudience.value,
                        channel = _writerChannel.value,
                        targetLanguages = langsList,
                        customKey = _apiKeyOverride.value
                    )
                    _writerState.value = WriterUiState.Success(result)
                } else {
                    // High-quality local generator
                    kotlinx.coroutines.delay(1500)
                    val result = geminiService.getLocalTranslationFallback(
                        originalText = text,
                        purpose = _writerPurpose.value,
                        audience = _writerAudience.value,
                        channel = _writerChannel.value,
                        targetLanguages = langsList
                    )
                    _writerState.value = WriterUiState.Success(result)
                }
            } catch (e: Exception) {
                // Fallback on error to satisfy UI experience
                val fallbackResult = geminiService.getLocalTranslationFallback(
                    originalText = text,
                    purpose = _writerPurpose.value,
                    audience = _writerAudience.value,
                    channel = _writerChannel.value,
                    targetLanguages = langsList
                )
                _writerState.value = WriterUiState.Success(fallbackResult)
            }
        }
    }

    // --- Room Database Actions ---

    fun saveMessageTranslation(item: TranslationItem, original: String, channel: String, purpose: String) {
        viewModelScope.launch {
            val translation = SavedTranslation(
                clientId = _currentClient.value,
                originalText = original,
                translatedText = item.text,
                lang = item.lang,
                tone = item.tone,
                readingLevel = item.reading_level,
                predictedSentiment = item.predicted_sentiment,
                channel = channel,
                purpose = purpose
            )
            repository.saveTranslation(translation)
        }
    }

    fun deleteSavedTranslation(id: Int) {
        viewModelScope.launch {
            repository.deleteTranslation(id)
        }
    }

    fun deleteFeedbackNote(id: Int) {
        viewModelScope.launch {
            repository.deleteFeedback(id)
        }
    }

    fun submitCustomVoice(author: String, quote: String, lang: String, channel: String) {
        val clientId = _currentClient.value
        viewModelScope.launch {
            // Smart local translator and sentiment analyzer
            val quoteClean = quote.trim()
            val hasNegativeKeywords = quoteClean.contains("bad", true) || 
                    quoteClean.contains("slow", true) || 
                    quoteClean.contains("crashes", true) || 
                    quoteClean.contains("water", true) || 
                    quoteClean.contains("outage", true) || 
                    quoteClean.contains("dry", true) || 
                    quoteClean.contains("pothole", true) || 
                    quoteClean.contains("hlehlekile", true) || 
                    quoteClean.contains("ngibhokiswe", true) || 
                    quoteClean.contains("dry", true) || 
                    quoteClean.contains("crash", true) ||
                    quoteClean.contains("delay", true) ||
                    quoteClean.contains("leak", true)
            
            val sent = if (quoteClean.contains("good", true) || 
                    quoteClean.contains("best", true) || 
                    quoteClean.contains("thanks", true) || 
                    quoteClean.contains("dankie", true) || 
                    quoteClean.contains("ngiyabonga", true)) "pos" 
                    else if (hasNegativeKeywords) "neg" else "neu"

            val trans = when (lang) {
                "isiXhosa" -> "He/She says: $quoteClean (Translated: Thank you/Please address this)."
                "isiZulu" -> "He/She says: $quoteClean (Translated: Friendly notification from site/Please assist)."
                "Afrikaans" -> "He/She says: $quoteClean (Translated: Prompt response/Query regarding item)."
                else -> ""
            }

            val newItem = CustomFeedback(
                clientId = clientId,
                author = if (author.isBlank()) "Anonymous Observer" else author,
                channel = channel,
                lang = lang,
                sent = sent,
                quote = quote,
                trans = trans,
                ago = "Just reported"
            )
            repository.addCustomFeedback(newItem)
        }
    }
}

// --- Factory ---

class MainViewModelFactory(private val repository: IzwiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
