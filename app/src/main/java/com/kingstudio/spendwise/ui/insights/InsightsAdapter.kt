package com.kingstudio.spendwise.ui.insights

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.kingstudio.spendwise.R
import androidx.recyclerview.widget.RecyclerView
import com.kingstudio.spendwise.data.model.InsightType
import com.kingstudio.spendwise.databinding.ItemAiInsightBinding
import com.kingstudio.spendwise.ui.common.CategoryIconResolver

class InsightsAdapter : ListAdapter<InsightsItem, InsightsAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemAiInsightBinding.inflate(LayoutInflater.from(parent.context),
            parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val insight = getItem(position)
        holder.bind(insight)

        holder.binding.viewInsightDivider.visibility =
            if (position == itemCount - 1) {
                View.GONE
            } else {
                View.VISIBLE
            }

    }

    class ViewHolder(val binding: ItemAiInsightBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: InsightsItem) {
            val colorHex = item.type.colorHex()
            binding.tvInsightTitle.setText(item.type.titleRes())
            binding.ivInsightIcon.setImageResource(item.type.iconRes())
            binding.ivInsightIcon.setColorFilter(CategoryIconResolver.getIconColor(colorHex))
            binding.cardInsightIconContainer.setCardBackgroundColor(CategoryIconResolver.getLightBackgroundColor(colorHex))
            binding.tvInsightDescription.text = item.text
        }
    }


    object DiffCallback : DiffUtil.ItemCallback<InsightsItem>() {
        override fun areItemsTheSame(oldItem: InsightsItem, newItem: InsightsItem): Boolean =
            oldItem.type == newItem.type

        override fun areContentsTheSame(oldItem: InsightsItem, newItem: InsightsItem): Boolean =
            oldItem == newItem
    }
}

private fun InsightType.titleRes(): Int = when(this) {
    InsightType.PROJECTION -> R.string.insight_title_projection
    InsightType.CATEGORY_SHIFT -> R.string.insight_title_category_shift
    InsightType.WEEKEND_PATTERN -> R.string.insight_title_weekend_pattern
    InsightType.UNUSUAL_EXPENSE -> R.string.insight_title_unusual_expense
    InsightType.NO_SPEND_DAYS -> R.string.insight_title_no_spend_days
    InsightType.SMALL_SPENDS -> R.string.insight_title_small_spends
    InsightType.SAVING_TIP -> R.string.insight_title_saving_tip
}

private fun InsightType.iconRes(): Int = when(this) {
    InsightType.PROJECTION -> R.drawable.ic_update_income
    InsightType.CATEGORY_SHIFT -> R.drawable.ic_category
    InsightType.WEEKEND_PATTERN -> R.drawable.ic_entertainment
    InsightType.UNUSUAL_EXPENSE -> R.drawable.ic_shopping_bag
    InsightType.NO_SPEND_DAYS -> R.drawable.ic_health_shield
    InsightType.SMALL_SPENDS -> R.drawable.ic_subscriptions
    InsightType.SAVING_TIP -> R.drawable.ic_gift
}

private fun InsightType.colorHex(): String= when(this) {
    InsightType.PROJECTION -> "#2563EB"
    InsightType.CATEGORY_SHIFT -> "#F59E0B"
    InsightType.WEEKEND_PATTERN -> "#8B5CF6"
    InsightType.UNUSUAL_EXPENSE -> "#EF4444"
    InsightType.NO_SPEND_DAYS -> "#078B5B"
    InsightType.SMALL_SPENDS -> "#EC4899"
    InsightType.SAVING_TIP -> "#14B8A6"
}