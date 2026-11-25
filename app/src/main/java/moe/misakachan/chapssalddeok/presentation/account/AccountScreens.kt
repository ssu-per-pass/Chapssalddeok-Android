package moe.misakachan.chapssalddeok.presentation.account

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.misakachan.chapssalddeok.ui.component.*
import moe.misakachan.chapssalddeok.ui.component.layout.AppNavDestination
import moe.misakachan.chapssalddeok.ui.component.layout.StandardSidebarFooter
import moe.misakachan.chapssalddeok.ui.component.layout.TabletNavigationShell
import moe.misakachan.chapssalddeok.ui.theme.AppFormFactor
import moe.misakachan.chapssalddeok.ui.theme.AppTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import moe.misakachan.chapssalddeok.presentation.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

internal data class JobProfile(
    val role: String = "",
    val experience: String = "신입",
    val status: String = "취업 준비 중",
)

internal enum class AccountSection(val title: String, val subtitle: String) {
    Profile("마이페이지", "나의 정보와 취업 준비 상태를 한곳에서 관리해요."),
    Basic("기본정보 수정", "이름과 연락처를 최신 정보로 관리해요."),
    Password("계정 관리", "비밀번호를 변경해 계정을 안전하게 관리해요."),
    Job("취업 관련 정보 수정", "지금 준비 중인 직무와 경력 정보를 알려주세요."),
}

/** 마이페이지 계열 화면과 [AccountViewModel]을 잇는다. 저장이 성공하면 [onBack]으로 돌아간다. */
@Composable
internal fun AccountRoute(
    section: AccountSection,
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
    onSection: (AccountSection) -> Unit,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountScreen(
        section = section,
        state = state,
        onNavigate = onNavigate,
        onBack = onBack,
        onSection = onSection,
        onSaveBasic = { name, email -> viewModel.saveBasic(name, email, onBack) },
        onSaveJob = { viewModel.saveJob(it, onBack) },
        onChangePassword = viewModel::changePassword,
        onRetry = viewModel::load,
        onLogout = viewModel::signOut, // user가 null이 되면 AppNavHost가 로그인으로 보낸다.
    )
}

@Composable
internal fun AccountScreen(
    section: AccountSection,
    state: AccountUiState,
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
    onSection: (AccountSection) -> Unit,
    onSaveBasic: (String, String) -> Unit,
    onSaveJob: (JobProfile) -> Unit,
    onChangePassword: (current: String, new: String, onSuccess: () -> Unit) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
) {
    val isProfile = section == AccountSection.Profile
    AccountPage(state.name, onNavigate, profileSelected = true) {
        val tablet = AppTheme.formFactor == AppFormFactor.Tablet
        if (!isProfile || !tablet) {
            AppButton(
                if (isProfile) "이전" else "‹ 마이페이지로 돌아가기",
                onBack,
                variant = AppButtonVariant.Text,
                size = AppButtonSize.Small,
                fullWidth = false,
            )
        }
        AppPageHeader(section.title, eyebrow = "MY PAGE".takeIf { tablet && isProfile }, subtitle = section.subtitle)
        state.error?.let { AppInfoBanner(it, tone = AppTone.Error) }
        if (!state.loaded) {
            if (state.saving) {
                Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) { AppLoadingIndicator() }
            } else {
                AppButton("다시 불러오기", onRetry, variant = AppButtonVariant.Secondary, fullWidth = false)
            }
        } else {
            when (section) {
                AccountSection.Profile -> ProfileSummary(state.name, state.email, state.job, onSection, onLogout)
                AccountSection.Basic -> BasicEditor(state.name, state.email, state.saving, onSaveBasic)
                AccountSection.Password -> PasswordEditor(state.canChangePassword, state.saving, onChangePassword)
                AccountSection.Job -> JobEditor(state.job, state.saving, onSaveJob)
            }
        }
    }
}

/** 설정 화면과 [SettingsViewModel]을 잇는다. [name]은 사이드바의 내 정보 카드에 쓴다. */
@Composable
internal fun SettingsRoute(
    name: String,
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountSettingsScreen(
        name = name,
        scheduleAlerts = state.scheduleAlerts,
        reportAlerts = state.reportAlerts,
        feedbackVisible = state.feedbackVisible,
        onScheduleAlerts = viewModel::setScheduleAlerts,
        onReportAlerts = viewModel::setReportAlerts,
        onFeedbackVisible = viewModel::setFeedbackVisible,
        onNavigate = onNavigate,
        onBack = onBack,
    )
}

