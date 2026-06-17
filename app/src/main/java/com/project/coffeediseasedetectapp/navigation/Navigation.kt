package com.project.coffeediseasedetectapp.navigation

data class DetectionResult(
    val diseaseName: String,
    val confidence: Float,
    val recommendations: String
)
