package com.emma.proyects.komonbe.features.auth.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.presentation.components.CarpoolTrustBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeBrandEmblem
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.authTextFieldColors
import com.emma.proyects.komonbe.features.auth.presentation.viewmodels.LoginViewModel
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.SurfaceCard

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    onNavigateToContact: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
        }
    }

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onLoginClick = viewModel::onLoginClick,
        onRegisterClick = onNavigateToRegister,
        onContactClick = onNavigateToContact,
    )
}

@Composable
fun LoginContent(
    uiState: LoginUIState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onContactClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    TzotzilPatternBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            TzotzilGrecaBorder()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(36.dp))

                KomonBeBrandEmblem(
                    containerSize = 72.dp,
                    containerColor = IndigoMayaLight,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "KomonBe",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IndigoMaya,
                    modifier = Modifier.semantics { heading() },
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Viajemos en común",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MountainSlate,
                )

                Spacer(modifier = Modifier.height(28.dp))

                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightThreadOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Correo electrónico",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            placeholder = { Text("correo@ejemplo.com") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Email,
                                    contentDescription = null,
                                    tint = IndigoMaya,
                                )
                            },
                            singleLine = true,
                            isError = uiState.emailError != null,
                            supportingText = uiState.emailError?.let { err ->
                                { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Contraseña",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChange,
                            placeholder = { Text("••••••••") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MountainSlate,
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = onTogglePasswordVisibility,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPasswordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (uiState.isPasswordVisible) {
                                            "Ocultar contraseña"
                                        } else {
                                            "Mostrar contraseña"
                                        },
                                        tint = MountainSlate,
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (uiState.isPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            isError = uiState.passwordError != null,
                            supportingText = uiState.passwordError?.let { err ->
                                { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onLoginClick() },
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = authTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                        )

                        AnimatedVisibility(visible = uiState.error != null) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                InlineErrorBanner(message = uiState.error.orEmpty())
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        KomonBePrimaryButton(
                            text = "Iniciar sesión",
                            isLoading = uiState.isLoading,
                            onClick = onLoginClick,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        CarpoolTrustBanner()
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                TextButton(
                    onClick = onRegisterClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "¿No tienes cuenta? Regístrate aquí",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = IndigoMaya,
                    )
                }

                TextButton(
                    onClick = onContactClick,
                    modifier = Modifier.heightIn(min = 44.dp),
                ) {
                    Text(
                        text = "¿Necesitas ayuda? Contáctame",
                        style = MaterialTheme.typography.labelLarge,
                        color = MountainSlate,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoginScreenPreview() {
    KomonBeTheme {
        LoginContent(
            uiState = LoginUIState(
                email = "emmanuel.urbina@gmail.com",
                password = "Password123!",
            ),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onLoginClick = {},
            onRegisterClick = {},
        )
    }
}
