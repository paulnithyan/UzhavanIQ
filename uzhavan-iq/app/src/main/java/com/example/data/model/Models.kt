package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "users")
@JsonClass(generateAdapter = true)
data class User(
    @PrimaryKey val id: String = "default_user",
    val name: String,
    val role: String, // Farmer, Trader, Exporter, Transporter
    val district: String,
    val phone: String,
    val cropTypes: String, // Comma separated list of crops
    val farmSize: String, // in acres/hectares
    val preferredLanguage: String = "Tamil", // Tamil, English
    val registeredDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "crop_prices")
@JsonClass(generateAdapter = true)
data class CropPrice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropNameEn: String,
    val cropNameTa: String,
    val districtEn: String,
    val districtTa: String,
    val pricePerKg: Double,
    val highPrice: Double,
    val lowPrice: Double,
    val date: String, // e.g. "2026-05-29"
    val trend: String, // "UP", "DOWN", "STABLE"
    val changePercent: Double
)

@Entity(tableName = "buyers")
@JsonClass(generateAdapter = true)
data class Buyer(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameTa: String,
    val companyEn: String,
    val companyTa: String,
    val districtEn: String,
    val districtTa: String,
    val phone: String,
    val cropsRequiredEn: String,
    val cropsRequiredTa: String,
    val quantityNeeded: String, // e.g. "500 Kg", "5 Tonnes"
    val districtScope: String, // e.g. "All TN", "Theni", "Idukki border"
    val isExporter: Boolean = false,
    val whatsAppEnabled: Boolean = true
)

@Entity(tableName = "market_alerts")
@JsonClass(generateAdapter = true)
data class MarketAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleEn: String,
    val titleTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val type: String, // e.g. "PRICE_SPIKE", "WEATHER_ALERT", "AI_ALERT", "HIGH_DEMAND"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "voice_queries")
@JsonClass(generateAdapter = true)
data class VoiceQuery(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val reply: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isTamil: Boolean = true
)
