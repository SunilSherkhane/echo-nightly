package dev.brahmkshatriya.echo.ui.settings

import dev.brahmkshatriya.echo.R
import dev.brahmkshatriya.echo.common.models.ImageHolder.Companion.toResourceImageHolder

class HistoryFragment : BaseSettingsFragment() {
    override val title get() = getString(R.string.history)
    override val icon get() = R.drawable.ic_history.toResourceImageHolder()
    override val creator = { HistoryStatsFragment() }
}