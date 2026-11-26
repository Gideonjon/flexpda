package com.flexplus.pda.ui.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.View
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.getSystemService
import androidx.core.text.bold
import androidx.core.text.buildSpannedString
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.flexplus.pda.NavGraphDirections
import com.flexplus.pda.R
import com.flexplus.pda.databinding.FragmentDashboardBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.ui.common.PendingSaleAdapter
import com.flexplus.pda.ui.common.QuickAction
import com.flexplus.pda.ui.common.listDivider
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.collectOnStarted
import com.flexplus.pda.util.confirmLogout
import com.flexplus.pda.util.doOnApplyWindowInsets
import com.flexplus.pda.util.snack

class DashboardFragment : BindingFragment<FragmentDashboardBinding>(FragmentDashboardBinding::inflate) {

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var pendingAdapter: PendingSaleAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.headerContent.applyStatusBarPadding()
        binding.content.doOnApplyWindowInsets { v, insets, initial ->
            v.updatePadding(bottom = initial.bottom + insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom)
        }

        setUpHeader()
        setUpQuickActions()
        setUpPendingSales()

        collectOnStarted(viewModel.uiState) { render(it) }
    }

    private fun render(state: DashboardUiState) = with(binding) {
        tvStoreName.text = state.storeName
        tvPhone.text = state.phone
        tvAccountYear.text = buildSpannedString {
            append(getString(R.string.account_year_prefix))
            append(" ")
            bold { append(state.accountYear.toString()) }
        }
        tvPendingSubtitle.text = resources.getQuantityString(
            R.plurals.pending_sales_subtitle, state.pendingCount, state.pendingCount
        )
        pendingAdapter.submitList(state.pendingPreview)
        rvPendingSales.isVisible = state.pendingPreview.isNotEmpty()
        tvPendingEmpty.isVisible = state.pendingPreview.isEmpty()
    }

    // ---------- Header ----------

    private fun setUpHeader() = with(binding) {
        btnNotifications.setOnClickListener {
            notificationBadge.isVisible = false
            snack(getString(R.string.no_notifications))
        }
        btnMore.setOnClickListener { showMoreMenu(it) }
        btnAccountYear.setOnClickListener { showYearPicker(it) }
        btnCopyPhone.setOnClickListener { copyPhone() }
    }

    private fun showYearPicker(anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            viewModel.availableYears.forEach { year ->
                menu.add(Menu.NONE, year, Menu.NONE, getString(R.string.account_year_format, year))
            }
            setOnMenuItemClickListener { item ->
                viewModel.selectAccountYear(item.itemId)
                true
            }
        }.show()
    }

    private fun showMoreMenu(anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menuInflater.inflate(R.menu.menu_dashboard_more, menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_settings -> openTab(R.id.settingsFragment)
                    R.id.action_profile -> openTab(R.id.profileFragment)
                    R.id.action_logout -> confirmLogout {
                        viewModel.logout()
                        findNavController().navigate(NavGraphDirections.actionGlobalLogout())
                    }
                }
                true
            }
        }.show()
    }

    private fun openTab(destinationId: Int) {
        findNavController().navigate(destinationId, null, navOptions {
            launchSingleTop = true
            popUpTo(R.id.dashboardFragment)
            anim {
                enter = R.anim.fade_in
                exit = R.anim.fade_out
                popEnter = R.anim.fade_in
                popExit = R.anim.fade_out
            }
        })
    }

    private fun copyPhone() {
        val phone = binding.tvPhone.text?.toString().orEmpty()
        requireContext().getSystemService<ClipboardManager>()
            ?.setPrimaryClip(ClipData.newPlainText(getString(R.string.label_phone), phone))
        // Android 13+ shows its own clipboard confirmation.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            snack(getString(R.string.phone_copied))
        }
    }

    // ---------- Quick actions ----------

    private fun setUpQuickActions() {
        binding.rvQuickActions.apply {
            layoutManager = GridLayoutManager(requireContext(), GRID_SPAN)
            adapter = QuickActionAdapter(::openQuickAction)
        }
        binding.btnAi.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardToAiAssistant())
        }
    }

    private fun openQuickAction(action: QuickAction) {
        findNavController().navigate(
            DashboardFragmentDirections.actionDashboardToFeature(
                title = getString(action.label),
                iconRes = action.icon,
                tintRes = action.tint,
            )
        )
    }

    // ---------- Pending sales ----------

    private fun setUpPendingSales() {
        pendingAdapter = PendingSaleAdapter { sale ->
            findNavController().navigate(DashboardFragmentDirections.actionDashboardToSaleDetail(sale.id))
        }
        binding.rvPendingSales.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pendingAdapter
            addItemDecoration(requireContext().listDivider())
        }
        binding.pendingHeader.setOnClickListener {
            findNavController().navigate(DashboardFragmentDirections.actionDashboardToPendingSales())
        }
    }

    private companion object {
        const val GRID_SPAN = 4
    }
}
