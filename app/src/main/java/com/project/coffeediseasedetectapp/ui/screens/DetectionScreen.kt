package com.project.coffeediseasedetectapp.ui.screens

import android.Manifest
import android.content.ContentValues
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.data.DetectionResult
import com.project.coffeediseasedetectapp.data.HistoryItem
import com.project.coffeediseasedetectapp.data.HistoryRepository
import com.project.coffeediseasedetectapp.ml.CoffeeDiseaseCNN
import com.project.coffeediseasedetectapp.ml.Disease
import com.project.coffeediseasedetectapp.ui.components.*
import com.project.coffeediseasedetectapp.ui.theme.*
import com.project.coffeediseasedetectapp.data.*
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectionScreen(
    language: String,
    onNavigateToResult: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Create these instances with proper lifecycle handling
    val historyRepository = remember { HistoryRepository.getInstance() }
    
    // Initialize ML model with proper error handling
    var modelInitialized by remember { mutableStateOf(false) }
    val coffeeDiseaseCNN = remember(language) {
        mutableStateOf<CoffeeDiseaseCNN?>(null)
    }
    
    LaunchedEffect(language, context) {
        try {
            coffeeDiseaseCNN.value = CoffeeDiseaseCNN(context)
            if (coffeeDiseaseCNN.value == null) {
                errorMessage = context.getString(R.string.error_model_init_failed, "Model initialization failed")
            } else {
                modelInitialized = true
            }
        } catch (e: Exception) {
            errorMessage = context.getString(R.string.error_model_init_failed, e.localizedMessage)
            e.printStackTrace()
            coffeeDiseaseCNN.value = null
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
        errorMessage = null
    }

    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = tempImageUri
            errorMessage = null
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] == true
        val readGranted = permissions[Manifest.permission.READ_EXTERNAL_STORAGE] == true
        if (cameraGranted && readGranted) {
            try {
                tempImageUri = createImageUri(context)
                cameraLauncher.launch(tempImageUri)
            } catch (e: Exception) {
                errorMessage = "Failed to create camera image: ${e.localizedMessage}"
                e.printStackTrace()
            }
        } else {
            errorMessage = "Camera and storage permissions are required to take photos"
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
        errorMessage = null // Clear error after showing
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detection_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image Selection Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { 
                        if (modelInitialized) {
                            errorMessage = null
                            permissionLauncher.launch(arrayOf(
                                Manifest.permission.CAMERA,
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            ))
                        } else {
                            errorMessage = "Please wait for model initialization"
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading && modelInitialized
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.take_photo))
                }

                Button(
                    onClick = { 
                        if (modelInitialized) {
                            errorMessage = null
                            imagePickerLauncher.launch("image/*") 
                        } else {
                            errorMessage = "Please wait for model initialization"
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading && modelInitialized
                ) {
                    Text(text = stringResource(R.string.choose_photo))
                }
            }

            // Error Message
            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Selected Image Preview and Analysis
            imageUri?.let { uri ->
                if (isLoading) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Analyzing image...",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                } else {
                    if (coffeeDiseaseCNN == null) {
                        Text(
                            text = "Error: Model initialization failed",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Button(
                            onClick = {
                                errorMessage = null
                                if (!isLoading) {
                                    isLoading = true
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            val bitmap = withContext(Dispatchers.IO) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                                                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                                                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                                                        decoder.isMutableRequired = true
                                                    }
                                                } else {
                                                    @Suppress("DEPRECATION")
                                                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                                                }
                                            }

                                            val result = coffeeDiseaseCNN.value?.detectDisease(bitmap) ?: throw IllegalStateException("Model not initialized")
                                            bitmap.recycle()

                                            withContext(Dispatchers.Main) {
                                                val historyItem = HistoryItem(
                                                    id = java.util.UUID.randomUUID().toString(),
                                                    diseaseName = result.disease.name,
                                                    probability = result.probability,
                                                    recommendations = result.disease.treatment[language] ?: result.disease.treatment["en"] ?: "",
                                                    timestamp = System.currentTimeMillis()
                                                )
                                                historyRepository.addHistoryItem(historyItem)
                                                
                                                val detectionResult = DetectionResult(
                                                    diseaseName = result.disease.name,
                                                    probability = result.probability,
                                                    recommendations = result.disease.treatment[language] ?: result.disease.treatment["en"] ?: ""
                                                )
                                                onNavigateToResult(DetectionResult.toJson(detectionResult))
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                errorMessage = "Error processing image: ${e.localizedMessage}"
                                            }
                                            e.printStackTrace()
                                        } finally {
                                            withContext(Dispatchers.Main) {
                                                isLoading = false
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        ) {
                            Text(text = stringResource(R.string.analyze))
                        }
                    }
                }
            }
        }
    }
}

private fun createImageUri(context: android.content.Context): Uri {
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "coffee_disease_${System.currentTimeMillis()}")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
    }
    return context.contentResolver.insert(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        },
        contentValues
    ) ?: throw IllegalStateException("Failed to create image URI")
}
