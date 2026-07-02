package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.core.app.ApplicationProvider
import com.example.data.BlockedTracker
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `test 7-day bar chart rendering and interaction`() {
    val trackers = listOf(
      BlockedTracker(domain = "google.com", trackerType = "Ad", pageUrl = "https://example.com", timestamp = System.currentTimeMillis()),
      BlockedTracker(domain = "analytics.com", trackerType = "Analytics", pageUrl = "https://example.com", timestamp = System.currentTimeMillis() - 86400000 * 2)
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        Trackers7DaysBarChart(blockedTrackers = trackers)
      }
    }

    // Check that the chart card is displayed
    composeTestRule.onNodeWithTag("trackers_7days_chart_card").assertIsDisplayed()

    // Click on the first bar (which corresponds to 6 days ago, likely 0 count)
    composeTestRule.onNodeWithTag("chart_bar_0").performClick()

    // Click on the last bar (which corresponds to today, 1 count)
    composeTestRule.onNodeWithTag("chart_bar_6").performClick()
  }

  @Test
  fun `test app whitelist adding and removing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)

    // Initially should contain default packages like WhatsApp and Telegram
    assert(viewModel.appWhitelist.value.contains("com.whatsapp"))
    assert(viewModel.appWhitelist.value.contains("org.telegram.messenger"))

    // Add a new package
    viewModel.addToWhitelist("com.example.testapp")
    assert(viewModel.appWhitelist.value.contains("com.example.testapp"))

    // Remove package
    viewModel.removeFromWhitelist("com.example.testapp")
    assert(!viewModel.appWhitelist.value.contains("com.example.testapp"))
  }

  @Test
  fun `test app whitelist card renders`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)

    composeTestRule.setContent {
      MyApplicationTheme {
        AppWhitelistSection(viewModel = viewModel)
      }
    }

    // Check that whitelist card is displayed
    composeTestRule.onNodeWithTag("app_whitelist_card").assertIsDisplayed()
  }

  @Test
  fun `test detailed items selection and selective clearing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    viewModel.isTestingMode = true

    // Populate details (simulates a scan outcome)
    viewModel.populateDetails()

    // Initially, all populated detailed items should be selected by default
    val totalItemsCount = viewModel.detailedScanItems.value.size
    assert(viewModel.selectedDetailedItems.value.size == totalItemsCount)

    // Toggle selection of one item
    val firstItemName = viewModel.detailedScanItems.value.first().name
    viewModel.toggleDetailedItemSelection(firstItemName)
    assert(!viewModel.selectedDetailedItems.value.contains(firstItemName))
    assert(viewModel.selectedDetailedItems.value.size == totalItemsCount - 1)

    // Select all back
    viewModel.setAllDetailedItemsSelected(true)
    assert(viewModel.selectedDetailedItems.value.size == totalItemsCount)

    // Clear selected items (e.g. all of them)
    viewModel.clearSelectedDetailedItems()

    // Use Compose's built-in waitUntil to drive the looper and wait non-blockingly until state flow is empty
    composeTestRule.waitUntil(timeoutMillis = 3000) {
        viewModel.detailedScanItems.value.isEmpty()
    }

    assert(viewModel.detailedScanItems.value.isEmpty())
    assert(viewModel.selectedDetailedItems.value.isEmpty())
  }

  @Test
  fun `test detailed items dialog selection UI renders`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    
    viewModel.populateDetails()
    viewModel.setShowDetailsDialog(true)

    composeTestRule.setContent {
      MyApplicationTheme {
        AnalysisDetailsDialog(viewModel = viewModel)
      }
    }

    // Verify select all checkbox is displayed
    composeTestRule.onNodeWithTag("select_all_detailed_checkbox").assertIsDisplayed()

    // Verify clear selected button is displayed
    composeTestRule.onNodeWithTag("clear_selected_btn").assertIsDisplayed()

    // Verify first item checkbox is displayed
    val firstItemName = viewModel.detailedScanItems.value.first().name
    composeTestRule.onNodeWithTag("detailed_item_checkbox_$firstItemName").assertIsDisplayed()
  }

  @Test
  fun `test automatic clean scheduling preferences and ViewModel state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    viewModel.isTestingMode = true

    // Initially disabled
    assert(!viewModel.autoCleanEnabled.value)

    // Save auto clean settings
    viewModel.saveAutoCleanSettings(
      enabled = true,
      frequency = "weekly",
      hour = 3,
      minute = 30,
      dayOfWeek = java.util.Calendar.WEDNESDAY,
      cleanCache = true,
      cleanCookies = false
    )

    // Verify view model state updated
    assert(viewModel.autoCleanEnabled.value)
    assert(viewModel.autoCleanFrequency.value == "weekly")
    assert(viewModel.autoCleanTimeHour.value == 3)
    assert(viewModel.autoCleanTimeMinute.value == 30)
    assert(viewModel.autoCleanDayOfWeek.value == java.util.Calendar.WEDNESDAY)
    assert(viewModel.autoCleanCleanCache.value)
    assert(!viewModel.autoCleanCleanCookies.value)

    // Instantiate a new ViewModel to verify preference persistence
    val newViewModel = com.example.ui.CleanViewModel(context)
    assert(newViewModel.autoCleanEnabled.value)
    assert(newViewModel.autoCleanFrequency.value == "weekly")
    assert(newViewModel.autoCleanTimeHour.value == 3)
    assert(newViewModel.autoCleanTimeMinute.value == 30)
    assert(newViewModel.autoCleanDayOfWeek.value == java.util.Calendar.WEDNESDAY)
    assert(newViewModel.autoCleanCleanCache.value)
    assert(!newViewModel.autoCleanCleanCookies.value)
  }

  @Test
  fun `test automatic clean schedule card UI rendering`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    viewModel.isTestingMode = true

    composeTestRule.setContent {
      MyApplicationTheme {
        AutoCleanScheduleCard(viewModel = viewModel)
      }
    }

    // Verify main card and switch are displayed
    composeTestRule.onNodeWithTag("auto_clean_schedule_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("auto_clean_switch").assertIsDisplayed()
  }

  @Test
  fun `test website whitelist ViewModel state and persistence`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    viewModel.isTestingMode = true

    // Initially should contain default websites
    assert(viewModel.websiteWhitelist.value.contains("google.com"))

    // Add a website
    viewModel.addToWebsiteWhitelist("example.com")
    assert(viewModel.websiteWhitelist.value.contains("example.com"))

    // Add another website with https prefix to verify cleanup formatting
    viewModel.addToWebsiteWhitelist("https://my-bank.org/login")
    assert(viewModel.websiteWhitelist.value.contains("my-bank.org"))

    // Remove a website
    viewModel.removeFromWebsiteWhitelist("google.com")
    assert(!viewModel.websiteWhitelist.value.contains("google.com"))

    // Verify persistence in a new ViewModel instance
    val newViewModel = com.example.ui.CleanViewModel(context)
    assert(newViewModel.websiteWhitelist.value.contains("example.com"))
    assert(newViewModel.websiteWhitelist.value.contains("my-bank.org"))
    assert(!newViewModel.websiteWhitelist.value.contains("google.com"))
  }

  @Test
  fun `test website whitelist UI rendering`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.CleanViewModel(context)
    viewModel.isTestingMode = true

    composeTestRule.setContent {
      MyApplicationTheme {
        WebsiteCookieWhitelistSection(viewModel = viewModel)
      }
    }

    // Verify card and title exist in semantic tree
    composeTestRule.onNodeWithTag("website_whitelist_card").assertExists()
    composeTestRule.onNodeWithTag("toggle_website_whitelist_btn").assertExists()
  }
}
