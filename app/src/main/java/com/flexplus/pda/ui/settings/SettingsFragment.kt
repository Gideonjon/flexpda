package com.flexplus.pda.ui.settings

import android.os.Bundle
import android.view.View
import com.flexplus.pda.BuildConfig
import com.flexplus.pda.databinding.FragmentSettingsBinding
import com.flexplus.pda.flexApp
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.util.applyStatusBarPadding

class SettingsFragment : BindingFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.content.applyStatusBarPadding()

        val app = requireContext().flexApp
        val settings = app.settings

        with(binding) {
            switchNotifications.isChecked = settings.notificationsEnabled
            switchAutoPrint.isChecked = settings.autoPrintReceipts
            switchOffline.isChecked = settings.offlineMode

            switchNotifications.setOnCheckedChangeListener { _, checked -> settings.notificationsEnabled = checked }
            switchAutoPrint.setOnCheckedChangeListener { _, checked -> settings.autoPrintReceipts = checked }
            switchOffline.setOnCheckedChangeListener { _, checked -> settings.offlineMode = checked }

            tvConnection.text = listOfNotNull(app.session.clientId, app.session.server).joinToString(" · ")
            tvVersion.text = BuildConfig.VERSION_NAME
        }
    }
}
