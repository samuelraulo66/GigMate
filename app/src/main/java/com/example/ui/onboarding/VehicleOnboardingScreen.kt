package com.example.ui.onboarding

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.data.UserProfile
import com.example.ui.components.GigMateLogo
import com.example.ui.theme.ExpenseRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ==========================================
// HIGH-CONTRAST ONBOARDING PALETTE (MINT & WHITE DESIGN)
// Fixes all low-contrast/invisible text across lighting conditions
// ==========================================
private val OnboardingTitleDark = Color(0xFF111827)       // Deep Slate-900 / Charcoal
private val OnboardingBodyText = Color(0xFF475569)        // Readable Slate-600
private val OnboardingMutedText = Color(0xFF64748B)       // Clear Subtitle Slate-500
private val OnboardingGreenDark = Color(0xFF15803D)       // Dark Green-700 for labels & titles
private val OnboardingGreenPrimary = Color(0xFF16A34A)    // High-visibility Green-600
private val OnboardingMintBg = Color(0xFFDCFCE7)          // Soft Mint-100 for selected card
private val OnboardingCardBorder = Color(0xFFE2E8F0)      // Crisp Card Border
private val OnboardingCardWhite = Color(0xFFFFFFFF)       // Clean White Card Surface
private val OnboardingRadioUnselected = Color(0xFFCBD5E1) // Visible Slate-300 Unselected Ring

data class VehicleTypeOption(
    val code: String,
    val title: String,
    val emoji: String,
    val description: String,
    val defaultFuel: String,
    val defaultMileage: Double,
    val defaultPrice: Double
)

val VEHICLE_TYPE_OPTIONS = listOf(
    VehicleTypeOption("Bike", "Bike", "🏍️", "Motorcycle / Two-Wheeler", "Petrol", 0.0, 0.0),
    VehicleTypeOption("Scooty", "Scooty", "🛵", "Gearless Scooter", "Petrol", 0.0, 0.0),
    VehicleTypeOption("EV", "EV", "⚡", "Electric Bike / Scooter", "Electric", 0.0, 0.0),
    VehicleTypeOption("Auto", "Auto", "🛺", "3-Wheeler Passenger / Cargo", "CNG", 0.0, 0.0),
    VehicleTypeOption("Car", "Car", "🚗", "Cab / Taxi / Commercial Car", "Petrol", 0.0, 0.0)
)

val BLOOD_GROUP_OPTIONS = listOf(
    "A+",
    "A−",
    "B+",
    "B−",
    "AB+",
    "AB−",
    "O+",
    "O−",
    "Unknown / Not tested"
)

