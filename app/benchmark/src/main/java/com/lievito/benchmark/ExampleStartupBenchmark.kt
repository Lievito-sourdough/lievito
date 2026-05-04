package com.lievito.benchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * This is an example startup benchmark.
 *
 * It navigates to the device's home screen, and launches the default activity.
 *
 * Before running this benchmark:
 * 1) switch your app's active build variant in the Studio (affects Studio runs only)
 * 2) add `<profileable android:shell="true" />` to your app's manifest, within the `<application>` tag
 *
 * Run this benchmark from Studio to see startup measurements, and captured system traces
 * for investigating your app's performance.
 */
@RunWith(AndroidJUnit4::class)
class ExampleStartupBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun startup() = benchmarkRule.measureRepeated(
        packageName = "com.lievito.app",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.COLD,
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun startup_warm() = benchmarkRule.measureRepeated(
        packageName = "com.lievito.app",
        metrics = listOf(StartupTimingMetric()),
        iterations = 5,
        startupMode = StartupMode.WARM
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun navigation_frame_test() = benchmarkRule.measureRepeated(
        packageName = "com.lievito.app",
        metrics = listOf(FrameTimingMetric(), StartupTimingMetric()),
        iterations = 2,
        startupMode = StartupMode.COLD,
        setupBlock = {
            pressHome()
            startActivityAndWait()

            handleLoginFlow()
        }
    ) {
        // Navigation Steps: Feed -> Recipes -> Starters -> Baking -> Profile -> Feed
        val tabs = listOf("Recipes", "Starters", "Baking", "Profile", "Feed")
        tabs.forEach { tabName ->
            device.findObject(By.desc(tabName))
            // Wait for a unique element on that screen to ensure navigation finished
            device.wait(Until.hasObject(By.text(tabName)), 2_000)
        }

        device.executeShellCommand("scroll ")

        device.wait(Until.findObject(By.scrollable(true)), 2_000)
        val list = device.findObject(By.scrollable(true))
        Thread.sleep(2000)
        list.setGestureMargin(device.displayHeight / 5)
        list.fling(Direction.DOWN)
    }

    private fun MacrobenchmarkScope.handleLoginFlow() {
        // 1. Handle Welcome Screen
        // Try to find "Login" or "Get started" button
        val getStartedBtn = device.wait(Until.findObject(By.text("Login")), 5000) ?:
        device.wait(Until.findObject(By.text("Get started")), 2000)

        if (getStartedBtn != null) {
            getStartedBtn.click()
        } else {
            return
        }

        // 2. Handle Login Screen
        val loginHeader = device.wait(Until.findObject(By.text("Login")), 5000)
        if (loginHeader != null) {
            val emailField = device.wait(Until.findObject(By.text("Username or email:")), 2000)
            if (emailField != null) {
                emailField.click()
                device.findObject(By.focused(true)).text = "test@test.com"

                // Hide keyboard to reveal more space for the password field
                device.pressBack()
            }

            // Scroll to find the password field if it's not visible
            val passwordField = device.wait(Until.findObject(By.text("Password:")), 2000)
            if (passwordField == null) {
                // Perform a small swipe up to bring password field into view
                device.executeShellCommand("input swipe 500 1500 500 1000")
            }

            device.wait(Until.findObject(By.text("Password:")), 2000)?.let {
                it.click()
                device.findObject(By.focused(true)).text = "test"
            }

            // Click the Login button (it's inside OnboardingBottomActions and has an icon with contentDesc "Login")
            val loginBtn = device.findObject(By.descContains("Login")) ?: device.findObject(By.text("Login"))
            if (loginBtn != null) {
                loginBtn.click()
            }

            device.wait(Until.hasObject(By.text("Feed")), 10000)
            device.waitForIdle()
        }
    }
}