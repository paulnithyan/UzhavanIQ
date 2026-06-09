package com.example.data.repository

import com.example.data.local.UzhavanDao
import com.example.data.model.*
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
class UzhavanRepository(private val uzhavanDao: UzhavanDao) {

    // User Profile Actions
    fun getUserFlow(): Flow<User?> = uzhavanDao.getUserFlow()
    suspend fun getUserSync(): User? = uzhavanDao.getUserSync()
    suspend fun saveUser(user: User) = uzhavanDao.insertUser(user)
    suspend fun logout() {
        uzhavanDao.clearUser()
        uzhavanDao.clearQueries()
    }

    // Prices Actions
    fun getAllPrices(): Flow<List<CropPrice>> = uzhavanDao.getAllPrices()
    fun getPricesForCrop(cropName: String): Flow<List<CropPrice>> = uzhavanDao.getPricesForCrop(cropName)
    fun getDistinctCrops(): Flow<List<String>> = uzhavanDao.getDistinctCrops()
    suspend fun savePrices(prices: List<CropPrice>) = uzhavanDao.insertPrices(prices)

    // Buyers Actions
    fun getAllBuyers(): Flow<List<Buyer>> = uzhavanDao.getAllBuyers()
    fun searchBuyers(query: String): Flow<List<Buyer>> = uzhavanDao.searchBuyers("%$query%")
    suspend fun saveBuyers(buyers: List<Buyer>) = uzhavanDao.insertBuyers(buyers)

    // Alerts Actions
    fun getAllAlerts(): Flow<List<MarketAlert>> = uzhavanDao.getAllAlerts()
    suspend fun addAlert(alert: MarketAlert) = uzhavanDao.insertAlert(alert)
    suspend fun markAlertAsRead(alertId: Long) = uzhavanDao.markAlertRead(alertId)

    // Voice Chats Actions
    fun getAllQueries(): Flow<List<VoiceQuery>> = uzhavanDao.getAllQueries()
    suspend fun askGemini(question: String, isTamil: Boolean): String {
        val systemPrompt = """
            You are 'Uzhavan IQ Voice Assistant', a friendly, highly intelligent agricultural expert assisting farmers and traders in Tamil Nadu.
            Respond strictly in clean, polite, easy-to-read Tamil language (using English names in Tamil script if necessary).
            Keep statements short, practical, and highly direct to the farmer's queries.
            If asked about market prices, mention relevant trading districts (like Theni, Bodinayakanur, Kangeyam, Ottanchathiram, Pollachi, Trichy).
            Focus on agricultural crops like Cardamom (ஏலக்காய்), Pepper (மிளகு), Coconut (தேங்காய்), and Banana (வாழைப்பழம்).
        """.trimIndent()

        val answer = GeminiClient.getGeminiResponse(question, systemPrompt)
        
        val record = VoiceQuery(
            query = question,
            reply = answer,
            isTamil = isTamil
        )
        uzhavanDao.insertQuery(record)
        return answer
    }

    suspend fun clearChatHistory() = uzhavanDao.clearQueries()

    // Database Seeder - Runs only once if the database is blank
    suspend fun checkAndSeedDatabase() {
        val existingCrops = uzhavanDao.getDistinctCrops().firstOrNull()
        if (existingCrops.isNullOrEmpty()) {
            seedCropPrices()
            seedBuyers()
            seedAlerts()
        }
    }

