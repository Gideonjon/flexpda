package com.flexplus.pda.ui.dashboard

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.flexplus.pda.databinding.ItemQuickActionBinding
import com.flexplus.pda.ui.common.QuickAction

class QuickActionAdapter(
    private val onClick: (QuickAction) -> Unit,
) : RecyclerView.Adapter<QuickActionAdapter.ViewHolder>() {

    private val items = QuickAction.entries

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemQuickActionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    inner class ViewHolder(private val binding: ItemQuickActionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(action: QuickAction) = with(binding) {
            ivIcon.setImageResource(action.icon)
            ImageViewCompat.setImageTintList(
                ivIcon,
                ColorStateList.valueOf(ContextCompat.getColor(root.context, action.tint)),
            )
            tvLabel.setText(action.label)
            root.contentDescription = root.context.getString(action.label)
            root.setOnClickListener { onClick(action) }
        }
    }
}
