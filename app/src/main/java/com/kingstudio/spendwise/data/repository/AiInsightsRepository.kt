package com.kingstudio.spendwise.data.repository


import com.kingstudio.spendwise.data.ai.GeminiInsightsClient
import com.kingstudio.spendwise.data.local.datastore.InsightsCachePreference
import com.kingstudio.spendwise.data.util.AiTextValidator
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds


data class AiWording(val texts: List<String>, val failed: Boolean)


@Singleton
class AiInsightsRepository @Inject constructor(
    private val client: GeminiInsightsClient,
    private val cache: InsightsCachePreference
) {

    private val lock = Mutex()
    @Volatile private var retryAfterMs = 0L
    private val introShown = mutableSetOf<String>()


    suspend fun polish(texts: List<String>, onLoading: suspend () -> Unit): AiWording {
        if(texts.isEmpty() || !client.isAvailable) return AiWording(texts, failed = false)

        val firstTime = introShown.add(texts.joinToString())
        val cached = cache.aiTexts()

        if(texts.all { cache.keyFor(it) in cached }) {
            if(firstTime) { onLoading(); delay(INTRO_DELAY_MS.milliseconds) }
            return wording(texts, cached, failed = false)
        }

        if(!isBackingOff()) onLoading()

        return lock.withLock {
            val saved = cache.aiTexts()
            val missing = texts.distinct().filter { cache.keyFor(it) !in saved }
            if(missing.isEmpty()) return@withLock wording(texts, saved, failed = false)
            if(isBackingOff()) return@withLock wording(texts, saved, failed = true)

            val rewritten = client.rewrite(missing)
            if(rewritten == null) {
                retryAfterMs = System.currentTimeMillis() + RETRY_DELAY_MS
                return@withLock wording(texts, saved, failed = true)
            }

            val updated = saved + missing.mapIndexed { index, source ->
                val ai = rewritten.getOrNull(index)
                cache.keyFor(source) to (ai?.takeIf { AiTextValidator.isValid(source, it)} ?: source)
            }

            cache.saveAiTexts(updated)
            wording(texts, updated, failed = false)
        }
    }


    fun allowRetry() { retryAfterMs = 0L }

    private fun isBackingOff() = System.currentTimeMillis() < retryAfterMs


    private fun wording(texts: List<String>, saved: Map<String, String>, failed: Boolean) =
        AiWording(texts.map { saved[cache.keyFor(it)] ?: it }, failed)


    private companion object {
        const val RETRY_DELAY_MS = 60 * 1000L
        const val INTRO_DELAY_MS = 2_000L
    }

}