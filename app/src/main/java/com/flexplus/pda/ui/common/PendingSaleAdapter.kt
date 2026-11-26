package com.flexplus.pda.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.flexplus.pda.R
import com.flexplus.pda.data.model.PendingSale
import com.flexplus.pda.databinding.ItemPendingSaleBinding
import com.flexplus.pda.util.asNaira

class PendingSaleAdapter(
    private val onClick: (PendingSale) -> Unit,
) : ListAdapter<PendingSale, PendingSaleAdapter.ViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemPendingSaleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemPendingSaleBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(sale: PendingSale) = with(binding) {
            val ctx = root.context
            tvSaleId.text = ctx.getString(R.string.sale_id_format, sale.id)
            tvCustomer.text = ctx.getString(R.string.customer_format, sale.customer)
            tvAmount.text = sale.total.asNaira()
            tvDue.bindDueBadge(sale.dueDate)
            root.setOnClickListener { onClick(sale) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<PendingSale>() {
        override fun areItemsTheSame(oldItem: PendingSale, newItem: PendingSale) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PendingSale, newItem: PendingSale) = oldItem == newItem
    }
}
