package com.project.coffeediseasedetectapp.data

import java.util.*

data class HistoryItem(
    val id: String,
    val diseaseName: String,
    val probability: Float,
    val recommendations: String,
    val timestamp: Long = System.currentTimeMillis()
)
