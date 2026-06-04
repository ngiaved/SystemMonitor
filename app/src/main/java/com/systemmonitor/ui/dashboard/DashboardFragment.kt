package com.systemmonitor.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.systemmonitor.R
import com.systemmonitor.data.model.SystemSnapshot
import com.systemmonitor.databinding.FragmentDashboardBinding
import com.systemmonitor.ui.MonitorViewModel
import com.systemmonitor.utils.ChartHelper
import com.systemmonitor.utils.FormatUtils
import com.systemmonitor.utils.setUsageProgress
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MonitorViewModel by activityViewModels()

    private val cpuEntries = mutableListOf<Entry>()
    private val ramEntries = mutableListOf<Entry>()
    private var tick = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ChartHelper.styleLineChart(binding.lineChart, yMax = 100f, showLegend = true, touchEnabled = true)
        observeData()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.snapshot.collect { snap ->
                    snap?.let { updateUI(it) }
                }
            }
        }
    }

    private fun updateUI(snap: SystemSnapshot) {
        val ctx = requireContext()

        // CPU card
        binding.tvCpuValue.text = FormatUtils.formatPercent(snap.cpu.usagePercent)
        binding.progressCpu.setUsageProgress(ctx, snap.cpu.usagePercent)
        binding.tvCpuCores.text = "${snap.cpu.coreCount} núcleos"
        binding.tvCpuFreq.text = if (snap.cpu.frequencyMhz > 0) "${snap.cpu.frequencyMhz} MHz" else "—"

        // RAM card
        val mem = snap.memory
        binding.tvRamValue.text = FormatUtils.formatPercent(mem.usagePercent)
        binding.progressRam.setUsageProgress(ctx, mem.usagePercent)
        binding.tvRamUsed.text  = FormatUtils.formatBytes(mem.usedBytes)
        binding.tvRamTotal.text = "/ ${FormatUtils.formatBytes(mem.totalBytes)}"

        // Disk card
        val disk = snap.disk
        binding.tvDiskValue.text = FormatUtils.formatPercent(disk.internalUsagePercent)
        binding.progressDisk.setUsageProgress(ctx, disk.internalUsagePercent)
        binding.tvDiskUsed.text  = FormatUtils.formatBytes(disk.internalUsedBytes)
        binding.tvDiskTotal.text = "/ ${FormatUtils.formatBytes(disk.internalTotalBytes)}"

        // Network card
        val net = snap.network
        binding.tvNetRx.text = "↓ ${FormatUtils.formatSpeed(net.rxSpeedBps)}"
        binding.tvNetTx.text = "↑ ${FormatUtils.formatSpeed(net.txSpeedBps)}"

        // Combined line chart
        cpuEntries.add(Entry(tick.toFloat(), snap.cpu.usagePercent))
        ramEntries.add(Entry(tick.toFloat(), mem.usagePercent))
        tick++
        if (cpuEntries.size > 30) { cpuEntries.removeAt(0); ramEntries.removeAt(0) }

        val cpuColor = ctx.getColor(R.color.chart_cpu)
        val ramColor = ctx.getColor(R.color.chart_ram)

        binding.lineChart.data = LineData(
            ChartHelper.makeLineDataSet(cpuEntries.toList(), "CPU", cpuColor),
            ChartHelper.makeLineDataSet(ramEntries.toList(), "RAM", ramColor)
        )
        binding.lineChart.notifyDataSetChanged()
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