@Composable
fun VehicleOnboardingScreen(
    onCompleteOnboarding: (BikeProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    VehicleOnboardingScreen(
        onCompleteOnboarding = { bike, _, onResult ->
            onCompleteOnboarding(bike)
            onResult(true, null)
        },
        modifier = modifier
    )
}

@Composable
fun VehicleOnboardingScreen(
    onCompleteOnboarding: (BikeProfile, UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    VehicleOnboardingScreen(
        onCompleteOnboarding = { bike, profile, onResult ->
            onCompleteOnboarding(bike, profile)
            onResult(true, null)
        },
        modifier = modifier
    )
}

@Composable
fun VehicleOnboardingScreen(
    onCompleteOnboarding: (BikeProfile, UserProfile, onResult: (success: Boolean, errorMsg: String?) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSubmitting by remember { mutableStateOf(false) }

    // Step state: 1..6
    var currentStep by remember { mutableIntStateOf(1) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Intercept hardware and gesture back button
    BackHandler(enabled = true) {
        if (isSubmitting) return@BackHandler
        if (currentStep > 1) {
            validationError = null
            currentStep--
        } else {
            (context as? android.app.Activity)?.finish()
        }
    }

    // Step 1: Vehicle Type
    var selectedType by remember { mutableStateOf<VehicleTypeOption>(VEHICLE_TYPE_OPTIONS[0]) }

    // Step 2: Rider Profile Registration
    var riderName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("Unknown / Not tested") }
    var contactNumber by remember { mutableStateOf("") }
    var bloodDropdownExpanded by remember { mutableStateOf(false) }

    // Step 3: Vehicle Details
    var vehicleName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }

    // Step 4: Fuel Type
    var fuelType by remember { mutableStateOf("Petrol") }

    // Step 5: Mileage / Range
    var mileageOrRangeText by remember { mutableStateOf("") }

    // Step 6: Energy Cost
    var energyCostText by remember { mutableStateOf("") }

    val isElectric = fuelType.equals("Electric", ignoreCase = true) || selectedType.code == "EV"

    // DatePickerDialog for Date of Birth
    val calendar = remember { Calendar.getInstance().apply { add(Calendar.YEAR, -24) } }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val cal = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH)
                dateOfBirth = sdf.format(cal.time)
                validationError = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFF1FBF7)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE8FDF3), // Soft mint tint
                            Color(0xFFF1FBF7), // Subtle pale mint
                            Color(0xFFFFFFFF)  // Pure white base
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Brand Header with explicit high-contrast text color
                GigMateLogo(
                    size = 56.dp,
                    showText = true,
                    showSubtitle = true,
                    textColor = OnboardingTitleDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Welcome Header (Bold Green & High-Contrast Slate)
                Text(
                    text = "Welcome to GigMate 👋",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = OnboardingGreenDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Register your rider profile & first vehicle to start tracking your business.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    ),
                    color = OnboardingBodyText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Progress Bar: STEP X OF 6
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STEP $currentStep OF 6",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = OnboardingGreenDark
                        )
                        Text(
                            text = when (currentStep) {
                                1 -> "Select Vehicle Type"
                                2 -> "Rider Profile"
                                3 -> "Vehicle Details"
                                4 -> "Fuel Type"
                                5 -> if (isElectric) "Range (KM/Charge)" else "Mileage (KM/Litre)"
                                else -> if (isElectric) "Charging Cost & Review" else "Fuel Price & Review"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnboardingTitleDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { currentStep / 6f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = OnboardingGreenPrimary,
                        trackColor = OnboardingMintBg,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Main Step Content Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(24.dp),
                            spotColor = Color(0x2600C853)
                        ),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = OnboardingCardWhite),
                    border = BorderStroke(1.dp, OnboardingCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (currentStep) {
                            // STEP 1: SELECT VEHICLE TYPE
                            1 -> {
                                Text(
                                    text = "Choose Vehicle Type",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Select the primary vehicle you ride for delivery or rideshare",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    ),
                                    color = OnboardingMutedText,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    VEHICLE_TYPE_OPTIONS.forEach { vType ->
                                        val isSelected = selectedType.code == vType.code
                                        val cardBg = if (isSelected) OnboardingMintBg else OnboardingCardWhite
                                        val cardBorder = if (isSelected) {
                                            BorderStroke(2.dp, OnboardingGreenPrimary)
                                        } else {
                                            BorderStroke(1.dp, OnboardingCardBorder)
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    selectedType = vType
                                                    fuelType = vType.defaultFuel
                                                    if (vehicleName.isBlank() || vehicleName.startsWith("My ")) {
                                                        vehicleName = "My ${vType.title}"
                                                    }
                                                }
                                                .testTag("vehicle_card_${vType.code}"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = cardBg,
                                            border = cardBorder
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isSelected) Color.White else Color(0xFFF8FAFC))
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isSelected) Color(0xFF86EFAC) else Color(0xFFE2E8F0),
                                                            shape = RoundedCornerShape(12.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = vType.emoji,
                                                        fontSize = 24.sp
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(14.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = vType.title,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontSize = 17.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        ),
                                                        color = OnboardingTitleDark
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = vType.description,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontSize = 13.sp,
                                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                                        ),
                                                        color = if (isSelected) OnboardingGreenDark else OnboardingBodyText
                                                    )
                                                }

                                                if (isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(OnboardingGreenPrimary),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .border(2.dp, OnboardingRadioUnselected, CircleShape)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 2: RIDER PROFILE REGISTRATION
                            2 -> {
                                Text(
                                    text = "Rider Profile Registration",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Personal details are kept 100% offline & private on your device",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = OnboardingMutedText,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // Rider Full Name
                                OutlinedTextField(
                                    value = riderName,
                                    onValueChange = { riderName = it; validationError = null },
                                    label = { Text("Rider Full Name *") },
                                    placeholder = { Text("e.g. Ramesh Kumar Sahoo") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = OnboardingGreenPrimary
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_rider_name")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Date of Birth (Interactive Picker + Direct Entry)
                                OutlinedTextField(
                                    value = dateOfBirth,
                                    onValueChange = { dateOfBirth = it; validationError = null },
                                    label = { Text("Date of Birth *") },
                                    placeholder = { Text("DD MMMM YYYY or tap calendar") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            tint = OnboardingGreenPrimary
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { datePickerDialog.show() },
                                            modifier = Modifier.testTag("button_open_date_picker")
                                        ) {
                                            Icon(
                                                Icons.Default.DateRange,
                                                contentDescription = "Select Date of Birth",
                                                tint = OnboardingGreenPrimary
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_rider_dob")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Contact Number (10-digit Indian Mobile)
                                OutlinedTextField(
                                    value = contactNumber,
                                    onValueChange = { input ->
                                        // Filter digits only, up to 10 digits
                                        val digits = input.filter { it.isDigit() }
                                        if (digits.length <= 10) {
                                            contactNumber = digits
                                        }
                                        validationError = null
                                    },
                                    label = { Text("Contact Number *") },
                                    placeholder = { Text("10-digit Indian mobile number") },
                                    leadingIcon = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 12.dp, end = 6.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Phone,
                                                contentDescription = null,
                                                tint = OnboardingGreenPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "+91",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnboardingTitleDark
                                                )
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_rider_phone")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Blood Group Dropdown
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = bloodGroup,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Blood Group (Optional)") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Bloodtype,
                                                contentDescription = null,
                                                tint = OnboardingGreenPrimary
                                            )
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { bloodDropdownExpanded = !bloodDropdownExpanded }) {
                                                Icon(
                                                    Icons.Default.ArrowDropDown,
                                                    contentDescription = "Expand Blood Group Dropdown",
                                                    tint = OnboardingTitleDark
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = OnboardingGreenPrimary,
                                            unfocusedBorderColor = OnboardingCardBorder,
                                            focusedLabelColor = OnboardingGreenDark,
                                            unfocusedLabelColor = OnboardingBodyText,
                                            focusedTextColor = OnboardingTitleDark,
                                            unfocusedTextColor = OnboardingTitleDark
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dropdown_blood_group")
                                    )
                                    // Overlay to handle clicks on the field
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { bloodDropdownExpanded = true }
                                    )
                                    DropdownMenu(
                                        expanded = bloodDropdownExpanded,
                                        onDismissRequest = { bloodDropdownExpanded = false }
                                    ) {
                                        BLOOD_GROUP_OPTIONS.forEach { option ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = option,
                                                        fontWeight = if (option == bloodGroup) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (option == bloodGroup) OnboardingGreenDark else OnboardingTitleDark
                                                    )
                                                },
                                                onClick = {
                                                    bloodGroup = option
                                                    bloodDropdownExpanded = false
                                                },
                                                modifier = Modifier.testTag("blood_option_$option")
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Emergency Disclaimer Card
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = OnboardingMintBg),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "🩺 Note: Blood group is self-reported for emergency reference only. Your data is stored locally in offline SQLite.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = OnboardingGreenDark,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            // STEP 3: VEHICLE DETAILS
                            3 -> {
                                Text(
                                    text = "Vehicle Details",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Enter your vehicle identification & model info",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = OnboardingMutedText
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = vehicleName,
                                    onValueChange = { vehicleName = it; validationError = null },
                                    label = { Text("Vehicle Name *") },
                                    placeholder = { Text("e.g. My Bike, Office Auto, Family Car") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.DirectionsBike,
                                            contentDescription = null,
                                            tint = OnboardingGreenPrimary
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_vehicle_name")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = brand,
                                    onValueChange = { brand = it; validationError = null },
                                    label = { Text("Vehicle Brand *") },
                                    placeholder = { Text("e.g. Honda, Hero, TVS, Bajaj, Tata, Mahindra, Piaggio") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_vehicle_brand")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = model,
                                    onValueChange = { model = it; validationError = null },
                                    label = { Text("Vehicle Model *") },
                                    placeholder = { Text("e.g. Activa 6G, Splendor, Pulsar, Nexon EV") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_vehicle_model")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = registrationNumber,
                                    onValueChange = { registrationNumber = it.uppercase(); validationError = null },
                                    label = { Text("Registration Number *") },
                                    placeholder = { Text("e.g. MH-02-CB-1234") },
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_vehicle_reg")
                                )
                            }

                            // STEP 4: FUEL TYPE
                            4 -> {
                                Text(
                                    text = "Select Fuel Type",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Choose the energy source for your ${selectedType.title}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = OnboardingMutedText
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                val fuelOptions = listOf("Petrol", "Diesel", "CNG", "Electric")
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    fuelOptions.forEach { option ->
                                        val isSelected = fuelType.equals(option, ignoreCase = true)
                                        val cardBg = if (isSelected) OnboardingMintBg else OnboardingCardWhite
                                        val cardBorder = if (isSelected) {
                                            BorderStroke(2.dp, OnboardingGreenPrimary)
                                        } else {
                                            BorderStroke(1.dp, OnboardingCardBorder)
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    fuelType = option
                                                }
                                                .testTag("fuel_option_$option"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = cardBg,
                                            border = cardBorder
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (option == "Electric") Icons.Default.EvStation else Icons.Default.LocalGasStation,
                                                    contentDescription = null,
                                                    tint = if (isSelected) OnboardingGreenPrimary else OnboardingBodyText,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = OnboardingTitleDark,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isSelected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(OnboardingGreenPrimary),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                            .border(2.dp, OnboardingRadioUnselected, CircleShape)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 5: MILEAGE / RANGE
                            5 -> {
                                Text(
                                    text = if (isElectric) "Electric Range" else "Average Mileage",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isElectric) "How many kilometers per full charge?" else "How many kilometers per litre of fuel?",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = OnboardingMutedText
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                OutlinedTextField(
                                    value = mileageOrRangeText,
                                    onValueChange = { mileageOrRangeText = it; validationError = null },
                                    label = { Text(if (isElectric) "Range (KM per Full Charge) *" else "Mileage (KM per Litre) *") },
                                    placeholder = { Text(if (isElectric) "e.g. 120" else "e.g. 55") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Speed,
                                            contentDescription = null,
                                            tint = OnboardingGreenPrimary
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_mileage")
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = OnboardingMintBg),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isElectric) "💡 Typical EV scooters get 80–150 KM range per full charge."
                                        else "💡 Typical 125cc bikes yield 50–65 KM/L under city conditions.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = OnboardingGreenDark,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            // STEP 6: ENERGY COST & REVIEW SUMMARY
                            6 -> {
                                Text(
                                    text = if (isElectric) "Charging Cost & Review" else "Fuel Price & Review",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnboardingTitleDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Confirm fuel rate and review your complete profile before saving",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = OnboardingMutedText,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OutlinedTextField(
                                    value = energyCostText,
                                    onValueChange = { energyCostText = it; validationError = null },
                                    label = { Text(if (isElectric) "Charging Cost (₹ per Full Charge) *" else "Current Fuel Price (₹ per Litre) *") },
                                    placeholder = { Text(if (isElectric) "e.g. 45.00" else "e.g. 100.00") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = {
                                        Text(
                                            "₹",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = OnboardingGreenPrimary,
                                            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OnboardingGreenPrimary,
                                        unfocusedBorderColor = OnboardingCardBorder,
                                        focusedLabelColor = OnboardingGreenDark,
                                        unfocusedLabelColor = OnboardingBodyText,
                                        focusedTextColor = OnboardingTitleDark,
                                        unfocusedTextColor = OnboardingTitleDark
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_energy_cost")
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Review Summary Card
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("review_summary_card")
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "📋 Review Setup Summary",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = OnboardingTitleDark
                                                )
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Rider Section
                                        Text(
                                            text = "RIDER DETAILS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = OnboardingGreenDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        SummaryRow(label = "Name", value = riderName.ifBlank { "Rider" })
                                        SummaryRow(label = "Contact", value = if (contactNumber.isNotBlank()) "+91 $contactNumber" else "Not provided")
                                        SummaryRow(label = "Date of Birth", value = dateOfBirth.ifBlank { "Not provided" })
                                        SummaryRow(label = "Blood Group", value = "$bloodGroup (Self-reported)")

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Vehicle Section
                                        Text(
                                            text = "PRIMARY VEHICLE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = OnboardingGreenDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        SummaryRow(label = "Vehicle", value = "$vehicleName (${selectedType.title})")
                                        SummaryRow(label = "Make & Model", value = "$brand $model")
                                        SummaryRow(label = "Registration", value = registrationNumber.ifBlank { "Not provided" })
                                        SummaryRow(
                                            label = "Fuel & Mileage",
                                            value = "$fuelType • ${mileageOrRangeText.ifBlank { "0" }} ${if (isElectric) "KM/Charge" else "KM/L"}"
                                        )
                                    }
                                }
                            }
                        }

                        // Validation Error Display
                        if (validationError != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ExpenseRed.copy(alpha = 0.1f)),
                                border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("validation_error_box")
                            ) {
                                Text(
                                    text = "⚠️ " + validationError!!,
                                    color = ExpenseRed,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom Action Button(s)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = {
                                if (isSubmitting) return@OutlinedButton
                                validationError = null
                                currentStep--
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, OnboardingCardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = OnboardingTitleDark,
                                disabledContentColor = OnboardingMutedText
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = if (isSubmitting) OnboardingMutedText else OnboardingTitleDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Back",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isSubmitting) OnboardingMutedText else OnboardingTitleDark
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isSubmitting) return@Button
                            when (currentStep) {
                                1 -> {
                                    validationError = null
                                    currentStep = 2
                                }
                                2 -> {
                                    // Rider Profile Validation
                                    val trimmedName = riderName.trim()
                                    if (trimmedName.length < 2) {
                                        validationError = "Please enter rider's full name (at least 2 letters)."
                                        return@Button
                                    }
                                    if (dateOfBirth.isBlank()) {
                                        validationError = "Please select or enter your date of birth."
                                        return@Button
                                    }
                                    val cleanedPhone = contactNumber.trim().replace(" ", "").removePrefix("+91")
                                    if (!cleanedPhone.matches(Regex("^[6-9]\\d{9}$"))) {
                                        validationError = "Please enter a valid 10-digit Indian mobile number (starting with 6, 7, 8, or 9)."
                                        return@Button
                                    }
                                    validationError = null
                                    currentStep = 3
                                }
                                3 -> {
                                    // Vehicle Details Validation
                                    if (vehicleName.isBlank()) {
                                        validationError = "Vehicle Name is required."
                                        return@Button
                                    }
                                    if (brand.isBlank()) {
                                        validationError = "Vehicle Brand is required."
                                        return@Button
                                    }
                                    if (model.isBlank()) {
                                        validationError = "Vehicle Model is required."
                                        return@Button
                                    }
                                    if (registrationNumber.isBlank()) {
                                        validationError = "Registration Number is required."
                                        return@Button
                                    }
                                    validationError = null
                                    currentStep = 4
                                }
                                4 -> {
                                    validationError = null
                                    currentStep = 5
                                }
                                5 -> {
                                    val mileageVal = mileageOrRangeText.toDoubleOrNull() ?: 0.0
                                    if (mileageVal <= 0) {
                                        validationError = if (isElectric) "Range must be greater than zero." else "Mileage must be greater than zero."
                                        return@Button
                                    }
                                    validationError = null
                                    currentStep = 6
                                }
                                6 -> {
                                    // Final step: Validate all & submit
                                    val trimmedName = riderName.trim()
                                    if (trimmedName.length < 2) {
                                        validationError = "Rider Name is required."
                                        currentStep = 2
                                        return@Button
                                    }
                                    if (dateOfBirth.isBlank()) {
                                        validationError = "Date of Birth is required."
                                        currentStep = 2
                                        return@Button
                                    }
                                    val cleanedPhone = contactNumber.trim().replace(" ", "").removePrefix("+91")
                                    if (!cleanedPhone.matches(Regex("^[6-9]\\d{9}$"))) {
                                        validationError = "Valid 10-digit contact number is required."
                                        currentStep = 2
                                        return@Button
                                    }

                                    if (vehicleName.isBlank()) {
                                        validationError = "Vehicle Name is required."
                                        currentStep = 3
                                        return@Button
                                    }
                                    if (brand.isBlank()) {
                                        validationError = "Vehicle Brand is required."
                                        currentStep = 3
                                        return@Button
                                    }
                                    if (model.isBlank()) {
                                        validationError = "Vehicle Model is required."
                                        currentStep = 3
                                        return@Button
                                    }
                                    if (registrationNumber.isBlank()) {
                                        validationError = "Registration Number is required."
                                        currentStep = 3
                                        return@Button
                                    }

                                    val mileageVal = mileageOrRangeText.toDoubleOrNull() ?: 0.0
                                    if (mileageVal <= 0) {
                                        validationError = if (isElectric) "Range must be greater than zero." else "Mileage must be greater than zero."
                                        currentStep = 5
                                        return@Button
                                    }

                                    val costVal = energyCostText.toDoubleOrNull() ?: 0.0
                                    if (costVal <= 0) {
                                        validationError = if (isElectric) "Charging cost must be greater than zero." else "Fuel price must be greater than zero."
                                        return@Button
                                    }

                                    isSubmitting = true
                                    validationError = null

                                    val createdBike = BikeProfile(
                                        bikeName = vehicleName.trim(),
                                        brand = brand.trim(),
                                        model = model.trim(),
                                        registrationNumber = registrationNumber.trim(),
                                        year = 2024,
                                        fuelType = fuelType,
                                        averageMileage = mileageVal,
                                        fuelTankCapacity = if (isElectric) 0.0 else 10.0,
                                        currentOdometer = 0.0,
                                        currentFuelPrice = costVal,
                                        isDefault = true,
                                        vehicleType = selectedType.code,
                                        photoUri = null
                                    )

                                    val updatedProfile = UserProfile(
                                        id = 1,
                                        name = trimmedName,
                                        vehicleName = vehicleName.trim(),
                                        vehicleNumber = registrationNumber.trim(),
                                        dailyGoal = 0.0,
                                        photoUri = null,
                                        dateOfBirth = dateOfBirth.trim(),
                                        bloodGroup = bloodGroup.trim(),
                                        contactNumber = cleanedPhone,
                                        isProfileCompleted = true
                                    )

                                    onCompleteOnboarding(createdBike, updatedProfile) { success, errorMsg ->
                                        if (!success) {
                                            isSubmitting = false
                                            validationError = errorMsg ?: "Failed to save registration. Please try again."
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OnboardingGreenPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = OnboardingGreenPrimary.copy(alpha = 0.65f),
                            disabledContentColor = Color.White.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag(if (currentStep < 6) "onboarding_next_button" else "onboarding_finish_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "SAVING SETUP...",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        } else if (currentStep < 6) {
                            Text(
                                "Next",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White
                            )
                        } else {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "SAVE & START GIGMATE 🎉",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OnboardingMutedText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = OnboardingTitleDark
        )
    }
}
