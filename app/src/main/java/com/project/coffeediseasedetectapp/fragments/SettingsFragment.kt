package com.project.coffeediseasedetectapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.databinding.FragmentSettingsBinding
import com.project.coffeediseasedetectapp.utils.LanguageManager
import com.project.coffeediseasedetectapp.utils.ThemeManager
import com.project.coffeediseasedetectapp.utils.AppLanguage

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var languageManager: LanguageManager
    private lateinit var themeManager: ThemeManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        languageManager = LanguageManager(requireContext())
        themeManager = ThemeManager(requireContext())
        
        setupLanguageSpinner()
        setupThemeToggle()
        setupAboutButton()
    }

    private fun setupLanguageSpinner() {
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            languages
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerLanguage.adapter = adapter
        
        // Set current language
        val currentLanguageCode = languageManager.getCurrentLanguage().code
        val currentLanguageName = when (currentLanguageCode) {
            "en" -> getString(R.string.english)
            "am" -> getString(R.string.amharic)
            "om" -> getString(R.string.language_oromifa)
            "gd" -> getString(R.string.language_gedeo)
            else -> getString(R.string.english)
        }
        val position = languages.indexOf(currentLanguageName)
        if (position != -1) {
            binding.spinnerLanguage.setSelection(position)
        }

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedLanguage = when (languages[position]) {
                    getString(R.string.english) -> "en"
                    getString(R.string.amharic) -> "am"
                    getString(R.string.language_oromifa) -> "om"
                    getString(R.string.language_gedeo) -> "gd"
                    else -> "en"
                }
                if (selectedLanguage != currentLanguageCode) {
                    languageManager.setLanguage(AppLanguage.fromCode(selectedLanguage))
                // Force activity recreation for immediate UI update
                requireActivity().recreate()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupThemeToggle() {
        binding.switchTheme.isChecked = themeManager.isDarkMode()
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            themeManager.setDarkMode(isChecked)
        }
    }

    private fun setupAboutButton() {
        binding.buttonAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun showAboutDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_about, null)

        MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .setPositiveButton(getString(R.string.ok), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
