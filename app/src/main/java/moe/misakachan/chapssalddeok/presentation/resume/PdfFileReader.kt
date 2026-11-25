package moe.misakachan.chapssalddeok.presentation.resume

/** 서버가 받는 PDF 최대 크기(5MB). */
const val MAX_PDF_BYTES: Long = 5L * 1024 * 1024

/** 고른 파일의 표시 이름과 크기. 크기를 알 수 없으면 [size]가 null이다. */
data class PdfFileInfo(val name: String, val size: Long?)

/** 읽으려는 파일이 [MAX_PDF_BYTES]를 넘을 때. */
class PdfTooLargeException : Exception("PDF는 5MB까지 올릴 수 있어요.")

/**
 * 문서 선택기가 준 `content://` 주소에서 파일 정보와 내용을 읽는다.
 * 안드로이드 ContentResolver에 기대는 부분을 가려 ViewModel을 단위 테스트할 수 있게 한다.
 * 구현은 메인 스레드를 막지 않아야 한다.
 */
interface PdfFileReader {
    /** 이름과 크기만 읽는다(내용은 읽지 않는다). */
    suspend fun info(uri: String): PdfFileInfo

    /** 내용을 읽는다. [maxBytes]를 넘으면 [PdfTooLargeException]. */
    suspend fun readBytes(uri: String, maxBytes: Long = MAX_PDF_BYTES): ByteArray
}
