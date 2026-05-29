package com.kms.pincock.feature.auth

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.designsystem.component.KokiMood
import com.kms.pincock.core.designsystem.component.PincockMascot
import com.kms.pincock.core.ui.component.BtnVariant
import com.kms.pincock.core.ui.component.PincockButton
import com.kms.pincock.core.ui.component.ScreenBody
import com.kms.pincock.core.ui.preview.PincockPreview
import com.kms.pincock.core.model.AuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    fun signIn(provider: AuthProvider, onLoggedIn: () -> Unit) {
        viewModelScope.launch {
            authRepository.signIn(provider)
            onLoggedIn()
        }
    }
}

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    LoginContent(onSignIn = { provider -> viewModel.signIn(provider, onLoggedIn) })
}

@Composable
fun LoginContent(onSignIn: (AuthProvider) -> Unit) {
    val cs = MaterialTheme.colorScheme
    ScreenBody {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PincockMascot(mood = KokiMood.HERO, modifier = Modifier.size(140.dp))
            Text(
                text = "핀콕",
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.6).sp,
                color = cs.onBackground,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = "약속만 위한 비공개 핀보드",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp),
            )

            Spacer(Modifier.height(40.dp))
            Column(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PincockButton(
                    text = "카카오로 시작하기",
                    onClick = { onSignIn(AuthProvider.KAKAO) },
                    variant = BtnVariant.PRIMARY,
                    block = true,
                )
                PincockButton(
                    text = "네이버로 시작하기",
                    onClick = { onSignIn(AuthProvider.NAVER) },
                    variant = BtnVariant.SOFT,
                    block = true,
                )
                PincockButton(
                    text = "Apple로 시작하기",
                    onClick = { onSignIn(AuthProvider.APPLE) },
                    variant = BtnVariant.INK,
                    block = true,
                )
            }
        }
    }
}

/* ---------- Previews ----------------------------------------------------- */

@Preview(name = "Light")
@Composable
private fun LoginPreviewLight() = PincockPreview(false) { LoginContent(onSignIn = {}) }

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginPreviewDark() = PincockPreview(true) { LoginContent(onSignIn = {}) }
