package com.flexplus.pda.ui.ai

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.widget.ImageViewCompat
import androidx.core.widget.doAfterTextChanged
import androidx.navigation.fragment.findNavController
import com.flexplus.pda.R
import com.flexplus.pda.databinding.ItemAiSuggestionBinding
import com.flexplus.pda.databinding.SheetAiAssistantBinding
import com.flexplus.pda.ui.common.QuickAction
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Lightweight "AI" launcher: matches a typed request to a Quick Action and opens it.
 * Swap [matchAction] for a call to your LLM/intent backend when it's ready.
 */
class AiAssistantSheet : BottomSheetDialogFragment() {

    private var _binding: SheetAiAssistantBinding? = null
    private val binding get() = checkNotNull(_binding)

    private val suggestions = listOf(
        R.string.ai_suggest_sell to QuickAction.SELL,
        R.string.ai_suggest_stock to QuickAction.STOCK_BALANCES,
        R.string.ai_suggest_report to QuickAction.SALES_REPORT,
        R.string.ai_suggest_balances to QuickAction.CUSTOMER_BALANCES,
    )

    private val keywords = linkedMapOf(
        "price" to QuickAction.PRICE_LIST,
        "credit" to QuickAction.CREDIT_SALES,
        "payment" to QuickAction.CUSTOMER_PAYMENTS,
        "balance" to QuickAction.CUSTOMER_BALANCES,
        "receive" to QuickAction.RECEIVE_GOODS,
        "goods" to QuickAction.RECEIVE_GOODS,
        "report" to QuickAction.SALES_REPORT,
        "item" to QuickAction.STOCK_ITEM,
        "stock" to QuickAction.STOCK_BALANCES,
        "customer" to QuickAction.CUSTOMERS,
        "sell" to QuickAction.SELL,
        "sale" to QuickAction.SELL,
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        SheetAiAssistantBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        suggestions.forEach { (text, action) -> addSuggestion(text, action) }

        binding.etPrompt.doAfterTextChanged { binding.tilPrompt.error = null }
        binding.tilPrompt.setEndIconOnClickListener { handlePrompt() }
        binding.etPrompt.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                handlePrompt(); true
            } else false
        }
    }

    private fun addSuggestion(@StringRes text: Int, action: QuickAction) {
        val tint = ContextCompat.getColor(requireContext(), action.tint)
        ItemAiSuggestionBinding.inflate(layoutInflater, binding.suggestionsContainer, true).apply {
            tvText.setText(text)
            ivIcon.setImageResource(action.icon)
            ImageViewCompat.setImageTintList(ivIcon, ColorStateList.valueOf(tint))
            iconBg.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(tint, 0x24))
            root.setOnClickListener { open(action) }
        }
    }

    private fun handlePrompt() {
        val prompt = binding.etPrompt.text?.toString().orEmpty()
        val action = matchAction(prompt)
        if (action != null) {
            open(action)
        } else {
            binding.tilPrompt.error = getString(R.string.ai_not_understood)
        }
    }

    private fun matchAction(prompt: String): QuickAction? {
        val text = prompt.lowercase()
        if (text.isBlank()) return null
        return keywords.entries.firstOrNull { (keyword, _) -> keyword in text }?.value
    }

    private fun open(action: QuickAction) {
        findNavController().navigate(
            AiAssistantSheetDirections.actionAiAssistantToFeature(
                title = getString(action.label),
                iconRes = action.icon,
                tintRes = action.tint,
            )
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
