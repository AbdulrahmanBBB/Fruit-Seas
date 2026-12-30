package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.LocalAuthResult
import com.example.data.LocalAuthStorage
import com.example.data.LocalAuthUser
import com.example.ui.theme.OceanAbyss

private val AuthOverlayScrim = Color(0xF0050B16)
private val AuthBoxBg = Color(0xFF111827)
private val AuthGold = Color(0xFFFACC15)
private val AuthSubText = Color(0xFF94A3B8)
private val AuthTabInactiveBg = Color(0xFF1E293B)
private val AuthTabInactiveText = Color(0xFFCBD5E1)
private val AuthBorderSlate = Color(0xFF334155)
private val AuthTabActiveBg = Color(0xFF0EA5E9)
private val AuthTabActiveText = Color(0xFF082F49)
private val AuthTabActiveBorder = Color(0xFF38BDF8)
private val AuthInputBg = Color(0xFF0F172A)
private val AuthInputText = Color(0xFFF8FAFC)
private val AuthSubmitBg = Color(0xFF22C55E)
private val AuthSubmitText = Color(0xFF052E16)
private val AuthSubmitBorder = Color(0xFF14532D)
private val AuthErrorText = Color(0xFFF87171)

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onLocalAuthSuccess: (LocalAuthUser) -> Unit,
    onPlayAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val localAuthStorage = remember(context) { LocalAuthStorage(context) }

    var showDeviceAuth by remember { mutableStateOf(false) }
    var isRegisterTab by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var authMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    fun submitLocalAuth() {
        authMessage = ""
        val result = if (isRegisterTab) {
            localAuthStorage.register(username, password)
        } else {
            localAuthStorage.login(username, password)
        }
        when (result) {
            is LocalAuthResult.Success -> onLocalAuthSuccess(result.user)
            is LocalAuthResult.Error -> authMessage = result.message
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_title_hero_1798585758493)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OceanAbyss)
            .testTag("local_auth_overlay")
    ) {
        AsyncImage(
            model = R.drawable.img_title_hero_1798585758493,
            contentDescription = stringResource(R.string.cd_title_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AuthOverlayScrim)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = AuthBoxBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(3.dp, AuthGold),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FRUIT SEAS",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = AuthGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Primary Server-Saved Login Card
                    Surface(
                        color = Color(0xFF0C1C36),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, AuthTabActiveBorder.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = AuthSubmitBg,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "SERVER ACCOUNT LOGIN",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AuthSubmitBg
                                )
                            }
                            Text(
                                text = "Your login and full pirate progress (level, Beli, fruits, stats, race & gear) are saved on the server. Sign back in anytime without making a new account.",
                                fontSize = 12.sp,
                                color = AuthTabInactiveText,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    authMessage = ""
                                    isGoogleLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isGoogleLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleLoading = false
                                            authMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            isGoogleLoading = false
                                        }
                                    )
                                },
                                enabled = !isGoogleLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuthSubmitBg,
                                    contentColor = AuthSubmitText
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isGoogleLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = AuthSubmitText,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sailing,
                                        contentDescription = null,
                                        tint = AuthSubmitText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Sign In / Restore with Google",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    if (authMessage.isNotEmpty() && !showDeviceAuth) {
                        Text(
                            text = authMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuthErrorText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_message")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = AuthBorderSlate)
                        Text(
                            text = "OR THIS DEVICE ONLY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuthSubText
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = AuthBorderSlate)
                    }

                    OutlinedButton(
                        onClick = onPlayAsGuest,
                        enabled = !isGoogleLoading,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, AuthBorderSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_as_guest_button")
                    ) {
                        Text(
                            text = stringResource(R.string.play_without_sign_in),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuthTabInactiveText
                        )
                    }

                    TextButton(
                        onClick = {
                            showDeviceAuth = !showDeviceAuth
                            authMessage = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Device-Only Username Login",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AuthTabActiveBorder
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (showDeviceAuth) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (showDeviceAuth) "Hide device login" else "Show device login",
                            tint = AuthTabActiveBorder,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showDeviceAuth) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Saved on this device only — use Google Server Account above to restore logins across devices.",
                                fontSize = 11.sp,
                                color = AuthSubText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AuthTabButton(
                                    label = "Login",
                                    active = !isRegisterTab,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_tab_login"),
                                    onClick = {
                                        isRegisterTab = false
                                        authMessage = ""
                                    }
                                )
                                AuthTabButton(
                                    label = "Register",
                                    active = isRegisterTab,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_tab_register"),
                                    onClick = {
                                        isRegisterTab = true
                                        authMessage = ""
                                    }
                                )
                            }

                            OutlinedTextField(
                                value = username,
                                onValueChange = {
                                    username = it
                                    if (authMessage.isNotEmpty()) authMessage = ""
                                },
                                placeholder = { Text("Username", color = AuthSubText, fontWeight = FontWeight.Bold) },
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = AuthInputText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = AuthInputBg,
                                    unfocusedContainerColor = AuthInputBg,
                                    focusedBorderColor = AuthTabActiveBorder,
                                    unfocusedBorderColor = AuthBorderSlate,
                                    cursorColor = AuthGold,
                                    focusedTextColor = AuthInputText,
                                    unfocusedTextColor = AuthInputText
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_username_input")
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    if (authMessage.isNotEmpty()) authMessage = ""
                                },
                                placeholder = { Text("Password", color = AuthSubText, fontWeight = FontWeight.Bold) },
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = AuthSubText
                                        )
                                    }
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = AuthInputText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = AuthInputBg,
                                    unfocusedContainerColor = AuthInputBg,
                                    focusedBorderColor = AuthTabActiveBorder,
                                    unfocusedBorderColor = AuthBorderSlate,
                                    cursorColor = AuthGold,
                                    focusedTextColor = AuthInputText,
                                    unfocusedTextColor = AuthInputText
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitLocalAuth() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            if (authMessage.isNotEmpty()) {
                                Text(
                                    text = authMessage,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AuthErrorText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_error_message")
                                )
                            }

                            Surface(
                                onClick = ::submitLocalAuth,
                                enabled = !isGoogleLoading,
                                color = AuthTabActiveBg,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(2.dp, AuthTabActiveBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("auth_submit_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isRegisterTab) "Create Device Account" else "Sign In (Device Only)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AuthTabActiveText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthTabButton(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) AuthTabActiveBg else AuthTabInactiveBg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            width = 2.dp,
            color = if (active) AuthTabActiveBorder else AuthBorderSlate
        ),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) AuthTabActiveText else AuthTabInactiveText
            )
        }
    }
}
