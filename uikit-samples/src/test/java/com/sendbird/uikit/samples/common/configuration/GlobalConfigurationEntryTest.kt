package com.sendbird.uikit.samples.common.configuration

import android.view.View
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.SelectServiceActivity
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

class GlobalConfigurationEntryTest : ConfigurationTestBase() {
    @Test
    fun settingsOpenBeforeLoginWithoutSelectingSampleOrChangingConfiguration() {
        PreferenceUtils.selectedSampleType = null
        PreferenceUtils.appId = ""
        val before = GlobalConfigOptions.snapshot()
        val controller = Robolectric.buildActivity(SelectServiceActivity::class.java).setup()
        try {
            val activity = controller.get()
            activity.findViewById<View>(R.id.configurationButton).performClick()
            val intent = shadowOf(activity).nextStartedActivity
            assertEquals(GlobalConfigurationActivity::class.java.name, intent.component?.className)
            assertNull(PreferenceUtils.selectedSampleType)
            assertEquals(before, GlobalConfigOptions.snapshot())
            assertFalse(activity.isFinishing)
            val activityInfo = activity.packageManager.getActivityInfo(requireNotNull(intent.component), 0)
            assertFalse(activityInfo.exported)
        } finally {
            controller.pause().stop().destroy()
        }
    }
}
