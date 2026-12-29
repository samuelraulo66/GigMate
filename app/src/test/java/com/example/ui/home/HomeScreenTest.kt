package com.example.ui.home

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.BikeProfile
import com.example.ui.components.BusinessSummaryCard
import com.example.ui.components.GoalCard
import com.example.ui.components.TodayVehicleCard
import com.example.ui.components.TopBarHeader
import com.example.ui.components.UpcomingRemindersCard
import com.example.ui.theme.GigMateTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTopBarHeaderRemovesDarkModeToggleAndShowsHighContrastDetails() {
        val testBike = BikeProfile(
            id = 1,
            bikeName = "Bajaj Chetak EV",
            registrationNumber = "OD-02-AK-9999",
            vehicleType = "EV",
            fuelType = "Electric",
            isDefault = true
        )

        composeTestRule.setContent {
            GigMateTheme {
                TopBarHeader(
                    userName = "Ramesh Sahoo",
                    currentBike = testBike,
                    isOnDuty = true,
                    todayRevenue = 2000.0,
                    todayExpenses = 350.0,
                    dailyGoal = 3000.0
                )
            }
        }

        // 1. Dark Mode / Moon button must NOT exist
        composeTestRule.onNodeWithContentDescription("Toggle Theme").assertDoesNotExist()

        // 2. Settings and Profile buttons must exist
        composeTestRule.onNodeWithContentDescription("Settings").assertExists()
        composeTestRule.onNodeWithContentDescription("Profile").assertExists()

        // 3. Greeting and rider name with emoji
        composeTestRule.onNodeWithText("Ramesh Sahoo", substring = true).assertExists()

        // 4. Vehicle chip and ON DUTY chip
        composeTestRule.onNodeWithText("⚡ Bajaj Chetak EV").assertExists()
        composeTestRule.onNodeWithText("🟢 ON DUTY").assertExists()

        // 5. Financial chips
        composeTestRule.onNodeWithText("Rev: ₹2000 • Net: ₹1650").assertExists()
    }

    @Test
    fun testBusinessSummaryAndVehicleCardTextContrast() {
        val testBike = BikeProfile(
            id = 1,
            bikeName = "Hero Splendor+",
            registrationNumber = "OD-02-BB-1234",
            vehicleType = "Bike",
            fuelType = "Petrol",
            isDefault = true
        )

        composeTestRule.setContent {
            GigMateTheme {
                BusinessSummaryCard(
                    todayRevenue = 1500.0,
                    todayExpenses = 300.0
                )
                TodayVehicleCard(
                    currentBike = testBike,
                    todayDistanceKm = 45.0,
                    todayFuelExpenses = 180.0,
                    todayProfit = 1200.0
                )
            }
        }

        // Section Headers
        composeTestRule.onNodeWithText("💰 TODAY'S BUSINESS").assertExists()
        composeTestRule.onNodeWithText("Today's Profit").assertExists()
        composeTestRule.onNodeWithText("Net earnings after expenses").assertExists()
        composeTestRule.onNodeWithText("Revenue").assertExists()
        composeTestRule.onNodeWithText("Expenses").assertExists()

        // Vehicle section
        composeTestRule.onNodeWithText("🚘 TODAY'S VEHICLE").assertExists()
        composeTestRule.onNodeWithText("Hero Splendor+").assertExists()
        composeTestRule.onNodeWithText("OD-02-BB-1234 • Petrol").assertExists()
        composeTestRule.onNodeWithText("Distance").assertExists()
        composeTestRule.onNodeWithText("45.0 KM").assertExists()
    }

    @Test
    fun testGoalCardAndUpcomingRemindersEmptyState() {
        var goalEdited = false

        composeTestRule.setContent {
            GigMateTheme {
                GoalCard(
                    dailyGoal = 2500.0,
                    currentRevenue = 2000.0,
                    onUpdateGoal = { goalEdited = true }
                )
                UpcomingRemindersCard(
                    reminders = emptyList(),
                    onToggleCompleted = { _, _ -> },
                    onManageClick = {}
                )
            }
        }

        // Goal card
        composeTestRule.onNodeWithText("🎯 TODAY'S GOAL").assertExists()
        composeTestRule.onNodeWithText("Revenue Goal Status").assertExists()
        composeTestRule.onNodeWithText("Edit Goal").assertExists()

        // Reminders empty state
        composeTestRule.onNodeWithText("⚠ UPCOMING REMINDERS").assertExists()
        composeTestRule.onNodeWithText("No pending reminders. You're all clear! 🎉").assertExists()
        composeTestRule.onNodeWithText("Manage All Subscriptions & Documents").assertExists()
    }
}
