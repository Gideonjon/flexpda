package com.flexplus.pda.ui.common

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.Filter.FilterResults
import androidx.annotation.LayoutRes

/**
 * Exposed-dropdown adapter that always shows every option.
 * A plain ArrayAdapter filters by the current text, so after a rotation only the selected server would show.
 */
class NoFilterArrayAdapter(
    context: Context,
    @LayoutRes layout: Int,
    private val items: List<String>,
) : ArrayAdapter<String>(context, layout, items) {

    private val noOpFilter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?) = FilterResults().apply {
            values = items
            count = items.size
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) = notifyDataSetChanged()
    }

    override fun getFilter(): Filter = noOpFilter
}
