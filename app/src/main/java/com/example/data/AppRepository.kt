package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class AppRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)

    private val walletDao = db.walletDao()
    private val selectedAppDao = db.selectedAppDao()
    private val rewardHistoryDao = db.rewardHistoryDao()

    val walletFlow: Flow<Wallet> = walletDao.getWalletFlow().map { it ?: Wallet() }
    val selectedAppsFlow: Flow<List<SelectedApp>> = selectedAppDao.getSelectedAppsFlow()
    val rewardHistoryFlow: Flow<List<RewardHistory>> = rewardHistoryDao.getHistoryFlow()

    suspend fun addCoins(amount: Int) {
        val currentWallet = walletDao.getWallet() ?: Wallet()
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        // Reset todaysCoins if it's a new day
        var todaysCoins = currentWallet.todaysCoins
        if (currentWallet.lastUpdated < startOfDay) {
            todaysCoins = 0
        }

        val updatedWallet = currentWallet.copy(
            currentCoins = currentWallet.currentCoins + amount,
            lifetimeCoins = currentWallet.lifetimeCoins + amount,
            todaysCoins = todaysCoins + amount,
            lastUpdated = System.currentTimeMillis()
        )
        walletDao.updateWallet(updatedWallet)
    }

    suspend fun toggleAppSelection(packageName: String, appName: String, isSelected: Boolean) {
        if (isSelected) {
            selectedAppDao.insertApp(SelectedApp(packageName, appName))
        } else {
            selectedAppDao.deleteApp(packageName)
        }
    }

    suspend fun recordReward(amount: Int, packageName: String, appName: String) {
        rewardHistoryDao.insertReward(RewardHistory(amount = amount, packageName = packageName, appName = appName))
        addCoins(amount)
    }
}