    private suspend fun seedCropPrices() {
        val prices = listOf(
            // Cardamom
            CropPrice(
                cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்",
                districtEn = "Theni (Bodi)", districtTa = "தேனி (போடி)",
                pricePerKg = 2150.0, highPrice = 2300.0, lowPrice = 1950.0,
                date = "2026-05-29", trend = "UP", changePercent = 3.5
            ),
            CropPrice(
                cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்",
                districtEn = "Dindigul", districtTa = "திண்டுக்கல்",
                pricePerKg = 2050.0, highPrice = 2150.0, lowPrice = 1900.0,
                date = "2026-05-29", trend = "STABLE", changePercent = 0.0
            ),
            CropPrice(
                cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்",
                districtEn = "Coimbatore", districtTa = "கோயம்புத்தூர்",
                pricePerKg = 2200.0, highPrice = 2400.0, lowPrice = 2000.0,
                date = "2026-05-29", trend = "UP", changePercent = 4.2
            ),

            // Pepper
            CropPrice(
                cropNameEn = "Pepper", cropNameTa = "மிளகு",
                districtEn = "Nilgiris", districtTa = "நீலகிரி",
                pricePerKg = 720.0, highPrice = 750.0, lowPrice = 690.0,
                date = "2026-05-29", trend = "UP", changePercent = 2.1
            ),
            CropPrice(
                cropNameEn = "Pepper", cropNameTa = "மிளகு",
                districtEn = "Theni (Cumbum)", districtTa = "தேனி (கம்பம்)",
                pricePerKg = 690.0, highPrice = 710.0, lowPrice = 660.0,
                date = "2026-05-29", trend = "STABLE", changePercent = -0.5
            ),
            CropPrice(
                cropNameEn = "Pepper", cropNameTa = "மிளகு",
                districtEn = "Kanyakumari", districtTa = "கன்னியாகுமரி",
                pricePerKg = 730.0, highPrice = 760.0, lowPrice = 700.0,
                date = "2026-05-29", trend = "UP", changePercent = 1.8
            ),

            // Coconut
            CropPrice(
                cropNameEn = "Coconut", cropNameTa = "தேங்காய்",
                districtEn = "Tiruppur (Kangeyam)", districtTa = "திருப்பூர் (காங்கேயம்)",
                pricePerKg = 125.0, highPrice = 135.0, lowPrice = 110.0,
                date = "2026-05-29", trend = "UP", changePercent = 5.6
            ),
            CropPrice(
                cropNameEn = "Coconut", cropNameTa = "தேங்காய்",
                districtEn = "Pollachi", districtTa = "பொள்ளாச்சி",
                pricePerKg = 120.0, highPrice = 128.0, lowPrice = 105.0,
                date = "2026-05-29", trend = "STABLE", changePercent = 0.8
            ),
            CropPrice(
                cropNameEn = "Coconut", cropNameTa = "தேங்காய்",
                districtEn = "Thanjavur", districtTa = "தஞ்சாவூர்",
                pricePerKg = 110.0, highPrice = 118.0, lowPrice = 98.0,
                date = "2026-05-29", trend = "DOWN", changePercent = -2.3
            ),

            // Banana
            CropPrice(
                cropNameEn = "Banana", cropNameTa = "வாழைப்பழம்",
                districtEn = "Trichy", districtTa = "திருச்சி",
                pricePerKg = 55.0, highPrice = 65.0, lowPrice = 45.0,
                date = "2026-05-29", trend = "UP", changePercent = 8.1
            ),
            CropPrice(
                cropNameEn = "Banana", cropNameTa = "வாழைப்பழம்",
                districtEn = "Theni", districtTa = "தேனி",
                pricePerKg = 48.0, highPrice = 52.0, lowPrice = 40.0,
                date = "2026-05-29", trend = "STABLE", changePercent = 0.0
            ),
            CropPrice(
                cropNameEn = "Banana", cropNameTa = "வாழைப்பழம்",
                districtEn = "Erode", districtTa = "ஈரோடு",
                pricePerKg = 50.0, highPrice = 58.0, lowPrice = 44.0,
                date = "2026-05-29", trend = "UP", changePercent = 3.2
            )
        )
        uzhavanDao.insertPrices(prices)
    }

