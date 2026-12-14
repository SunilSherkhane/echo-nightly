package dev.brahmkshatriya.echo.ui.settings

import android.os.Handler
import android.os.Looper
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import dev.brahmkshatriya.echo.databinding.FragmentHistoryStatsBinding
import dev.brahmkshatriya.echo.playback.HistoryManager
import dev.brahmkshatriya.echo.ui.common.UiViewModel.Companion.applyContentInsets
import dev.brahmkshatriya.echo.ui.common.UiViewModel.Companion.applyInsets
import dev.brahmkshatriya.echo.utils.ui.AutoClearedValue.Companion.autoCleared
import java.text.NumberFormat
import java.util.Locale

class HistoryStatsFragment : Fragment() {

    private var binding: FragmentHistoryStatsBinding by autoCleared()
    private val handler = Handler(Looper.getMainLooper())

    private val update = object : Runnable {
        override fun run() {
            bind()
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentHistoryStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        HistoryManager.init(requireContext())
        binding.root.apply {
            clipToPadding = false
            applyInsets { applyContentInsets(it) }
            isVerticalScrollBarEnabled = false
        }
        bind()
        handler.post(update)
    }

    override fun onDestroyView() {
        handler.removeCallbacks(update)
        super.onDestroyView()
    }

    private fun bind() {
        val plays = HistoryManager.plays()
        val listenMs = HistoryManager.listenMs()
        val count = NumberFormat.getNumberInstance(Locale.getDefault()).format(plays)
        val hours = String.format(Locale.getDefault(), "%.1f h", listenMs / 3_600_000.0)
        binding.songsValue.text = count
        binding.hoursValue.text = hours
    }
}