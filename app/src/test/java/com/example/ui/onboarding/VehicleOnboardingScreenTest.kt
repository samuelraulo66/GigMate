package com.example.ui.onboarding

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.BikeProfile
import com.example.data.UserProfile
import com.example.ui.theme.GigMateTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VehicleOnboardingScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testSixStepOnboardingFlowWithRiderRegistration() {
        var completedBike: BikeProfile? = null
        var completedProfile: UserProfile? = null

        composeTestRule.setContent {
            GigMateTheme {
                VehicleOnboardingScreen(
                    onCompleteOnboarding = { bike, profile, onResult ->
                        completedBike = bike
                        completedProfile = profile
                        onResult(true, null)
                    }
                )
            }
        }

        // 1. Verify branding and Step 1 of 6
        composeTestRule.onNodeWithText("Welcome to GigMate 👋").assertExists()
        composeTestRule.onNodeWithText("STEP 1 OF 6").assertExists()
        composeTestRule.onNodeWithText("Select Vehicle Type").assertExists()
        composeTestRule.onNodeWithText("Choose Vehicle Type").assertExists()

        // Verify all 5 vehicle options exist in semantic tree
        composeTestRule.onNodeWithText("Bike").assertExists()
        composeTestRule.onNodeWithText("Scooty").assertExists()
        composeTestRule.onNodeWithText("EV").assertExists()
        composeTestRule.onNodeWithText("Auto").assertExists()
        composeTestRule.onNodeWithText("Car").assertExists()

        // Select EV card and navigate to Step 2
        composeTestRule.onNodeWithTag("vehicle_card_EV").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // 2. Step 2 of 6: Rider Profile Registration
        composeTestRule.onNodeWithText("STEP 2 OF 6").assertExists()
        composeTestRule.onNodeWithText("Rider Profile Registration").assertExists()
        composeTestRule.onNodeWithText("Personal details are kept 100% offline & private on your device").assertExists()
        composeTestRule.onNodeWithTag("input_rider_name").assertExists()
        composeTestRule.onNodeWithTag("input_rider_dob").assertExists()
        composeTestRule.onNodeWithTag("input_rider_phone").assertExists()
        composeTestRule.onNodeWithTag("dropdown_blood_group").assertExists()

        // Test validation: Click Next without filling required fields
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("validation_error_box").assertExists()

        // Enter Rider Full Name
        composeTestRule.onNodeWithTag("input_rider_name").performTextInput("Ramesh Kumar Sahoo")

        // Try Next again (DOB missing)
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("validation_error_box").assertExists()

        // Enter Date of Birth
        composeTestRule.onNodeWithTag("input_rider_dob").performTextInput("15 August 1996")

        // Enter invalid phone
        composeTestRule.onNodeWithTag("input_rider_phone").performTextInput("12345")
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("validation_error_box").assertExists()

        // Clear and enter valid 10-digit Indian phone (e.g. 9876543210)
        composeTestRule.onNodeWithTag("input_rider_phone").performTextClearance()
        composeTestRule.onNodeWithTag("input_rider_phone").performTextInput("9876543210")

        // Proceed to Step 3
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // 3. Step 3 of 6: Vehicle Details
        composeTestRule.onNodeWithText("STEP 3 OF 6").assertExists()
        composeTestRule.onAllNodesWithText("Vehicle Details").assertCountEquals(2)
        composeTestRule.onNodeWithTag("input_vehicle_name").assertExists()
        composeTestRule.onNodeWithTag("input_vehicle_brand").assertExists()
        composeTestRule.onNodeWithTag("input_vehicle_model").assertExists()
        composeTestRule.onNodeWithTag("input_vehicle_reg").assertExists()

        // Fill vehicle details
        composeTestRule.onNodeWithTag("input_vehicle_name").performTextClearance()
        composeTestRule.onNodeWithTag("input_vehicle_name").performTextInput("My Electric Chetak")
        composeTestRule.onNodeWithTag("input_vehicle_brand").performTextInput("Bajaj")
        composeTestRule.onNodeWithTag("input_vehicle_model").performTextInput("Chetak Premium")
        composeTestRule.onNodeWithTag("input_vehicle_reg").performTextInput("OD-02-AK-9999")

        // Back button returns to Step 2
        composeTestRule.onNodeWithTag("onboarding_back_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("STEP 2 OF 6").assertExists()
        composeTestRule.onNodeWithText("Rider Profile Registration").assertExists()

        // Forward to Step 3 again
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("STEP 3 OF 6").assertExists()

        // Proceed to Step 4: Fuel Type
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("STEP 4 OF 6").assertExists()
        composeTestRule.onNodeWithText("Select Fuel Type").assertExists()
        composeTestRule.onNodeWithTag("fuel_option_Electric").performScrollTo().performClick()

        // Proceed to Step 5: Mileage / Range
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("STEP 5 OF 6").assertExists()
        composeTestRule.onNodeWithText("Electric Range").assertExists()
        composeTestRule.onNodeWithTag("input_mileage").performTextInput("108")

        // Proceed to Step 6: Review Summary & Finish
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("STEP 6 OF 6").assertExists()
        composeTestRule.onAllNodesWithText("Charging Cost & Review").assertCountEquals(2)
        composeTestRule.onNodeWithTag("review_summary_card").assertExists()
        composeTestRule.onNodeWithText("RIDER DETAILS").assertExists()
        composeTestRule.onNodeWithText("Ramesh Kumar Sahoo").assertExists()
        composeTestRule.onNodeWithText("+91 9876543210").assertExists()
        composeTestRule.onNodeWithText("OD-02-AK-9999").assertExists()

        // Enter charging cost
        composeTestRule.onNodeWithTag("input_energy_cost").performTextInput("45.0")

        // Tap SAVE & START GIGMATE button
        composeTestRule.onNodeWithTag("onboarding_finish_button").performScrollTo().performClick()

        // Verify callback was triggered with complete objects
        assertNotNull(completedBike)
        assertNotNull(completedProfile)
        assertEquals("My Electric Chetak", completedBike!!.bikeName)
        assertEquals("OD-02-AK-9999", completedBike!!.registrationNumber)
        assertEquals("EV", completedBike!!.vehicleType)
        assertEquals(108.0, completedBike!!.averageMileage, 0.01)
        assertEquals(45.0, completedBike!!.currentFuelPrice, 0.01)
        assertTrue(completedBike!!.isDefault)

        assertEquals("Ramesh Kumar Sahoo", completedProfile!!.name)
        assertEquals("15 August 1996", completedProfile!!.dateOfBirth)
        assertEquals("9876543210", completedProfile!!.contactNumber)
        assertEquals("OD-02-AK-9999", completedProfile!!.vehicleNumber)
        assertTrue(completedProfile!!.isProfileCompleted)
    }

    @Test
    fun testSaveAndStartPreventsDuplicateClicksDuringSubmission() {
        var submitCount = 0
        var completeCallback: ((Boolean, String?) -> Unit)? = null

        composeTestRule.setContent {
            GigMateTheme {
                VehicleOnboardingScreen(
                    onCompleteOnboarding = { _, _, onResult ->
                        submitCount++
                        completeCallback = onResult
                    }
                )
            }
        }

        // Navigate Step 1 -> Step 2
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // Fill Rider info
        composeTestRule.onNodeWithTag("input_rider_name").performTextInput("Priya Ranjan")
        composeTestRule.onNodeWithTag("input_rider_dob").performTextInput("10 Jan 1998")
        composeTestRule.onNodeWithTag("input_rider_phone").performTextInput("9123456789")
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // Fill Vehicle info (Step 3)
        composeTestRule.onNodeWithTag("input_vehicle_name").performTextInput("Honda Shine")
        composeTestRule.onNodeWithTag("input_vehicle_brand").performTextInput("Honda")
        composeTestRule.onNodeWithTag("input_vehicle_model").performTextInput("Shine 125")
        composeTestRule.onNodeWithTag("input_vehicle_reg").performTextInput("OD-05-AB-1234")
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // Step 4: Fuel (default is Petrol)
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // Step 5: Mileage
        composeTestRule.onNodeWithTag("input_mileage").performTextInput("55")
        composeTestRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()

        // Step 6: Cost
        composeTestRule.onNodeWithTag("input_energy_cost").performTextInput("102.50")

        // First click
        composeTestRule.onNodeWithTag("onboarding_finish_button").performScrollTo().performClick()
        assertEquals(1, submitCount)

        // Button should now show "SAVING SETUP..." and be disabled
        composeTestRule.onNodeWithText("SAVING SETUP...").assertExists()
        composeTestRule.onNodeWithTag("onboarding_finish_button").assertIsNotEnabled()

        // Try clicking again while submitting - should NOT increment submitCount
        composeTestRule.onNodeWithTag("onboarding_finish_button").performClick()
        assertEquals(1, submitCount)

        // Complete callback with error to verify error box appears and button re-enables
        completeCallback?.invoke(false, "Storage write error. Please retry.")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("validation_error_box").assertExists()
        composeTestRule.onNodeWithText("⚠️ Storage write error. Please retry.").assertExists()
        composeTestRule.onNodeWithTag("onboarding_finish_button").assertIsEnabled()
    }
}
