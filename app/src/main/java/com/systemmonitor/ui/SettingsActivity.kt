package com.systemmonitor.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.systemmonitor.R
import com.systemmonitor.databinding.ActivitySettingsBinding
import com.systemmonitor.utils.PreferenceHelper

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.settings_container, SettingsFragment())
                .commit()
        }
    }

    // ── Settings Fragment ─────────────────────────────────────────────────────

    class SettingsFragment : PreferenceFragmentCompat() {

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)
            wireIntervalPref()
            wireBootPref()
            showCurrentInterval()
        }

        /** Updates the interval in SharedPreferences; the service reads it on next restart. */
        private fun wireIntervalPref() {
            findPreference<ListPreference>("sample_interval")
                ?.setOnPreferenceChangeListener { _, newValue ->
                    val ms = (newValue as? String)?.toLongOrNull() ?: return@setOnPreferenceChangeListener false
                    PreferenceHelper.setInterval(requireContext(), ms)
                    true
                }
        }

        private fun wireBootPref() {
            findPreference<SwitchPreferenceCompat>("start_on_boot")
                ?.setOnPreferenceChangeListener { _, newValue ->
                    PreferenceHelper.setStartOnBoot(requireContext(), newValue as Boolean)
                    true
                }
        }

        private fun showCurrentInterval() {
            val pref = findPreference<ListPreference>("sample_interval") ?: return
            val ms   = PreferenceHelper.getInterval(requireContext())
            pref.value = ms.toString()
        }
    }
}
