package moe.misakachan.chapssalddeok.ui.component.layout

import android.view.View
import android.widget.PopupMenu
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.MenuRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import moe.misakachan.chapssalddeok.R
import moe.misakachan.chapssalddeok.ui.component.AppIcons

/** 주 내비게이션 목적지. 순서와 글자는 res/menu/main_navigation.xml이 정한다. */
enum class AppNavDestination(@IdRes val menuId: Int, @DrawableRes val icon: Int, @StringRes val label: Int) {
    Home(R.id.nav_home, AppIcons.NavHome, R.string.nav_home),
    Interview(R.id.nav_interview, AppIcons.NavInterview, R.string.nav_interview),
    Resume(R.id.nav_resume, AppIcons.NavResume, R.string.nav_resume),
    History(R.id.nav_history, AppIcons.NavHistory, R.string.nav_history),
    Phone(R.id.nav_phone, AppIcons.NavPhone, R.string.nav_phone),
    ;

    companion object {
        fun fromMenuId(@IdRes id: Int): AppNavDestination? = entries.firstOrNull { it.menuId == id }
    }
}

/** 내비게이션에 보이는 항목 하나. */
data class AppNavItem(val destination: AppNavDestination, val label: String)

/**
 * 메뉴 리소스([menu])를 읽어 내비게이션 항목을 만든다. 폰의 하단 바와 태블릿의 사이드바가 같은 목록을 쓴다.
 * 메뉴를 읽지 못하면(미리보기 등) 목적지 기본 글자로 대신한다.
 */
@Composable
fun rememberNavigationItems(@MenuRes menu: Int = R.menu.main_navigation): List<AppNavItem> {
    val context = LocalContext.current
    val fallback = AppNavDestination.entries.map { AppNavItem(it, stringResource(it.label)) }
    return remember(context, menu) {
        runCatching {
            val popup = PopupMenu(context, View(context))
            popup.menuInflater.inflate(menu, popup.menu)
            (0 until popup.menu.size()).mapNotNull { index ->
                val item = popup.menu.getItem(index)
                AppNavDestination.fromMenuId(item.itemId)?.let { AppNavItem(it, item.title.toString()) }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: fallback
    }
}
