package com.project.coffeediseasedetectapp.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.project.coffeediseasedetectapp.R
import com.project.coffeediseasedetectapp.data.DatabaseHelper
import com.project.coffeediseasedetectapp.data.DetectionHistory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    detectionId: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val databaseHelper = remember { DatabaseHelper(context) }
    val detection = remember(detectionId) {
        databaseHelper.getDetection(detectionId.toIntOrNull() ?: -1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detection_history)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        detection?.let { history ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Image
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    AsyncImage(
                        model = history.imagePath,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Disease Information
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.basic_information),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when (history.disease) {
                                "COFFEE_BERRY_DISEASE" -> stringResource(R.string.coffee_berry_disease)
                                "COFFEE_RUST_DISEASE" -> stringResource(R.string.coffee_rust_disease)
                                "COFFEE_WILT_DISEASE" -> stringResource(R.string.coffee_wilt_disease)
                                else -> stringResource(R.string.unknown_disease)
                            }
                        )
                        Text(
                            text = stringResource(
                                R.string.confidence_level,
                                String.format("%.2f", history.confidence)
                            )
                        )
                        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                        Text(text = dateFormat.format(Date(history.timestamp)))
                    }
                }

                // Recommendations
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.recommendations_label),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = history.recommendation)
                    }
                }
            }
        }
    }
}
