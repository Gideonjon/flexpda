package com.flexplus.pda.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.flexplus.pda.R
import com.flexplus.pda.databinding.SheetForgotPasswordBinding
import com.flexplus.pda.flexApp
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class ForgotPasswordSheet : BottomSheetDialogFragment() {

    private var _binding: SheetForgotPasswordBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        SheetForgotPasswordBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.etEmail.doAfterTextChanged { binding.tilEmail.error = null }
        binding.etEmail.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                send(); true
            } else false
        }
        binding.btnSend.setOnClickListener { send() }
    }

    private fun send() {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.error_email_invalid)
            return
        }
        setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            requireContext().flexApp.authRepository.requestPasswordReset(email)
            Toast.makeText(requireContext(), getString(R.string.reset_sent, email), Toast.LENGTH_LONG).show()
            dismiss()
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.tilEmail.isEnabled = !loading
        binding.btnSend.isClickable = !loading
        binding.btnSend.text = if (loading) "" else getString(R.string.action_send_link)
        binding.progress.isVisible = loading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
