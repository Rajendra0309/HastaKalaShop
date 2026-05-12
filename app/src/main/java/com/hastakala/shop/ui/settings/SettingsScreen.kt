package com.hastakala.shop.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.hastakala.shop.R
import com.hastakala.shop.data.local.entity.User
import com.hastakala.shop.ui.theme.*
import com.hastakala.shop.utils.PreferenceManager
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: ProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.observeAsState()
    val isSyncing by viewModel.isSyncing.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()
    
    val prefManager = remember { PreferenceManager.getInstance(context) }
    val themeMode by prefManager.themeMode.collectAsState()
    val isBiometricEnabled by prefManager.isBiometricEnabled.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var dob by remember { mutableStateOf(0L) }
    var isEditMode by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val calendar = Calendar.getInstance()
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, y, m, d ->
            val sel = Calendar.getInstance().apply { set(y, m, d) }
            dob = sel.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    LaunchedEffect(userProfile) {
        userProfile?.let {
            if (!isEditMode) {
                name = it.fullName
                phone = it.phoneNumber
                address = it.address
                gender = it.gender.ifEmpty { "Male" }
                dob = it.dob
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Personal Info Section

            // Personal Info Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.label_personal_info), style = Typography.titleMedium, color = PrimaryTerracotta)
                    if (!isEditMode) {
                        TextButton(onClick = { isEditMode = true }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                ProfileTextField(stringResource(R.string.label_full_name), name, { name = it }, Icons.Default.Person, enabled = isEditMode)
                
                // Gender Selection
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        val isSelected = gender == option
                        FilterChip(
                            selected = isSelected,
                            onClick = { if (isEditMode) gender = option },
                            label = { Text(option) },
                            modifier = Modifier.weight(1f),
                            enabled = isEditMode,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryTerracotta,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Date of Birth / Age
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable(enabled = isEditMode) { datePickerDialog.show() },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Cake, contentDescription = null, tint = PrimaryTerracotta)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.label_date_of_birth), style = Typography.labelSmall, color = TextSecondary)
                            val dobStr = if (dob == 0L) stringResource(R.string.label_select_date) else java.text.DateFormat.getDateInstance().format(Date(dob))
                            val age = viewModel.calculateAge(dob)
                            Text("$dobStr ${if (age > 0) "($age years old)" else ""}", style = Typography.bodyLarge)
                        }
                    }
                }

                ProfileTextField(stringResource(R.string.label_phone_number), phone, { phone = it }, Icons.Default.Phone, KeyboardOptions(keyboardType = KeyboardType.Phone), enabled = isEditMode)
                ProfileTextField(stringResource(R.string.label_address), address, { address = it }, Icons.Default.Home, enabled = isEditMode)
            }

            // App Settings Section
            item {

                SectionHeader(stringResource(R.string.label_app_settings))

                Spacer(modifier = Modifier.height(16.dp))
                
                // Manage Products
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { navController.navigate("product_management") },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, tint = PrimaryTerracotta)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Manage Items", style = Typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text("Edit or delete your products and colors", style = Typography.bodySmall, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Biometric Toggle
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = PrimaryTerracotta)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(stringResource(R.string.label_secure_lock), style = Typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.label_secure_lock_desc), style = Typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { prefManager.setBiometricEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryTerracotta,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }

            // Actions
            item {
                Spacer(modifier = Modifier.height(24.dp))
                
                if (isEditMode) {
                    Button(
                        onClick = {
                            viewModel.saveProfile(name, gender, dob, phone, address)
                            isEditMode = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Information saved successfully! ✨")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta)
                    ) {
                        Text(stringResource(R.string.label_save_profile), style = Typography.labelLarge)
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedButton(
                        onClick = {
                            isEditMode = false
                            // Revert changes from userProfile
                            userProfile?.let {
                                name = it.fullName
                                phone = it.phoneNumber
                                address = it.address
                                gender = it.gender.ifEmpty { "Male" }
                                dob = it.dob
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                var showLogoutDialog by remember { mutableStateOf(false) }
                
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.label_logout), style = Typography.labelLarge)
                }

                if (showLogoutDialog) {
                    AlertDialog(
                        onDismissRequest = { showLogoutDialog = false },
                        title = { Text("Confirm Logout") },
                        text = { Text("Are you sure you want to logout from your artisan account?") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showLogoutDialog = false
                                    // RESET SECURITY ON LOGOUT
                                    prefManager.setBiometricEnabled(false)
                                    FirebaseAuth.getInstance().signOut()
                                    navController.navigate("login") { popUpTo(0) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTerracotta)
                            ) {
                                Text("LOGOUT")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showLogoutDialog = false }) {
                                Text("CANCEL")
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                // DELETE ACCOUNT SECTION
                var showDeleteDialog by remember { mutableStateOf(false) }
                
                Text(
                    text = stringResource(R.string.label_delete_account),
                    color = AlertBrick,
                    style = Typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = stringResource(R.string.label_delete_warning),
                    color = TextSecondary,
                    style = Typography.bodySmall,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertBrick)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.label_delete_account), fontWeight = FontWeight.Bold)
                }

                if (showDeleteDialog) {
                    var confirmDob by remember { mutableStateOf(0L) }
                    var confirmPass by remember { mutableStateOf("") }
                    var deleteError by remember { mutableStateOf<String?>(null) }
                    
                    val confirmDatePicker = android.app.DatePickerDialog(
                        context,
                        { _, y, m, d -> confirmDob = Calendar.getInstance().apply { set(y, m, d) }.timeInMillis },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )

                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text(stringResource(R.string.label_delete_confirm_title), color = AlertBrick) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(stringResource(R.string.label_delete_instructions))
                                
                                // DOB Selector
                                OutlinedButton(
                                    onClick = { confirmDatePicker.show() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (confirmDob == 0L) "Select Date of Birth" else java.text.DateFormat.getDateInstance().format(Date(confirmDob)))
                                }
                                
                                // Password Input
                                OutlinedTextField(
                                    value = confirmPass,
                                    onValueChange = { confirmPass = it },
                                    label = { Text("Enter Password") },
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                if (deleteError != null) {
                                    Text(deleteError!!, color = AlertBrick, fontSize = 12.sp)
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.deleteAccount(
                                        enteredDob = confirmDob,
                                        password = confirmPass,
                                        onSuccess = {
                                            showDeleteDialog = false
                                            // RESET SECURITY ON DELETE
                                            prefManager.setBiometricEnabled(false)
                                            navController.navigate("login") { popUpTo(0) }
                                        },
                                        onError = { deleteError = it }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertBrick)
                            ) {
                                Text("DELETE")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("CANCEL")
                            }
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = Typography.titleMedium,
        color = PrimaryTerracotta,
        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
    )
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = PrimaryTerracotta) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = keyboardOptions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryTerracotta,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor = PrimaryTerracotta,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            disabledLeadingIconColor = PrimaryTerracotta.copy(alpha = 0.6f)
        )
    )
}

@Composable
fun ThemeSelectorRow(currentMode: Int, onModeSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeOption(label = "System", isSelected = currentMode == 0, onClick = { onModeSelected(0) }, modifier = Modifier.weight(1f))
        ThemeOption(label = "Light", isSelected = currentMode == 1, onClick = { onModeSelected(1) }, modifier = Modifier.weight(1f))
        ThemeOption(label = "Dark", isSelected = currentMode == 2, onClick = { onModeSelected(2) }, modifier = Modifier.weight(1f))
    }
}

@Composable
fun ThemeOption(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(48.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) PrimaryTerracotta else MaterialTheme.colorScheme.surface,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
