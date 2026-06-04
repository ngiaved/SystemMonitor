package com.systemmonitor.ui.network

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.*
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.systemmonitor.R
import com.systemmonitor.data.model.NetworkStats
import com.systemmonitor.databinding.FragmentNetworkBinding
import com.systemmonitor.ui.MonitorViewModel
import com.systemmonitor.utils.FormatUtils
import kotlinx.coroutines.launch

class NetworkFragment : Fragment() {

    private var _b: FragmentNetworkBinding? = null
    private val b get() = _b!!
    private val vm: MonitorViewModel by activityViewModels()

    private val rxEntries = mutableListOf<Entry>()
    private val txEntries = mutableListOf<Entry>()
    private var tick = 0

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentNetworkBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        b.netLineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            axisRight.isEnabled = false
            xAxis.setDrawLabels(false)
            axisLeft.axisMinimum = 0f
            legend.isEnabled = true
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.snapshot.collect { it?.let { s -> update(s.network) } }
            }
        }
    }

    private fun update(n: NetworkStats) {
        b.tvNetRxSpeed.text   = "↓ ${FormatUtils.formatSpeed(n.rxSpeedBps)}"
        b.tvNetTxSpeed.text   = "↑ ${FormatUtils.formatSpeed(n.txSpeedBps)}"
        b.tvNetRxTotal.text   = FormatUtils.formatBytes(n.rxBytes)
        b.tvNetTxTotal.text   = FormatUtils.formatBytes(n.txBytes)
        b.tvNetMobileRx.text  = FormatUtils.formatBytes(n.mobileRxBytes)
        b.tvNetMobileTx.text  = FormatUtils.formatBytes(n.mobileTxBytes)
        b.tvNetWifiRx.text    = FormatUtils.formatBytes(n.wifiRxBytes)
        b.tvNetWifiTx.text    = FormatUtils.formatBytes(n.wifiTxBytes)

        rxEntries.add(Entry(tick.toFloat(), n.rxSpeedBps.toFloat()))
        txEntries.add(Entry(tick.toFloat(), n.txSpeedBps.toFloat()))
        tick++
        if (rxEntries.size > 60) { rxEntries.removeAt(0); txEntries.removeAt(0) }

        val rxColor = requireContext().getColor(R.color.chart_rx)
        val txColor = requireContext().getColor(R.color.chart_tx)

        fun makeSet(entries: List<Entry>, label: String, color: Int) =
            LineDataSet(entries, label).apply {
                this.color = color
                lineWidth = 2f
                setDrawCircles(false)
                valueTextSize = 0f
                setDrawFilled(true)
                fillAlpha = 30
                fillColor = color
                mode = LineDataSet.Mode.CUBIC_BEZIER
                axisDependency = YAxis.AxisDependency.LEFT
            }

        b.netLineChart.data = LineData(
            makeSet(rxEntries.toList(), "Descarga", rxColor),
            makeSet(txEntries.toList(), "Subida", txColor)
        )
        b.netLineChart.notifyDataSetChanged()
        b.netLineChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
