package com.kingstudio.spendwise.ui.insights


import com.kingstudio.spendwise.data.model.HealthScore
import com.kingstudio.spendwise.data.model.InsightType

data class InsightsItem(val type: InsightType, val text: String)

data class InsightsUiState(
    val isLoading: Boolean = true,
    val score: HealthScore? = null,
    val items: List<InsightsItem> = emptyList(),
    val isAiLoading: Boolean = false,
    val canRetryAi: Boolean = false,
    val loadingRows: Int = 4
)
