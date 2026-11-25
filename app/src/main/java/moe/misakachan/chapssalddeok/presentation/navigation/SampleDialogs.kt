package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun SampleDialogs(s: SampleSession, defaultRole: String,
    booking: Boolean, closeBooking: () -> Unit,
    cancel: PhoneScheduleItem?, closeCancel: () -> Unit) {
    if (booking) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val tablet = moe.misakachan.chapssalddeok.ui.theme.AppTheme.formFactor == moe.misakachan.chapssalddeok.ui.theme.AppFormFactor.Tablet
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        var date by rememberSaveable { mutableStateOf(LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).format(formatter)) }
        var role by rememberSaveable { mutableStateOf(defaultRole) }
        var expired by rememberSaveable { mutableStateOf(false) }
        val parsed = runCatching { LocalDateTime.parse(date, formatter) }.getOrNull()
        fun validAt(value: LocalDateTime?, now: LocalDateTime) =
            value != null && value.isAfter(now.plusMinutes(1)) && value.isBefore(now.plusDays(30))
        val valid = validAt(parsed, LocalDateTime.now())
        val selection = parsed ?: LocalDateTime.now().plusDays(1)
        fun updateDateTime(value: LocalDateTime) {
            date = value.format(formatter)
            expired = false
        }
        AlertDialog(onDismissRequest = closeBooking, title = { Text("전화면접 예약") },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (tablet) {
                    AppTextField(date, { date = it; expired = false }, label = "예약 일시", supportingText = "yyyy-MM-dd HH:mm · 1분 뒤부터 30일 이내", isError = !valid || expired)
                } else {
                    AppButton("날짜 · ${selection.toLocalDate()}", {
                        val day = selection.toLocalDate()
                        android.app.DatePickerDialog(context, { _, year, month, dateOfMonth ->
                            updateDateTime(java.time.LocalDate.of(year, month + 1, dateOfMonth).atTime(selection.toLocalTime()))
                        }, day.year, day.monthValue - 1, day.dayOfMonth).apply {
                            val now = java.util.Calendar.getInstance()
                            datePicker.minDate = now.timeInMillis
                            now.add(java.util.Calendar.DAY_OF_YEAR, 30)
                            datePicker.maxDate = now.timeInMillis
                        }.show()
                    }, variant = AppButtonVariant.Secondary)
                    AppButton("시간 · ${selection.toLocalTime()}", {
                        android.app.TimePickerDialog(context, { _, hour, minute ->
                            updateDateTime(selection.toLocalDate().atTime(hour, minute))
                        }, selection.hour, selection.minute, android.text.format.DateFormat.is24HourFormat(context)).show()
                    }, variant = AppButtonVariant.Secondary)
                    Text("현재 시각에서 1분 뒤부터 30일 이내에 예약할 수 있어요.")
                    if (!valid || expired) AppInfoBanner("예약 범위에 맞는 날짜와 시간을 선택해 주세요.", tone = AppTone.Error)
                }
                AppTextField(role, { role = it }, label = "지원 직무")
                Text("샘플 예약입니다. 실제 전화나 알림은 발생하지 않아요.")
            } }, dismissButton = { AppButton("닫기", closeBooking, variant = AppButtonVariant.Text) },
            confirmButton = { AppButton("예약하기", {
                if (!validAt(parsed, LocalDateTime.now())) {
                    expired = true
                } else {
                    s.schedules = (s.schedules + PhoneScheduleItem(java.util.UUID.randomUUID().toString(), date, role)).sortedBy { it.scheduledAt }
                    closeBooking()
                }
            }, enabled = valid && !expired && role.isNotBlank() && s.schedules.size < 10) })
    }
    if (cancel != null) AlertDialog(onDismissRequest = closeCancel, title = { Text("예약을 취소할까요?") },
        text = { Text(cancel.scheduledAt + "\n" + cancel.jobRole) },
        dismissButton = { AppButton("유지하기", closeCancel, variant = AppButtonVariant.Text) },
        confirmButton = { AppButton("예약 취소", { s.schedules = s.schedules.filterNot { it.id == cancel.id }; closeCancel() }) })
}
