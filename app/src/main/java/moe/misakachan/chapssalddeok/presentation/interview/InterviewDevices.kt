package moe.misakachan.chapssalddeok.presentation.interview

import kotlinx.coroutines.flow.Flow

/** 마이크 입력. ViewModel은 이 인터페이스만 알아서 단위 테스트에서 가짜로 바꿀 수 있다. */
interface AudioRecorder {
    /**
     * 16kHz·모노·16bit PCM을 [chunkBytes] 단위로 [onChunk]에 넘기며 녹음한다. 호출한 코루틴이 취소될 때까지 끝나지 않고,
     * 취소되면 남은 조각까지 넘긴 뒤 마이크를 놓는다. 메인 스레드에서 돌지 않는다.
     * 권한이 없거나 마이크를 열 수 없으면 예외를 던진다.
     */
    suspend fun record(chunkBytes: Int = CHUNK_BYTES, onChunk: suspend (ByteArray) -> Unit)

    /** 환경 점검용 입력 크기(0.0~1.0)를 약 0.1초마다 낸다. 수집을 멈추면 마이크를 놓는다. 열 수 없으면 예외. */
    fun levels(): Flow<Float>

    companion object {
        /** 서버가 권장하는 20~40KB 안의 크기(16kHz·16bit 모노로 약 1초). */
        const val CHUNK_BYTES = 32_000
    }
}

/** 면접관 질문을 소리 내어 읽는다(TextToSpeech). */
interface Speaker {
    /** [text]를 읽고 끝날 때까지 기다린다. 끝까지 읽었으면 true, 읽지 못했으면 false. 코루틴이 취소되면 읽기를 멈춘다. */
    suspend fun speak(text: String): Boolean

    fun stop()

    /** 엔진을 놓는다. 이후에는 쓰지 않는다. */
    fun shutdown()
}

/** 기기에 카메라가 있는지. */
fun interface CameraAvailability {
    fun hasCamera(): Boolean
}
