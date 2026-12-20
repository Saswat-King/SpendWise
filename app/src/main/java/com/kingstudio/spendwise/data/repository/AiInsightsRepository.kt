package com.kingstudio.spendwise.data.repository

import com.kingstudio.spendwise.data.ai.GeminiInsightsClient
import com.kingstudio.spendwise.data.local.datastore.InsightsCachePreference
import com.kingstudio.spendwise.data.util.AiTextValidator
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiInsightsRepository @Inject constructor(
    private val client: GeminiInsightsClient,
    private val cache: InsightsCachePreference
) {

    private val lock = Mutex()
    private var retryAfterMs = 0L


    suspend fun polish(texts: List<String>): List<String> {
        if(texts.isEmpty() || !client.isAvailable) return texts

        return lock.withLock {
            var saved = cache.aiTexts()
            val missing = texts.distinct().filter { cache.keyFor(it) !in saved }

            if(missing.isNotEmpty() && System.currentTimeMillis() >= retryAfterMs) {
                val rewritten = client.rewrite(missing)
                if(rewritten == null) {
                    retryAfterMs = System.currentTimeMillis() + RETRY_DELAY_MS
                }
                else {
                    val results = missing.mapIndexed { index, source ->
                        val ai = rewritten.getOrNull(index)
                        cache.keyFor(source) to
                                (ai?.takeIf { AiTextValidator.isValid(source, it) } ?: source)
                    }
                    saved = saved + results
                    cache.saveAiTexts(saved)
                }
            }
            texts.map { saved[cache.keyFor(it)] ?: it }
        }
    }


    private companion object {
        const val RETRY_DELAY_MS = 5 * 60 * 1000L
    }

}