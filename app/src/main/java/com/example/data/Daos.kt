package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet WHERE id = 1")
    fun getWalletFlow(): Flow<Wallet?>

    @Query("SELECT * FROM wallet WHERE id = 1")
    suspend fun getWallet(): Wallet?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateWallet(wallet: Wallet)
}

@Dao
interface SelectedAppDao {
    @Query("SELECT * FROM selected_apps")
    fun getSelectedAppsFlow(): Flow<List<SelectedApp>>

    @Query("SELECT * FROM selected_apps")
    suspend fun getSelectedApps(): List<SelectedApp>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: SelectedApp)

    @Query("DELETE FROM selected_apps WHERE packageName = :packageName")
    suspend fun deleteApp(packageName: String)
}

@Dao
interface RewardHistoryDao {
    @Query("SELECT * FROM reward_history ORDER BY timestamp DESC")
    fun getHistoryFlow(): Flow<List<RewardHistory>>

    @Insert
    suspend fun insertReward(reward: RewardHistory)
    
    @Query("SELECT SUM(amount) FROM reward_history WHERE timestamp >= :startOfDay")
    suspend fun getTodaysEarnings(startOfDay: Long): Int?
}
