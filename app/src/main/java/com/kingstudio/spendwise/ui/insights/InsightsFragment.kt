package com.kingstudio.spendwise.ui.insights

import android.content.res.ColorStateList
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.kingstudio.spendwise.R
import com.kingstudio.spendwise.data.model.HealthStatus
import com.kingstudio.spendwise.databinding.FragmentInsightsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"


@AndroidEntryPoint
class InsightsFragment : Fragment() {

    private var param1: String? = null
    private var param2: String? = null

    private var _binding: FragmentInsightsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: InsightsViewModel by viewModels()
    private val insightsAdapter = InsightsAdapter()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInsightsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvKeyInsights.apply{
            layoutManager = LinearLayoutManager(requireContext())
            adapter = insightsAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }

        binding.btnRetryInsights.setOnClickListener { viewModel.retryAi() }
    }

    private fun render(state: InsightsUiState) {
        insightsAdapter.submitList(state.items)
        binding.keyInsightsCard.isVisible = true
        binding.rvKeyInsights.isVisible = !state.isAiLoading
        binding.aiInsightsLoading.isVisible = state.isAiLoading
        if(state.isAiLoading) {
            val rows = state.loadingRows.coerceIn(1,4)
            val files = intArrayOf(R.raw.ai_insights_loading_1, R.raw.ai_insights_loading_2, R.raw.ai_insights_loading_3,
                R.raw.ai_insights_loading)

            binding.aiInsightsLoading.updateLayoutParams {
                height = (rows * 104 * resources.displayMetrics.density).toInt()
            }

            binding.aiInsightsLoading.setAnimation(files[rows - 1])
            binding.aiInsightsLoading.playAnimation()
        }
        else binding.aiInsightsLoading.cancelAnimation()
        binding.btnRetryInsights.isVisible = state.canRetryAi


        val score = state.score
        if(score == null) {
            binding.healthScoreProgress.progress = 0
            binding.tvHealthScoreValue.setText(R.string.financial_health_score_empty)
            binding.tvHealthScoreStatus.isVisible = false
            if(state.isLoading) binding.tvHealthScoreMessage.text = ""
            else binding.tvHealthScoreMessage.setText(R.string.financial_health_not_enough_data)
            return
        }

        val (statusRes, messageRes, colorRes) = when(score.status) {
            HealthStatus.GOOD -> Triple(
                R.string.financial_health_status_good,
                R.string.financial_health_message_good, R.color.sw_primary
            )

            HealthStatus.AVERAGE -> Triple(
                R.string.financial_health_status_average,
                R.string.financial_health_message_average, R.color.sw_health_average
            )

            HealthStatus.NEEDS_IMPROVEMENT -> Triple(
                R.string.financial_health_status_needs_improvement,
                R.string.financial_health_message_needs_improvement, R.color.sw_indicator_light_red_bg
            )
        }

        val color = ContextCompat.getColor(requireContext(), colorRes)

        binding.healthScoreProgress.setIndicatorColor(color)
        binding.healthScoreProgress.setProgressCompat(score.score, true)

        binding.tvHealthScoreValue.text = buildSpannedString {
            append(score.score.toString())
            inSpans(
                RelativeSizeSpan(0.55f),
                ForegroundColorSpan(ContextCompat.getColor(requireContext(),
                    R.color.sw_text_secondary))) { append("/100") }
        }


        binding.tvHealthScoreValue.contentDescription = getString(R.string.financial_health_score_description,
            score.score)

        binding.tvHealthScoreValue.setTextColor(color)
        binding.tvHealthScoreStatus.setText(statusRes)
        binding.tvHealthScoreStatus.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 31))
        binding.tvHealthScoreStatus.setTextColor(color)
        binding.tvHealthScoreStatus.isVisible = true
        binding.tvHealthScoreMessage.setText(messageRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}