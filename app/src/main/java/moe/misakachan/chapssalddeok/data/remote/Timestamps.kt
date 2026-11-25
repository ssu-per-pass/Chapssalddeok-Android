package moe.misakachan.chapssalddeok.data.remote

import java.time.Instant
import java.time.OffsetDateTime

/** 서버의 ISO-8601 시각(`Z`나 `+09:00` 같은 오프셋 포함)을 [Instant]로 읽는다. */
internal fun parseInstant(value: String): Instant = OffsetDateTime.parse(value).toInstant()
