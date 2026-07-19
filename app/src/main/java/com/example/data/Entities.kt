package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class Wallet(
    @PrimaryKey val id: Int = 1, // Single row table
    val currentCoins: Int = 0,
    val lifetimeCoins: Int = 0,
    val todaysCoins: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "selected_apps")
data class SelectedApp(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isTracking: Boolean = true
)

@Entity(tableName = "reward_history")
data class RewardHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val packageName: String,
    val appName: String
)
