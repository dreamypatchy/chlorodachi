package com.stupid.chlorodachi.ui.login

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

private data class LoginDialogContent(
    val title: Int,
    val message: String
)

@Composable
fun LoginDataField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    type: String,
    modifier: Modifier = Modifier
) {
    var passwordVisibility by rememberSaveable() { mutableStateOf(false) }
    val icon = if (passwordVisibility)
        painterResource(id = R.drawable.ic_visibility)
    else
        painterResource(id = R.drawable.ic_visibility_off)

    when (type) {
        "uri" ->
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
        "username" ->
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                label = { Text(label) },
                singleLine = true,
            )
        "password" ->
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                label = { Text(label) },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {
                        passwordVisibility = !passwordVisibility
                    }) {
                        Icon(
                            painter = icon,
                            contentDescription = if (passwordVisibility) stringResource(R.string.login_screen_hide_password)
                            else stringResource(R.string.login_screen_show_password)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (passwordVisibility) VisualTransformation.None
                else PasswordVisualTransformation()
            )
    }
}

@Composable
fun LoginRoute(
    repository: ChlorodachiRepository,
    onConnected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = repositoryViewModel(repository) { LoginViewModel(repository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var dialogContent by remember { mutableStateOf<LoginDialogContent?>(null) }

    LaunchedEffect(uiState.isConnected) {
        if (uiState.isConnected) onConnected()
    }

    LaunchedEffect(uiState.connectionError) {
        val connectionError = uiState.connectionError
        dialogContent = connectionError?.let {
            LoginDialogContent(
                title = R.string.login_connection_error_title,
                message = it
            )
        }
    }

    dialogContent?.let { dialog ->
        AlertDialog(
            onDismissRequest = { dialogContent = null },
            title = { Text(stringResource(dialog.title)) },
            text = {
                Text(
                    text = dialog.message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { dialogContent = null }) {
                    Text(stringResource(R.string.dialog_close))
                }
            }
        )
    }

    val context = LocalContext.current
    val permission = Manifest.permission.ACCESS_LOCAL_NETWORK

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onConnectClick()
    }

    val onConnectClick = {
        if (
            Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, permission) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(permission)
        } else {
            viewModel.onConnectClick()
        }
    }

    LoginScreen(
        uiState = uiState,
        onServerAddressChange = viewModel::onServerAddressChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConnectClick = onConnectClick,
        onRegistrationModeChange = viewModel::onRegistrationModeChange,
        modifier = modifier
    )
}
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onServerAddressChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConnectClick: () -> Unit,
    onRegistrationModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val layoutDirection = LocalLayoutDirection.current
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(
                start = WindowInsets.safeDrawing.asPaddingValues()
                    .calculateStartPadding(layoutDirection),
                end = WindowInsets.safeDrawing.asPaddingValues()
                    .calculateEndPadding(layoutDirection),
            ),
    ) {
        Column(
            modifier = modifier
                .padding(horizontal = 20.dp)
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(R.string.login_screen_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            LoginDataField(
                value = uiState.serverAddress,
                onValueChange = onServerAddressChange,
                label = stringResource(R.string.login_screen_server_address),
                type = "uri",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            LoginDataField(
                value = uiState.username,
                onValueChange = onUsernameChange,
                label = stringResource(R.string.login_screen_username),
                type = "username",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            LoginDataField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.login_screen_password),
                type = "password",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onConnectClick,
                enabled = !uiState.isConnecting
            ) {
                if (uiState.isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(
                            if (uiState.isRegistration) R.string.login_screen_register
                            else R.string.login_screen_connect
                        )
                    )
                }
            }
            TextButton(
                onClick = { onRegistrationModeChange(!uiState.isRegistration) },
                enabled = !uiState.isConnecting
            ) {
                Text(
                    stringResource(
                        if (uiState.isRegistration) R.string.login_screen_switch_to_login
                        else R.string.login_screen_switch_to_registration
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    ChlorodachiTheme() {
        LoginScreen(
            uiState = LoginUiState(serverAddress = "https://example.com", username = "admin", password = "admin123"),
            onServerAddressChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onConnectClick = {},
            onRegistrationModeChange = {},
            modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
        )
    }
}