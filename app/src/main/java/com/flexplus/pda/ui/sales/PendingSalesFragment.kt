package com.flexplus.pda.ui.sales

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.flexplus.pda.databinding.FragmentPendingSalesBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.ui.common.PendingSaleAdapter
import com.flexplus.pda.ui.common.listDivider
import com.flexplus.pda.util.applyNavigationBarPadding
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.collectOnStarted

class PendingSalesFragment : BindingFragment<FragmentPendingSalesBinding>(FragmentPendingSalesBinding::inflate) {

    private val viewModel: SalesViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.applyStatusBarPadding()
        binding.root.applyNavigationBarPadding()
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val adapter = PendingSaleAdapter { sale ->
            findNavController().navigate(PendingSalesFragmentDirections.actionPendingSalesToSaleDetail(sale.id))
        }
        binding.rvSales.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSales.adapter = adapter
        binding.rvSales.addItemDecoration(requireContext().listDivider())

        collectOnStarted(viewModel.pendingSales) { sales ->
            val sorted = sales.sortedBy { it.dueDate }
            adapter.submitList(sorted)
            binding.listCard.isVisible = sorted.isNotEmpty()
            binding.tvEmpty.isVisible = sorted.isEmpty()
        }
    }
}
