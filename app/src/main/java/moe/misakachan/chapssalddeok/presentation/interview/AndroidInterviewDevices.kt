package moe.misakachan.chapssalddeok.presentation.interview

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.math.min
import kotlin.math.sqrt
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private const val SAMPLE_RATE = 16_000

/** 읽기 한 번에 가져오는 크기(약 0.1초). 취소를 이 간격 안에 알아챈다. */
private const val READ_BYTES = 3_200

/** [AudioRecord]로 16kHz·모노·16bit PCM을 읽는다. 권한(RECORD_AUDIO)은 호출하는 쪽이 먼저 받아 둔다. */
class AndroidAudioRecorder : AudioRecorder {

    override suspend fun record(chunkBytes: Int, onChunk: suspend (ByteArray) -> Unit) {
        withContext(Dispatchers.IO) {
            val recorder = open()
            val read = ByteArray(READ_BYTES)
            val pending = ByteArray(chunkBytes)
            var filled = 0
            try {
                recorder.startRecording()
                while (isActive) {
                    val n = recorder.read(read, 0, read.size)
                    check(n >= 0) { "AudioRecord.read=$n" }
                    var offset = 0
                    while (offset < n) {
                        val take = min(n - offset, chunkBytes - filled)
                        System.arraycopy(read, offset, pending, filled, take)
                        offset += take
                        filled += take
                        if (filled == chunkBytes) {
                            onChunk(pending.copyOf())
                            filled = 0
                        }
                    }
                }
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
                if (filled > 0) withContext(NonCancellable) { onChunk(pending.copyOf(filled)) }
            }
        }
    }

    override fun levels(): Flow<Float> = flow {
        val recorder = open()
        val read = ByteArray(READ_BYTES)
        try {
            recorder.startRecording()
            while (true) {
                currentCoroutineContext().ensureActive()
                val n = recorder.read(read, 0, read.size)
                check(n >= 0) { "AudioRecord.read=$n" }
                emit(level(read, n))
            }
        } finally {
            runCatching { recorder.stop() }
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)

    @SuppressLint("MissingPermission")
    private fun open(): AudioRecord {
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        check(minBuffer > 0) { "AudioRecord unsupported" }
        val recorder = AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.MIC)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuffer * 2, READ_BYTES * 4))
            .build()
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            error("AudioRecord not initialized")
        }
        return recorder
    }

    /** 16bit 리틀엔디언 샘플의 RMS를 0~1로 바꾼다. 말소리가 보통 0.05~0.2라 5배로 키워 미터에 쓴다. */
    private fun level(buffer: ByteArray, bytes: Int): Float {
        val samples = bytes / 2
        if (samples == 0) return 0f
        var sum = 0.0
        for (i in 0 until samples) {
            val v = ((buffer[2 * i + 1].toInt() shl 8) or (buffer[2 * i].toInt() and 0xFF)).toShort().toInt()
            sum += v.toDouble() * v
        }
        val rms = sqrt(sum / samples) / Short.MAX_VALUE
        return min(1.0, rms * 5).toFloat()
    }
}

/** 한국어 [TextToSpeech]. 엔진은 처음 읽을 때 만든다. 한국어 음성이 없으면 [speak]는 읽지 않고 false를 돌려준다. */
class AndroidSpeaker(context: Context) : Speaker {
    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null
    private var ready: CompletableDeferred<Boolean>? = null

    private fun engineReady(): CompletableDeferred<Boolean> {
        ready?.let { return it }
        val result = CompletableDeferred<Boolean>()
        ready = result
        engine = TextToSpeech(appContext) { status ->
            val language = if (status == TextToSpeech.SUCCESS) engine?.setLanguage(Locale.KOREAN) else null
            result.complete(language != null && language != TextToSpeech.LANG_MISSING_DATA && language != TextToSpeech.LANG_NOT_SUPPORTED)
        }
        return result
    }

    override suspend fun speak(text: String): Boolean {
        if (text.isBlank() || !engineReady().await()) return false
        val tts = engine ?: return false
        val utterance = UUID.randomUUID().toString()
        return suspendCancellableCoroutine { cont ->
            fun finish(done: Boolean) {
                if (cont.isActive) cont.resume(done)
            }
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) = finish(true)

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = finish(false)
                override fun onError(utteranceId: String?, errorCode: Int) = finish(false)
                override fun onStop(utteranceId: String?, interrupted: Boolean) = finish(false)
            })
            if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utterance) != TextToSpeech.SUCCESS) finish(false)
            cont.invokeOnCancellation { tts.stop() }
        }
    }

    override fun stop() {
        engine?.stop()
    }

    override fun shutdown() {
        engine?.run {
            stop()
            shutdown()
        }
        engine = null
        ready = null
    }
}

class AndroidCameraAvailability(private val context: Context) : CameraAvailability {
    override fun hasCamera() = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
}
