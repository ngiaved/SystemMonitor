package com.systemmonitor.ui.memory

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import com.github.mikephil.charting.data.*
import com.systemmonitor.R
import com.systemmonitor.data.model.MemoryStats
import com.systemmonitor.databinding.FragmentMemoryBinding
import com.systemmonitor.ui.MonitorViewModel
import com.systemmonitor.utils.FormatUtils
import kotlinx.coroutines.launch

class MemoryFragment : Fragment() {

    private var _b: FragmentMemoryBinding? = null
    private val b get() = _b!!
    private val vm: MonitorViewModel by activityViewModels()
    private val history = mutableListOf<Entry>()
    private var tick = 0

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentMemoryBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        b.memLineChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
            axisRight.isEnabled = false
            xAxis.setDrawLabels(false)
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 100f
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.snapshot.collect { it?.let { s -> update(s.memory) } }
            }
        }
    }

    private fun update(m: MemoryStats) {
        b.tvMemPercent.text    = FormatUtils.formatPercent(m.usagePercent)
        b.tvMemUsed.text       = FormatUtils.formatBytes(m.usedBytes)
        b.tvMemAvail.text      = FormatUtils.formatBytes(m.availableBytes)
        b.tvMemTotal.text      = FormatUtils.formatBytes(m.totalBytes)
        b.tvMemThreshold.text  = FormatUtils.formatBytes(m.lowMemThresholdBytes)
        b.tvMemLow.text        = if (m.isLowMemory) "⚠ Memoria baja" else "✓ Normal"
        b.tvMemLow.setTextColor(
            requireContext().getColor(
                if (m.isLowMemory) R.color.usage_critical else R.color.usage_low
            )
        )
        b.memProgressBar.progress = m.usagePercent.toInt()

        // Pie chart — used vs free
        val pieEntries = listOf(
            PieEntry(m.usedBytes.toFloat(), "Usado"),
            PieEntry(m.availableBytes.toFloat(), "Libre")
        )
        val pieSet = PieDataSet(pieEntries, "").apply {
            colors = listOf(
                requireContext().getColor(R.color.chart_ram),
                requireContext().getColor(R.color.usage_low)
            )
            valueTextSize = 12f
            sliceSpace = 2f
        }
        b.memPieChart.apply {
            data = PieData(pieSet)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 55f
            setDrawEntryLabels(false)
            centerText = FormatUtils.formatPercent(m.usagePercent)
            setCenterTextSize(16f)
            invalidate()
        }

        // History line
        history.add(Entry(tick++.toFloat(), m.usagePercent))
        if (history.size > 60) history.removeAt(0)
        val set = LineDataSet(history.toList(), "RAM").apply {
            color = requireContext().getColor(R.color.chart_ram)
            lineWidth = 2f
            setDrawCircles(false)
            valueTextSize = 0f
            setDrawFilled(true)
            fillAlpha = 40
            fillColor = color
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        b.memLineChart.data = LineData(set)
        b.memLineChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
