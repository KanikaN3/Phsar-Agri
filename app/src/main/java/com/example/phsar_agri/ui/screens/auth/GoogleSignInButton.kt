package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phsar_agri.R
import com.example.phsar_agri.ui.theme.BorderLight
import com.example.phsar_agri.ui.theme.SurfaceWhite
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

/** Round Google logo button. Tap → Google account picker → signed in. */
@Composable
fun GoogleCircleButton(
    onResult: (SignInResult) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignInOptionsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.result) {
        uiState.result?.let {
            viewModel.resultHandled()
            onResult(it)
        }
    }

    fun signInWithGoogle() {
        viewModel.startGoogle()
        scope.launch {
            try {
                val option = GetSignInWithGoogleOption.Builder(
                    context.getString(R.string.default_web_client_id)
                ).build()
                val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val credential = CredentialManager.create(context).getCredential(context, request).credential

                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    viewModel.onGoogleToken(GoogleIdTokenCredential.createFrom(credential.data).idToken)
                } else {
                    viewModel.onGoogleFailed("Google sign-in failed. Please try again.")
                }
            } catch (e: GetCredentialCancellationException) {
                viewModel.onGoogleFailed(null)   // user closed the window
            } catch (e: NoCredentialException) {
                viewModel.onGoogleFailed("No Google account on this phone. Add one in Settings → Google.")
            } catch (e: GetCredentialException) {
                viewModel.onGoogleFailed(e.message ?: "Google sign-in failed. Please try again.")
            }
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(SurfaceWhite)
                .border(1.dp, BorderLight, CircleShape)
                .clickable(enabled = !uiState.isLoading) { signInWithGoogle() },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Icon(
                    painterResource(R.drawable.ic_google),
                    contentDescription = "Continue with Google",
                    tint = Color.Unspecified,   // keep Google's colors
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        uiState.errorMessage?.let {
            Spacer(Modifier.height(6.dp))
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
    }
}