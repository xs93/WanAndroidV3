package com.github.xs93.wan.login.compose

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.xs93.ui.compose.mvi.EventEffect
import com.github.xs93.ui.compose.mvi.WanScreenScaffold
import com.github.xs93.ui.compose.theme.AppTheme
import com.github.xs93.wan.login.R
import com.github.xs93.wan.login.viewmodel.LoginAction
import com.github.xs93.wan.login.viewmodel.LoginEvent
import com.github.xs93.wan.login.viewmodel.LoginState
import com.github.xs93.wan.login.viewmodel.LoginViewModel
import com.github.xs93.wan.common.R as CommonR

/**
 * 登录界面 Compose 版, 与原 login_activity.xml 视觉/交互一致。
 *
 * 作为后续所有界面迁移的模板: hiltViewModel -> collectAsStateWithLifecycle -> EventEffect ->
 * loginAction.send(Action), loading 由 WanScreenScaffold 统一处理。
 *
 * @author XuShuai
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onLoginSuccess: () -> Unit = {},
) {
    val context = LocalContext.current
    val loginFailedText = stringResource(R.string.login_failed)
    val state by viewModel.loginStateFlow.collectAsStateWithLifecycle()

    EventEffect(viewModel.loginEventFlow) { event ->
        when (event) {
            is LoginEvent.LoginResultEvent -> {
                if (event.success) {
                    Toast.makeText(context, R.string.login_success, Toast.LENGTH_SHORT).show()
                    onLoginSuccess()
                } else {
                    val msg = event.errorMsg ?: loginFailedText
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    WanScreenScaffold(viewModel) {
        LoginContent(
            state = state,
            onAccountChanged = {
                if (it.isNotBlank()) {
                    viewModel.loginAction.send(LoginAction.AccountErrorEnableAction(false))
                }
            },
            onPasswordChanged = {
                if (it.isNotBlank()) {
                    viewModel.loginAction.send(LoginAction.PwdErrorEnableAction(false))
                }
            },
            onLogin = { account, password ->
                viewModel.loginAction.send(LoginAction.ClickLoginAction(account, password))
            },
            onBack = onBack,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginContent(
    state: LoginState,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: (account: String, password: String) -> Unit,
    onBack: () -> Unit,
) {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.login_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(CommonR.drawable.ic_logo),
                contentDescription = null,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .padding(top = 30.dp)
                    .size(88.dp),
            )

            OutlinedTextField(
                value = account,
                onValueChange = {
                    account = it
                    onAccountChanged(it)
                },
                label = { Text(stringResource(R.string.login_account)) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.login_ic_account), contentDescription = null)
                },
                isError = state.accountErrorEnable,
                supportingText = state.accountErrorMsg?.let { msg -> { Text(msg) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onPasswordChanged(it)
                },
                label = { Text(stringResource(R.string.login_password)) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.login_ic_password), contentDescription = null)
                },
                trailingIcon = {
                    val toggleIcon = if (passwordVisible) {
                        R.drawable.login_ic_visibility_off
                    } else {
                        R.drawable.login_ic_visibility
                    }
                    val toggleDesc = if (passwordVisible) "隐藏密码" else "显示密码"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            painter = painterResource(toggleIcon),
                            contentDescription = toggleDesc,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                isError = state.pwdErrorEnable,
                supportingText = state.pwdErrorMsg?.let { msg -> { Text(msg) } },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )

            Button(
                onClick = { onLogin(account.trim(), password.trim()) },
                modifier = Modifier
                    .padding(top = 24.dp)
                    .width(240.dp)
                    .height(48.dp),
            ) {
                Text(text = stringResource(R.string.login_btn_login), fontSize = 18.sp)
            }

            Text(
                text = stringResource(R.string.login_register_label),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginContentPreview() {
    AppTheme {
        LoginContent(
            state = LoginState(),
            onAccountChanged = {},
            onPasswordChanged = {},
            onLogin = { _, _ -> },
            onBack = {},
        )
    }
}