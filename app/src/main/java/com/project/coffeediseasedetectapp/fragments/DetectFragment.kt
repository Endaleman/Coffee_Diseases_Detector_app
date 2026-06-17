package com.project.coffeediseasedetectapp.fragments

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.graphics.ImageDecoder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.databinding.FragmentDetectBinding
import com.project.coffeediseasedetectapp.ml.CoffeeDiseaseCNN
import com.project.coffeediseasedetectapp.ml.Disease
import com.project.coffeediseasedetectapp.data.DatabaseHelper
import com.project.coffeediseasedetectapp.data.DetectionHistory
import java.util.Locale
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetectFragment : Fragment() {
    private var _binding: FragmentDetectBinding? = null
    private val binding get() = _binding!!
    private var selectedImageBitmap: Bitmap? = null
    private lateinit var coffeeDiseaseCNN: CoffeeDiseaseCNN
    private lateinit var databaseHelper: DatabaseHelper
    private var cameraImageUri: Uri? = null
    private val language: String
        get() = Locale.getDefault().language.lowercase()

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), getString(R.string.camera_permission_required), Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { processImageUri(it) }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = cameraImageUri?.let { uri ->
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(requireActivity().contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, uri)
                    }
                } catch (e: Exception) {
                    null
                }
            }
            bitmap?.let {
                selectedImageBitmap = it
                binding.imageView.setImageBitmap(it)
                showDetectButton()
            } ?: run {
                Toast.makeText(requireContext(), "Failed to capture image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            coffeeDiseaseCNN = CoffeeDiseaseCNN(requireContext())
            databaseHelper = DatabaseHelper(requireContext())
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), getString(R.string.error_during_detection) + ": " + e.message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        initializeViews()

        // UI result views
        val cardResult = view.findViewById<View>(R.id.cardResult)
        val iconResult = view.findViewById<ImageView>(R.id.iconResult)
        val textResultTitle = view.findViewById<TextView>(R.id.textResultTitle)
        val textResultDisease = view.findViewById<TextView>(R.id.textResultDisease)
        val textResultConfidence = view.findViewById<TextView>(R.id.textResultConfidence)
        val textResultRecommendationLabel = view.findViewById<TextView>(R.id.textResultRecommendationLabel)
        val textResultRecommendation = view.findViewById<TextView>(R.id.textResultRecommendation)
        val buttonCopyRecommendation = view.findViewById<Button>(R.id.buttonCopyRecommendation)

        // Hide recommendation section by default
        textResultRecommendationLabel.visibility = View.GONE
        textResultRecommendation.visibility = View.GONE
        buttonCopyRecommendation.visibility = View.GONE

        fun updateResultUI(disease: Disease, confidence: Float, recommendation: String?) {
            // Set icon and color
            iconResult.setImageResource(disease.iconRes)
            cardResult.setBackgroundColor(ContextCompat.getColor(requireContext(), disease.colorRes))

            // Set main result texts
            textResultTitle.text = getString(R.string.result_title)
            textResultDisease.text = getString(R.string.disease_name, disease.name.replace('_', ' '))
            textResultConfidence.text = getString(R.string.confidence_level, String.format("%.2f", confidence))

            // Show recommendations
            if (!recommendation.isNullOrBlank()) {
                textResultRecommendationLabel.visibility = View.VISIBLE
                textResultRecommendation.visibility = View.VISIBLE
                buttonCopyRecommendation.visibility = View.VISIBLE
                textResultRecommendation.text = recommendation
            } else {
                textResultRecommendationLabel.visibility = View.GONE
                textResultRecommendation.visibility = View.GONE
                buttonCopyRecommendation.visibility = View.GONE
            }
        }

        buttonCopyRecommendation.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("recommendation", textResultRecommendation.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeViews() {
        binding.buttonDetect.visibility = View.GONE
        binding.buttonCamera.visibility = View.VISIBLE
        binding.buttonGallery.visibility = View.VISIBLE
        binding.progressBar.visibility = View.GONE
    }

    private fun setupClickListeners() {
        binding.buttonCamera.setOnClickListener {
            if (checkCameraPermission()) {
                startCamera()
            } else {
                requestCameraPermission()
            }
        }

        binding.buttonGallery.setOnClickListener {
            openGallery()
        }

        binding.buttonDetect.setOnClickListener {
            selectedImageBitmap?.let { bitmap ->
                detectDisease(bitmap)
            } ?: run {
                Toast.makeText(requireContext(), getString(R.string.select_image), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkCameraPermission(): Boolean {
        return requireContext().checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        try {
            val imageFile = File(requireContext().cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
            cameraImageUri = FileProvider.getUriForFile(
                requireContext(),
                requireContext().packageName + ".provider",
                imageFile
            )
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), getString(R.string.error_during_detection) + ": " + e.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        try {
            galleryLauncher.launch("image/*")
        } catch (e: Exception) {
            Toast.makeText(requireContext(), getString(R.string.error_during_detection) + ": " + e.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun processImageUri(uri: Uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(requireActivity().contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                val source = ImageDecoder.createSource(requireActivity().contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            }
            selectedImageBitmap = bitmap
            binding.imageView.setImageBitmap(bitmap)
            showDetectButton()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), getString(R.string.failed_load_image), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDetectButton() {
        binding.buttonDetect.visibility = View.VISIBLE
    }

    private fun detectDisease(bitmap: Bitmap) {
        binding.progressBar.visibility = View.VISIBLE
        binding.buttonDetect.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
                val result = coffeeDiseaseCNN.detectDisease(scaledBitmap)
                // Save result to history
                val detection = DetectionHistory(
                    disease = result.disease.label,
                    confidence = result.confidence,
                    recommendation = result.disease.treatment[language] ?: result.disease.treatment["en"] ?: "",
                    imagePath = saveBitmapToInternalStorage(scaledBitmap)
                )
                databaseHelper.addDetection(detection)
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.buttonDetect.isEnabled = true
                    val cardResult = requireView().findViewById<View>(R.id.cardResult)
                    val iconResult = requireView().findViewById<ImageView>(R.id.iconResult)
                    val textResultTitle = requireView().findViewById<TextView>(R.id.textResultTitle)
                    val textResultDisease = requireView().findViewById<TextView>(R.id.textResultDisease)
                    val textResultConfidence = requireView().findViewById<TextView>(R.id.textResultConfidence)
                    val textResultRecommendationLabel = requireView().findViewById<TextView>(R.id.textResultRecommendationLabel)
                    val textResultRecommendation = requireView().findViewById<TextView>(R.id.textResultRecommendation)
                    val buttonCopyRecommendation = requireView().findViewById<Button>(R.id.buttonCopyRecommendation)

                    // Hide recommendation section by default
                    textResultRecommendationLabel.visibility = View.GONE
                    textResultRecommendation.visibility = View.GONE
                    buttonCopyRecommendation.visibility = View.GONE

                    fun updateResultUI(disease: Disease, confidence: Float, recommendation: String?) {
                        // Set icon and color
                        iconResult.setImageResource(disease.iconRes)
                        cardResult.setBackgroundColor(ContextCompat.getColor(requireContext(), disease.colorRes))

                    }

                    updateResultUI(result.disease, result.confidence, result.disease.treatment[language] ?: result.disease.treatment["en"] ?: "")
                    // Navigate to history page after displaying result
                    findNavController().navigate(R.id.navigation_history)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.buttonDetect.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.error_during_detection) + ": " + e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Helper to save bitmap to internal storage and return path
    private fun saveBitmapToInternalStorage(bitmap: Bitmap): String {
        val filename = "detection_${System.currentTimeMillis()}.png"
        val file = File(requireContext().filesDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file.absolutePath
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
