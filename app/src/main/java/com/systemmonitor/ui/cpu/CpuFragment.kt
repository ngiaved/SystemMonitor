package com.systemmonitor.ui.cpu

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.systemmonitor.R
import com.systemmonitor.databinding.FragmentCpuBinding
import com.systemmonitor.data.model.CpuStats
import com.systemmonitor.ui.MonitorViewModel
import com.systemmonitor.utils.FormatUtils
import kotlinx.coroutines.launch

class CpuFragment : Fragment() {

    private var _binding: FragmentCpuBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MonitorViewModel by activityViewModels()

    private val historyEntries = mutableListOf<Entry>()
    private var tick = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCpuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupLineChart()
        setupBarChart()
        observeData()
    }

    private fun setupLineChart() = binding.cpuLineChart.apply {
        description.isEnabled = false
        legend.isEnabled       = false
        setTouchEnabled(false)
        axisRight.isEnabled    = false
        xAxis.setDrawLabels(false)
        axisLeft.axisMinimum   = 0f
        axisLeft.axisMaximum   = 100f
    }

    private fun setupBarChart() = binding.cpuBarChart.apply {
        description.isEnabled = false
        legend.isEnabled       = false
        setTouchEnabled(false)
        axisRight.isEnabled    = false
        axisLeft.axisMinimum   = 0f
        axisLeft.axisMaximum   = 100f
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.snapshot.collect { snap ->
                    snap?.let { updateCpuUI(it.cpu) }
                }
            }
        }
    }

    private fun updateCpuUI(cpu: CpuStats) {
        // Header
        binding.tvCpuPercent.text = FormatUtils.formatPercent(cpu.usagePercent)
        binding.tvCpuCoreCount.text = "${cpu.coreCount} núcleos"
        binding.tvCpuFrequency.text =
            if (cpu.frequencyMhz > 0) "${cpu.frequencyMhz} MHz" else "Frecuencia N/D"
        binding.cpuProgressBar.progress = cpu.usagePercent.toInt()

        // History line chart
        historyEntries.add(Entry(tick.toFloat(), cpu.usagePercent))
        if (historyEntries.size > 60) historyEntries.removeAt(0)
        tick++

        val set = LineDataSet(historyEntries.toList(), "CPU").apply {
            color = requireContext().getColor(R.color.chart_cpu)
            valueTextSize = 0f
            lineWidth = 2.5f
            setDrawCircles(false)
            setDrawFilled(true)
            fillAlpha = 40
            fillColor = requireContext().getColor(R.color.chart_cpu)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        binding.cpuLineChart.data = LineData(set)
        binding.cpuLineChart.notifyDataSetChanged()
        binding.cpuLineChart.invalidate()

        // Per-core bar chart
        if (cpu.coreUsages.isNotEmpty()) {
            binding.cpuBarChart.visibility = View.VISIBLE
            binding.tvCoresTitle.visibility = View.VISIBLE

            val entries = cpu.coreUsages.mapIndexed { i, usage ->
                BarEntry(i.toFloat(), usage)
            }
            val barSet = BarDataSet(entries, "Núcleos").apply {
                val colors = cpu.coreUsages.map { usage ->
                    when {
                        usage > 80 -> requireContext().getColor(R.color.usage_critical)
                        usage > 60 -> requireContext().getColor(R.color.usage_high)
                        usage > 40 -> requireContext().getColor(R.color.usage_medium)
                        else       -> requireContext().getColor(R.color.usage_low)
                    }
                }
                setColors(colors)
                valueTextSize = 9f
                valueFormatter = com.github.mikephil.charting.formatter.PercentFormatter()
            }
            binding.cpuBarChart.data = BarData(barSet).apply { barWidth = 0.5f }
            binding.cpuBarChart.xAxis.apply {
                setLabelCount(cpu.coreUsages.size)
                granularity = 1f
            }
            binding.cpuBarChart.notifyDataSetChanged()
            binding.cpuBarChart.invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
