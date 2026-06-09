package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UzhavanDatabase
import com.example.data.model.*
import com.example.data.repository.UzhavanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class UzhavanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UzhavanRepository

    // Base flows from Database
    val userState: StateFlow<User?>
    val allPrices: StateFlow<List<CropPrice>>
    val allBuyers: StateFlow<List<Buyer>>
    val allAlerts: StateFlow<List<MarketAlert>>
    val chatHistory: StateFlow<List<VoiceQuery>>

    // UI Input States
    var selectedCropFilter = MutableStateFlow("All")
    var buyerSearchQuery = MutableStateFlow("")

    // Onboarding Form States
    var usernameInput = MutableStateFlow("")
    var userPhoneInput = MutableStateFlow("")
    var userDistrictInput = MutableStateFlow("Theni") // Default to major agri hub
    var userRoleInput = MutableStateFlow("Farmer") // Farmer, Trader, Exporter, Transporter
    var selectedOnboardingCrops = MutableStateFlow(setOf("Cardamom", "Coconut"))
    var farmSizeInput = MutableStateFlow("2.5")
    var preferredOnboardingLang = MutableStateFlow("Tamil") // Tamil, English

    // AI Chat/Voice Animation States
    var isRecording = MutableStateFlow(false)
    var isThinking = MutableStateFlow(false)
    var lastVoiceResponseText = MutableStateFlow("")

    // Filtered lists exposed to the UI
    val filteredPrices: StateFlow<List<CropPrice>>
    val filteredBuyers: StateFlow<List<Buyer>>

    init {
        val database = UzhavanDatabase.getDatabase(application)
        repository = UzhavanRepository(database.uzhavanDao())

        // Fetch DB flows
        userState = repository.getUserFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        allPrices = repository.getAllPrices().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allBuyers = repository.getAllBuyers().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allAlerts = repository.getAllAlerts().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        chatHistory = repository.getAllQueries().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Setup filter logic
        filteredPrices = combine(allPrices, selectedCropFilter) { prices, filter ->
            if (filter == "All") {
                prices
            } else {
                prices.filter { it.cropNameEn.equals(filter, ignoreCase = true) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        filteredBuyers = combine(allBuyers, buyerSearchQuery) { buyers, query ->
            if (query.isBlank()) {
                buyers
            } else {
                buyers.filter {
                    it.nameEn.contains(query, ignoreCase = true) ||
                    it.nameTa.contains(query) ||
                    it.companyEn.contains(query, ignoreCase = true) ||
                    it.companyTa.contains(query) ||
                    it.districtEn.contains(query, ignoreCase = true) ||
                    it.districtTa.contains(query) ||
                    it.cropsRequiredEn.contains(query, ignoreCase = true) ||
                    it.cropsRequiredTa.contains(query)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initial Seed
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    // Onboarding completion
    fun registerUser() {
        val cropsStr = selectedOnboardingCrops.value.joinToString(", ")
        val user = User(
            name = usernameInput.value.ifBlank { "விவசாயி (Farmer)" },
            role = userRoleInput.value,
            district = userDistrictInput.value,
            phone = userPhoneInput.value.ifBlank { "+91 9443210987" },
            cropTypes = cropsStr,
            farmSize = farmSizeInput.value,
            preferredLanguage = preferredOnboardingLang.value
        )
        viewModelScope.launch {
            repository.saveUser(user)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    // Toggle and select languages (Tamil / English)
    fun toggleLanguage() {
        val currentUser = userState.value
        val currentLang = currentUser?.preferredLanguage ?: preferredOnboardingLang.value
        val nextLang = if (currentLang == "Tamil") "English" else "Tamil"
        viewModelScope.launch {
            if (currentUser != null) {
                repository.saveUser(currentUser.copy(preferredLanguage = nextLang))
            } else {
                preferredOnboardingLang.value = nextLang
            }
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            val currentUser = userState.value
            if (currentUser != null) {
                repository.saveUser(currentUser.copy(preferredLanguage = language))
            } else {
                preferredOnboardingLang.value = language
            }
        }
    }

    // Toggle selected crops on onboarding screen
    fun toggleOnboardingCrop(crop: String) {
        val current = selectedOnboardingCrops.value.toMutableSet()
        if (current.contains(crop)) {
            current.remove(crop)
        } else {
            current.add(crop)
        }
        selectedOnboardingCrops.value = current
    }

    // Asking Voice AI Assistant
    fun askAssistant(question: String, isTamil: Boolean = true) {
        if (question.isBlank()) return
        isThinking.value = true
        viewModelScope.launch {
            try {
                val response = repository.askGemini(question, isTamil)
                lastVoiceResponseText.value = response
            } catch (e: Exception) {
                lastVoiceResponseText.value = "மன்னிக்கவும். தகவல் பெறுவதில் சிக்கல் ஏற்பட்டது."
            } finally {
                isThinking.value = false
            }
        }
    }

    fun sendVoiceInputSimulation(cropName: String) {
        val query = when (cropName) {
            "Cardamom" -> "இன்று ஏலக்காய் விலை என்ன?"
            "Pepper" -> "மிளகு எங்கு நல்ல விலை?"
            "Coconut" -> "இன்று எந்த சந்தையில் தேவை அதிகம்?"
            "Banana" -> "செவ்வாழை மற்றும் கதலி ஏற்றுமதி தரம் என்ன?"
            else -> "இன்று சந்தை விலை நிலவரம் எப்படி உள்ளது?"
        }
        isRecording.value = true
        viewModelScope.launch {
            // Simulate voice recording wave animation for 1.2s
            kotlinx.coroutines.delay(1200)
            isRecording.value = false
            askAssistant(query, preferredOnboardingLang.value == "Tamil")
        }
    }

    fun addCustomAlert(type: String, titleEn: String, titleTa: String, descEn: String, descTa: String) {
        viewModelScope.launch {
            repository.addAlert(
                MarketAlert(
                    titleEn = titleEn,
                    titleTa = titleTa,
                    descriptionEn = descEn,
                    descriptionTa = descTa,
                    type = type
                )
            )
        }
    }

    fun markAlertAsSaved(alertId: Long) {
        viewModelScope.launch {
            repository.markAlertAsRead(alertId)
        }
    }

    // AI Market Analytics States
    var aiMarketReport = MutableStateFlow("")
    var isAnalyzing = MutableStateFlow(false)

    fun fetchMarketAnalysis(crop: String) {
        if (crop == "All" || crop.isBlank()) {
            aiMarketReport.value = ""
            return
        }
        isAnalyzing.value = true
        viewModelScope.launch {
            try {
                // Collect localized prices for this crop to feed the AI
                val cropPrices = allPrices.value.filter { it.cropNameEn.equals(crop, ignoreCase = true) }
                val priceInfo = if (cropPrices.isEmpty()) {
                    "No current prices in database."
                } else {
                    cropPrices.joinToString("\n") { 
                        "${it.districtEn}: Current price ₹${it.pricePerKg}/kg, High ₹${it.highPrice}, Low ₹${it.lowPrice}, Trend ${it.trend} (${it.changePercent}%)"
                    }
                }
                
                // Fetch analysis from Gemini
                val analysis = com.example.data.api.GeminiClient.uzhavanGeminiService.getMarketAnalysis(crop, priceInfo)
                aiMarketReport.value = analysis
            } catch (e: Exception) {
                aiMarketReport.value = "சந்தை பகுப்பாய்வை ஏற்றுவதில் சிக்கல் ஏற்பட்டது: ${e.message}"
            } finally {
                isAnalyzing.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
            lastVoiceResponseText.value = ""
        }
    }

    // --- Simulated LIVE REST API Pricing Engine ---
    val apiPricesState = MutableStateFlow<List<CropPrice>>(emptyList())
    val isApiFetching = MutableStateFlow(false)
    val apiResponseStatus = MutableStateFlow<Int?>(null)
    val apiResponseLatency = MutableStateFlow<Long?>(null)
    val apiResponseServerTime = MutableStateFlow("")

    fun fetchLivePricesFromApi() {
        isApiFetching.value = true
        viewModelScope.launch {
            try {
                val response = com.example.data.api.SimulatedMarketPriceApi.fetchLivePrices()
                apiPricesState.value = response.data
                apiResponseStatus.value = response.status
                apiResponseLatency.value = response.latencyMs
                apiResponseServerTime.value = response.serverTime
            } catch (e: Exception) {
                apiResponseStatus.value = 500
            } finally {
                isApiFetching.value = false
            }
        }
    }

    fun syncApiPricesToLocalRoom() {
        val currentFetched = apiPricesState.value
        if (currentFetched.isNotEmpty()) {
            viewModelScope.launch {
                // To keep IDs clean, we overwrite or insert directly
                repository.savePrices(currentFetched)
                addCustomAlert(
                    type = "PRICE_SPIKE",
                    titleEn = "Market database updated",
                    titleTa = "சந்தை தரவுத்தளம் புதுப்பிக்கப்பட்டது",
                    descEn = "Successfully synced the latest fetched prices from Simulated Live API.",
                    descTa = "சிமுலேட்டட் லைவ் ஏபிஐ இலிருந்து சமீபத்திய விலைகள் வெற்றிகரமாக ஒத்திசைக்கப்பட்டன."
                )
            }
        }
    }
}
