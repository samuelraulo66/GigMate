package com.example.ui.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.GigMateLogo
import java.util.Locale

// High-contrast design palette strictly aligned with reference design
private val ProfileMintBgLight = Color(0xFFE8FDF3)
private val ProfileMintBgMid = Color(0xFFF1FBF7)
private val ProfileMintSurface = Color(0xFFE7F8EF)
private val ProfileMintBorder = Color(0xFF86EFAC)
private val ProfileGreenPrimary = Color(0xFF079B55)
private val ProfileGreenDark = Color(0xFF065F46)
private val ProfileTextNavy = Color(0xFF111827)
private val ProfileTextSlate = Color(0xFF64748B)
private val ProfileDivider = Color(0xFFF1F5F9)

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    onEditProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ProfileMintBgLight,
                        ProfileMintBgMid,
                        Color(0xFFFFFFFF)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. GIGMATE BRANDING HEADER
            // Circular logo + "Gig" (Navy) "Mate" (Green) + "Run Your Gig Like a Business"
            GigMateLogo(
                size = 64.dp,
                showText = true,
                showSubtitle = true,
                textColor = ProfileTextNavy
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 2. MAIN RIDER PROFILE CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(26.dp),
                        spotColor = Color(0x1400C853)
                    ),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Profile Header: Avatar, Name, Verification badge & Compact Edit button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular Rider Avatar
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(ProfileMintSurface)
                                .border(2.dp, ProfileMintBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Rider Avatar",
                                tint = ProfileGreenPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Rider Name and Verified Badge
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.name.ifBlank { "Rider" },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.3).sp
                                ),
                                color = ProfileTextNavy,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // High-contrast verification label
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = ProfileMintSurface,
                                border = BorderStroke(1.dp, ProfileMintBorder)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = ProfileGreenPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Verified Gig Delivery Partner",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = ProfileGreenDark
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Compact Edit Button at top right
                        Surface(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(12.dp),
                            color = ProfileMintSurface,
                            border = BorderStroke(1.dp, ProfileMintBorder),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("button_edit_profile_compact")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = ProfileGreenPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // 3. PROFILE INFORMATION ROWS
                    // A. Contact Mobile
                    val contactDisplay = if (userProfile.contactNumber.isNotBlank()) {
                        "+91 ${userProfile.contactNumber}"
                    } else {
                        "Not added"
                    }
                    ProfileInfoRow(
                        icon = Icons.Default.Phone,
                        label = "Contact Mobile",
                        value = contactDisplay,
                        showChevron = true,
                        onClick = onEditProfileClick,
                        testTag = "row_contact_mobile"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // B. Date of Birth
                    val dobDisplay = userProfile.dateOfBirth.ifBlank { "Not added" }
                    ProfileInfoRow(
                        icon = Icons.Default.CalendarToday,
                        label = "Date of Birth",
                        value = dobDisplay,
                        showChevron = true,
                        onClick = onEditProfileClick,
                        testTag = "row_date_of_birth"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // C. Blood Group (Emergency)
                    val rawBg = userProfile.bloodGroup.trim()
                    val bloodDisplay = if (rawBg.isNotBlank() && rawBg != "Unknown / Not tested" && rawBg != "Not specified") {
                        "$rawBg (Self-reported)"
                    } else if (rawBg.isNotBlank()) {
                        rawBg
                    } else {
                        "Not added"
                    }
                    ProfileInfoRow(
                        icon = Icons.Default.Bloodtype,
                        label = "Blood Group (Emergency)",
                        value = bloodDisplay,
                        showChevron = true,
                        onClick = onEditProfileClick,
                        testTag = "row_blood_group"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // D. Primary Vehicle
                    val vehicleDisplay = if (userProfile.vehicleName.isNotBlank()) {
                        val regText = if (userProfile.vehicleNumber.isNotBlank()) userProfile.vehicleNumber else "Not added"
                        "${userProfile.vehicleName} ($regText)"
                    } else {
                        "Not added"
                    }
                    ProfileInfoRow(
                        icon = Icons.Default.DirectionsBike,
                        label = "Primary Vehicle",
                        value = vehicleDisplay,
                        showChevron = true,
                        onClick = onEditProfileClick,
                        testTag = "row_primary_vehicle"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // E. Daily Target Goal
                    val targetDisplay = if (userProfile.dailyGoal > 0) {
                        String.format(Locale.getDefault(), "₹%,.0f / day", userProfile.dailyGoal)
                    } else {
                        "Not set (Tap to configure)"
                    }
                    ProfileInfoRow(
                        icon = Icons.Default.Star,
                        label = "Daily Target Goal",
                        value = targetDisplay,
                        showChevron = true,
                        onClick = onEditProfileClick,
                        testTag = "row_daily_goal"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // F. Union Membership
                    ProfileInfoRow(
                        icon = Icons.Default.Badge,
                        label = "Union Membership",
                        value = "All Odisha Gig Workers Union",
                        showChevron = false,
                        testTag = "row_union_membership"
                    )

                    HorizontalDivider(color = ProfileDivider, thickness = 1.dp)

                    // G. Storage Engine
                    ProfileInfoRow(
                        icon = Icons.Default.Storage,
                        label = "Storage Engine",
                        value = "Local SQLite Database",
                        showChevron = false,
                        testTag = "row_storage_engine"
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 4. EDIT RIDER PROFILE & PREFERENCES BUTTON
                    Button(
                        onClick = onEditProfileClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileGreenPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("button_edit_rider_profile")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "EDIT RIDER PROFILE & PREFERENCES",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.4.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // 5. APP INFORMATION FOOTER CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = BorderStroke(1.dp, Color(0xFFDCFCE7))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ProfileMintSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ProfileGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "GigMate • Version 1.0 Beta",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ProfileTextNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Official Single Brand Identity • Crafted for Indian Gig Workers 🇮🇳",
                            style = MaterialTheme.typography.bodySmall,
                            color = ProfileTextSlate
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Green icon inside pale mint rounded container
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ProfileMintSurface)
                .border(1.dp, Color(0xFFDCFCE7), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ProfileGreenPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Label and Value stacked vertically
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.2.sp
                ),
                color = ProfileTextSlate
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                ),
                color = ProfileTextNavy
            )
        }

        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
