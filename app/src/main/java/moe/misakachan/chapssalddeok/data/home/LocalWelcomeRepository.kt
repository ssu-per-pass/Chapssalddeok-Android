package moe.misakachan.chapssalddeok.data.home

import android.content.Context
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.domain.home.WelcomeRepository

class LocalWelcomeRepository(private val context: Context) : WelcomeRepository {
    override fun welcomeMessage(): String = context.getString(R.string.home_welcome)
}
