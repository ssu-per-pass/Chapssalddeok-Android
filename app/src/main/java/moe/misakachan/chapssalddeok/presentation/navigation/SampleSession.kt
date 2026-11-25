package moe.misakachan.chapssalddeok.presentation.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import moe.misakachan.chapssalddeok.presentation.phone.*

/** 전화면접 예약 화면이 연동되기 전까지 쓰는 오프라인 샘플 상태. 회전에는 유지되고 프로세스가 죽으면 사라진다. */
class SampleSession : ViewModel() {
    var schedules by mutableStateOf(emptyList<PhoneScheduleItem>())
}
