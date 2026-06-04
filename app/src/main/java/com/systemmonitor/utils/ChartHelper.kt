package com.systemmonitor.utils

import android.content.Context
import android.graphics.Color
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.systemmonitor.R

/**
 * Centralised chart configuration so every fragment uses the exact same
 * dark-theme aesthetic — no copy-paste styling scattered across fragments.
 */
object ChartHelper {

    private val TRANSPARENT = Color.TRANSPARENT

    // ──────────────────────────────────────────────────────────────────────────
    // LineChart
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Applies the app's dark-theme style to a [LineChart].
     *
     * @param chart         the chart to configure
     * @param yMax          maximum value on the Y axis (100 for percentages, 0 = auto)
     * @param showLegend    whether to render the legend
     * @param touchEnabled  allow drag/pinch-zoom
     */
    fun styleLineChart(
        chart: LineChart,
        yMax: Float = 100f,
        showLegend: Boolean = false,
        touchEnabled: Boolean = false
    ) {
        chart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setBackgroundColor(TRANSPARENT)
            setTouchEnabled(touchEnabled)
            isDragEnabled    = touchEnabled
            isScaleXEnabled  = touchEnabled
            isScaleYEnabled  = false
            setPinchZoom(false)
            setNoDataText("Esperando datos…")
            setNoDataTextColor(Color.parseColor("#8B949E"))

            legend.apply {
                isEnabled    = showLegend
                textColor    = Color.parseColor("#8B949E")
                textSize     = 10f
                form         = Legend.LegendForm.LINE
                formLineWidth = 2f
            }

            xAxis.apply {
                position           = XAxis.XAxisPosition.BOTTOM
                setDrawLabels(false)
                setDrawGridLines(false)
                setDrawAxisLine(false)
                axisLineColor      = Color.parseColor("#21262D")
            }

            axisLeft.apply {
                if (yMax > 0) axisMaximum = yMax
                axisMinimum  = 0f
                gridColor    = Color.parseColor("#21262D")
                textColor    = Color.parseColor("#8B949E")
                textSize     = 9f
                setDrawAxisLine(false)
                gridLineWidth = 0.5f
            }

            axisRight.isEnabled = false
        }
    }

    /**
     * Creates a styled [LineDataSet] for the dark theme.
     */
    fun makeLineDataSet(
        entries: List<Entry>,
        label: String,
        lineColor: Int,
        fillColor: Int = lineColor,
        fillAlpha: Int = 35,
        axisDep: YAxis.AxisDependency = YAxis.AxisDependency.LEFT
    ): LineDataSet = LineDataSet(entries, label).apply {
        color              = lineColor
        lineWidth          = 2f
        setDrawCircles(false)
        setDrawValues(false)
        mode               = LineDataSet.Mode.CUBIC_BEZIER
        cubicIntensity     = 0.2f
        this.axisDependency = axisDep
        setDrawFilled(true)
        this.fillAlpha     = fillAlpha
        this.fillColor     = fillColor
    }

    // ──────────────────────────────────────────────────────────────────────────
    // BarChart
    // ──────────────────────────────────────────────────────────────────────────

    fun styleBarChart(chart: BarChart, yMax: Float = 100f) {
        chart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setBackgroundColor(TRANSPARENT)
            setTouchEnabled(false)
            legend.isEnabled      = false
            setFitBars(true)

            xAxis.apply {
                position           = XAxis.XAxisPosition.BOTTOM
                granularity        = 1f
                textColor          = Color.parseColor("#8B949E")
                textSize           = 9f
                setDrawGridLines(false)
                setDrawAxisLine(false)
            }

            axisLeft.apply {
                axisMinimum  = 0f
                axisMaximum  = yMax
                gridColor    = Color.parseColor("#21262D")
                textColor    = Color.parseColor("#8B949E")
                textSize     = 9f
                setDrawAxisLine(false)
                gridLineWidth = 0.5f
            }

            axisRight.isEnabled = false
        }
    }

    fun styleBarDataSet(set: BarDataSet, colors: List<Int>) {
        set.apply {
            setColors(colors)
            valueTextSize  = 8f
            valueTextColor = Color.parseColor("#8B949E")
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float) = "%.0f%%".format(value)
            }
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // PieChart
    // ──────────────────────────────────────────────────────────────────────────

    fun stylePieChart(
        chart: PieChart,
        centerText: String = "",
        centerTextSize: Float = 16f
    ) {
        chart.apply {
            description.isEnabled   = false
            setBackgroundColor(TRANSPARENT)
            isDrawHoleEnabled        = true
            holeRadius               = 58f
            transparentCircleRadius  = 62f
            setHoleColor(Color.TRANSPARENT)
            setTransparentCircleColor(Color.parseColor("#161B22"))
            setTransparentCircleAlpha(80)
            setDrawEntryLabels(false)
            this.centerText          = centerText
            setCenterTextSize(centerTextSize)
            setCenterTextColor(Color.parseColor("#EAEEF4"))
            setUsePercentValues(false)
            rotationAngle            = -90f
            isRotationEnabled        = false

            legend.apply {
                isEnabled    = true
                textColor    = Color.parseColor("#8B949E")
                textSize     = 10f
                form         = Legend.LegendForm.CIRCLE
                formSize     = 8f
            }
        }
    }

    fun stylePieDataSet(set: PieDataSet, colors: List<Int>) {
        set.apply {
            setColors(colors)
            sliceSpace          = 3f
            selectionShift      = 4f
            setDrawValues(false)
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Helpers
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns a color int based on usage percentage:
     *   < 40  → green, < 60 → yellow-orange, < 80 → orange, ≥ 80 → red
     */
    fun usageColor(context: Context, percent: Float): Int = context.getColor(
        when {
            percent < 40f -> R.color.usage_low
            percent < 60f -> R.color.usage_medium
            percent < 80f -> R.color.usage_high
            else          -> R.color.usage_critical
        }
    )
}
