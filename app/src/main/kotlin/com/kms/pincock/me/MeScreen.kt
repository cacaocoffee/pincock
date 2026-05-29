package com.kms.pincock.me

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.designsystem.theme.PincockTheme
import com.kms.pincock.core.ui.component.Avatar
import com.kms.pincock.core.ui.component.PincockCard
import com.kms.pincock.core.ui.component.PincockTopBar
import com.kms.pincock.core.ui.component.ScreenBody
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MeUiState(
    val userName: String = "게스트",
    val settings: List<String> = DEFAULT_SETTINGS,
) {
    companion object {
        const val LOGOUT_LABEL = "로그아웃"
        val DEFAULT_SETTINGS = listOf("알림", "테마", "개인정보", "도움말", LOGOUT_LABEL)
    }
}

@HiltViewModel
class MeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    val uiState: StateFlow<MeUiState> =
        authRepository.currentUser
            .map { user -> MeUiState(userName = user?.name ?: "게스트") }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MeUiState())

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
        }
    }
}

@Composable
fun MeScreen(onSignedOut: () -> Unit) {
    val vm: MeViewModel = hiltViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    MeContent(
        state = state,
        onSettingClick = { label ->
            if (label == MeUiState.LOGOUT_LABEL) vm.signOut(onSignedOut)
        },
    )
}

@Composable
fun MeContent(state: MeUiState, onSettingClick: (String) -> Unit = {}) {
    ScreenBody {
        PincockTopBar(title = "나", kicker = "MY", large = true)
        Spacer(Modifier.height(8.dp))
        PincockCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(name = state.userName)
                Spacer(Modifier.width(16.dp))
                Text(
                    text = state.userName,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PincockCard {
            state.settings.forEachIndexed { index, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSettingClick(label) }
                        .padding(vertical = 12.dp),
                )
                if (index != state.settings.lastIndex) HorizontalDivider()
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun MeContentPreviewLight() {
    PincockTheme(darkTheme = false) {
        MeContent(MeUiState(userName = "지우"))
    }
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MeContentPreviewDark() {
    PincockTheme(darkTheme = true) {
        MeContent(MeUiState(userName = "지우"))
    }
}
