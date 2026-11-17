package moe.misakachan.chapssalddeok.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import moe.misakachan.chapssalddeok.BuildConfig
import moe.misakachan.chapssalddeok.data.auth.FirebaseTokenProvider
import moe.misakachan.chapssalddeok.data.auth.GoogleSignIn
import moe.misakachan.chapssalddeok.data.home.LocalWelcomeRepository
import moe.misakachan.chapssalddeok.data.remote.InterviewSocketClient
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.data.remote.withAppPlugins
import moe.misakachan.chapssalddeok.domain.auth.TokenProvider
import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository
import moe.misakachan.chapssalddeok.presentation.debug.ConnectionCheckViewModel
import moe.misakachan.chapssalddeok.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private val networkModule = module {
    single<TokenProvider> { FirebaseTokenProvider() }
    single { GoogleSignIn() }
    single { HttpClient(OkHttp).withAppPlugins() }
    single { ServerApi(get(), BuildConfig.API_BASE_URL, get()) }
    single { InterviewSocketClient(get(), BuildConfig.API_BASE_URL, get()) }
}

val appModules = listOf(
    networkModule,
    module { single<WelcomeRepository> { LocalWelcomeRepository(get()) } },
    module { viewModel { HomeViewModel(get()) } },
    module { viewModel { ConnectionCheckViewModel(get(), get(), get()) } },
)
