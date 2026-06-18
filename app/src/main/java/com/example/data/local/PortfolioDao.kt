package com.example.data.local

import androidx.room.*
import com.example.data.model.PortfolioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio_composition WHERE id = 1 LIMIT 1")
    fun getPortfolioFlow(): Flow<PortfolioEntity?>

    @Query("SELECT * FROM portfolio_composition WHERE id = 1 LIMIT 1")
    suspend fun getPortfolioDirect(): PortfolioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePortfolio(portfolio: PortfolioEntity)
}
