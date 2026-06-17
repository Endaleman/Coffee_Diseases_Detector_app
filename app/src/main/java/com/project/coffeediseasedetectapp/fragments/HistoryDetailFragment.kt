package com.project.coffeediseasedetectapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.data.DatabaseHelper
import com.project.coffeediseasedetectapp.databinding.FragmentHistoryDetailBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryDetailFragment : Fragment() {
    private var _binding: FragmentHistoryDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        databaseHelper = DatabaseHelper(requireContext())
        
        // Get detection ID from arguments
        val detectionId = arguments?.getInt("detection_id", -1) ?: -1
        if (detectionId == -1) {
            // Handle invalid ID
            return
        }

        // Load detection details
        val detection = databaseHelper.getDetection(detectionId)
        detection?.let { history ->
            // Load image
            Glide.with(this)
                .load(history.imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_dialog_alert)
                .into(binding.imageViewDisease)

            // Set disease name
            binding.textViewDiseaseName.text = when (history.disease) {
                "COFFEE_BERRY_DISEASE" -> getString(R.string.coffee_berry_disease)
                "COFFEE_WILT_DISEASE" -> getString(R.string.coffee_wilt_disease)
                "COFFEE_RUST_DISEASE" -> getString(R.string.coffee_rust_disease)
                else -> getString(R.string.unknown_disease)
            }

            // Set confidence
            binding.textViewConfidence.text = getString(
                R.string.confidence_level,
                String.format("%.2f", history.confidence)
            )

            // Set date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            binding.textViewDate.text = dateFormat.format(Date(history.timestamp))

            // Set recommendation
            binding.textViewRecommendation.text = history.recommendation
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(detectionId: Int): HistoryDetailFragment {
            return HistoryDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt("detection_id", detectionId)
                }
            }
        }
    }
}
