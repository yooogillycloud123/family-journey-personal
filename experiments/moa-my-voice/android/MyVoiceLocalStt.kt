package com.juhyeon.familyjourney

import android.content.Context
import android.net.Uri
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.*
import java.util.Locale
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withTimeout

/** Local saved-file recognition. No paid API or audio upload fallback.
 * Static input cannot provide word timing; all returned text is UNVERIFIED speaker draft. */
object MyVoiceLocalStt {
    data class Draft(val parts: List<String>, val speaker: String = "unknown")
    suspend fun transcribe(context: Context, uri: Uri, allowModelDownload: Boolean): Draft {
        require(uri.scheme == "content" || uri.scheme == "file")
        val recognizer = SpeechRecognition.getClient(speechRecognizerOptions {
            locale = Locale.KOREA
            preferredMode = SpeechRecognizerOptions.Mode.MODE_ADVANCED
        })
        try {
            when (recognizer.checkStatus()) {
                FeatureStatus.AVAILABLE -> Unit
                FeatureStatus.DOWNLOADABLE -> {
                    check(allowModelDownload) { "MODEL_DOWNLOAD_APPROVAL_REQUIRED" }
                    withTimeout(900000L) {
                        recognizer.download().collect {
                            if (it is DownloadStatus.DownloadFailed) error("MODEL_DOWNLOAD_FAILED")
                        }
                    }
                    check(recognizer.checkStatus() == FeatureStatus.AVAILABLE) { "MODEL_NOT_READY" }
                }
                else -> error("LOCAL_MODEL_UNAVAILABLE_OR_DOWNLOADING")
            }
            val source = if (uri.scheme == "file") AudioSource.fromFile(java.io.File(requireNotNull(uri.path))) else AudioSource.fromUri(context, uri)
            try {
                val parts = mutableListOf<String>()
                var completed = false
                val request = speechRecognizerRequest { audioSource = source }
                withTimeout(1800000L) {
                    recognizer.startRecognition(request).collect { response ->
                        when (response) {
                            is SpeechRecognizerResponse.FinalTextResponse -> {
                                check(!completed)
                                if(response.text.isNotBlank()) parts.add(response.text.trim())
                            }
                            is SpeechRecognizerResponse.ErrorResponse -> error("LOCAL_RECOGNITION_FAILED")
                            is SpeechRecognizerResponse.CompletedResponse -> completed = true
                            else -> Unit
                        }
                    }
                }
                check(completed) { "INCOMPLETE_TRANSCRIPTION" }
                return Draft(parts.toList())
            } finally { source.close() }
        } finally { recognizer.close() }
    }
}
