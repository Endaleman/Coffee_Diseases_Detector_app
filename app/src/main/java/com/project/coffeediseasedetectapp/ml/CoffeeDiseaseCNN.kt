package com.project.coffeediseasedetectapp.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class CoffeeDiseaseCNN(private val context: Context) {
    private lateinit var interpreter: Interpreter
    private val imageSize = 224 // Standard input size for many CNN models
    private val numClasses = 4  // Cercospora, Healthy, Leaf Rust, Phoma
    private val modelPath = "Detect_model.tflite" // Your model file name
    private var gpuDelegate: GpuDelegate? = null

    init {
        try {
            initializeModel()
        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize model: ${e.message}", e)
        }
    }

    private fun initializeModel() {
        try {
            println("\nStarting model initialization...")
            
            // First check if model file exists in assets
            val assetManager = context.assets
            try {
                println("Checking model file in assets...")
                assetManager.open(modelPath).close()
                println("Model file found in assets")
            } catch (e: Exception) {
                throw RuntimeException("Model file not found in assets: $modelPath. Please ensure the file exists in the assets directory.")
            }

            // Create interpreter options
            val options = Interpreter.Options()
            options.setNumThreads(4)
            println("Using ${options.numThreads} threads for inference")
            
            // Load and verify model file
            println("Loading model file...")
            val modelBuffer = loadModelFile(context, modelPath) ?: throw RuntimeException("Failed to load model file")
            if (modelBuffer.capacity() == 0) {
                throw RuntimeException("Failed to load model file. Buffer is empty")
            }
            println("Model file loaded successfully")
            
            // Initialize interpreter
            println("Initializing TensorFlow Lite interpreter...")
            interpreter = Interpreter(modelBuffer, options)
            println("Interpreter initialized successfully")
            
            // Log model information
            println("\nModel Information:")
            println("Input Tensor Count: ${interpreter.inputTensorCount}")
            println("Output Tensor Count: ${interpreter.outputTensorCount}")
            
            // Get input and output tensor indices
            val inputIndex = 0  // First input tensor
            val outputIndex = 0  // First output tensor
            
            // Verify model input/output shapes
            val inputShape = interpreter.getInputTensor(inputIndex).shape()
            val outputShape = interpreter.getOutputTensor(outputIndex).shape()
            
            // Log tensor shapes
            println("Input Tensor Shape: ${inputShape.toList()}")
            println("Output Tensor Shape: ${outputShape.toList()}")
            
            // Verify input shape
            if (inputShape.size != 4 || inputShape[1] != imageSize || inputShape[2] != imageSize || inputShape[3] != 3) {
                throw RuntimeException("Invalid model input shape. Expected: [1, $imageSize, $imageSize, 3], Got: ${inputShape.toList()}\n" +
                    "This indicates the model might not be compatible with MobileNetV2 architecture")
            }
            
            // Verify output shape
            if (outputShape.size != 2 || outputShape[1] != numClasses) {
                throw RuntimeException("Invalid model output shape. Expected: [1, $numClasses], Got: ${outputShape.toList()}\n" +
                    "This indicates the model might not have been trained with the correct number of classes")
            }
            
            // Verify tensor data types
            val inputTensor = interpreter.getInputTensor(inputIndex)
            val outputTensor = interpreter.getOutputTensor(outputIndex)
            println("Input Tensor Data Type: ${inputTensor.dataType()}")
            println("Output Tensor Data Type: ${outputTensor.dataType()}")
            
            // Ensure input tensor is FLOAT32 for MobileNetV2
            if (inputTensor.dataType() != org.tensorflow.lite.DataType.FLOAT32) {
                throw RuntimeException("Input tensor must be FLOAT32 for MobileNetV2, but found: ${inputTensor.dataType()}\n" +
                    "This indicates the model might need to be re-exported with correct data type")
            }
            
            // Check for metadata
            try {
                // Check if metadata is available
                val metadataBuffer = modelBuffer.duplicate()
                metadataBuffer.position(0)
                println("\nModel Metadata:")
                println("Metadata check skipped: Model metadata is not available")
                println("Continuing with basic model verification...")
            } catch (e: Exception) {
                println("\nWarning: No metadata found in model. This is normal if the model was not exported with metadata.")
                println("Continuing with basic model verification...")
            }
            
            println("\nModel initialization completed successfully!")
            
        } catch (e: Exception) {
            println("\nError during model initialization: ${e.message}")
            e.printStackTrace()
            throw RuntimeException("Failed to initialize model: ${e.message}", e)
        }
    }

    private fun loadModelFile(context: Context, modelPath: String): ByteBuffer {
        try {
            // Get the asset file descriptor for the model
            val assetManager = context.assets
            val assetFileDescriptor = assetManager.openFd(modelPath)
            
            // Create a buffer of the correct size
            val fileChannel = assetFileDescriptor.createInputStream().channel
            val modelBuffer = ByteBuffer.allocateDirect(fileChannel.size().toInt())
            modelBuffer.order(ByteOrder.nativeOrder())
            
            // Read the model file into the buffer
            fileChannel.read(modelBuffer)
            fileChannel.close()
            assetFileDescriptor.close()
            
            // Rewind buffer for use
            modelBuffer.rewind()
            return modelBuffer
        } catch (e: Exception) {
            throw RuntimeException("Failed to load model file: ${e.message}", e)
        }
    }

    fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, imageSize, imageSize, true)
        val byteBuffer = ByteBuffer.allocateDirect(4 * imageSize * imageSize * 3)
        byteBuffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(imageSize * imageSize)
        scaledBitmap.getPixels(pixels, 0, imageSize, 0, 0, imageSize, imageSize)
        
        var pixel = 0
        for (i in 0 until imageSize) {
            for (j in 0 until imageSize) {
                val value = pixels[pixel++]
                // Simple normalization to [0, 1] range
                val r = (value shr 16 and 0xFF) / 255f
                val g = (value shr 8 and 0xFF) / 255f
                val b = (value and 0xFF) / 255f
                
                // Put normalized values directly
                byteBuffer.putFloat(r)
                byteBuffer.putFloat(g)
                byteBuffer.putFloat(b)
            }
        }
        
        scaledBitmap.recycle()
        return byteBuffer
    }

    fun detectDisease(bitmap: Bitmap, language: String = "en"): DiseaseResult {
        val inputArray = preprocessImage(bitmap)
        val outputArray = Array(1) { FloatArray(numClasses) }

        try {
            interpreter.run(inputArray, outputArray)
            return processResults(outputArray[0], language)
        } catch (e: Exception) {
            throw RuntimeException("Error during model inference: ${e.message}", e)
        }
    }

    private fun softmax(logits: FloatArray): FloatArray {
        val maxLogit = logits.maxOrNull() ?: 0f
        val exps = logits.map { Math.exp((it - maxLogit).toDouble()) }
        val sumExps = exps.sum()
        return exps.map { (it / sumExps).toFloat() }.toFloatArray()
    }

    private fun processResults(outputs: FloatArray, language: String): DiseaseResult {
        val probabilities = softmax(outputs)
        val maxIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: throw IllegalStateException("No valid output probabilities found")
        val maxProbability = probabilities[maxIndex]

        val disease = when (maxIndex) {
            0 -> Disease.CERCOSPORA
            1 -> Disease.HEALTHY
            2 -> Disease.LEAF_RUST
            3 -> Disease.PHOMA
            else -> throw IllegalStateException("Invalid model output index: $maxIndex")
        }

        return DiseaseResult(
            disease,
            maxProbability,
            language
        )
    }

    fun close() {
        interpreter.close()
        gpuDelegate?.close()
    }

    /**
     * Test function to verify model predictions with a dummy input
     */
    fun testModel(): FloatArray {
        println("\nTesting model with dummy input...")
        
        // Create a dummy input array (all zeros)
        val dummyInput = ByteBuffer.allocateDirect(4 * imageSize * imageSize * 3)
        dummyInput.order(ByteOrder.nativeOrder())
        
        // Fill with zeros
        for (i in 0 until imageSize * imageSize * 3) {
            dummyInput.putFloat(0f)
        }
        dummyInput.rewind()
        
        // Run prediction
        val outputArray = Array(1) { FloatArray(numClasses) }
        interpreter.run(dummyInput, outputArray)
        
        // Print results
        println("Test prediction output: ${outputArray[0].contentToString()}")
        return outputArray[0]
    }
}