@Composable
internal fun AccountSettingsScreen(
    name: String,
    scheduleAlerts: Boolean,
    reportAlerts: Boolean,
    feedbackVisible: Boolean,
    onScheduleAlerts: (Boolean) -> Unit,
    onReportAlerts: (Boolean) -> Unit,
    onFeedbackVisible: (Boolean) -> Unit,
    onNavigate: (AppNavDestination) -> Unit,
    onBack: () -> Unit,
) {
    var document by rememberSaveable { mutableStateOf<String?>(null) }
    document?.let { title ->
        AccountNotice(title, "현재 앱은 샘플 데이터를 사용합니다. 정식 문서는 서비스 출시 시 제공됩니다.") {
            document = null
        }
    }
    AccountPage(name, onNavigate, settingsSelected = true) {
        val tablet = AppTheme.formFactor == AppFormFactor.Tablet
        if (!tablet) {
            AppButton("이전", onBack, variant = AppButtonVariant.Text, size = AppButtonSize.Small, fullWidth = false)
        }
        AppPageHeader(
            "설정",
            eyebrow = "SETTINGS".takeIf { tablet },
            subtitle = "알림과 면접 환경을 나에게 맞게 설정해요.",
        )
        AppCard(padding = 28.dp, spacing = 16.dp) {
            AppCardHeader("알림 설정")
            AppSwitchRow("면접 일정 알림", scheduleAlerts, onScheduleAlerts,
                description = "예약한 전화면접이 시작되기 전에 알려드려요.")
            AccountDivider()
            AppSwitchRow("리포트 완료 알림", reportAlerts, onReportAlerts,
                description = "면접 분석이 끝나면 결과를 확인할 수 있도록 알려드려요.")
            Text("설정은 이 기기에만 저장돼요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
        }
        AppCard(padding = 28.dp, spacing = 16.dp) {
            AppCardHeader("연습 설정")
            AppSwitchRow("연습 피드백 보기", feedbackVisible, onFeedbackVisible,
                description = "리포트에서 평가와 개선 제안을 함께 보여드려요.")
        }
        AppCard(padding = 28.dp, spacing = 4.dp) {
            AppCardHeader("개인정보 및 서비스")
            DocumentRow("개인정보 처리방침") { document = "개인정보 처리방침" }
            AccountDivider()
            DocumentRow("서비스 이용약관") { document = "서비스 이용약관" }
        }
    }
}

@Composable
private fun AccountPage(
    name: String,
    onNavigate: (AppNavDestination) -> Unit,
    profileSelected: Boolean = false,
    settingsSelected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (AppTheme.formFactor == AppFormFactor.Tablet) {
        TabletNavigationShell(
            selected = null,
            onSelect = onNavigate,
            sidebarFooter = {
                StandardSidebarFooter(name, profileSelected = profileSelected, settingsSelected = settingsSelected)
            },
        ) {
            AppPage(Modifier.imePadding(), content = content)
        }
    } else {
        AppPage(Modifier.safeDrawingPadding().imePadding(), content = content)
    }
}

@Composable
internal fun ProfileInitial(name: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).background(AppTheme.colors.primarySoft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.trim().take(1).ifEmpty { "나" }, style = AppTheme.typography.title, color = AppTheme.colors.primary)
    }
}

