package com.flexplus.pda.util

import android.content.Context
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnAttach
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.flexplus.pda.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// ---------- Window insets (the app draws edge-to-edge) ----------

data class InitialPadding(val left: Int, val top: Int, val right: Int, val bottom: Int)

fun View.doOnApplyWindowInsets(block: (View, WindowInsetsCompat, InitialPadding) -> Unit) {
    val initial = InitialPadding(paddingLeft, paddingTop, paddingRight, paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        block(view, insets, initial)
        insets
    }
    if (isAttachedToWindow) ViewCompat.requestApplyInsets(this)
    else doOnAttach { ViewCompat.requestApplyInsets(it) }
}

fun View.applyStatusBarPadding() = doOnApplyWindowInsets { view, insets, initial ->
    view.updatePadding(top = initial.top + insets.getInsets(WindowInsetsCompat.Type.statusBars()).top)
}

fun View.applyNavigationBarPadding() = doOnApplyWindowInsets { view, insets, initial ->
    view.updatePadding(bottom = initial.bottom + insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom)
}

/** Pads by the keyboard height so focused fields scroll into view. */
fun View.applyImePadding() = doOnApplyWindowInsets { view, insets, initial ->
    view.updatePadding(bottom = initial.bottom + insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
}

// ---------- Fragment helpers ----------

fun <T> Fragment.collectOnStarted(flow: Flow<T>, action: suspend (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { action(it) }
        }
    }
}

fun Fragment.hideKeyboard() {
    val window = activity?.window ?: return
    WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.ime())
}

/** Snackbar that floats above the bottom bar when it is showing. */
fun Fragment.snack(message: CharSequence) {
    val root = view ?: return
    val anchor = activity?.findViewById<View>(R.id.bottom_bar)?.takeIf { it.isVisible }
    Snackbar.make(root, message, Snackbar.LENGTH_SHORT)
        .apply { anchor?.let { anchorView = it } }
        .show()
}

fun Fragment.confirmLogout(onConfirm: () -> Unit) {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.logout_title)
        .setMessage(R.string.logout_message)
        .setNegativeButton(R.string.cancel, null)
        .setPositiveButton(R.string.menu_logout) { _, _ -> onConfirm() }
        .show()
}

// ---------- Formatting ----------

private val nairaFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US)

fun Long.asNaira(): String = "₦" + nairaFormat.format(this)

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
