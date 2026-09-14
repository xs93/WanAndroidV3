package com.github.xs93.wan.login.activity

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.login.compose.LoginScreen
import com.github.xs93.wan.router.PageRouterPath
import com.therouter.router.Route
import dagger.hilt.android.AndroidEntryPoint


/**
 * @author XuShuai
 * @version v1.0
 * @date 2026/2/2
 * @description 登录界面
 *
 * 已由 Compose 版 [com.github.xs93.wan.login.compose.LoginScreen] 承载,
 * 原 login_activity.xml 与 ViewBinding 保留但不再被 inflate。
 */
@AndroidEntryPoint
@Route(path = PageRouterPath.ACTIVITY_LOGIN)
class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            // darkTheme 默认取 isSystemInDarkTheme(), 会跟随 AppCompatDelegate 的夜间设置
            AppTheme {
                LoginScreen(
                    onBack = { finish() },
                    onLoginSuccess = { finish() },
                )
            }
        }
    }
}