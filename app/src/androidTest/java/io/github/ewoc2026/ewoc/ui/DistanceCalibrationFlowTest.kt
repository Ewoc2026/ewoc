package io.github.ewoc2026.ewoc.ui

import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import io.github.ewoc2026.ewoc.AppScreen
import io.github.ewoc2026.ewoc.DistanceCalibration
import io.github.ewoc2026.ewoc.DistanceCalibrationCoordinator
import io.github.ewoc2026.ewoc.DistanceCalibrationSettings
import io.github.ewoc2026.ewoc.DistanceCalibrationSettingsStorage
import io.github.ewoc2026.ewoc.R
import io.github.ewoc2026.ewoc.session.SessionSummary
import java.io.File
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Synthetic completed rides exercise the real root UI, input actions and Android preferences. */
class DistanceCalibrationFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = object : ContextWrapper(instrumentation.targetContext) {
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences =
            baseContext.getSharedPreferences("distance_calibration_test_fixture", mode)
    }
    private val model = mutableStateOf(MainActivityUiModelTestFactory.base(AppScreen.SUMMARY))
    private lateinit var coordinator: DistanceCalibrationCoordinator

    @Before fun pinRequestedOrientationForEachActivityLaunch() {
        val variant = InstrumentationRegistry.getArguments().getString("variant", "default")
        if (!variant.contains("portrait") && !variant.contains("landscape")) return
        val landscape = variant.contains("landscape")
        rule.runOnUiThread {
            rule.activity.requestedOrientation = if (landscape) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        val expected = if (landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
        rule.waitUntil(5_000) { rule.activity.resources.configuration.orientation == expected }
    }

    @After fun cleanup() {
        instrumentation.targetContext.deleteSharedPreferences("distance_calibration_test_fixture")
    }

    @Test fun deferredCalibrationCanBeCompletedInDeviceSettingsThenEditedDirectly() {
        show(summary(12000))
        rule.onNodeWithTag("distance_calibration_dialog").assertIsDisplayed()
        capture("first-offer")
        rule.onNodeWithTag("distance_dismiss").performClick()
        rule.runOnIdle { model.value = MainActivityUiModelTestFactory.base(AppScreen.MENU) }
        rule.onNodeWithTag(DebugAutomationTags.MENU_STEP_DEVICES).performClick()
        rule.onNodeWithTag("distance_settings_action").performScrollTo().assertIsDisplayed()
        capture("settings-uncalibrated")
        rule.onNodeWithTag("distance_settings_action").performClick()
        rule.onNodeWithTag("distance_reference_meters").performScrollTo().performClick().performTextReplacement("0")
        capture("comparison-invalid-input")
        saveFactor()
        rule.onNodeWithTag("distance_validation_error").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("distance_validation_error").assertTextEquals(context.getString(R.string.distance_invalid_distances))
        capture("comparison-invalid-feedback")
        rule.onNodeWithTag("distance_reference_meters").performScrollTo().performTextReplacement("1")
        saveFactor()
        rule.onNodeWithTag("distance_validation_error").performScrollTo()
            .assertTextEquals(context.getString(R.string.distance_invalid_comparison_factor))
        capture("comparison-out-of-range-feedback")
        rule.onNodeWithTag("distance_reference_meters").performScrollTo().performTextReplacement("10000")
        rule.onNodeWithTag("distance_multiplier_preview").performScrollTo().assertIsDisplayed()
        capture("comparison-preview")
        saveFactor()
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle {
            assertEquals(0.833, DistanceCalibrationSettingsStorage.load(context).multiplier, 0.0)
            assertTrue(DistanceCalibrationSettingsStorage.load(context).calibrated)
        }
        rule.onNodeWithTag("distance_settings_action").performScrollTo().performClick()
        rule.onNodeWithTag("distance_multiplier_input").performScrollTo().performClick().performTextReplacement("0,834")
        saveFactor()
        rule.runOnIdle {
            val restored = DistanceCalibrationCoordinator(DistanceCalibrationSettingsStorage.load(context)) {}
            assertEquals(0.834, restored.state.settings.multiplier, 0.0)
        }
        rule.onNodeWithTag("distance_settings_action").performScrollTo().assertIsDisplayed()
        capture("settings-calibrated")
    }

    @Test fun firstCalibrationAcceptsKnownFactorWithoutComparisonDistances() {
        show(summary(null))
        rule.runOnIdle { model.value = MainActivityUiModelTestFactory.base(AppScreen.MENU) }
        rule.onNodeWithTag(DebugAutomationTags.MENU_STEP_DEVICES).performClick()
        rule.onNodeWithTag("distance_settings_action").performScrollTo().performClick()
        rule.onNodeWithTag("distance_enter_multiplier").performScrollTo().assertIsDisplayed()
        capture("first-use-direct-option")
        rule.onNodeWithTag("distance_enter_multiplier").performClick()
        capture("direct-entry-opening")
        rule.onNodeWithTag("distance_multiplier_input").performScrollTo().performClick().performTextReplacement("0")
        saveFactor()
        rule.onNodeWithTag("distance_validation_error").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("distance_example").assertDoesNotExist()
        capture("first-use-direct-invalid")
        rule.onNodeWithTag("distance_dismiss").assertIsDisplayed().performClick()
        rule.runOnIdle {
            assertEquals(DistanceCalibrationSettings(), DistanceCalibrationSettingsStorage.load(context))
        }
        rule.onNodeWithTag("distance_settings_action").performScrollTo().performClick()
        rule.onNodeWithTag("distance_reference_meters").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("distance_enter_multiplier").performScrollTo().performClick()
        rule.onNodeWithTag("distance_multiplier_input").performScrollTo().performClick().performTextReplacement("0,10049")
        rule.onNodeWithTag("distance_multiplier_preview").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("distance_example_result").performScrollTo().assertIsDisplayed()
            .assertTextEquals(context.getString(R.string.distance_example_ewoc, DistanceCalibration.formatMeters(1000)))
        rule.onNodeWithTag("distance_multiplier_input").performScrollTo().performTextReplacement("2")
        rule.onNodeWithTag("distance_example_result").performScrollTo()
            .assertTextEquals(context.getString(R.string.distance_example_ewoc, DistanceCalibration.formatMeters(20000)))
        rule.onNodeWithTag("distance_multiplier_input").performScrollTo().performTextReplacement("")
        rule.onNodeWithTag("distance_example").assertDoesNotExist()
        rule.onNodeWithTag("distance_multiplier_input").performTextReplacement("0,10049")
        rule.onNodeWithTag("distance_example_result").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("distance_dismiss").assertIsDisplayed()
        rule.onNodeWithTag("distance_save").assertIsDisplayed()
        capture("first-use-direct-preview")
        saveFactor()
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle {
            val saved = DistanceCalibrationSettingsStorage.load(context)
            assertTrue(saved.calibrated)
            assertFalse(saved.automaticPromptShown)
            val restored = DistanceCalibrationCoordinator(saved) {}
            assertEquals(0.1, restored.state.settings.multiplier, 0.0)
            model.value = MainActivityUiModelTestFactory.base(AppScreen.SUMMARY, summary(5000))
        }
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
    }

    @Test fun automaticCalibrationAtOneCompletesWithoutChangingTheSummaryOrRepeating() {
        val ride = summary(12000)
        show(ride)
        rule.runOnIdle {
            assertEquals("12000", coordinator.state.ewocDistanceMetersInput)
        }
        rule.onNodeWithTag("distance_reference_meters").performScrollTo().performClick().performTextReplacement("12000")
        saveFactor()
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle {
            assertTrue(coordinator.state.settings.calibrated)
            assertEquals(ride, model.value.summary)
            model.value = model.value.copy(summary = summary(20000))
        }
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        capture("summary-after-calibration")
    }

    @Test fun missingAndZeroDistanceDoNotConsumeTheAutomaticOffer() {
        show(summary(null))
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle { model.value = model.value.copy(summary = summary(0)) }
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle { model.value = model.value.copy(summary = summary(5000)) }
        rule.onNodeWithTag("distance_calibration_dialog").assertIsDisplayed()
        rule.onNodeWithTag("distance_dismiss").performClick()
        rule.runOnIdle { model.value = model.value.copy(summary = summary(6000)) }
        rule.onNodeWithTag("distance_calibration_dialog").assertDoesNotExist()
        rule.runOnIdle {
            val restored = DistanceCalibrationSettingsStorage.load(context)
            assertTrue(restored.automaticPromptShown)
            assertFalse(restored.calibrated)
        }
    }

    private fun show(summary: SessionSummary) {
        instrumentation.targetContext.deleteSharedPreferences("distance_calibration_test_fixture")
        coordinator = DistanceCalibrationCoordinator(DistanceCalibrationSettings()) {
            DistanceCalibrationSettingsStorage.save(context, it)
        }
        model.value = MainActivityUiModelTestFactory.base(AppScreen.SUMMARY, summary)
        rule.setContent {
            MainActivityContent(
                model = model.value, distanceCalibrationState = coordinator.state,
                onDistanceCalibrationAction = coordinator::onAction,
                onSelectWorkoutFile = {}, onFtpInputChanged = {}, onHrProfileAgeInputChanged = {},
                onHrProfileSexSelected = {}, onSearchFtmsDevices = {}, onSearchHrDevices = {},
                onScannedDeviceSelected = {}, onDismissDeviceSelection = {},
                onDismissConnectionIssue = {}, onSearchFtmsDevicesFromConnectionIssue = {},
                onOpenAppSettingsFromConnectionIssue = {}, onAiMenuAssistantAction = { false },
                onActiveMenuSetupStepChanged = { step ->
                    model.value = model.value.copy(menuState = model.value.menuState.copy(activeSetupStep = step))
                },
                onStartSession = {}, onEndSession = {}, onBackToMenu = {}, onRequestSummaryFitExport = {},
            )
        }
        rule.runOnIdle {
            val variant = InstrumentationRegistry.getArguments().getString("variant", "default")
            val config = rule.activity.resources.configuration
            if (variant.contains("portrait")) assertEquals(Configuration.ORIENTATION_PORTRAIT, config.orientation)
            if (variant.contains("landscape")) assertEquals(Configuration.ORIENTATION_LANDSCAPE, config.orientation)
            val directory = File(instrumentation.targetContext.getExternalFilesDir(null), "distance-calibration").apply { mkdirs() }
            File(directory, "$variant-configuration.txt").writeText(
                "widthDp=${config.screenWidthDp}\nheightDp=${config.screenHeightDp}\n" +
                    "densityDpi=${config.densityDpi}\nfontScale=${config.fontScale}\nlocale=${config.locales}\n",
            )
        }
    }

    private fun capture(name: String) {
        rule.waitForIdle()
        if (rule.onAllNodesWithTag("distance_calibration_dialog").fetchSemanticsNodes().isNotEmpty()) {
            waitForStableDialog()
        }
        val variant = InstrumentationRegistry.getArguments().getString("variant", "default")
        val directory = File(instrumentation.targetContext.getExternalFilesDir(null), "distance-calibration").apply { mkdirs() }
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(directory, "$variant-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    private fun saveFactor() {
        waitForStableDialog()
        rule.onNodeWithTag("distance_save").assertIsDisplayed().performClick()
    }

    /** Platform IME/window motion can outlive Compose idleness and move the tap target. */
    private fun waitForStableDialog() {
        var previous: List<Rect>? = null
        var stableSince = SystemClock.uptimeMillis()
        rule.waitUntil(5_000) {
            val bounds = listOf("distance_calibration_dialog", "distance_save").map {
                rule.onNodeWithTag(it).fetchSemanticsNode().boundsInWindow
            }
            val now = SystemClock.uptimeMillis()
            if (bounds != previous) {
                previous = bounds
                stableSince = now
            }
            now - stableSince >= 500
        }
    }

    private fun summary(distance: Int?) = SessionSummary(
        startTimestampMillis = 1000, stopTimestampMillis = 601000, durationSeconds = 600,
        actualTss = null, avgPower = null, maxPower = null, avgCadence = null, maxCadence = null,
        avgHeartRate = null, maxHeartRate = null, distanceMeters = distance, totalEnergyKcal = null,
    )
}
