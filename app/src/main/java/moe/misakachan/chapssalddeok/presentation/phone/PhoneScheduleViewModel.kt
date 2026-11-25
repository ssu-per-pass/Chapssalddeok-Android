package moe.misakachan.chapssalddeok.presentation.phone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import moe.misakachan.chapssalddeok.domain.error.AppError
import moe.misakachan.chapssalddeok.domain.phone.MAX_SCHEDULES
import moe.misakachan.chapssalddeok.domain.phone.PhoneSchedule
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleSync
import moe.misakachan.chapssalddeok.domain.phone.ScheduleAlarms
import moe.misakachan.chapssalddeok.domain.phone.ScheduleStatus
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.domain.user.shownName

/**
 * 전화면접 예약 목록(대기 중만, 가까운 순). 화면이 다시 보일 때마다 [refresh]를 부르고, 목록을 받을 때마다 기기 알람을 맞춘다.
 * 예약을 만들면 알람을 걸고, 취소하면 알람을 지운다. 알림에서 들어온 예약은 [startFromAlarm]으로 면접을 시작한다.
 * 이미 시작된 예약은 목록에서 숨긴다(기록 화면에서 본다).
 */
class PhoneScheduleViewModel(
    private val phones: PhoneScheduleRepository,
    private val sync: PhoneScheduleSync,
    private val alarms: ScheduleAlarms,
    private val launcher: PhoneInterviewLauncher,
    users: UserRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val now: () -> Instant = Instant::now,
) : ViewModel() {
    private var pending: List<PhoneSchedule> = emptyList()

    private val _uiState = MutableStateFlow(PhoneScheduleUiState(
            loading = true,
            userName = users.profile.value?.shownName().orEmpty(),
            defaultRole = users.profile.value?.jobRole.orEmpty(),
        ))
    val uiState: StateFlow<PhoneScheduleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            users.profile.collect { profile -> _uiState.update { it.copy(userName = profile?.shownName().orEmpty(), defaultRole = profile?.jobRole.orEmpty()) } }
        }
    }

    /** 대기 중 예약을 새로 불러온다. 실패하면 보던 목록은 두고 이유만 [PhoneScheduleUiState.error]에 둔다. */
    fun refresh() {
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            phones.list(ScheduleStatus.SCHEDULED).fold(
                onSuccess = { list ->
                    sync.reconcile(list)
                    setPending(list.filter { it.status == ScheduleStatus.SCHEDULED })
                    _uiState.update { it.copy(loading = false) }
                },
                onFailure = { e -> _uiState.update { it.copy(loading = false, error = messageOf(e)) } },
            )
        }
    }

    /**
     * 새 예약. [at]은 기기 시간대의 날짜·시각이다. 이력서는 서버가 요구하고, 직무는 비우면 이력서의 직무를 쓴다.
     * 성공하면 알람을 걸고 [PhoneScheduleUiState.booked]를 켠다. 실패 이유는 [PhoneScheduleUiState.bookingError].
     */
    fun create(resumeId: String?, jobRole: String, at: LocalDateTime) {
        if (_uiState.value.saving) return
        val instant = at.atZone(zone).toInstant()
        val role = jobRole.trim()
        val problem = when {
            resumeId == null -> RESUME_MESSAGE
            pending.size >= MAX_SCHEDULES -> LIMIT_MESSAGE
            !isBookable(instant, now()) -> TIME_MESSAGE
            role.length > MAX_JOB_ROLE -> ROLE_MESSAGE
            else -> null
        }
        if (problem != null || resumeId == null) {
            _uiState.update { it.copy(bookingError = problem) }
            return
        }
        _uiState.update { it.copy(saving = true, bookingError = null) }
        viewModelScope.launch {
            phones.create(resumeId, role.ifBlank { null }, instant).fold(
                onSuccess = { created ->
                    alarms.schedule(created.id, created.scheduledAt)
                    setPending(pending + created)
                    _uiState.update { it.copy(saving = false, booked = true) }
                },
                onFailure = { e -> _uiState.update { it.copy(saving = false, bookingError = messageOf(e)) } },
            )
        }
    }

    /** 예약을 취소한다. 서버가 이미 없다고 하면(not_found) 지워진 것으로 보고 알람도 지운다. */
    fun cancel(item: PhoneScheduleItem) {
        if (_uiState.value.cancellingId != null) return
        _uiState.update { it.copy(cancellingId = item.id, error = null) }
        viewModelScope.launch {
            phones.cancel(item.id).fold(
                onSuccess = { removed(item.id) },
                onFailure = { e ->
                    if ((e as? AppError)?.kind == AppError.Kind.NOT_FOUND) removed(item.id)
                    else _uiState.update { it.copy(cancellingId = null, error = messageOf(e)) }
                },
            )
        }
    }

    /** 예약 알림을 눌러 들어왔다. 면접을 만들고 성공하면 [PhoneScheduleUiState.startedSessionId]에 세션 id를 둔다. */
    fun startFromAlarm(scheduleId: String) {
        if (_uiState.value.starting) return
        _uiState.update { it.copy(starting = true, error = null) }
        viewModelScope.launch {
            launcher.start(scheduleId).fold(
                onSuccess = { sessionId ->
                    alarms.cancel(scheduleId)
                    setPending(pending.filterNot { it.id == scheduleId })
                    _uiState.update { it.copy(starting = false, startedSessionId = sessionId) }
                },
                onFailure = { e ->
                    // 이미 쓰였거나 없는 예약이면 남은 알람도 의미가 없다.
                    if ((e as? AppError)?.code in DEAD_SCHEDULE_CODES) alarms.cancel(scheduleId)
                    _uiState.update { it.copy(starting = false, error = messageOf(e)) }
                },
            )
        }
    }

    fun onBookedHandled() = _uiState.update { it.copy(booked = false) }

    fun onStartedHandled() = _uiState.update { it.copy(startedSessionId = null) }

    /** 예약 창을 닫거나 새로 열 때 이전 오류를 지운다. */
    fun clearBookingError() = _uiState.update { it.copy(bookingError = null) }

    private fun removed(id: String) {
        alarms.cancel(id)
        setPending(pending.filterNot { it.id == id })
        _uiState.update { it.copy(cancellingId = null) }
    }

    private fun setPending(list: List<PhoneSchedule>) {
        pending = list.sortedBy { it.scheduledAt }
        _uiState.update { it.copy(schedules = pending.map(::toItem)) }
    }

    private fun toItem(s: PhoneSchedule) = PhoneScheduleItem(
        id = s.id,
        scheduledAt = s.scheduledAt.atZone(zone).format(FORMAT),
        jobRole = s.jobRole?.takeIf { it.isNotBlank() } ?: "직무 미지정",
    )

    private fun messageOf(e: Throwable) = (e as? AppError)?.message ?: AppError.UNKNOWN_MESSAGE

    companion object {
        const val MAX_JOB_ROLE = 100
        const val RESUME_MESSAGE = "예약에 쓸 이력서를 선택해 주세요."
        const val TIME_MESSAGE = "예약 시각은 지금부터 1분 뒤에서 30일 이내로 정해 주세요."
        const val LIMIT_MESSAGE = "대기 중인 예약은 ${MAX_SCHEDULES}개까지 만들 수 있어요."
        const val ROLE_MESSAGE = "직무는 ${MAX_JOB_ROLE}자 이내로 입력해 주세요."
        private val DEAD_SCHEDULE_CODES = setOf("schedule_not_available", "not_found")
        private val FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일 a h:mm", Locale.KOREAN)

        /** 서버 규칙: 지금부터 1분 뒤 ~ 30일 이내. */
        fun isBookable(at: Instant, now: Instant): Boolean =
            !at.isBefore(now.plus(Duration.ofMinutes(1))) && !at.isAfter(now.plus(Duration.ofDays(30)))
    }
}
