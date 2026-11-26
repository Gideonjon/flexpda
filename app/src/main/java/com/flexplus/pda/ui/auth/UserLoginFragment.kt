package com.flexplus.pda.ui.auth

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.flexplus.pda.R
import com.flexplus.pda.databinding.FragmentUserLoginBinding
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.util.applyImePadding
import com.flexplus.pda.util.applyNavigationBarPadding
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.collectOnStarted
import com.flexplus.pda.util.hideKeyboard
import com.flexplus.pda.util.snack

/** Step 2 — User ID and password for the connected client. */
class UserLoginFragment : BindingFragment<FragmentUserLoginBinding>(FragmentUserLoginBinding::inflate) {

    private val viewModel: UserLoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.top.root.applyStatusBarPadding()
        binding.sheet.applyNavigationBarPadding()
        binding.scroll.applyImePadding()

        binding.top.btnBack.setOnClickListener { findNavController().navigateUp() }

        val clientId = viewModel.clientId
        binding.tvConnection.isVisible = clientId != null
        if (clientId != null) {
            binding.tvConnection.text = getString(R.string.connected_to, clientId, viewModel.server.orEmpty())
        }

        binding.etUserId.doAfterTextChanged { viewModel.clearIdError() }
        binding.etPassword.doAfterTextChanged { viewModel.clearPasswordError() }
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit(); true
            } else false
        }
        binding.btnProcess.setOnClickListener { submit() }
        binding.btnForgotPassword.setOnClickListener {
            findNavController().navigate(UserLoginFragmentDirections.actionUserLoginToForgotPassword())
        }

        collectOnStarted(viewModel.state) { render(it) }
        collectOnStarted(viewModel.events) { event ->
            when (event) {
                LoginEvent.Success -> findNavController().navigate(
                    UserLoginFragmentDirections.actionUserLoginToDashboard()
                )
                is LoginEvent.Failure -> snack(event.message)
            }
        }
    }

    private fun submit() {
        hideKeyboard()
        viewModel.login(
            userId = binding.etUserId.text?.toString().orEmpty(),
            password = binding.etPassword.text?.toString().orEmpty(),
        )
    }

    private fun render(state: LoginUiState) = with(binding) {
        tilUserId.error = state.idError?.let { getString(it) }
        tilPassword.error = state.passwordError?.let { getString(it) }
        tilUserId.isEnabled = !state.loading
        tilPassword.isEnabled = !state.loading
        btnForgotPassword.isEnabled = !state.loading
        btnProcess.isClickable = !state.loading
        btnProcess.text = if (state.loading) "" else getString(R.string.action_process)
        progress.isVisible = state.loading
    }
}
