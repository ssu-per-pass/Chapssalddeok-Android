package moe.misakachan.chapssalddeok.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import moe.misakachan.chapssalddeok.BuildConfig
import moe.misakachan.chapssalddeok.data.auth.FirebaseAuthRepository
import moe.misakachan.chapssalddeok.presentation.login.AuthViewModel
import moe.misakachan.chapssalddeok.data.auth.FirebaseTokenProvider
import moe.misakachan.chapssalddeok.data.auth.GoogleSignIn
import moe.misakachan.chapssalddeok.data.interview.RemoteInterviewRepository
import moe.misakachan.chapssalddeok.data.phone.AndroidScheduleAlarms
import moe.misakachan.chapssalddeok.data.phone.CallReadiness
import moe.misakachan.chapssalddeok.data.phone.RemotePhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleSync
import moe.misakachan.chapssalddeok.domain.phone.ScheduleAlarms
import moe.misakachan.chapssalddeok.presentation.phone.PhoneInterviewLauncher
import moe.misakachan.chapssalddeok.presentation.phone.PhoneScheduleViewModel
import moe.misakachan.chapssalddeok.data.remote.InterviewSocketClient
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.data.remote.withAppPlugins
import moe.misakachan.chapssalddeok.data.report.RemoteReportRepository
import moe.misakachan.chapssalddeok.data.settings.PreferencesSettingsRepository
import moe.misakachan.chapssalddeok.presentation.account.AccountViewModel
import moe.misakachan.chapssalddeok.presentation.settings.SettingsViewModel
import android.content.Context
import org.koin.android.ext.koin.androidContext
import moe.misakachan.chapssalddeok.data.resume.RemoteResumeRepository
import moe.misakachan.chapssalddeok.data.user.RemoteUserRepository
import moe.misakachan.chapssalddeok.domain.auth.AuthRepository
import moe.misakachan.chapssalddeok.domain.auth.TokenProvider
import moe.misakachan.chapssalddeok.domain.settings.SettingsRepository
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository
import moe.misakachan.chapssalddeok.domain.phone.PhoneScheduleRepository
import moe.misakachan.chapssalddeok.domain.report.ReportRepository
import moe.misakachan.chapssalddeok.domain.resume.ResumeRepository
import moe.misakachan.chapssalddeok.domain.user.UserRepository
import moe.misakachan.chapssalddeok.presentation.debug.ConnectionCheckViewModel
import moe.misakachan.chapssalddeok.presentation.home.HomeViewModel
import moe.misakachan.chapssalddeok.presentation.resume.ContentResolverPdfFileReader
import moe.misakachan.chapssalddeok.presentation.resume.PdfFileReader
import moe.misakachan.chapssalddeok.presentation.resume.ResumeRegistrationViewModel
import moe.misakachan.chapssalddeok.presentation.resume.ResumeViewModel
import moe.misakachan.chapssalddeok.presentation.interview.AndroidAudioRecorder
import moe.misakachan.chapssalddeok.presentation.interview.AndroidCameraAvailability
import moe.misakachan.chapssalddeok.presentation.interview.AndroidSpeaker
import moe.misakachan.chapssalddeok.presentation.interview.AudioRecorder
import moe.misakachan.chapssalddeok.presentation.interview.CameraAvailability
import moe.misakachan.chapssalddeok.presentation.interview.InterviewLaunchConfigs
import moe.misakachan.chapssalddeok.presentation.interview.InterviewRoomViewModel
import moe.misakachan.chapssalddeok.presentation.history.HistoryViewModel
import moe.misakachan.chapssalddeok.presentation.report.ReportViewModel
import moe.misakachan.chapssalddeok.presentation.interview.InterviewSetupViewModel
import moe.misakachan.chapssalddeok.presentation.interview.InterviewStarter
import moe.misakachan.chapssalddeok.presentation.interview.Speaker
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private val networkModule = module {
    single<TokenProvider> { FirebaseTokenProvider() }
    single { GoogleSignIn() }
    single { HttpClient(OkHttp).withAppPlugins() }
    single { ServerApi(get(), BuildConfig.API_BASE_URL, get()) }
    single { InterviewSocketClient(get(), BuildConfig.API_BASE_URL, get()) }
}

private val repositoryModule = module {
    single<AuthRepository> { FirebaseAuthRepository(google = get()) }
    single<UserRepository> { RemoteUserRepository(get(), get<AuthRepository>().user) }
    single<SettingsRepository> {
        PreferencesSettingsRepository(androidContext().getSharedPreferences(PreferencesSettingsRepository.FILE_NAME, Context.MODE_PRIVATE))
    }
    single<ResumeRepository> { RemoteResumeRepository(get()) }
    single<PdfFileReader> { ContentResolverPdfFileReader(androidContext()) }
    single<InterviewRepository> { RemoteInterviewRepository(get(), get()) }
    single<ReportRepository> { RemoteReportRepository(get()) }
    single<PhoneScheduleRepository> { RemotePhoneScheduleRepository(get()) }
    single {
        AndroidScheduleAlarms(androidContext(), androidContext().getSharedPreferences(AndroidScheduleAlarms.FILE_NAME, Context.MODE_PRIVATE))
    }
    single<ScheduleAlarms> { get<AndroidScheduleAlarms>() }
    single { CallReadiness(androidContext(), androidContext().getSharedPreferences(CallReadiness.FILE_NAME, Context.MODE_PRIVATE)) }
    single { PhoneScheduleSync(get(), get()) }
    single { PhoneInterviewLauncher(get(), get()) }
}

private val interviewModule = module {
    single { InterviewLaunchConfigs() }
    single { InterviewStarter(get(), get()) }
    single<AudioRecorder> { AndroidAudioRecorder() }
    single<CameraAvailability> { AndroidCameraAvailability(androidContext()) }
    // 면접방마다 새 TextToSpeech를 만들고, ViewModel이 사라질 때 놓는다.
    factory<Speaker> { AndroidSpeaker(androidContext()) }
    viewModel { InterviewSetupViewModel(get(), get(), get(), get()) }
    viewModel { (sessionId: String) -> InterviewRoomViewModel(sessionId, get(), get(), get(), get()) }
    viewModel { (sessionId: String) -> ReportViewModel(sessionId, get(), get(), get(), get()) }
    viewModel { HistoryViewModel(get(), get()) }
}

val appModules = listOf(
    networkModule,
    repositoryModule,
    interviewModule,
    module { viewModel { HomeViewModel(get(), get(), get(), get()) } },
    module { viewModel { AccountViewModel(get(), get()) } },
    module { viewModel { ResumeViewModel(get(), get()) } },
    module { viewModel { PhoneScheduleViewModel(get(), get(), get(), get(), get()) } },
    module { viewModel { ResumeRegistrationViewModel(get(), get(), get()) } },
    module { viewModel { SettingsViewModel(get()) } },
    module { viewModel { ConnectionCheckViewModel(get(), get(), get()) } },
    module { viewModel { AuthViewModel(get(), get()) } },
)
