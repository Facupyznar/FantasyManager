package com.example.fantasy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.fragment.app.FragmentActivity
import com.example.fantasy.R
import com.example.fantasy.ui.theme.FantasyDimens
import com.example.fantasy.ui.viewmodel.LoginUiState
import com.example.fantasy.ui.viewmodel.LoginViewModel

@Composable
fun LoginRoute(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    LaunchedEffect(activity) {
        activity?.let(viewModel::checkBiometricAvailability)
    }

    LoginScreen(
        uiState = uiState,
        onUserNameChange = viewModel::onUserNameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onCreateUser = viewModel::createUser,
        onBiometricLogin = { activity?.let(viewModel::loginWithBiometrics) },
        onGoogleLogin = { activity?.let(viewModel::loginWithGoogle) },
        modifier = modifier
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onUserNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onCreateUser: () -> Unit,
    onBiometricLogin: () -> Unit,
    onGoogleLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = FantasyDimens.screenHorizontalPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.login_title),
                color = colorScheme.onBackground,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.login_subtitle),
                color = colorScheme.onBackground.copy(alpha = 0.7f),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = uiState.userName,
                onValueChange = onUserNameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text(text = stringResource(R.string.login_user_name_label)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text(text = stringResource(R.string.login_password_label)) },
                visualTransformation = PasswordVisualTransformation()
            )

            uiState.errorMessage?.let { errorMessage ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onLogin,
                enabled = !uiState.isLoading && !uiState.isBiometricAuthenticating,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.login_button))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onCreateUser,
                enabled = !uiState.isLoading && !uiState.isBiometricAuthenticating,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.login_create_user_button))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onGoogleLogin,
                enabled = !uiState.isLoading && !uiState.isBiometricAuthenticating,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.login_google_button))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBiometricLogin,
                    enabled = uiState.isBiometricAvailable && !uiState.isLoading && !uiState.isBiometricAuthenticating
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fingerprint,
                        contentDescription = stringResource(R.string.login_biometric_button),
                        tint = if (uiState.isBiometricAvailable) {
                            colorScheme.primary
                        } else {
                            colorScheme.onBackground.copy(alpha = 0.35f)
                        }
                    )
                }
                Text(
                    text = stringResource(R.string.login_biometric_button),
                    color = colorScheme.onBackground.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }

            uiState.biometricMessage?.let { biometricMessage ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = biometricMessage,
                    color = colorScheme.onBackground.copy(alpha = 0.65f),
                    fontSize = 13.sp
                )
            }

            if (uiState.isLoading || uiState.isBiometricAuthenticating) {
                Spacer(modifier = Modifier.height(18.dp))
                CircularProgressIndicator()
            }
        }
    }
}
