package com.custom.datawidget

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.NetworkCapabilities
import android.os.Process
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat
import java.util.Calendar

object SimRepository {

    private const val PREFS_NAME = "sim_data_prefs"
    private const val KEY_LIMIT_PREFIX = "data_limit_"

    /**
     * Precision check for Usage Access specifically required by NetworkStatsManager.
     */
    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = appOps.noteOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getActiveSims(context: Context): List<SimInfo> {
        // Check READ_PHONE_STATE
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) 
            != PackageManager.PERMISSION_GRANTED) {
            return emptyList()
        }

        val subscriptionManager = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
        val subscriptions = try {
            subscriptionManager.activeSubscriptionInfoList
        } catch (_: SecurityException) {
            return emptyList()
        }

        return subscriptions.orEmpty().map { subscriptionInfo ->
            val subId = subscriptionInfo.subscriptionId
            val usage = getMobileDataUsage(context)
            val limit = getSavedDataLimit(context, subId)
            
            SimInfo(
                subscriptionId = subId,
                simSlot = subscriptionInfo.simSlotIndex,
                displayName = subscriptionInfo.displayName.toString(),
                dataUsageBytes = usage,
                dataLimitBytes = limit,
            )
        }
    }

    private fun getMobileDataUsage(context: Context): Long {
        if (!hasUsageAccess(context)) return 0L

        val networkStatsManager = context.getSystemService(NetworkStatsManager::class.java) ?: return 0L
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        return try {
            // Note: subscriberId is often null on Android 10+ for general mobile usage querying
            // without specific carrier permissions or READ_PRIVILEGED_PHONE_STATE.
            // Using null aggregates all mobile data which is usually sufficient for single-SIM
            // or total mobile usage tracking.
            val bucket = networkStatsManager.querySummaryForDevice(
                NetworkCapabilities.TRANSPORT_CELLULAR,
                null,
                calendar.timeInMillis,
                System.currentTimeMillis()
            )
            bucket.rxBytes + bucket.txBytes
        } catch (e: Exception) {
            0L
        }
    }

    fun saveDataLimit(context: Context, subscriptionId: Int, limitBytes: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putLong("$KEY_LIMIT_PREFIX$subscriptionId", limitBytes)
            .putLong("${KEY_LIMIT_PREFIX}global", limitBytes)
            .apply()
    }

    fun getSavedDataLimitGB(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val globalDefault = (1.5 * 1024 * 1024 * 1024).toLong()
        val bytes = prefs.getLong("${KEY_LIMIT_PREFIX}global", globalDefault)
        return bytes.toDouble() / (1024 * 1024 * 1024)
    }

    private fun getSavedDataLimit(context: Context, subscriptionId: Int): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val globalDefault = (1.5 * 1024 * 1024 * 1024).toLong()
        val global = prefs.getLong("${KEY_LIMIT_PREFIX}global", globalDefault)
        return prefs.getLong("$KEY_LIMIT_PREFIX$subscriptionId", global)
    }
}
