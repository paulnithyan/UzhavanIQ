package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UzhavanDao {

    // User Profile
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUserSync(): User?

    @Query("SELECT * FROM users LIMIT 1")
    fun getUserFlow(): Flow<User?>

    @Query("DELETE FROM users")
    suspend fun clearUser()

    // Crop Prices
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrices(prices: List<CropPrice>)

    @Query("SELECT * FROM crop_prices ORDER BY cropNameEn ASC, pricePerKg DESC")
    fun getAllPrices(): Flow<List<CropPrice>>

    @Query("SELECT * FROM crop_prices WHERE cropNameEn = :cropName ORDER BY pricePerKg DESC")
    fun getPricesForCrop(cropName: String): Flow<List<CropPrice>>

    @Query("SELECT DISTINCT cropNameEn FROM crop_prices")
    fun getDistinctCrops(): Flow<List<String>>

    @Query("DELETE FROM crop_prices")
    suspend fun clearPrices()

    // Buyers Connect
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuyers(buyers: List<Buyer>)

    @Query("SELECT * FROM buyers")
    fun getAllBuyers(): Flow<List<Buyer>>

    @Query("SELECT * FROM buyers WHERE districtEn LIKE :query OR districtTa LIKE :query OR cropsRequiredEn LIKE :query OR cropsRequiredTa LIKE :query OR companyEn LIKE :query OR companyTa LIKE :query OR nameEn LIKE :query")
    fun searchBuyers(query: String): Flow<List<Buyer>>

    @Query("DELETE FROM buyers")
    suspend fun clearBuyers()

    // Market Alerts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: MarketAlert)

    @Query("SELECT * FROM market_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<MarketAlert>>

    @Query("UPDATE market_alerts SET isRead = 1 WHERE id = :alertId")
    suspend fun markAlertRead(alertId: Long)

    @Query("DELETE FROM market_alerts")
    suspend fun clearAlerts()

    // Voice Chats
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuery(query: VoiceQuery)

    @Query("SELECT * FROM voice_queries ORDER BY timestamp DESC")
    fun getAllQueries(): Flow<List<VoiceQuery>>

    @Query("DELETE FROM voice_queries")
    suspend fun clearQueries()
}
