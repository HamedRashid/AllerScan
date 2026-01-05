package com.allerscan.app.fragments

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.allerscan.app.adapters.ResultsAdapter
import com.allerscan.app.databinding.FragmentScanBinding
import com.allerscan.app.ml.FoodClassifier
import com.allerscan.app.models.ScanResult
import com.allerscan.app.repository.PredictionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class ScanFragment : Fragment() {

    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!

    private lateinit var foodClassifier: FoodClassifier
    private lateinit var predictionRepository: PredictionRepository
    private var selectedBitmap: Bitmap? = null

    companion object {
        private const val CAMERA_REQUEST = 100
        private const val GALLERY_REQUEST = 101
        private const val CAMERA_PERMISSION_REQUEST = 200
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        foodClassifier = FoodClassifier(requireContext())
        predictionRepository = PredictionRepository(requireContext())

        setupListeners()
    }

    private fun setupListeners() {
        binding.cameraButton.setOnClickListener {
            checkCameraPermission()
        }

        binding.galleryButton.setOnClickListener {
            openGallery()
        }

        binding.analyzeButton.setOnClickListener {
            analyzeImage()
        }
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera()
            } else {
                Toast.makeText(requireContext(), "Camera permission required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(cameraIntent, CAMERA_REQUEST)
    }

    private fun openGallery() {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(galleryIntent, GALLERY_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                CAMERA_REQUEST -> {
                    selectedBitmap = data?.extras?.get("data") as? Bitmap
                    displayImage()
                }
                GALLERY_REQUEST -> {
                    try {
                        val imageUri: Uri? = data?.data
                        selectedBitmap = MediaStore.Images.Media.getBitmap(
                            requireContext().contentResolver,
                            imageUri
                        )
                        displayImage()
                    } catch (e: IOException) {
                        e.printStackTrace()
                        Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun displayImage() {
        selectedBitmap?.let {
            binding.imagePreview.setImageBitmap(it)
            binding.placeholderLayout.visibility = View.GONE
            binding.analyzeButton.isEnabled = true
            binding.analyzeButton.alpha = 1.0f
        }
    }

    private fun analyzeImage() {
        if (selectedBitmap == null) {
            Toast.makeText(requireContext(), "No image selected", Toast.LENGTH_SHORT).show()
            return
        }

        binding.loadingOverlay.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                Log.d("ScanFragment", "Starting analysis...")

                val results = withContext(Dispatchers.Default) {
                    try {
                        foodClassifier.classifyImage(selectedBitmap!!)
                    } catch (e: Exception) {
                        Log.e("ScanFragment", "Classifier error", e)
                        emptyList()
                    }
                }

                Log.d("ScanFragment", "Got ${results.size} results")


                if (!isAdded || _binding == null) return@launch

                withContext(Dispatchers.Main) {
                    binding.loadingOverlay.visibility = View.GONE

                    if (results.isNotEmpty()) {
                        displayResults(results)
                        savePredictions(results)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "No food detected. Please try another image.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("ScanFragment", "Error in analyzeImage", e)
                withContext(Dispatchers.Main) {
                    binding.loadingOverlay.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun displayResults(results: List<FoodClassifier.Recognition>) {

        if (!isAdded || _binding == null) return

        try {
            Log.d("ScanFragment", "Displaying ${results.size} results")

            binding.resultsRecyclerView.visibility = View.VISIBLE

            val resultsWithAllergens = mutableListOf<ScanResult>()

            results.forEach { recognition ->
                Log.d("ScanFragment", "Processing: ${recognition.title} (${(recognition.confidence * 100).toInt()}%)")

                try {
                    val foodItem = predictionRepository.getFoodItemByName(recognition.title)


                    if (foodItem != null) {
                        val allergens = predictionRepository.getAllergensForFood(foodItem.id)
                        Log.d("ScanFragment", "Found ${allergens.size} allergens for ${recognition.title}")

                        resultsWithAllergens.add(
                            ScanResult(
                                foodName = recognition.title,
                                confidence = recognition.confidence,
                                allergens = allergens,
                                imagePath = ""
                            )
                        )
                    } else {

                        Log.w("ScanFragment", "Food item not in database: ${recognition.title}")
                        resultsWithAllergens.add(
                            ScanResult(
                                foodName = recognition.title,
                                confidence = recognition.confidence,
                                allergens = emptyList(),
                                imagePath = ""
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.e("ScanFragment", "Error processing ${recognition.title}", e)
                }
            }

            if (resultsWithAllergens.isNotEmpty()) {
                Log.d("ScanFragment", "Setting adapter with ${resultsWithAllergens.size} items")
                binding.resultsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                binding.resultsRecyclerView.adapter = ResultsAdapter(resultsWithAllergens)

                Toast.makeText(
                    requireContext(),
                    "Found: ${resultsWithAllergens[0].foodName}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Log.w("ScanFragment", "No results to display")
                Toast.makeText(requireContext(), "No results found", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("ScanFragment", "Error in displayResults", e)
            e.printStackTrace()
            Toast.makeText(requireContext(), "Display error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun savePredictions(results: List<FoodClassifier.Recognition>) {
        val prefs = requireActivity().getSharedPreferences("AllerScan", Activity.MODE_PRIVATE)
        val userId = prefs.getInt("userId", -1)

        if (userId == -1) return

        lifecycleScope.launch(Dispatchers.IO) {
            val imagePath = "scan_${System.currentTimeMillis()}.jpg"
            val imageId = predictionRepository.saveFoodImage(userId, imagePath)

            results.forEach { recognition ->
                val foodItem = predictionRepository.getFoodItemByName(recognition.title)
                foodItem?.let {
                    val allergens = predictionRepository.getAllergensForFood(it.id)
                    allergens.forEach { allergen ->
                        predictionRepository.savePrediction(
                            imageId.toInt(),
                            it.id,
                            allergen.id,
                            recognition.confidence
                        )
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        foodClassifier.close()
    }
}