package moe.misakachan.chapssalddeok

import android.app.Application
import moe.misakachan.chapssalddeok.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ChapssalddeokApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ChapssalddeokApplication)
            modules(appModules)
        }
    }
}
