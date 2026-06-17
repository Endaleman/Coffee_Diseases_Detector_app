package com.project.coffeediseasedetectapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Apply animations
        binding.logoImage.startAnimation(
            AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
        )
        
        binding.welcomeText.startAnimation(
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up)
        )
        
        binding.descriptionText.startAnimation(
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
