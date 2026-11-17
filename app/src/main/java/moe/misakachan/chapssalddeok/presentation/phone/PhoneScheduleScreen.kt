package moe.misakachan.chapssalddeok.presentation.phone

import androidx.compose.runtime.Composable
import moe.misakachan.chapssalddeok.ui.component.AppButton
import moe.misakachan.chapssalddeok.ui.component.AppCard
import moe.misakachan.chapssalddeok.ui.component.AppScaffold
import moe.misakachan.chapssalddeok.ui.component.AppSecondaryButton
import moe.misakachan.chapssalddeok.ui.component.BodyText
import moe.misakachan.chapssalddeok.ui.component.EmptyState
import moe.misakachan.chapssalddeok.ui.preview.TabletPhonePreview
import moe.misakachan.chapssalddeok.ui.theme.ChapssalddeokTheme

/** `POST /phone-schedules`로 저장하는 예약. 알람은 앱(AlarmManager)이 직접 울린다. */
data class PhoneScheduleItem(val id: String, val scheduledAt: String, val jobRole: String)

@Composable
fun PhoneScheduleScreen(
    schedules: List<PhoneScheduleItem>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onCancel: (PhoneScheduleItem) -> Unit,
) {
    AppScaffold(title = "전화 면접 예약", onBack = onBack) {
        BodyText("정해둔 시각에 면접관이 전화를 걸어옵니다. 예약은 1분 뒤~30일 안, 최대 10개까지 가능합니다.")
        AppButton("새 예약 만들기", onAdd, enabled = schedules.size < 10)
        if (schedules.isEmpty()) EmptyState("예약된 전화 면접이 없습니다.")
        schedules.forEach { item ->
            AppCard {
                BodyText(item.scheduledAt)
                BodyText(item.jobRole)
                AppSecondaryButton("예약 취소", { onCancel(item) })
            }
        }
    }
}

@TabletPhonePreview
@Composable
private fun PhoneSchedulePreview() {
    ChapssalddeokTheme {
        PhoneScheduleScreen(
            listOf(PhoneScheduleItem("1", "2026-11-14 20:00", "백엔드 개발자")),
            onBack = {}, onAdd = {}, onCancel = {},
        )
    }
}
