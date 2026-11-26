package com.flexplus.pda.ui.profile

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import com.flexplus.pda.NavGraphDirections
import com.flexplus.pda.databinding.FragmentProfileBinding
import com.flexplus.pda.flexApp
import com.flexplus.pda.ui.common.BindingFragment
import com.flexplus.pda.util.applyStatusBarPadding
import com.flexplus.pda.util.confirmLogout

class ProfileFragment : BindingFragment<FragmentProfileBinding>(FragmentProfileBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.content.applyStatusBarPadding()

        val app = requireContext().flexApp
        val session = app.session
        val storeName = session.storeName.orEmpty()

        with(binding) {
            tvAvatar.text = initials(storeName)
            tvStoreName.text = storeName
            tvUserId.text = session.userId.orEmpty()
            tvClientId.text = session.clientId.orEmpty()
            tvServer.text = session.server.orEmpty()
            tvPhone.text = session.phone.orEmpty()

            btnLogout.setOnClickListener {
                confirmLogout {
                    session.logout()
                    app.salesRepository.reset()
                    findNavController().navigate(NavGraphDirections.actionGlobalLogout())
                }
            }
        }
    }

    private fun initials(name: String): String =
        name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
}
