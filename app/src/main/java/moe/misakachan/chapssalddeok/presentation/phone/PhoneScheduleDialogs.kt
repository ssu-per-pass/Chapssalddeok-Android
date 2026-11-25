package moe.misakachan.chapssalddeok.presentation.phone

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppButtonVariant
import moe.misakachan.chapssalddeok.ui.component.AppDropdown
import moe.misakachan.chapssalddeok.ui.component.AppDropdownOption
import moe.misakachan.chapssalddeok.ui.component.AppInfoBanner
import moe.misakachan.chapssalddeok.ui.component.AppTextField
import moe.misakachan.chapssalddeok.ui.component.AppTone
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar

private val DATE_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

/**
 * 새 예약 창: 이력서(서버 필수), 지원 직무(비우면 이력서의 직무), 기기 시간대의 날짜·시각.
 * 시각 범위는 [PhoneScheduleViewModel.isBookable]로 미리 확인하고, 서버가 거절한 이유는 [error]로 보여 준다.
 * 폰은 날짜·시간 선택창, 태블릿은 "yyyy-MM-dd HH:mm" 입력창을 쓴다.
 */
@Composable
fun PhoneBookingDialog(
    resumes: List<ResumeItem>,
    defaultRole: String,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onConfirm: (resumeId: String, jobRole: String, at: LocalDateTime) -> Unit,
) {
    val context = LocalContext.current
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    var date by rememberSaveable { mutableStateOf(LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).format(DATE_TIME)) }
    var resumeId by rememberSaveable { mutableStateOf<String?>(null) }
    // null이면 사용자가 아직 직무를 고치지 않은 것이라 선택한 이력서의 직무를 따라간다.
    var editedRole by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = resumes.firstOrNull { it.id == resumeId } ?: resumes.firstOrNull()
    val role = editedRole ?: selected?.jobRole?.takeIf { it.isNotBlank() } ?: defaultRole
    val parsed = runCatching { LocalDateTime.parse(date, DATE_TIME) }.getOrNull()
    val valid = parsed != null && PhoneScheduleViewModel.isBookable(parsed.atZone(ZoneId.systemDefault()).toInstant(), java.time.Instant.now())
    val selection = parsed ?: LocalDateTime.now().plusDays(1)

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("전화면접 예약") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (resumes.isEmpty()) {
                    AppInfoBanner("예약에 쓸 이력서가 없어요. 이력서를 먼저 등록해 주세요.", tone = AppTone.Error)
                } else {
                    AppDropdown(
                        options = resumes.map { AppDropdownOption(it.id, it.fileName, it.subtitle.ifBlank { null }) },
                        selected = selected?.id,
                        onSelected = { resumeId = it; editedRole = null },
                        label = "이력서",
                    )
                }
                if (tablet) {
                    AppTextField(date, { date = it }, label = "예약 일시", supportingText = "yyyy-MM-dd HH:mm · 1분 뒤부터 30일 이내", isError = !valid)
                } else {
                    AppButton("날짜 · ${selection.toLocalDate()}", {
                        val day = selection.toLocalDate()
                        DatePickerDialog(context, { _, year, month, dayOfMonth ->
                            date = LocalDate.of(year, month + 1, dayOfMonth).atTime(selection.toLocalTime()).format(DATE_TIME)
                        }, day.year, day.monthValue - 1, day.dayOfMonth).apply {
                            val now = Calendar.getInstance()
                            datePicker.minDate = now.timeInMillis
                            now.add(Calendar.DAY_OF_YEAR, 30)
                            datePicker.maxDate = now.timeInMillis
                        }.show()
                    }, variant = AppButtonVariant.Secondary)
                    AppButton("시간 · ${selection.toLocalTime()}", {
                        TimePickerDialog(context, { _, hour, minute ->
                            date = selection.toLocalDate().atTime(hour, minute).format(DATE_TIME)
                        }, selection.hour, selection.minute, DateFormat.is24HourFormat(context)).show()
                    }, variant = AppButtonVariant.Secondary)
                    Text("현재 시각에서 1분 뒤부터 30일 이내에 예약할 수 있어요.")
                    if (!valid) AppInfoBanner("예약 범위에 맞는 날짜와 시간을 선택해 주세요.", tone = AppTone.Error)
                }
                AppTextField(role, { editedRole = it }, label = "지원 직무", supportingText = "비우면 이력서의 직무로 진행해요.")
                Text("예약 시각에 알림이 와요. 기기 상태에 따라 몇 분 늦을 수 있어요.")
                if (error != null) AppInfoBanner(error, tone = AppTone.Error)
            }
        },
        dismissButton = { AppButton("닫기", onDismiss, variant = AppButtonVariant.Text, enabled = !saving) },
        confirmButton = {
            AppButton("예약하기", { if (selected != null && parsed != null) onConfirm(selected.id, role, parsed) },
                enabled = valid && selected != null && !saving)
        },
    )
}

/** 예약 취소 확인창. */
@Composable
fun PhoneCancelDialog(item: PhoneScheduleItem, onKeep: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text("예약을 취소할까요?") },
        text = { Text(item.scheduledAt + "\n" + item.jobRole) },
        dismissButton = { AppButton("유지하기", onKeep, variant = AppButtonVariant.Text) },
        confirmButton = { AppButton("예약 취소", onCancel) },
    )
}
