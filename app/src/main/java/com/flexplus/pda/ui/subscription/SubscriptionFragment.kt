package com.flexplus.pda.ui.subscription

import android.os.Bundle
import android.view.View
import com.flexplus.pda.R
import com.flexplus.pda.databinding.FragmentSubscriptionBinding
import com.flexplus.pda.databinding.ItemPlanFeatureBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.snack

class SubscriptionFragment : BindingFragment<FragmentSubscriptionBinding>(FragmentSubscriptionBinding::inflate) {

    private val features = listOf(
        R.string.plan_feature_1,
        R.string.plan_feature_2,
        R.string.plan_feature_3,
        R.string.plan_feature_4,
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.content.applyStatusBarPadding()

        features.forEach { text ->
            ItemPlanFeatureBinding.inflate(layoutInflater, binding.featuresContainer, true).root.setText(text)
        }
        binding.btnManage.setOnClickListener { snack(getString(R.string.manage_plan_soon)) }
    }
}
