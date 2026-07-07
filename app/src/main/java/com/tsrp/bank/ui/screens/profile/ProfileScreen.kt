package com.tsrp.bank.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tsrp.bank.R
import com.tsrp.bank.ui.components.Avatar
import com.tsrp.bank.ui.components.CardSurface
import com.tsrp.bank.ui.components.TopBar
import com.tsrp.bank.viewmodel.AppLanguage
import com.tsrp.bank.viewmodel.AppSettingsViewModel
import com.tsrp.bank.viewmodel.ProfileViewModel
import com.tsrp.bank.viewmodel.ThemeMode

@Composable
fun ProfileScreen(
    settingsVm: AppSettingsViewModel,
    onLoggedOut: () -> Unit,
    vm: ProfileViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val settings by settingsVm.state.collectAsState()

    var editProfile by remember { mutableStateOf(false) }
    var changePwd by remember { mutableStateOf(false) }
    var changeLang by remember { mutableStateOf(false) }
    var changeTheme by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLoggedOut()
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopBar(title = stringResource(R.string.profile_title))

        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                CardSurface(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF0B2447), Color(0xFF19376D)))
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Avatar(name = state.user?.fullName ?: "TS", size = 60.dp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                state.user?.fullName ?: "—",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                state.user?.email ?: "—",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            )
                        }
                        TextButton(onClick = { editProfile = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.profile_edit))
                        }
                    }
                }
            }
            item {
                ProfileInfoCard(
                    rows = listOf(
                        Triple(stringResource(R.string.profile_account_number), state.user?.accountNumber ?: "—", null),
                        Triple(stringResource(R.string.profile_phone), state.user?.phone ?: "—", Icons.Outlined.Phone),
                        Triple(stringResource(R.string.profile_email), state.user?.email ?: "—", Icons.Outlined.Mail),
                    )
                )
            }
            item {
                CardSurface(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        ProfileRow(
                            icon = Icons.Outlined.Lock,
                            label = stringResource(R.string.profile_change_password),
                            onClick = { changePwd = true },
                        )
                        HorizontalDivider()
                        ProfileRow(
                            icon = Icons.Outlined.Language,
                            label = stringResource(R.string.profile_language) + "  •  " + languageName(settings.language),
                            onClick = { changeLang = true },
                        )
                        HorizontalDivider()
                        ProfileRow(
                            icon = Icons.Outlined.DarkMode,
                            label = stringResource(R.string.profile_theme) + "  •  " + themeName(settings.themeMode),
                            onClick = { changeTheme = true },
                        )
                        HorizontalDivider()
                        ProfileRow(
                            icon = Icons.Outlined.Logout,
                            label = stringResource(R.string.profile_logout),
                            onClick = { confirmLogout = true },
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }

    if (editProfile) {
        EditProfileDialog(
            initialName = state.user?.fullName.orEmpty(),
            initialEmail = state.user?.email.orEmpty(),
            initialPhone = state.user?.phone.orEmpty(),
            onDismiss = { editProfile = false },
            onSave = { n, e, p ->
                vm.saveProfile(n, e, p)
                editProfile = false
            },
        )
    }
    if (changePwd) {
        ChangePasswordDialog(
            onDismiss = { changePwd = false },
            onSubmit = { cur, n, c ->
                vm.changePassword(cur, n, c)
                changePwd = false
            },
        )
    }
    if (changeLang) {
        LanguagePickerDialog(
            current = settings.language,
            onDismiss = { changeLang = false },
            onPick = {
                settingsVm.setLanguage(it)
                changeLang = false
            },
        )
    }
    if (changeTheme) {
        ThemePickerDialog(
            current = settings.themeMode,
            onDismiss = { changeTheme = false },
            onPick = {
                settingsVm.setTheme(it)
                changeTheme = false
            },
        )
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(stringResource(R.string.profile_logout)) },
            text = { Text(stringResource(R.string.common_logout_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    vm.logout()
                }) { Text(stringResource(R.string.common_yes), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(stringResource(R.string.common_no)) } },
        )
    }
}

@Composable
private fun ProfileInfoCard(rows: List<Triple<String, String, ImageVector?>>) {
    CardSurface(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            rows.forEachIndexed { idx, (label, value, icon) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                    icon?.let {
                        Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (idx != rows.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), color = tint, style = MaterialTheme.typography.titleMedium)
        Text("›", color = tint.copy(alpha = 0.5f), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit)) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.profile_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(stringResource(R.string.profile_email)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(stringResource(R.string.profile_phone)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, email, phone) }) { Text(stringResource(R.string.profile_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.profile_cancel)) } }
    )
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
) {
    var current by remember { mutableStateOf("") }
    var n by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_change_password)) },
        text = {
            Column {
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text(stringResource(R.string.profile_pwd_current)) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = n, onValueChange = { n = it }, label = { Text(stringResource(R.string.profile_pwd_new)) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text(stringResource(R.string.profile_pwd_confirm)) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onSubmit(current, n, c) }) { Text(stringResource(R.string.common_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

@Composable
private fun LanguagePickerDialog(
    current: AppLanguage,
    onDismiss: () -> Unit,
    onPick: (AppLanguage) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_language)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onPick(AppLanguage.EN) }) {
                    RadioButton(selected = current == AppLanguage.EN, onClick = { onPick(AppLanguage.EN) })
                    Text(stringResource(R.string.profile_lang_en))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onPick(AppLanguage.AR) }) {
                    RadioButton(selected = current == AppLanguage.AR, onClick = { onPick(AppLanguage.AR) })
                    Text(stringResource(R.string.profile_lang_ar))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) } },
    )
}

@Composable
private fun ThemePickerDialog(
    current: ThemeMode,
    onDismiss: () -> Unit,
    onPick: (ThemeMode) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_theme)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onPick(ThemeMode.SYSTEM) }) {
                    RadioButton(selected = current == ThemeMode.SYSTEM, onClick = { onPick(ThemeMode.SYSTEM) })
                    Text(stringResource(R.string.profile_theme_system))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onPick(ThemeMode.LIGHT) }) {
                    RadioButton(selected = current == ThemeMode.LIGHT, onClick = { onPick(ThemeMode.LIGHT) })
                    Text(stringResource(R.string.profile_theme_light))
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onPick(ThemeMode.DARK) }) {
                    RadioButton(selected = current == ThemeMode.DARK, onClick = { onPick(ThemeMode.DARK) })
                    Text(stringResource(R.string.profile_theme_dark))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_ok)) } },
    )
}

private fun languageName(lang: AppLanguage) = if (lang == AppLanguage.AR) "العربية" else "English"
private fun themeName(t: ThemeMode) = when (t) {
    ThemeMode.SYSTEM -> "System"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}