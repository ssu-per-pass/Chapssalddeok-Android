package moe.misakachan.chapssalddeok.data.resume

import moe.misakachan.chapssalddeok.data.remote.ResumeDetailDto
import moe.misakachan.chapssalddeok.data.remote.ResumeSummaryDto
import moe.misakachan.chapssalddeok.data.remote.parseInstant
import moe.misakachan.chapssalddeok.domain.resume.ResumeDetail
import moe.misakachan.chapssalddeok.domain.resume.ResumeSummary

internal fun ResumeSummaryDto.toDomain() = ResumeSummary(id, fileName, textLength, parseInstant(createdAt), jobRole)

internal fun ResumeDetailDto.toDomain() = ResumeDetail(ResumeSummary(id, fileName, textLength, parseInstant(createdAt), jobRole), text)
