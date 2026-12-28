
package com.nexapay.app

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log

data class WalletSummary(
    val transactionCount: Int,
    val totalCredits: Long,
    val totalDebits: Long,
    val netAmount: Long
)

class WalletSummaryService : Service() {

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {

        fun getSummary(userId: String): WalletSummary? {
            return calculateSummary(userId)
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("WalletSummaryService", "Service created")
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d("WalletSummaryService", "Service bound")
        return binder
    }

    private fun calculateSummary(userId: String): WalletSummary? {

        val store = AppStore(applicationContext)
        val user = store.current ?: return null

        if (user.id != userId || user.admin) {
            return null
        }

        val transactions = store.transactions.filter {
            it.userId == userId
        }

        val credits = transactions
            .filter { it.amount > 0 }
            .sumOf { it.amount }

        val debits = -transactions
            .filter { it.amount < 0 }
            .sumOf { it.amount }

        Log.d("WalletSummaryService", "Summary calculated")

        return WalletSummary(
            transactionCount = transactions.size,
            totalCredits = credits,
            totalDebits = debits,
            netAmount = credits - debits
        )
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d("WalletSummaryService", "Service unbound")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        Log.d("WalletSummaryService", "Service destroyed")
        super.onDestroy()
    }
}
