package com.example.data.local

import androidx.room.*
import com.example.data.model.IndicatorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IndicatorDao {
    @Query("SELECT * FROM historical_indicators ORDER BY date ASC")
    fun getAllIndicators(): Flow<List<IndicatorEntity>>

    @Query("SELECT * FROM historical_indicators ORDER BY date DESC LIMIT 1")
    fun getLatestIndicator(): Flow<IndicatorEntity?>

    @Query("SELECT * FROM historical_indicators ORDER BY date DESC LIMIT 1")
    suspend fun getLatestIndicatorDirect(): IndicatorEntity?

    @Query("SELECT * FROM historical_indicators ORDER BY date ASC")
    suspend fun getAllIndicatorsDirect(): List<IndicatorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndicators(indicators: List<IndicatorEntity>)

    @Query("DELETE FROM historical_indicators")
    suspend fun clearIndicators()
}
