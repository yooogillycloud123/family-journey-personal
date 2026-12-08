package com.juhyeon.familyjourney

import android.content.Context
import android.net.Uri
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.*
import java.util.Locale
import com.juhyeon.familyjournea.myvoice.MoaWhisperNative
import org.json.JSONArray
import java.io.File
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withTimeout

/** Local saved-file recognition. No paid API or audio upload fallback.
 * Static input cannot provide word timing; all returned text is UNVERIFIED speaker draft. */
object MyVoiceLocalStt {
    data class Draft(val parts: List<String>, val speaker: String = "unknown")
    private val gate=Mutex()
    suspend fun transcribe(context: Context, uri: Uri, allowModelDownload: Boolean): Draft = gate.withLock {
        val engine=context.getSharedPreferences("myvoice_batch",0).getString("engine","mlkit")
        if(engine=="whisper") return@withLock whisper(context,uri)
        mlkit(context,uri,allowModelDownload)
    }
    private fun whisper(context: Context, uri:Uri):Draft {
        check(MyVoiceModel.available(context)){"WHISPER_MODEL_REQUIRED"}
        val model=MyVoiceModel.file(context);val parts=mutableListOf<String>()
        fun read(wav:File){val a=JSONArray(MoaWhisperNative.transcribe(model,wav,4))
            for(i in 0 until a.length()){val t=a.getJSONObject(i).getString("text").trim();if(t.isNotBlank())parts.add(t)}
        }
        if(uri.scheme=="file" && uri.path?.endsWith(".wav")==true){
            val f=File(requireNotNull(uri.path))
            if(f.canonicalFile.parentFile==File(context.noBackupFilesDir,"myvoice_capture").canonicalFile)read(f)
            else MyVoicePcmDecoder.decode(context,uri){read(it)}
        }else MyVoicePcmDecoder.decode(context,uri){read(it)}
        return Draft(parts)
    }
    private suspend fun mlkit(context: Context, uri: Uri, allowModelDownload: Boolean): Draft {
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
