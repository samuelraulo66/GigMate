package com.example.ui.profile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.UserProfile
import com.example.ui.theme.GigMateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testProfileScreenDisplaysAllSavedRiderDetailsWithHighContrast() {
        var editClickedCount = 0

        val sampleProfile = UserProfile(
            id = 1,
            name = "Ramesh Kumar Sahoo",
            contactNumber = "9876543210",
            dateOfBirth = "15 August 1996",
            bloodGroup = "O+",
            vehicleName = "Bajaj Chetak",
            vehicleNumber = "OD-02-AK-9999",
            dailyGoal = 3000.0,
            isProfileCompleted = true
        )

        composeTestRule.setContent {
            GigMateTheme {
                ProfileScreen(
                    userProfile = sampleProfile,
                    onEditProfileClick = { editClickedCount++ }
                )
            }
        }

        // 1. Branding Header
        composeTestRule.onNodeWithText("Run Your Gig Like a Business").assertExists()

        // 2. Rider Name & Verification Badge
        composeTestRule.onNodeWithText("Ramesh Kumar Sahoo").assertExists()
        composeTestRule.onNodeWithText("Verified Gig Delivery Partner").assertExists()

        // 3. Information Rows
        // A. Contact Mobile
        composeTestRule.onNodeWithText("Contact Mobile").assertExists()
        composeTestRule.onNodeWithText("+91 9876543210").assertExists()

        // B. Date of Birth
        composeTestRule.onNodeWithText("Date of Birth").assertExists()
        composeTestRule.onNodeWithText("15 August 1996").assertExists()

        // C. Blood Group
        composeTestRule.onNodeWithText("Blood Group (Emergency)").assertExists()
        composeTestRule.onNodeWithText("O+ (Self-reported)").assertExists()

        // D. Primary Vehicle
        composeTestRule.onNodeWithText("Primary Vehicle").assertExists()
        composeTestRule.onNodeWithText("Bajaj Chetak (OD-02-AK-9999)").assertExists()

        // E. Daily Target Goal
        composeTestRule.onNodeWithText("Daily Target Goal").assertExists()
        composeTestRule.onNodeWithText("₹3,000 / day").assertExists()

        // F. Union Membership
        composeTestRule.onNodeWithText("Union Membership").assertExists()
        composeTestRule.onNodeWithText("All Odisha Gig Workers Union").assertExists()

        // G. Storage Engine
        composeTestRule.onNodeWithText("Storage Engine").assertExists()
        composeTestRule.onNodeWithText("Local SQLite Database").assertExists()

        // 4. Test Buttons
        // Compact edit button (at top)
        composeTestRule.onNodeWithTag("button_edit_profile_compact").assertExists().performClick()
        assertEquals(1, editClickedCount)

        // Full-width edit button (scroll to it)
        composeTestRule.onNodeWithTag("button_edit_rider_profile").performScrollTo().performClick()
        assertEquals(2, editClickedCount)

        // Interactive row click also triggers edit
        composeTestRule.onNodeWithTag("row_contact_mobile").performScrollTo().performClick()
        assertEquals(3, editClickedCount)
    }

    @Test
    fun testProfileScreenHandlesMissingFieldsGracefully() {
        val emptyProfile = UserProfile(
            id = 1,
            name = "",
            contactNumber = "",
            dateOfBirth = "",
            bloodGroup = "",
            vehicleName = "",
            vehicleNumber = "",
            dailyGoal = 2500.0,
            isProfileCompleted = true
        )

        composeTestRule.setContent {
            GigMateTheme {
                ProfileScreen(
                    userProfile = emptyProfile,
                    onEditProfileClick = {}
                )
            }
        }

        // Rider fallback
        composeTestRule.onNodeWithText("Rider").assertExists()

        // Fallbacks for missing fields
        composeTestRule.onNodeWithText("Contact Mobile").assertExists()
        composeTestRule.onNodeWithText("Date of Birth").assertExists()
        composeTestRule.onNodeWithText("Primary Vehicle").assertExists()
        composeTestRule.onNodeWithText("₹2,500 / day").assertExists()
    }
}
