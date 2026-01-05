package com.allerscan.app.ml

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class FoodClassifier(private val context: Context) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()
    private var outputSize = 30

    companion object {
        private const val MODEL_PATH = "food_allergen_model.tflite"
        private const val LABELS_PATH = "labels.txt"
        private const val INPUT_SIZE = 224
        private const val PIXEL_SIZE = 3
        private const val IMAGE_MEAN = 127.5f
        private const val IMAGE_STD = 127.5f
        private const val MAX_RESULTS = 5
        private const val CONFIDENCE_THRESHOLD = 0.3f
        private const val TAG = "FoodClassifier"
    }

    init {
        loadModel()
        loadLabels()
    }

    private fun loadModel() {
        try {
            val model = loadModelFile(MODEL_PATH)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)


            val outputTensor = interpreter?.getOutputTensor(0)
            if (outputTensor != null) {
                val shape = outputTensor.shape()
                outputSize = shape[1]
                Log.d(TAG, "Model output size detected: $outputSize")
            }

            Log.d(TAG, "Model loaded successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading model", e)
        }
    }

    private fun loadModelFile(modelPath: String): MappedByteBuffer {
        val fileDescriptor: AssetFileDescriptor = context.assets.openFd(modelPath)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun loadLabels() {
        try {
            labels = BufferedReader(InputStreamReader(context.assets.open(LABELS_PATH)))
                .useLines { it.toList() }
            Log.d(TAG, "Labels loaded: ${labels.size}")


            if (labels.size != outputSize) {
                Log.w(TAG, "Warning: Label count (${labels.size}) doesn't match output size ($outputSize)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading labels", e)
        }
    }

    fun classifyImage(bitmap: Bitmap?): List<Recognition> {
        if (bitmap == null) {
            Log.e(TAG, "Bitmap is null, cannot classify")
            return emptyList()
        }

        if (interpreter == null || labels.isEmpty()) {
            Log.e(TAG, "Interpreter or labels not initialized")
            return emptyList()
        }

        try {
            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
            val byteBuffer = convertBitmapToByteBuffer(scaledBitmap)


            val result = Array(1) { FloatArray(outputSize) }
            interpreter?.run(byteBuffer, result)

            return getSortedResults(result[0])
        } catch (e: Exception) {
            Log.e(TAG, "Error classifying image", e)
            return emptyList()
        }
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE)
        byteBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        var pixel = 0
        for (i in 0 until INPUT_SIZE) {
            for (j in 0 until INPUT_SIZE) {
                val value = intValues[pixel++]
                byteBuffer.putFloat(((value shr 16 and 0xFF) - IMAGE_MEAN) / IMAGE_STD)
                byteBuffer.putFloat(((value shr 8 and 0xFF) - IMAGE_MEAN) / IMAGE_STD)
                byteBuffer.putFloat(((value and 0xFF) - IMAGE_MEAN) / IMAGE_STD)
            }
        }
        return byteBuffer
    }

    private fun getSortedResults(outputArray: FloatArray): List<Recognition> {
        val results = mutableListOf<Recognition>()

        for (i in outputArray.indices) {
            val confidence = outputArray[i]
            if (confidence >= CONFIDENCE_THRESHOLD) {
                val rawLabel = if (i < labels.size) labels[i] else "Food_Class_$i"
                val formattedLabel = formatLabel(rawLabel)
                results.add(Recognition(i.toString(), formattedLabel, confidence))
            }
        }

        val sorted = results.sortedByDescending { it.confidence }.take(MAX_RESULTS)
        Log.d(TAG, "Found ${sorted.size} results above threshold")

        sorted.forEach {
            Log.d(TAG, "  ${it.title}: ${(it.confidence * 100).toInt()}%")
        }

        return sorted
    }

    private fun formatLabel(label: String): String {
        return label
            .split("_")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
    }

    fun close() {
        interpreter?.close()
        interpreter = null
        Log.d(TAG, "Interpreter closed")
    }

    data class Recognition(
        val id: String,
        val title: String,
        val confidence: Float
    )
}