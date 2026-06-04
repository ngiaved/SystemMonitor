package com.systemmonitor.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.systemmonitor.R
import com.systemmonitor.databinding.ActivityMainBinding
import com.systemmonitor.ui.cpu.CpuFragment
import com.systemmonitor.ui.dashboard.DashboardFragment
import com.systemmonitor.ui.disk.DiskFragment
import com.systemmonitor.ui.memory.MemoryFragment
import com.systemmonitor.ui.network.NetworkFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    val viewModel: MonitorViewModel by viewModels()

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or denied — service works either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupTabs()
        requestNotificationPermission()
        observeServiceState()

        // Auto-start service when the app opens for the first time
        viewModel.startService()
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private fun setupTabs() {
        val pages = listOf(
            DashboardFragment(),
            CpuFragment(),
            MemoryFragment(),
            DiskFragment(),
            NetworkFragment()
        )
        val labels = listOf("Panel", "CPU", "RAM", "Disco", "Red")
        val icons  = listOf(
            R.drawable.ic_dashboard,
            R.drawable.ic_cpu,
            R.drawable.ic_memory,
            R.drawable.ic_disk,
            R.drawable.ic_network
        )

        binding.viewPager.apply {
            adapter = object : FragmentStateAdapter(this@MainActivity) {
                override fun getItemCount() = pages.size
                override fun createFragment(position: Int) = pages[position]
            }
            // Keep all fragments alive so charts continue updating off-screen
            offscreenPageLimit = pages.size
        }

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, pos ->
            tab.text    = labels[pos]
            tab.setIcon(icons[pos])
        }.attach()
    }

    // ── Observers ─────────────────────────────────────────────────────────────

    private fun observeServiceState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.serviceRunning.collect { running ->
                    supportActionBar?.subtitle = if (running) "● Activo" else "○ Detenido"
                }
            }
        }
    }

    // ── Permissions ───────────────────────────────────────────────────────────

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ── Options menu ──────────────────────────────────────────────────────────

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_settings -> {
            startActivity(android.content.Intent(this, SettingsActivity::class.java))
            true
        }
        R.id.action_toggle -> {
            viewModel.toggleService()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