@Composable
private fun ProfileSummary(
    name: String,
    email: String,
    job: JobProfile,
    onSection: (AccountSection) -> Unit,
    onLogout: () -> Unit,
) {
    var confirmation by rememberSaveable { mutableStateOf<String?>(null) }
    if (confirmation == "logout") {
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = { Text("로그아웃할까요?") },
            confirmButton = {
                AppButton("로그아웃", { confirmation = null; onLogout() }, fullWidth = false)
            },
            dismissButton = {
                AppButton("취소", { confirmation = null }, variant = AppButtonVariant.Text, fullWidth = false)
            },
        )
    } else if (confirmation == "withdraw") {
        AccountNotice("회원 탈퇴", "회원 탈퇴는 아직 앱에서 지원하지 않아요.") {
            confirmation = null
        }
    }

    AppCard(padding = 28.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProfileInitial(name, if (AppTheme.formFactor == AppFormFactor.Tablet) 72.dp else 52.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (AppTheme.formFactor == AppFormFactor.Tablet) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(name, Modifier.weight(1f, fill = false), style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                        AppBadge(job.status, tone = AppTone.Primary)
                    }
                } else {
                    Text(name, style = AppTheme.typography.title, color = AppTheme.colors.textPrimary)
                    AppBadge(job.status, tone = AppTone.Primary)
                }
                Text(listOf(job.role, job.experience).filter { it.isNotBlank() }.joinToString(" · ").ifEmpty { "희망 직무를 등록해 주세요" }, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            }
        }
    }
    val basic: @Composable () -> Unit = {
        AppCard(padding = 28.dp, spacing = 16.dp) {
            AppCardHeader("기본 정보", trailing = { EditButton("수정", "기본 정보 수정") { onSection(AccountSection.Basic) } })
            ProfileField("이름", name)
            ProfileField("이메일", email.ifBlank { "등록되지 않았어요" })
            ProfileField("휴대폰 번호", "등록되지 않았어요")
        }
    }
    val employment: @Composable () -> Unit = {
        AppCard(padding = 28.dp, spacing = 16.dp) {
            AppCardHeader("취업 관련 정보", trailing = { EditButton("수정", "취업 관련 정보 수정") { onSection(AccountSection.Job) } })
            ProfileField("희망 직무", job.role.ifBlank { "등록되지 않았어요" })
            ProfileField("경력", job.experience)
            ProfileField("준비 상태", job.status)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 680.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Box(Modifier.weight(1.5f)) { basic() }
                Box(Modifier.weight(1f)) { employment() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { basic(); employment() }
        }
    }
    AppCard(padding = 28.dp, spacing = 8.dp) {
        AppCardHeader("계정 관리")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("비밀번호", style = AppTheme.typography.bodyStrong, color = AppTheme.colors.textPrimary)
                Text("계정을 안전하게 관리해 주세요.", style = AppTheme.typography.caption, color = AppTheme.colors.textSecondary)
            }
            EditButton("수정", "비밀번호 수정") { onSection(AccountSection.Password) }
        }
        AccountDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            EditButton("로그아웃") { confirmation = "logout" }
            EditButton("회원 탈퇴") { confirmation = "withdraw" }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        Text(value, Modifier.weight(2f), style = AppTheme.typography.bodySmall, color = AppTheme.colors.textPrimary)
    }
}

