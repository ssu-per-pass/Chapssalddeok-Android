package moe.misakachan.chapssalddeok.presentation.phone

import moe.misakachan.chapssalddeok.data.phone.CallRequirement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallSetupUiStateTest {
    @Test
    fun `필수 항목이 모두 켜져야 완료할 수 있다`() {
        assertFalse(CallSetupUiState(callSetupItems { it == CallRequirement.NOTIFICATIONS }).ready)
        assertFalse(CallSetupUiState(callSetupItems { it == CallRequirement.FULL_SCREEN }).ready)
        assertTrue(CallSetupUiState(callSetupItems { it.required }).ready)
    }

    @Test
    fun `배터리 최적화 제외는 권장일 뿐이라 꺼져 있어도 완료할 수 있다`() {
        val state = CallSetupUiState(callSetupItems { it != CallRequirement.BATTERY })
        assertTrue(state.ready)
        assertFalse(state.items.first { it.requirement == CallRequirement.BATTERY }.granted)
    }

    @Test
    fun `항목은 알림, 잠금 화면, 배터리 순으로 모두 나온다`() {
        assertEquals(
            listOf(CallRequirement.NOTIFICATIONS, CallRequirement.FULL_SCREEN, CallRequirement.BATTERY),
            callSetupItems { true }.map { it.requirement },
        )
    }
}
