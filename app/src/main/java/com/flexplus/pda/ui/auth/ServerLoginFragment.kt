package com.flexplus.pda.ui.auth

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.flexplus.pda.R
import com.flexplus.pda.databinding.FragmentServerLoginBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.ui.common.NoFilterArrayAdapter
import com.flexplus.pda.util.applyImePadding
import com.flexplus.pda.util.applyNavigationBarPadding
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.collectOnStarted
import com.flexplus.pda.util.hideKeyboard
import com.flexplus.pda.util.snack

/** Step 1 — Client ID, password and server. */
class ServerLoginFragment : BindingFragment<FragmentServerLoginBinding>(FragmentServerLoginBinding::inflate) {

    private val viewModel: ServerLoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.top.root.applyStatusBarPadding()
        binding.sheet.applyNavigationBarPadding()
        binding.scroll.applyImePadding()

        binding.top.btnBack.setOnClickListener { requireActivity().finish() }
        setUpServerDropdown()

        binding.etClientId.doAfterTextChanged { viewModel.clearIdError() }
        binding.etPassword.doAfterTextChanged { viewModel.clearPasswordError() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit(); true
            } else false
        }
        binding.btnProcess.setOnClickListener { submit() }

        collectOnStarted(viewModel.state) { render(it) }
        collectOnStarted(viewModel.events) { event ->
            when (event) {
                LoginEvent.Success -> findNavController().navigate(
                    ServerLoginFragmentDirections.actionServerLoginToUserLogin()
                )
                is LoginEvent.Failure -> snack(event.message)
            }
        }
    }

    private fun setUpServerDropdown() {
        val servers = resources.getStringArray(R.array.servers).toList()
        binding.actvServer.setAdapter(NoFilterArrayAdapter(requireContext(), R.layout.item_dropdown, servers))
        if (binding.actvServer.text.isNullOrEmpty()) {
            val initial = viewModel.lastServer?.takeIf { it in servers } ?: servers.first()
            binding.actvServer.setText(initial, false)
        }
    }

    private fun submit() {
        hideKeyboard()
        viewModel.connect(
            clientId = binding.etClientId.text?.toString().orEmpty(),
            password = binding.etPassword.text?.toString().orEmpty(),
            server = binding.actvServer.text?.toString().orEmpty(),
        )
    }

    private fun render(state: LoginUiState) = with(binding) {
        tilClientId.error = state.idError?.let { getString(it) }
        tilPassword.error = state.passwordError?.let { getString(it) }
        tilClientId.isEnabled = !state.loading
        tilPassword.isEnabled = !state.loading
        tilServer.isEnabled = !state.loading
        btnProcess.isClickable = !state.loading
        btnProcess.text = if (state.loading) "" else getString(R.string.action_process)
        progress.isVisible = state.loading
    }
}
