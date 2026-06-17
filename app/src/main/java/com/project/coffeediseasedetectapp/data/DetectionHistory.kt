package com.project.coffeediseasedetectapp.data

import java.util.Date

data class DetectionHistory(
    val id: Int = 0,
    val disease: String,
    val confidence: Float,
    val recommendation: String,
    val imagePath: String,
    val timestamp: Long = System.currentTimeMillis()
)
