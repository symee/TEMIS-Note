package com.temisnote.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.temisnote.databinding.FragmentSettingsBinding
import com.temisnote.util.ThemeManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupThemeSelection()
        binding.btnAbout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("About TEMIS Note")
                .setMessage("Write. Calculate. Create. Export.\n\nVersion 1.0")
                .setPositiveButton("OK", null)
                .show()
        }
    }
    
    private fun setupThemeSelection() {
        val currentTheme = ThemeManager.getTheme(requireContext())
        when (currentTheme) {
            ThemeManager.ThemeMode.LIGHT -> binding.radioLight.isChecked = true
            ThemeManager.ThemeMode.DARK -> binding.radioDark.isChecked = true
            ThemeManager.ThemeMode.SYSTEM -> binding.radioSystem.isChecked = true
        }
        
        binding.themeGroup.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                binding.radioLight.id -> ThemeManager.ThemeMode.LIGHT
                binding.radioDark.id -> ThemeManager.ThemeMode.DARK
                else -> ThemeManager.ThemeMode.SYSTEM
            }
            ThemeManager.setTheme(requireContext(), mode)
            requireActivity().recreate()
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}