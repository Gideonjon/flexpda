package com.flexplus.pda

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.navigation.FloatingWindow
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.flexplus.pda.databinding.ActivityMainBinding
import com.flexplus.pda.util.doOnApplyWindowInsets

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    /** Destinations that show the floating bottom bar. */
    private val tabDestinations = setOf(
        R.id.dashboardFragment,
        R.id.settingsFragment,
        R.id.subscriptionFragment,
        R.id.profileFragment,
    )

    /** Destinations whose top area is dark, so status-bar icons should be light. */
    private val darkTopDestinations = setOf(
        R.id.serverLoginFragment,
        R.id.userLoginFragment,
        R.id.dashboardFragment,
    )

    private val authDestinations = setOf(R.id.serverLoginFragment, R.id.userLoginFragment)

    private val tabs: List<Pair<View, Int>> by lazy {
        with(binding.bottomBar) {
            listOf(
                tabHome to R.id.dashboardFragment,
                tabSettings to R.id.settingsFragment,
                tabSubscription to R.id.subscriptionFragment,
                tabProfile to R.id.profileFragment,
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = binding.navHost.getFragment<NavHostFragment>()
        navController = navHost.navController

        // Skip the login flow when a session already exists.
        val graph = navController.navInflater.inflate(R.navigation.nav_graph).apply {
            setStartDestination(
                if (flexApp.session.isLoggedIn) R.id.dashboardFragment else R.id.serverLoginFragment
            )
        }
        navController.setGraph(graph, intent.extras)

        setUpBottomBar()
        navController.addOnDestinationChangedListener { _, destination, _ -> onDestinationChanged(destination) }
    }

    private fun setUpBottomBar() {
        val baseMargin = resources.getDimensionPixelSize(R.dimen.bottom_bar_margin)
        binding.bottomBar.root.doOnApplyWindowInsets { view, insets, _ ->
            val navBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.updateLayoutParams<ViewGroup.MarginLayoutParams> { bottomMargin = baseMargin + navBar }
        }
        tabs.forEach { (view, destinationId) -> view.setOnClickListener { openTab(destinationId) } }
    }

    private fun openTab(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return
        if (destinationId == R.id.dashboardFragment) {
            navController.popBackStack(R.id.dashboardFragment, false)
            return
        }
        navController.navigate(destinationId, null, navOptions {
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

    private fun onDestinationChanged(destination: NavDestination) {
        // Bottom sheets float over the current screen; keep its chrome as is.
        if (destination is FloatingWindow) return

        binding.bottomBar.root.isVisible = destination.id in tabDestinations
        tabs.forEach { (view, id) -> view.isSelected = id == destination.id }

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = destination.id !in darkTopDestinations
            isAppearanceLightNavigationBars = destination.id !in authDestinations
        }
    }
}
