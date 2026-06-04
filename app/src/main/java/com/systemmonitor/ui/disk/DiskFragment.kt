package com.systemmonitor.ui.disk

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import com.github.mikephil.charting.data.*
import com.systemmonitor.R
import com.systemmonitor.data.model.DiskStats
import com.systemmonitor.databinding.FragmentDiskBinding
import com.systemmonitor.ui.MonitorViewModel
import com.systemmonitor.utils.FormatUtils
import kotlinx.coroutines.launch

class DiskFragment : Fragment() {

    private var _b: FragmentDiskBinding? = null
    private val b get() = _b!!
    private val vm: MonitorViewModel by activityViewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentDiskBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.snapshot.collect { it?.let { snap -> update(snap.disk) } }
            }
        }
    }

    private fun update(d: DiskStats) {
        // Internal
        b.tvDiskInternalPercent.text = FormatUtils.formatPercent(d.internalUsagePercent)
        b.tvDiskInternalUsed.text    = FormatUtils.formatBytes(d.internalUsedBytes)
        b.tvDiskInternalFree.text    = FormatUtils.formatBytes(d.internalFreeBytes)
        b.tvDiskInternalTotal.text   = FormatUtils.formatBytes(d.internalTotalBytes)
        b.progressDiskInternal.progress = d.internalUsagePercent.toInt()

        // External
        val hasExternal = d.externalTotalBytes > 0
        b.cardExternalStorage.visibility = if (hasExternal) View.VISIBLE else View.GONE
        if (hasExternal) {
            b.tvDiskExternalPercent.text = FormatUtils.formatPercent(d.externalUsagePercent)
            b.tvDiskExternalUsed.text    = FormatUtils.formatBytes(d.externalUsedBytes)
            b.tvDiskExternalFree.text    = FormatUtils.formatBytes(d.externalFreeBytes)
            b.tvDiskExternalTotal.text   = FormatUtils.formatBytes(d.externalTotalBytes)
            b.progressDiskExternal.progress = d.externalUsagePercent.toInt()
        }

        // Pie chart for internal
        val entries = listOf(
            PieEntry(d.internalUsedBytes.toFloat(), "Usado"),
            PieEntry(d.internalFreeBytes.toFloat(), "Libre")
        )
        val set = PieDataSet(entries, "").apply {
            colors = listOf(
                requireContext().getColor(R.color.chart_disk),
                requireContext().getColor(R.color.usage_low)
            )
            valueTextSize = 11f
            sliceSpace = 2f
        }
        b.diskPieChart.apply {
            data = PieData(set)
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 55f
            setDrawEntryLabels(false)
            centerText = FormatUtils.formatPercent(d.internalUsagePercent)
            setCenterTextSize(16f)
            invalidate()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
