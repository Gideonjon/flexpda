package com.flexplus.pda.ui.feature

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.widget.ImageViewCompat
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.flexplus.pda.R
import com.flexplus.pda.databinding.FragmentFeatureBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.util.applyNavigationBarPadding
import com.flexplus.pda.util.applyStatusBarPadding

/**
 * Landing screen for each Quick Action. Replace with the real module
 * (e.g. a SellFragment) by adding a destination to nav_graph.xml.
 */
class FeatureFragment : BindingFragment<FragmentFeatureBinding>(FragmentFeatureBinding::inflate) {

    private val args: FeatureFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.applyStatusBarPadding()
        binding.root.applyNavigationBarPadding()
        binding.toolbar.title = args.title
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val tint = ContextCompat.getColor(requireContext(), args.tintRes)
        binding.ivIcon.setImageResource(args.iconRes)
        ImageViewCompat.setImageTintList(binding.ivIcon, ColorStateList.valueOf(tint))
        binding.iconBg.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(tint, 0x24))
        binding.tvTitle.text = args.title

        binding.btnBackHome.setOnClickListener {
            findNavController().popBackStack(R.id.dashboardFragment, false)
        }
    }
}
