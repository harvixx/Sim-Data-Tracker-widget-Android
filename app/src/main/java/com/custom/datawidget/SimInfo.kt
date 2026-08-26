package com.custom.datawidget

data class SimInfo(
    val subscriptionId: Int,
    val simSlot: Int,
    val displayName: String,
    val dataUsageBytes: Long,
    val dataLimitBytes: Long
)
