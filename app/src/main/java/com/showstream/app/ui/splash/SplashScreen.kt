package com.showstream.app.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.showstream.app.R
import com.showstream.app.ui.AppViewModelProvider
import com.showstream.app.ui.TestTags
import com.showstream.app.ui.components.StatusBarIcons
import com.showstream.app.ui.theme.BrandAmber
import com.showstream.app.ui.theme.BrandNavy

@Composable
fun SplashScreen(
    onSplashFinished: (isLoggedIn: Boolean) -> Unit,
    viewModel: SplashViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    // Fondo azul oscuro: iconos de la barra de estado en blanco
    StatusBarIcons(lightIcons = true)

    // Cuando el ViewModel ya sabe si hay sesión, avisamos al NavHost para que navegue
    LaunchedEffect(isLoggedIn) {
        isLoggedIn?.let { onSplashFinished(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandNavy)
            .testTag(TestTags.SPLASH_SCREEN),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_showstream_logo),
            contentDescription = stringResource(R.string.cd_app_logo),
            modifier = Modifier.size(140.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = BrandAmber
        )
        Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
    }
}