@Composable
private fun BasicEditor(name: String, email: String, saving: Boolean, onSave: (String, String) -> Unit) {
    var draftName by rememberSaveable { mutableStateOf(name) }
    var draftEmail by rememberSaveable { mutableStateOf(email) }
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(draftEmail.trim()).matches()
    EditorCard("기본 정보", "입력한 정보는 면접 서비스와 알림에 사용돼요.") {
        AppTextField(draftName, { draftName = it }, label = "이름", supportingText = "서비스에서 사용할 이름을 입력해 주세요.")
        AppTextField(
            draftEmail, { draftEmail = it }, label = "이메일",
            supportingText = if (draftEmail.isNotBlank() && !validEmail) "이메일 주소를 확인해 주세요." else "로그인과 안내 메일을 받을 이메일이에요.",
            isError = draftEmail.isNotBlank() && !validEmail,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        SaveButton("저장하기", draftName.isNotBlank() && validEmail, saving) { onSave(draftName.trim(), draftEmail.trim()) }
    }
}

@Composable
private fun JobEditor(job: JobProfile, saving: Boolean, onSave: (JobProfile) -> Unit) {
    var role by rememberSaveable { mutableStateOf(job.role) }
    var experience by rememberSaveable { mutableStateOf(job.experience) }
    var status by rememberSaveable { mutableStateOf(job.status) }
    EditorCard("취업 관련 정보", "입력한 정보를 바탕으로 나에게 맞는 면접을 준비할 수 있어요.", Modifier.widthIn(max = 744.dp)) {
        AppTextField(role, { role = it }, label = "희망 직무", supportingText = "면접을 준비하고 싶은 직무를 입력해 주세요.")
        ProfileChoice("경력 구분", experience, listOf("신입", "인턴", "경력"), "지원하려는 포지션의 경력 구분을 선택해 주세요.") { experience = it }
        ProfileChoice("준비 상태", status, listOf("취업 준비 중", "이직 준비 중", "재직 중"), "현재 취업 준비 상태를 선택해 주세요.") { status = it }
        SaveButton("저장하기", role.isNotBlank(), saving) { onSave(JobProfile(role.trim(), experience, status)) }
    }
}

@Composable
private fun PasswordEditor(canChange: Boolean, saving: Boolean, onChange: (String, String, () -> Unit) -> Unit) {
    var current by remember { mutableStateOf("") }
    var updated by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var showNotice by rememberSaveable { mutableStateOf(false) }
    val meetsRules = updated.length >= 8 && updated.any { it in 'a'..'z' || it in 'A'..'Z' } &&
        updated.any(Char::isDigit) && updated.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    if (showNotice) {
        AccountNotice("비밀번호 변경", "비밀번호를 변경했어요.") { showNotice = false }
    }
    if (!canChange) {
        EditorCard("비밀번호 변경", "Google 계정으로 로그인했어요.") {
            AppInfoBanner("비밀번호는 Google 계정 설정에서 관리해요. 이 앱에서는 바꿀 수 없어요.")
        }
        return
    }
    EditorCard("비밀번호 변경", "현재 비밀번호를 확인한 뒤 새 비밀번호를 설정해 주세요.") {
        PasswordField("현재 비밀번호", current, { current = it }, "현재 로그인에 사용하는 비밀번호를 입력해 주세요.")
        PasswordField("새 비밀번호", updated, { updated = it }, "영문, 숫자, 특수문자를 조합해 8자 이상 입력해 주세요.", updated.isNotEmpty() && !meetsRules)
        PasswordField("새 비밀번호 확인", confirmation, { confirmation = it }, "위에서 입력한 새 비밀번호와 동일하게 입력해 주세요.", confirmation.isNotEmpty() && updated != confirmation)
        SaveButton("비밀번호 변경", current.isNotBlank() && meetsRules && updated == confirmation, saving) {
            onChange(current, updated) {
                current = ""
                updated = ""
                confirmation = ""
                showNotice = true
            }
        }
    }
}

@Composable
private fun PasswordField(label: String, value: String, onValue: (String) -> Unit, hint: String, error: Boolean = false) {
    AppTextField(
        value, onValue, label = label, placeholder = "$label 입력", supportingText = hint, isError = error,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = PasswordVisualTransformation(),
    )
}

@Composable
private fun ProfileChoice(label: String, value: String, options: List<String>, hint: String, onValue: (String) -> Unit) {
    AppDropdown(
        options = options.map { AppDropdownOption(it, it) },
        selected = value,
        onSelected = onValue,
        label = label,
        supportingText = hint,
    )
}

@Composable
private fun EditorCard(title: String, description: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    AppCard(modifier = modifier, padding = if (AppTheme.formFactor == AppFormFactor.Tablet) 40.dp else 20.dp, spacing = 20.dp) {
        AppCardHeader(title)
        Text(description, style = AppTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
        content()
    }
}

@Composable
private fun SaveButton(label: String, enabled: Boolean, saving: Boolean, onClick: () -> Unit) {
    val tablet = AppTheme.formFactor == AppFormFactor.Tablet
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        AppButton(label, onClick, Modifier.widthIn(min = if (tablet) 160.dp else 0.dp), enabled = enabled && !saving, loading = saving, fullWidth = !tablet)
    }
}

@Composable
private fun EditButton(label: String, accessibleLabel: String = label, onClick: () -> Unit) {
    AppButton(
        label,
        onClick,
        Modifier.semantics { contentDescription = accessibleLabel },
        variant = AppButtonVariant.Text,
        size = AppButtonSize.Small,
        fullWidth = false,
    )
}

@Composable
private fun DocumentRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), style = AppTheme.typography.bodySmall, color = AppTheme.colors.textPrimary)
        AppIcon(AppIcons.ChevronRight, tint = AppTheme.colors.textPrimary, size = 20.dp)
    }
}

@Composable
private fun AccountDivider() {
    HorizontalDivider(color = AppTheme.colors.border)
}

@Composable
private fun AccountNotice(title: String, message: String, dismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { AppButton("확인", dismiss, fullWidth = false) },
    )
}
