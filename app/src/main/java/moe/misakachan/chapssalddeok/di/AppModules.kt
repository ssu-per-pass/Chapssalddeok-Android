package moe.misakachan.chapssalddeok.di

import moe.misakachan.chapssalddeok.data.home.LocalWelcomeRepository
import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository
import moe.misakachan.chapssalddeok.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModules = listOf(
    module { single<WelcomeRepository> { LocalWelcomeRepository(get()) } },
    module { viewModel { HomeViewModel(get()) } },
)
