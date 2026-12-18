package com.showstream.app.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.showstream.app.R
import com.showstream.app.ui.AppViewModelProvider
import com.showstream.app.ui.TestTags
import com.showstream.app.ui.components.FormTextField
import com.showstream.app.ui.components.LoadingButton

@Composable
fun LoginScreen(
    showRegisteredMessage: Boolean,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Login correcto → el NavHost navega a la lista y limpia el backstack
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) onLoginSuccess()
    }

    // Mensajes de error del servidor en Snackbar
    LaunchedEffect(Unit) {
        viewModel.messages.collect { messageRes ->
            snackbarHostState.showSnackbar(context.getString(messageRes))
        }
    }

    // Venimos del registro: avisamos de que ya puede iniciar sesión
    // rememberSaveable sobrevive al giro de pantalla, así el aviso no se repite
    var registeredMessageShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showRegisteredMessage) {
        if (showRegisteredMessage && !registeredMessageShown) {
            registeredMessageShown = true
            snackbarHostState.showSnackbar(context.getString(R.string.register_success))
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.testTag(TestTags.LOGIN_SCREEN)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_showstream_logo),
                contentDescription = stringResource(R.string.cd_app_logo),
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(24.dp))

            FormTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.field_email),
                errorText = uiState.emailError?.let { stringResource(it) },
                testTag = TestTags.EMAIL_FIELD,
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(8.dp))
            FormTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.field_password),
                errorText = uiState.passwordError?.let { stringResource(it) },
                testTag = TestTags.PASSWORD_FIELD,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = viewModel::login
            )
            Spacer(Modifier.height(16.dp))
            LoadingButton(
                text = stringResource(R.string.button_login),
                isLoading = uiState.isLoading,
                loadingDescription = stringResource(R.string.cd_loading_login),
                onClick = viewModel::login,
                testTag = TestTags.LOGIN_BUTTON
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRegisterClick) {
                Text(stringResource(R.string.button_go_to_register))
            }
        }
    }
}
