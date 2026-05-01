package com.sample.browserstack.samplecalculator;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.MediumTest;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.rule.ActivityTestRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.icu.util.Calendar;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Espresso tests to ensure that simple operations result in
 * correct output when the number & operations buttons are clicked
 */

@MediumTest
@RunWith(AndroidJUnit4.class)
public class EnsureOperationTests {

    @Rule
    public ActivityTestRule<MainActivity> activityRule =
            new ActivityTestRule<MainActivity>(MainActivity.class);

    private MainActivity mainActivity;

    @BeforeClass
    public static void dismissSystemDialogIfShown() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        // Use this technique as of September 2023, to avoid seeing
        // the deprecation warning that is mentioned below.
        try {
            String commandOutput = UiDevice
                    .getInstance(InstrumentationRegistry.getInstrumentation())
                    .executeShellCommand(
                            "am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS");

            Log.d(context.getApplicationInfo().className,
                    "Broadcasted CLOSE_SYSTEM_DIALOGS Intent...\n\n\t" +
                    "Command Output:\n\t" + commandOutput);

        } catch (IOException e) {
            Log.e(context.getApplicationInfo().className, "Exception: " + e);
        }

        // The previous way of doing this was to use Intent.ACTION_CLOSE_SYSTEM_DIALOGS directly.
        // But as of September 2023, when compiling against API 31 (Android 12), this will give
        // a deprecation warning. These techniques are shown below for historical reasons.

        // Use the 'testing' Context
//        context.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));

        // Alternative: Use the Activity for the Context
//        Activity activityUnderTest = activityRule.getActivity();
//        activityUnderTest.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS));
    }

    public static boolean isAppInForeground() {
        final boolean[] isInForeground = {false};

        // Must run on the Main Thread to access the Monitor safely
        InstrumentationRegistry.getInstrumentation().runOnMainSync(new Runnable() {
            @Override
            public void run() {
                Collection<Activity> resumedActivities =
                        ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED);
                isInForeground[0] = !resumedActivities.isEmpty();
            }
        });

        return isInForeground[0];
    }

    public void bringToFrontRecents() throws RemoteException, UiObjectNotFoundException, InterruptedException {
        Context context = mainActivity.getApplicationContext();
        String className = context.getApplicationInfo().className;

        boolean isAppInForeground = isAppInForeground();
        Log.d(className,"isAppInForeground: " + isAppInForeground);

        if(!isAppInForeground){
            // Bring to front Using the Recents Button
            UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
            device.pressRecentApps();

            String appLabel = context.getPackageManager().getApplicationLabel(context.getApplicationInfo()).toString();

            UiObject app = device.findObject(new UiSelector().descriptionContains(appLabel));
            app.click();
            Thread.sleep(2000);

            isAppInForeground = isAppInForeground();

            Log.d(className,"isAppInForeground: " + isAppInForeground);
        }
    }

    public void bringToFrontIntent() throws InterruptedException {

        Context context = mainActivity.getApplicationContext();
        String className = context.getApplicationInfo().className;
        boolean isAppInForeground = isAppInForeground();
        Log.d(className,"isAppInForeground: " + isAppInForeground);

        if(!isAppInForeground){
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(className);
            if(intent != null){
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // Key flag to bring existing instance to front
                context.startActivity(intent);
            }
            Thread.sleep(1000);
            isAppInForeground = isAppInForeground();

            Log.d(className,"isAppInForeground: " + isAppInForeground);
        }

    }

    @Before
    public void setUp() throws InterruptedException, RemoteException, UiObjectNotFoundException {
        mainActivity = activityRule.getActivity();

        // Optionally, use one of the below methods to ensure the App Under Test has foreground focus
//        bringToFrontRecents();
//        bringToFrontIntent();
    }

    @Test
    public void ensureAdditionWorks() {
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonAdd)).perform(click());
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonEqual)).perform(click());
        onView(withId(R.id.editText)).check(matches(withText("33")));
        NativeScreenshot.capture("post_addition");
        Log.d ( "FOO", "post_addition" );
    }

    @Test
    public void ensureSubtractionWorks() {
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonSubtract)).perform(click());
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonEqual)).perform(click());
        onView(withId(R.id.editText)).check(matches(withText("11")));
        NativeScreenshot.capture("post_subtraction");
    }

    @Test
    public void ensureMultiplicationWorks() {
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonMultiply)).perform(click());
        onView(withId(R.id.buttonFive)).perform(click());
        onView(withId(R.id.buttonEqual)).perform(click());
        onView(withId(R.id.editText)).check(matches(withText("60")));

        NativeScreenshot.capture("post_multiplication");
    }

    @Test
    public void ensureDivisionWorks() {
        onView(withId(R.id.buttonOne)).perform(click());
        onView(withId(R.id.buttonTwo)).perform(click());
        onView(withId(R.id.buttonDivide)).perform(click());
        onView(withId(R.id.buttonThree)).perform(click());
        onView(withId(R.id.buttonEqual)).perform(click());
        onView(withId(R.id.editText)).check(matches(withText("4")));

        NativeScreenshot.capture("post_division");
    }
}
