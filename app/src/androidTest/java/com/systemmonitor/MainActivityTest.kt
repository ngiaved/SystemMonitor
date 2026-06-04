package com.systemmonitor

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.systemmonitor.ui.MainActivity
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @Test
    fun activityLaunches() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.tabLayout)).check(matches(isDisplayed()))
            onView(withId(R.id.viewPager)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun toolbarIsVisible() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.toolbar)).check(matches(isDisplayed()))
        }
    }
}