    private suspend fun seedBuyers() {
        val buyers = listOf(
            Buyer(
                id = "b1",
                nameEn = "Vasan Agri Exporters", nameTa = "வாசன் அக்ரி எக்ஸ்போர்ட்ஸ்",
                companyEn = "Vasan Spice Ventures Pvt Ltd", companyTa = "வாசன் ஸ்பைஸ் வென்ச்சர்ஸ்",
                districtEn = "Theni", districtTa = "தேனி",
                phone = "+919876543210",
                cropsRequiredEn = "Cardamom, Pepper", cropsRequiredTa = "ஏலக்காய், மிளகு",
                quantityNeeded = "5 Tonnes / Week",
                districtScope = "High Quality, Clean, Green Grade A",
                isExporter = true, whatsAppEnabled = true
            ),
            Buyer(
                id = "b2",
                nameEn = "Kovai Coconut Traders", nameTa = "கோவை கொக்கனட் டிரேடர்ஸ்",
                companyEn = "Kovai Agro Mills Ltd", companyTa = "கோவை அக்ரோ மில்ஸ்",
                districtEn = "Coimbatore", districtTa = "கோயம்புத்தூர்",
                phone = "+919846352710",
                cropsRequiredEn = "Coconut, Copra", cropsRequiredTa = "தேங்காய், கொப்பரை",
                quantityNeeded = "10,000 Pieces / Day",
                districtScope = "Pollachi, Kangeyam procurement",
                isExporter = false, whatsAppEnabled = true
            ),
            Buyer(
                id = "b3",
                nameEn = "Nellai Banana Wholesalers", nameTa = "நெல்லை வாழை மொத்தவியாபாரம்",
                companyEn = "Nellai Fruits & Co", companyTa = "நெல்லை புரூட்ஸ் அண்டு கோ",
                districtEn = "Tirunelveli", districtTa = "திருநெல்வேலி",
                phone = "+919445123987",
                cropsRequiredEn = "Banana (G9, Kadali, Red)", cropsRequiredTa = "வாழைப்பழம் (G9, கதலி, செவ்வாழை)",
                quantityNeeded = "200 Bunches / Week",
                districtScope = "Trichy, Theni region",
                isExporter = false, whatsAppEnabled = false
            ),
            Buyer(
                id = "b4",
                nameEn = "Spices India Exporters", nameTa = "ஸ்பைசஸ் இந்தியா எக்ஸ்போர்ட்டர்ஸ்",
                companyEn = "Spices India Global Ltd", companyTa = "ஸ்பைசஸ் இந்தியா குளோபல்",
                districtEn = "Thoothukudi", districtTa = "தூத்துக்குடி",
                phone = "+919001234567",
                cropsRequiredEn = "Pepper, Cardamom", cropsRequiredTa = "மிளகு, ஏலக்காய்",
                quantityNeeded = "12 Tonnes / Month",
                districtScope = "Global export standards",
                isExporter = true, whatsAppEnabled = true
            ),
            Buyer(
                id = "b5",
                nameEn = "Salem Organic Agro Farms", nameTa = "சேலம் ஆர்கானிக் அக்ரோ பார்ம்ஸ்",
                companyEn = "Salem Agro Producers Co.", companyTa = "சேலம் விவசாய உற்பத்தியாளர் நிறுவனம்",
                districtEn = "Salem", districtTa = "சேலம்",
                phone = "+919865432101",
                cropsRequiredEn = "Coconut, Banana", cropsRequiredTa = "தேங்காய், வாழைப்பழம்",
                quantityNeeded = "3 Tonnes / Week",
                districtScope = "Organic Certified crops only",
                isExporter = false, whatsAppEnabled = true
            )
        )
        uzhavanDao.insertBuyers(buyers)
    }

    private suspend fun seedAlerts() {
        val alerts = listOf(
            MarketAlert(
                titleEn = "Cardamom Price Spike Predicted!",
                titleTa = "ஏலக்காய் விலை உயர வாய்ப்பு!",
                descriptionEn = "Uzhavan IQ AI forecasts cardamom demand in Middle East markets to shoot up next week. Prices in Bodinayakanur might rise by ₹150-₹200/kg.",
                descriptionTa = "மத்திய கிழக்கு நாடுகளில் ஏலக்காய் தேவை அதிகரித்துள்ளதால், அடுத்த வாரம் போடிநாயக்கனூர் சந்தையில் கிலோவிற்கு ₹150 முதல் ₹200 வரை உயர வாய்ப்புள்ளது.",
                type = "AI_ALERT"
            ),
            MarketAlert(
                titleEn = "Copra Price Stable at Kangeyam",
                titleTa = "காங்கேயத்தில் கொப்பரை விலை சீராக உள்ளது",
                descriptionEn = "Procurement demand remains stable. It is recommended to sell dried copra this week for steady profits.",
                descriptionTa = "கொப்பரைத் தேங்காய் கொள்முதல் தேவை தற்போதைக்கு சீராக உள்ளது. உலர்ந்த கொப்பரையை இந்த வாரமே நிலையான லாபத்திற்கு விற்கலாம்.",
                type = "PRICE_SPIKE"
            ),
            MarketAlert(
                titleEn = "Heavy Rain Alert - Southern TN",
                titleTa = "மழை எச்சரிக்கை - தென் மாவட்டங்கள்",
                descriptionEn = "Meteorological dept forecasts heavy showers in Theni, Tenkasi, and Kanyakumari. Protect harvested cardamom and drying pepper heaps securely.",
                descriptionTa = "வானிலை ஆய்வு மையம் தேனி, தென்காசி, கன்னியாகுமரி மாவட்டங்களில் கனமழை எச்சரிக்கை விடுத்துள்ளது. அறுவடை செய்த ஏலக்காய் மற்றும் மிளகுகளைப் பாதுகாப்பாக வைக்கவும்.",
                type = "WEATHER_ALERT"
            )
        )
        for (alert in alerts) {
            uzhavanDao.insertAlert(alert)
        }
    }
}
