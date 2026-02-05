package com.freeme.cardbox.util

import android.media.Image
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.regex.Pattern

object CardOcrHelper {
    private const val TAG = "CardOcrHelper"
    
    // Pattern to match 13-19 digits, allowing spaces or dashes
    // This is a naive pattern; card numbers usually don't have dashes in OCR results 
    // unless the card is printed that way, but spaces are common.
    // We'll capture groups of digits.
    private val CARD_NUMBER_PATTERN = Pattern.compile("\\b(?:\\d[ -]*?){13,19}\\b")

    fun analyzeImage(
        imageProxy: ImageProxy,
        onResult: (String?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            processImage(image, onResult, onError) { imageProxy.close() }
        } else {
            imageProxy.close()
            onError(Exception("MediaImage is null"))
        }
    }

    fun analyzeImage(
        context: android.content.Context,
        uri: android.net.Uri,
        onResult: (String?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, uri)
            processImage(image, onResult, onError) { }
        } catch (e: Exception) {
            onError(e)
        }
    }

    private fun processImage(
        image: InputImage,
        onResult: (String?) -> Unit,
        onError: (Exception) -> Unit,
        onComplete: () -> Unit
    ) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val extractedText = visionText.text
                Log.d(TAG, "OCR Result: $extractedText")
                val cardNumber = findCardNumber(extractedText)
                onResult(cardNumber)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "OCR Failed", e)
                onError(e)
            }
            .addOnCompleteListener {
                onComplete()
            }
    }

    private fun findCardNumber(text: String): String? {
        // Normalize text: replace newlines with spaces to handle broken lines
        val normalized = text.replace("\n", " ")
        
        // Find match
        val matcher = CARD_NUMBER_PATTERN.matcher(normalized)
        
        var bestMatch: String? = null
        
        while (matcher.find()) {
            val rawMatch = matcher.group()
            // Clean up: remove spaces and dashes
            val cleanNumber = rawMatch.replace(Regex("[ -]"), "")
            
            // Check length (13 to 19 digits) and Luhn algorithm (optional, but good for filtering)
            if (cleanNumber.length in 13..19 && isValidLuhn(cleanNumber)) {
                // If multiple matches, maybe prefer the standard 16 digits? 
                // For now, take the first valid one or the one with 16 digits.
                if (bestMatch == null || (cleanNumber.length == 16 && bestMatch.length != 16)) {
                    bestMatch = cleanNumber
                }
            }
        }
        
        return bestMatch
    }
    
    private fun isValidLuhn(number: String): Boolean {
        var sum = 0
        var alternate = false
        for (i in number.length - 1 downTo 0) {
            var n = number[i].toString().toInt()
            if (alternate) {
                n *= 2
                if (n > 9) {
                    n -= 9
                }
            }
            sum += n
            alternate = !alternate
        }
        return (sum % 10 == 0)
    }
}
