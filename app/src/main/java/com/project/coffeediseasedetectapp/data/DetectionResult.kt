package com.project.coffeediseasedetectapp.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class DetectionResult(
    val diseaseName: String,
    val probability: Float,
    val recommendations: String
) {
    companion object {
        private val json = Json { 
            ignoreUnknownKeys = true 
            isLenient = true
        }

        fun fromJson(jsonString: String): DetectionResult {
            return try {
                val parsed = json.decodeFromString<DetectionResult>(jsonString)
                val diseaseName = parsed.diseaseName.uppercase()
                val recommendation = when (diseaseName) {
                    "HEALTHY" -> "No disease detected. Keep up with regular monitoring, proper nutrition, sanitation, and pest control to maintain plant health."
                    "UNKNOWN" -> "Image does not match any known coffee disease. Please retake and upload a clear, close-up photo of the affected leaf (both front and back)."
                    "COFFEE_RUST_DISEASE" -> "1. Spray appropriate fungicides regularly (e.g., copper-based or systemic fungicides).\n2. Prune plants to improve air circulation and reduce humidity.\n3. Apply balanced fertilizers to strengthen plant immunity.\n4. Remove and destroy infected leaves promptly."
                    "COFFEE_PHOMA_DISEASE" -> "1. Prune and remove infected branches and plant parts.\n2. Use recommended fungicides targeted for Phoma control.\n3. Avoid overhead irrigation to minimize leaf wetness.\n4. Maintain high field hygiene by clearing fallen debris."
                    "COFFEE_CERCOSPORA_DISEASE" -> "1. Apply copper-based fungicides as per schedule.\n2. Remove and destroy infected leaves.\n3. Ensure plants have balanced nutrients (especially nitrogen, potassium, and calcium).\n4. Improve drainage to avoid water stagnation."
                    else -> "No recommendation available."
                }
                parsed.copy(
                    diseaseName = diseaseName.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                    recommendations = recommendation
                )
            } catch (e: Exception) {
                DetectionResult(
                    diseaseName = "Unknown",
                    probability = 0f,
                    recommendations = "Error parsing result: ${e.message}"
                )
            }
        }

        fun toJson(result: DetectionResult): String {
            return json.encodeToString(serializer(), result)
        }
    }
}
