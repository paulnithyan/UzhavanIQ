package com.example.data.api

import com.example.data.model.CropPrice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Highly realistic simulated REST API Service for Tamil Nadu Agricultural Commodity Prices.
 * Returns live data representing different districts and crop telemetry.
 */
object SimulatedMarketPriceApi {

    // Initial baseline data representing Tamil Nadu's crop distribution networks
    private val baselinePrices = listOf(
        CropPrice(id = 101, cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்", districtEn = "Theni (Bodi)", districtTa = "தேனி (போடி)", pricePerKg = 2150.0, highPrice = 2300.0, lowPrice = 1950.0, date = "", trend = "UP", changePercent = 3.5),
        CropPrice(id = 102, cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்", districtEn = "Dindigul", districtTa = "திண்டுக்கல்", pricePerKg = 2050.0, highPrice = 2150.0, lowPrice = 1900.0, date = "", trend = "STABLE", changePercent = 0.0),
        CropPrice(id = 103, cropNameEn = "Cardamom", cropNameTa = "ஏலக்காய்", districtEn = "Coimbatore", districtTa = "கோயம்புத்தூர்", pricePerKg = 2200.0, highPrice = 2400.0, lowPrice = 2000.0, date = "", trend = "UP", changePercent = 4.2),
        CropPrice(id = 104, cropNameEn = "Pepper", cropNameTa = "மிளகு", districtEn = "Nilgiris", districtTa = "நீலகிரி", pricePerKg = 720.0, highPrice = 750.0, lowPrice = 690.0, date = "", trend = "UP", changePercent = 2.1),
        CropPrice(id = 105, cropNameEn = "Pepper", cropNameTa = "மிளகு", districtEn = "Theni (Cumbum)", districtTa = "தேனி (கம்பம்)", pricePerKg = 690.0, highPrice = 710.0, lowPrice = 660.0, date = "", trend = "STABLE", changePercent = -0.5),
        CropPrice(id = 106, cropNameEn = "Pepper", cropNameTa = "மிளகு", districtEn = "Kanyakumari", districtTa = "கன்னியாகுமரி", pricePerKg = 730.0, highPrice = 760.0, lowPrice = 700.0, date = "", trend = "UP", changePercent = 1.8),
        CropPrice(id = 107, cropNameEn = "Coconut", cropNameTa = "தேங்காய்", districtEn = "Tiruppur (Kangeyam)", districtTa = "திருப்பூர் (காங்கேயம்)", pricePerKg = 125.0, highPrice = 135.0, lowPrice = 110.0, date = "", trend = "UP", changePercent = 5.6),
        CropPrice(id = 108, cropNameEn = "Coconut", cropNameTa = "தேங்காய்", districtEn = "Pollachi", districtTa = "பொள்ளாச்சி", pricePerKg = 120.0, highPrice = 128.0, lowPrice = 105.0, date = "", trend = "STABLE", changePercent = 0.8),
        CropPrice(id = 109, cropNameEn = "Coconut", cropNameTa = "தேங்காய்", districtEn = "Thanjavur", districtTa = "தஞ்சாவூர்", pricePerKg = 110.0, highPrice = 118.0, lowPrice = 98.0, date = "", trend = "DOWN", changePercent = -2.3),
        CropPrice(id = 110, cropNameEn = "Banana", cropNameTa = "வாழைப்பழம்", districtEn = "Trichy", districtTa = "திருச்சி", pricePerKg = 55.0, highPrice = 65.0, lowPrice = 45.0, date = "", trend = "UP", changePercent = 8.1),
        CropPrice(id = 111, cropNameEn = "Banana", cropNameTa = "வாழைப்பழம்", districtEn = "Theni", districtTa = "தேனி", pricePerKg = 48.0, highPrice = 52.0, lowPrice = 40.0, date = "", trend = "STABLE", changePercent = 0.0),
        CropPrice(id = 122, cropNameEn = "Rice (Paddy)", cropNameTa = "நெல் (பயிர்)", districtEn = "Madurai", districtTa = "மதுரை", pricePerKg = 34.0, highPrice = 38.0, lowPrice = 30.0, date = "", trend = "UP", changePercent = 1.2),
        CropPrice(id = 113, cropNameEn = "Rice (Paddy)", cropNameTa = "நெல் (பயிர்)", districtEn = "Tirunelveli", districtTa = "திருநெல்வேலி", pricePerKg = 36.5, highPrice = 41.0, lowPrice = 32.0, date = "", trend = "UP", changePercent = 2.4),
        CropPrice(id = 114, cropNameEn = "Turmeric", cropNameTa = "மஞ்சள்", districtEn = "Salem", districtTa = "சேலம்", pricePerKg = 145.0, highPrice = 160.0, lowPrice = 130.0, date = "", trend = "UP", changePercent = 6.8),
        CropPrice(id = 115, cropNameEn = "Turmeric", cropNameTa = "மஞ்சள்", districtEn = "Erode", districtTa = "ஈரோடு", pricePerKg = 152.0, highPrice = 170.0, lowPrice = 140.0, date = "", trend = "UP", changePercent = 7.5),
        CropPrice(id = 116, cropNameEn = "Cashew", cropNameTa = "முந்திரி", districtEn = "Cuddalore", districtTa = "கடலூர்", pricePerKg = 680.0, highPrice = 720.0, lowPrice = 640.0, date = "", trend = "STABLE", changePercent = 0.5),
        CropPrice(id = 117, cropNameEn = "Jasmine Flower", cropNameTa = "மல்லிகைப் பூ", districtEn = "Madurai", districtTa = "மதுரை", pricePerKg = 450.0, highPrice = 600.0, lowPrice = 350.0, date = "", trend = "UP", changePercent = 14.2)
    )

    /**
     * ApiResponse wrapping the actual results with metadata
     */
    data class ApiResponse(
        val status: Int,
        val message: String,
        val serverTime: String,
        val latencyMs: Long,
        val data: List<CropPrice>
    )

    /**
     * Executes simulated API network request.
     * Introduces a realistic 1200ms latency and subtle random fluctuations in prices.
     */
    suspend fun fetchLivePrices(): ApiResponse = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        // Network lag simulation
        delay(1200)

        // Random price fluctuations (+-3.5% drift) to simulate active trading
        val fluctuatedData = baselinePrices.map { original ->
            val driftFactor = 1.0 + (Random.nextDouble(-3.5, 4.0) / 100.0)
            val newPrice = (original.pricePerKg * driftFactor).coerceAtLeast(10.0)
            val newHigh = (original.highPrice * driftFactor).coerceAtLeast(newPrice)
            val newLow = (original.lowPrice * driftFactor).coerceAtMost(newPrice)
            
            val originalTrend = original.changePercent
            val newChange = originalTrend + Random.nextDouble(-1.0, 1.5)
            val computedTrend = when {
                newChange > 0.5 -> "UP"
                newChange < -0.5 -> "DOWN"
                else -> "STABLE"
            }

            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            original.copy(
                pricePerKg = Math.round(newPrice * 100.0) / 100.0,
                highPrice = Math.round(newHigh * 100.0) / 100.0,
                lowPrice = Math.round(newLow * 100.0) / 100.0,
                trend = computedTrend,
                changePercent = Math.round(newChange * 10.0) / 10.0,
                date = todayDate
            )
        }

        val latency = System.currentTimeMillis() - startTime
        val formattedTime = SimpleDateFormat("HH:mm:ss dd-MMM-yyyy", Locale.getDefault()).format(Date())

        ApiResponse(
            status = 200,
            message = "Success",
            serverTime = formattedTime,
            latencyMs = latency,
            data = fluctuatedData
        )
    }
}
