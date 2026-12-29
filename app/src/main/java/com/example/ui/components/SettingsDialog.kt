package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserProfile
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.info.AppInfoDialog
import com.example.ui.onboarding.BLOOD_GROUP_OPTIONS
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun SettingsDialog(
    userProfile: UserProfile,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onDismiss: () -> Unit,
    onOpenMyVehicles: () -> Unit = {},
    onLanguageSelected: (AppLanguage) -> Unit = {},
    onSaveProfile: (name: String, vehicleName: String, vehicleNumber: String, dailyGoal: Double) -> Unit
) {
    SettingsDialog(
        userProfile = userProfile,
        currentLanguage = currentLanguage,
        onDismiss = onDismiss,
        onOpenMyVehicles = onOpenMyVehicles,
        onLanguageSelected = onLanguageSelected,
        onSaveFullProfile = { name, _, _, _, vehicleName, vehicleNumber, dailyGoal ->
            onSaveProfile(name, vehicleName, vehicleNumber, dailyGoal)
        }
    )
}

@Composable
fun SettingsDialog(
    userProfile: UserProfile,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onDismiss: () -> Unit,
    onOpenMyVehicles: () -> Unit = {},
    onLanguageSelected: (AppLanguage) -> Unit = {},
    onSaveFullProfile: (
        name: String,
        contactNumber: String,
        dateOfBirth: String,
        bloodGroup: String,
        vehicleName: String,
        vehicleNumber: String,
        dailyGoal: Double
    ) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedLanguage by remember { mutableStateOf(currentLanguage) }

    var nameText by remember { mutableStateOf(userProfile.name) }
    var contactNumberText by remember { mutableStateOf(userProfile.contactNumber) }
    var dateOfBirthText by remember { mutableStateOf(userProfile.dateOfBirth) }
    var bloodGroupText by remember { mutableStateOf(userProfile.bloodGroup.ifBlank { "Unknown / Not tested" }) }
    var bloodDropdownExpanded by remember { mutableStateOf(false) }

    var vehicleNameText by remember { mutableStateOf(userProfile.vehicleName) }
    var vehicleNumberText by remember { mutableStateOf(userProfile.vehicleNumber) }
    var dailyGoalText by remember {
        mutableStateOf(if (userProfile.dailyGoal > 0) userProfile.dailyGoal.toInt().toString() else "")
    }

    var validationError by remember { mutableStateOf<String?>(null) }
    var showAppInfo by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance().apply { add(Calendar.YEAR, -24) } }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
                dateOfBirthText = sdf.format(cal.time)
                validationError = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }
    }

    if (showAppInfo) {
        AppInfoDialog(onDismiss = { showAppInfo = false })
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = EmeraldGreenPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rider Profile & Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // LANGUAGE SELECTION SECTION
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = EmeraldGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.language} / ${strings.selectLanguage}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppLanguage.values().forEach { lang ->
                            val isSelected = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) EmeraldGreenPrimary else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable {
                                        selectedLanguage = lang
                                        onLanguageSelected(lang)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = lang.flag, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // RIDER DETAILS HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = EmeraldGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rider Profile Information",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreenPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Rider Name
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it; validationError = null },
                    label = { Text("Rider Full Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rider_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Contact Number
                OutlinedTextField(
                    value = contactNumberText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 10) contactNumberText = digits
                        validationError = null
                    },
                    label = { Text("Contact Number (10 digits) *") },
                    leadingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = EmeraldGreenPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+91", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rider_phone")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Date of Birth
                OutlinedTextField(
                    value = dateOfBirthText,
                    onValueChange = { dateOfBirthText = it; validationError = null },
                    label = { Text("Date of Birth *") },
                    placeholder = { Text("DD MMMM YYYY or tap calendar") },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = EmeraldGreenPrimary)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rider_dob")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Blood Group Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = bloodGroupText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Blood Group (Self-reported)") },
                        leadingIcon = { Icon(Icons.Default.Bloodtype, contentDescription = null, tint = EmeraldGreenPrimary) },
                        trailingIcon = {
                            IconButton(onClick = { bloodDropdownExpanded = !bloodDropdownExpanded }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_blood_group")
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { bloodDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = bloodDropdownExpanded,
                        onDismissRequest = { bloodDropdownExpanded = false }
                    ) {
                        BLOOD_GROUP_OPTIONS.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group) },
                                onClick = {
                                    bloodGroupText = group
                                    bloodDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // VEHICLE & GOAL SECTION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = EmeraldGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Vehicle & Target Preferences",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreenPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = vehicleNameText,
                    onValueChange = { vehicleNameText = it },
                    label = { Text(strings.vehicleModel) },
                    leadingIcon = { Icon(Icons.Default.DirectionsBike, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = vehicleNumberText,
                    onValueChange = { vehicleNumberText = it.uppercase() },
                    label = { Text(strings.vehicleRegNumber) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dailyGoalText,
                    onValueChange = { dailyGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Target Goal (₹)") },
                    leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = EmeraldGreenPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (validationError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚠️ " + validationError!!,
                        color = ExpenseRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmedName = nameText.trim()
                        if (trimmedName.length < 2) {
                            validationError = "Rider full name is required (min 2 characters)."
                            return@Button
                        }
                        val cleanedPhone = contactNumberText.trim().replace(" ", "").removePrefix("+91")
                        if (cleanedPhone.isNotBlank() && !cleanedPhone.matches(Regex("^[6-9]\\d{9}$"))) {
                            validationError = "Please enter a valid 10-digit Indian mobile number."
                            return@Button
                        }
                        val enteredGoal = dailyGoalText.toDoubleOrNull()
                        val goal = if (enteredGoal != null && enteredGoal > 0) enteredGoal else userProfile.dailyGoal
                        onSaveFullProfile(
                            trimmedName,
                            cleanedPhone,
                            dateOfBirthText.trim(),
                            bloodGroupText.trim(),
                            vehicleNameText.trim(),
                            vehicleNumberText.trim(),
                            goal
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("button_save_settings"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.savePreferences, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenMyVehicles()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = EmeraldGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("🛵 ${strings.myVehicles.uppercase()}", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showAppInfo = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = EmeraldGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ℹ️ ${strings.appInformation.uppercase()}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
