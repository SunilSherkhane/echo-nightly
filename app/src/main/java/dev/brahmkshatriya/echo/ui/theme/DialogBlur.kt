package dev.brahmkshatriya.echo.ui.theme

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build

/**
 * Turns a dialog window into a real backdrop-blur surface: the window itself
 * becomes transparent so the frosted card can show the blurred app behind it.
 *
 * Window blur needs API 33+; older devices fall back to the translucent card,
 * which still reads as glass over the liquid backdrop.
 */
fun Dialog.enableBackdropBlur() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val w = window ?: return
    val density = context.resources.displayMetrics.density
    runCatching {
        w.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        w.setBackgroundBlurRadius((48 * density).toInt())
        w.setDimAmount(0.35f)
    }
}