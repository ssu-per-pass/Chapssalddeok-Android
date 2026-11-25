package moe.misakachan.chapssalddeok.presentation.settings

import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import moe.misakachan.chapssalddeok.data.settings.PreferencesSettingsRepository
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private class FakeSettings : SettingsRepository {
        override val scheduleAlerts = MutableStateFlow(true)
        override val reportAlerts = MutableStateFlow(true)
        override val feedbackVisible = MutableStateFlow(true)
        override fun setScheduleAlerts(enabled: Boolean) { scheduleAlerts.value = enabled }
        override fun setReportAlerts(enabled: Boolean) { reportAlerts.value = enabled }
        override fun setFeedbackVisible(enabled: Boolean) { feedbackVisible.value = enabled }
    }

    /** 메모리에만 저장하는 최소한의 SharedPreferences. getBoolean과 edit().putBoolean().apply()만 지원한다. */
    private fun memoryPrefs(store: MutableMap<String, Boolean>): SharedPreferences {
        val editor = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SharedPreferences.Editor::class.java)) { proxy, method, args ->
            if (method.name == "putBoolean") store[args[0] as String] = args[1] as Boolean
            if (method.returnType == SharedPreferences.Editor::class.java) proxy else null
        }
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SharedPreferences::class.java)) { _, method, args ->
            when (method.name) {
                "getBoolean" -> store[args[0] as String] ?: args[1]
                "edit" -> editor
                else -> null
            }
        } as SharedPreferences
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun viewModelReflectsAndForwardsChanges() {
        val settings = FakeSettings()
        val vm = SettingsViewModel(settings)
        assertEquals(SettingsUiState(true, true, true), vm.uiState.value)
        vm.setScheduleAlerts(false)
        vm.setFeedbackVisible(false)
        assertEquals(SettingsUiState(scheduleAlerts = false, reportAlerts = true, feedbackVisible = false), vm.uiState.value)
        vm.setReportAlerts(false)
        assertFalse(vm.uiState.value.reportAlerts)
        assertFalse(settings.reportAlerts.value)
    }

    @Test fun preferencesRepositoryDefaultsOnAndPersists() {
        val store = mutableMapOf<String, Boolean>()
        val repo = PreferencesSettingsRepository(memoryPrefs(store))
        assertTrue(repo.scheduleAlerts.value && repo.reportAlerts.value && repo.feedbackVisible.value)
        repo.setFeedbackVisible(false)
        repo.setScheduleAlerts(false)
        assertFalse(repo.feedbackVisible.value)
        assertFalse(repo.scheduleAlerts.value)
        assertTrue(repo.reportAlerts.value)
        // 다시 만들면 저장된 값을 읽는다.
        val reopened = PreferencesSettingsRepository(memoryPrefs(store))
        assertFalse(reopened.feedbackVisible.value)
        assertFalse(reopened.scheduleAlerts.value)
        assertTrue(reopened.reportAlerts.value)
    }
}
