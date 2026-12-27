package com.hadirpro.app.feature.attendance.presentation

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

enum class LivenessStep {
    SEARCHING_FACE,
    BLINK_REQUIRED,
    PASSED
}

class LivenessAnalyzer(
    private val onStepChanged: (LivenessStep, String) -> Unit
) : ImageAnalysis.Analyzer {

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .setMinFaceSize(0.35f)
        .build()

    private val detector = FaceDetection.getClient(options)
    private var eyesClosedDetected = false
    private var isCompleted = false

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isCompleted) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        detector.process(inputImage)
            .addOnSuccessListener { faces ->
                val face = faces.firstOrNull()
                if (face == null) {
                    eyesClosedDetected = false
                    onStepChanged(LivenessStep.SEARCHING_FACE, "Posisikan wajah di dalam bingkai")
                    return@addOnSuccessListener
                }

                val leftOpen = face.leftEyeOpenProbability ?: 1f
                val rightOpen = face.rightEyeOpenProbability ?: 1f

                if (!eyesClosedDetected) {
                    if (leftOpen < 0.25f && rightOpen < 0.25f) {
                        eyesClosedDetected = true
                    } else {
                        onStepChanged(LivenessStep.BLINK_REQUIRED, "Kedipkan mata Anda")
                    }
                } else if (leftOpen > 0.7f && rightOpen > 0.7f) {
                    isCompleted = true
                    onStepChanged(LivenessStep.PASSED, "Verifikasi wajah berhasil")
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun close() {
        detector.close()
    }
}
