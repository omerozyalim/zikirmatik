package com.example.counter.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.R
import com.example.counter.group.AuthRepository
import com.google.firebase.auth.AuthCredential
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Giriş ekranı: Google, e-posta ya da misafir.
 * [fromMenu]: menüden "Hesap ekle" ile açıldıysa misafir butonu yerine geri dönülür.
 */
@Composable
fun LoginScreen(fromMenu: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var emailMode by remember { mutableStateOf(false) }
    var collision by remember { mutableStateOf<AuthCredential?>(null) }

    fun handle(result: AuthRepository.Result) {
        busy = false
        when (result) {
            is AuthRepository.Result.Success -> if (fromMenu) {
                Toast.makeText(context, R.string.account_linked, Toast.LENGTH_SHORT).show()
                onClose()
            }
            is AuthRepository.Result.Collision -> collision = result.credential
            is AuthRepository.Result.Error -> Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            AuthRepository.Result.Cancelled -> Unit
        }
    }

    BackHandler(enabled = emailMode || fromMenu) {
        if (emailMode) emailMode = false else onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .safeDrawingPadding()
            .imePadding()
    ) {
        if (fromMenu || emailMode) {
            IconButton(onClick = { if (emailMode) emailMode = false else onClose() }, modifier = Modifier.padding(4.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_close), tint = TextPrimary)
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp)
        ) {
            Spacer(Modifier.height(36.dp))
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(if (emailMode) R.string.login_email_title else R.string.login_welcome),
                fontSize = 26.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.login_desc),
                fontSize = 16.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 22.sp
            )
            Spacer(Modifier.height(32.dp))

            if (emailMode) {
                EmailForm(busy = busy, onSubmit = { email, pass, register ->
                    busy = true
                    scope.launch {
                        handle(
                            if (register) AuthRepository.registerWithEmail(context, email, pass)
                            else AuthRepository.signInWithEmail(context, email, pass)
                        )
                    }
                }, onForgot = { email ->
                    scope.launch {
                        val r = AuthRepository.sendPasswordReset(email)
                        if (r is AuthRepository.Result.Success) Toast.makeText(context, R.string.login_reset_sent, Toast.LENGTH_LONG).show()
                        else handle(r)
                    }
                })
            } else {
                // Google
                OutlinedButton(
                    onClick = {
                        busy = true
                        scope.launch { handle(AuthRepository.signInWithGoogle(context)) }
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LineColor),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBackground, contentColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.login_google), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(12.dp))
                LoginButton(Icons.Default.Email, stringResource(R.string.login_email), !busy) { emailMode = true }

                if (!fromMenu) {
                    Spacer(Modifier.height(28.dp))
                    // Misafir: hiç bilgi vermeden başla
                    Button(
                        onClick = {
                            busy = true
                            scope.launch { AuthRepository.continueAsGuest(context); busy = false }
                        },
                        enabled = !busy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(stringResource(R.string.login_guest), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.login_guest_note),
                        fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 19.sp
                    )
                }
            }

            if (busy) {
                Spacer(Modifier.height(20.dp))
                CircularProgressIndicator(color = PrimaryNeon, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(28.dp))
            Text(
                stringResource(R.string.login_privacy),
                fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 16.sp
            )
        }
    }

    collision?.let { cred ->
        AlertDialog(
            onDismissRequest = { collision = null },
            title = { Text(stringResource(R.string.login_switch_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.login_switch_desc), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    collision = null
                    busy = true
                    scope.launch { handle(AuthRepository.switchTo(context, cred)) }
                }) { Text(stringResource(R.string.login_switch_confirm), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { collision = null }) { Text(stringResource(R.string.cancel), color = TextSecondary) } },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun LoginButton(icon: ImageVector, text: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LineColor),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardBackground, contentColor = TextPrimary),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryNeon, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EmailForm(busy: Boolean, onSubmit: (String, String, Boolean) -> Unit, onForgot: (String) -> Unit) {
    var register by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PrimaryNeon, unfocusedBorderColor = LineColor,
        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = PrimaryNeon,
        focusedLabelColor = PrimaryNeon, unfocusedLabelColor = TextSecondary,
        focusedContainerColor = CardBackground, unfocusedContainerColor = CardBackground
    )
    val valid = email.contains("@") && email.contains(".") && pass.length >= 6

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email, onValueChange = { email = it.take(100) },
            label = { Text(stringResource(R.string.login_email_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = colors, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = pass, onValueChange = { pass = it.take(100) },
            label = { Text(stringResource(R.string.login_password_hint)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = colors, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onSubmit(email, pass, register) },
            enabled = valid && !busy,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(
                stringResource(if (register) R.string.login_register else R.string.login_sign_in),
                fontSize = 17.sp, fontWeight = FontWeight.SemiBold
            )
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { register = !register }) {
                Text(
                    stringResource(if (register) R.string.login_switch_to_sign_in else R.string.login_switch_to_register),
                    color = PrimaryNeon, fontSize = 14.sp
                )
            }
            if (!register) {
                TextButton(onClick = { onForgot(email) }, enabled = email.contains("@")) {
                    Text(stringResource(R.string.login_forgot), color = TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}
