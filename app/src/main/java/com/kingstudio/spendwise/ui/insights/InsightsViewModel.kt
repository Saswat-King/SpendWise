package com.kingstudio.spendwise.ui.insights

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kingstudio.spendwise.data.local.datastore.InsightsCachePreference
import com.kingstudio.spendwise.data.repository.AiInsightsRepository
import com.kingstudio.spendwise.data.repository.CurrencyRepository
import com.kingstudio.spendwise.data.repository.InsightsRepository
import com.kingstudio.spendwise.data.util.InsightSelector
import com.kingstudio.spendwise.data.util.InsightTemplates
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    insightsRepository: InsightsRepository,
    currencyRepository: CurrencyRepository,
    private val cache: InsightsCachePreference,
    private val aiInsights: AiInsightsRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private var shownTypesSaved = false
    private val retries = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<InsightsUiState> = flow {
        val recent = cache.recentTypes.first()
        emitAll(
            combine(
                insightsRepository.observeSnapshot(),
                currencyRepository.selectedCurrencyCode,
                retries
            ) { snapshot, code, attempt ->
                InsightsUiState(
                    isLoading = false,
                    score = snapshot.score,
                    items = InsightSelector.select(snapshot.facts, recent)
                        .map { InsightsItem(it.type, InsightTemplates.text(it, code, context)) }
                ) to attempt

            }   .distinctUntilChanged()
                .flatMapLatest { (state, _) -> withAiWording(state) }
        )
    }
        .onEach { rememberShownTypes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState())


    private suspend fun rememberShownTypes(state: InsightsUiState) {
        if(shownTypesSaved || state.items.isEmpty()) return
        shownTypesSaved = true
        cache.saveRecentTypes(state.items.map { it.type })
    }


    private fun withAiWording(state: InsightsUiState): Flow<InsightsUiState> = flow {
       if(state.items.isEmpty()) {
           emit(state)
           return@flow
       }

        val result = aiInsights.polish(state.items.map { it.text }) {
            emit(state.copy(items = emptyList(), isAiLoading = true, loadingRows = state.items.size))
        }

        emit(
            state.copy(
                items = state.items.zip(result.texts) { item, text -> item.copy(text = text) },
                canRetryAi = result.failed
            )
        )
    }

    fun retryAi() {
        aiInsights.allowRetry()
        retries.value +=1
    }
}