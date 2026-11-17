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
import moe.misakachan.chapssalddeok.presentation.resume.ResumeItem
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun SampleDialogs(s: SampleSession, settings: Boolean, closeSettings: () -> Unit,
    upload: Boolean, closeUpload: () -> Unit, booking: Boolean, closeBooking: () -> Unit,
    cancel: PhoneScheduleItem?, closeCancel: () -> Unit, delete: ResumeItem?, closeDelete: () -> Unit,
    onContinue: () -> Unit) {
    if (settings) {
        AlertDialog(onDismissRequest = closeSettings, title = { Text("설정") },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                AppTextField(s.userName, { s.userName = it }, label = "프로필 이름")
                AppSwitchRow("면접 일정 알림", s.notifications, { s.notifications = it }, description = "샘플 설정으로 실제 알림을 보내지 않아요.")
                AppSwitchRow("연습 피드백 표시", s.feedback, { s.feedback = it })
                Text("샘플 모드 · 인증과 서버 연결 없이 체험할 수 있어요.")
            } }, confirmButton = { AppButton("저장", closeSettings) })
    }
    if (upload) {
        var name by rememberSaveable { mutableStateOf("안드로이드_개발_이력서.pdf") }
        var review by rememberSaveable { mutableStateOf(false) }
        AlertDialog(onDismissRequest = closeUpload, title = { Text(if (review) "추출 내용 확인" else "샘플 이력서 등록") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AppTextField(name, { name = it }, label = "이력서 이름")
                Text(if (review) "프로젝트: 면접 리허설 앱\n경험: Kotlin · Compose · 협업 및 테스트\n샘플 추출 결과입니다." else "실제 파일을 업로드하지 않고 샘플 PDF로 등록 과정을 체험해요.")
            } },
            dismissButton = { AppButton("취소", closeUpload, variant = AppButtonVariant.Text) },
            confirmButton = { AppButton(if (review) "등록하고 면접 설정" else "내용 확인하기", {
                if (!review) review = true else {
                    val item = ResumeItem(java.util.UUID.randomUUID().toString(), name, "샘플 등록")
                    s.resumes = listOf(item) + s.resumes
                    s.setup = s.setup.copy(selectedResumeId = item.id)
                    closeUpload(); onContinue()
                }
            }, enabled = name.isNotBlank() && s.resumes.size < 5) })
    }
    if (booking) {
        var date by rememberSaveable { mutableStateOf(LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))) }
        var role by rememberSaveable { mutableStateOf(s.setup.jobRole) }
        val parsed = runCatching { LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) }.getOrNull()
        val valid = parsed != null && parsed.isAfter(LocalDateTime.now().plusMinutes(1)) && parsed.isBefore(LocalDateTime.now().plusDays(30))
        AlertDialog(onDismissRequest = closeBooking, title = { Text("전화면접 예약") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AppTextField(date, { date = it }, label = "예약 일시", supportingText = "yyyy-MM-dd HH:mm · 1분 뒤부터 30일 이내", isError = !valid)
                AppTextField(role, { role = it }, label = "지원 직무")
                Text("샘플 예약입니다. 실제 전화나 알림은 발생하지 않아요.")
            } }, dismissButton = { AppButton("닫기", closeBooking, variant = AppButtonVariant.Text) },
            confirmButton = { AppButton("예약하기", {
                s.schedules = (s.schedules + PhoneScheduleItem(java.util.UUID.randomUUID().toString(), date, role)).sortedBy { it.scheduledAt }
                closeBooking()
            }, enabled = valid && role.isNotBlank() && s.schedules.size < 10) })
    }
    if (cancel != null) AlertDialog(onDismissRequest = closeCancel, title = { Text("예약을 취소할까요?") },
        text = { Text(cancel.scheduledAt + "\n" + cancel.jobRole) },
        dismissButton = { AppButton("유지하기", closeCancel, variant = AppButtonVariant.Text) },
        confirmButton = { AppButton("예약 취소", { s.schedules = s.schedules.filterNot { it.id == cancel.id }; closeCancel() }) })
    if (delete != null) AlertDialog(onDismissRequest = closeDelete, title = { Text("이력서를 삭제할까요?") },
        text = { Text(delete.fileName) }, dismissButton = { AppButton("유지하기", closeDelete, variant = AppButtonVariant.Text) },
        confirmButton = { AppButton("삭제", {
            s.resumes = s.resumes.filterNot { it.id == delete.id }
            if (s.setup.selectedResumeId == delete.id) s.setup = s.setup.copy(selectedResumeId = s.resumes.firstOrNull()?.id)
            closeDelete()
        }) })
}
