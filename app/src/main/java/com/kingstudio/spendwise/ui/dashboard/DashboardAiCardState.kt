package com.kingstudio.spendwise.ui.dashboard

import com.kingstudio.spendwise.data.model.InsightType

data class DashboardAiCardState(
    val isLoading: Boolean = true,
    val canRetry: Boolean = false,
    val type: InsightType? = null,
    val text: String? = null
)
