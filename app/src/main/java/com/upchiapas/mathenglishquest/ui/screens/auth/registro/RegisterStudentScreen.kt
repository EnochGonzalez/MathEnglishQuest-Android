package com.upchiapas.mathenglishquest.ui.screens.auth.registro

import com.upchiapas.mathenglishquest.ui.screens.auth.registro.model.QrMessage
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upchiapas.mathenglishquest.R
import com.upchiapas.mathenglishquest.integration.qr.model.QrScanOutcome
import com.upchiapas.mathenglishquest.integration.qr.rememberClassQrScanner
import com.upchiapas.mathenglishquest.ui.rememberAppViewModelFactory
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthErrorText
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthField
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthHero
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthLink
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthPrimaryButton
import com.upchiapas.mathenglishquest.ui.screens.auth.components.AuthScreenContainer

@Composable
fun RegisterStudentScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterStudentViewModel = viewModel(factory = rememberAppViewModelFactory())
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val qrScanner = rememberClassQrScanner()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onSuccess()
    }

    AuthScreenContainer {
        AuthHero(title = "Registro de estudiante")

        AuthField(
            label = "Nombre completo",
            iconRes = R.drawable.ic_person,
            value = state.name,
            onValueChange = viewModel::onNameChange,
            placeholder = "Tu nombre y dos apellidos",
            capitalization = KeyboardCapitalization.Words,
            hint = "Escribe tu nombre y tus dos apellidos (mínimo 3 palabras)."
        )
        AuthField(
            label = "Correo",
            iconRes = R.drawable.ic_mail,
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "tucorreo@ejemplo.com",
            keyboardType = KeyboardType.Email
        )
        AuthField(
            label = "Contraseña",
            iconRes = R.drawable.ic_lock,
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "••••••••",
            isPassword = true
        )
        AuthField(
            label = "Código de clase",
            iconRes = R.drawable.ic_key,
            value = state.classCode,
            onValueChange = viewModel::onClassCodeChange,
            placeholder = "Ej. AB3C7D",
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Done,
            onImeAction = {
                focusManager.clearFocus()
                viewModel.register()
            }
        )

        // Alternativa a escribir el código: escanear el QR que muestra el maestro
        Spacer(modifier = Modifier.height(10.dp))
        QrScanButton(onClick = {
            focusManager.clearFocus()
            qrScanner.scan { outcome ->
                when (outcome) {
                    is QrScanOutcome.Scanned -> viewModel.onQrScanned(outcome.rawValue)
                    QrScanOutcome.Canceled -> Unit
                    is QrScanOutcome.Failed -> viewModel.onQrScanFailed()
                }
            }
        })
        QrScanMessage(state.qrMessage)

        AuthErrorText(state.error)

        Spacer(modifier = Modifier.height(16.dp))

        AuthPrimaryButton(
            text = if (state.isLoading) "Registrando..." else "Registrarme",
            onClick = {
                focusManager.clearFocus()
                viewModel.register()
            },
            enabled = !state.isLoading
        )

        AuthLink(text = "← Volver", onClick = onBack)
    }
}
