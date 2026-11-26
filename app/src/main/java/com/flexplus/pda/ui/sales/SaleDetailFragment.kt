package com.flexplus.pda.ui.sales

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.flexplus.pda.R
import com.flexplus.pda.data.model.PendingSale
import com.flexplus.pda.databinding.FragmentSaleDetailBinding
import com.flexplus.pda.databinding.ItemSaleLineBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.ui.common.bindDueBadge
import com.flexplus.pda.util.applyNavigationBarPadding
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.asNaira
import com.flexplus.pda.util.collectOnStarted
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.format.DateTimeFormatter
import java.util.Locale

class SaleDetailFragment : BindingFragment<FragmentSaleDetailBinding>(FragmentSaleDetailBinding::inflate) {

    private val args: SaleDetailFragmentArgs by navArgs()
    private val viewModel: SalesViewModel by viewModels()
    private val dateFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.applyStatusBarPadding()
        binding.root.applyNavigationBarPadding()
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        collectOnStarted(viewModel.sale(args.saleId)) { sale ->
            if (sale == null) {
                // Completed (or unknown id) — leave the screen.
                if (findNavController().currentDestination?.id == R.id.saleDetailFragment) {
                    findNavController().navigateUp()
                }
            } else {
                bind(sale)
            }
        }
    }

    private fun bind(sale: PendingSale) = with(binding) {
        tvSaleId.text = getString(R.string.sale_id_format, sale.id)
        tvCustomer.text = sale.customer
        tvDueDate.text = sale.dueDate.format(dateFormat)
        tvDue.bindDueBadge(sale.dueDate)
        tvTotal.text = sale.total.asNaira()

        itemsContainer.removeAllViews()
        sale.lines.forEach { line ->
            ItemSaleLineBinding.inflate(layoutInflater, itemsContainer, true).apply {
                tvName.text = line.name
                tvQty.text = getString(R.string.line_qty_format, line.quantity, line.unitPrice.asNaira())
                tvLineTotal.text = line.total.asNaira()
            }
        }

        btnComplete.setOnClickListener { confirmComplete(sale) }
    }

    private fun confirmComplete(sale: PendingSale) {
        val displayId = getString(R.string.sale_id_format, sale.id)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.complete_sale_title)
            .setMessage(getString(R.string.complete_sale_message, displayId, sale.customer))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.action_complete) { _, _ ->
                viewModel.complete(sale.id)
                Toast.makeText(requireContext(), getString(R.string.sale_completed, displayId), Toast.LENGTH_SHORT).show()
            }
            .show()
    }
}
