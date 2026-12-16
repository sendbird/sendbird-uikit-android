package com.sendbird.uikit.samples.common.configuration

import android.os.Bundle
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.BaseApplication
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.shadows.ShadowDialog

class GlobalConfigurationResetTest : ConfigurationTestBase() {
    private var controller: ActivityController<GlobalConfigurationActivity>? = null

    @After
    fun closeEditor() {
        controller?.pause()?.stop()?.destroy()
        controller = null
    }

    @Test
    fun resetWithSameVisibleValueIsSaveableAndSurvivesRecreation() {
        PreferenceUtils.uikitConfiguration = """{"group.input.enableDocument":"true"}"""
        GlobalConfigStore.applySaved()
        var activity = launch()
        reset(activity)
        assertTrue(activity.findViewById<View>(R.id.save).isEnabled)
        assertEquals(mapOf("group.input.enableDocument" to "true"), GlobalConfigStore.load())
        val state = Bundle()
        controller!!.saveInstanceState(state)
        closeEditor()
        activity = launch(state)
        assertTrue(activity.findViewById<View>(R.id.save).isEnabled)
        click(activity, R.id.save)
        assertTrue(GlobalConfigStore.load().isEmpty())
        loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        simulateFreshProcess()
        BaseApplication.setupConfigurations()
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
    }

    @Test
    fun resetPreviewAndDiscardDoNotChangeSdkOrPreferences() {
        val overrides = mapOf("group.input.enableDocument" to "false", "group.enableMention" to "false")
        saveEdits(overrides)
        val activity = launch()
        search(activity, "group.input.enableDocument")
        assertFalse(control(activity).isChecked)
        reset(activity)
        assertTrue(control(activity).isChecked)
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertEquals(overrides, GlobalConfigStore.load())
        click(activity, R.id.discard)
        assertFalse(control(activity).isChecked)
        assertFalse(activity.findViewById<View>(R.id.save).isEnabled)
        assertEquals(overrides, GlobalConfigStore.load())
    }

    @Test
    fun editingAfterResetSavesOnlyTheNewOverride() {
        saveEdits(mapOf("group.input.enableDocument" to "false"))
        val activity = launch()
        reset(activity)
        search(activity, "open.input.enableDocument")
        control(activity).performClick()
        assertTrue(UIKitConfig.openChannelConfig.input.enableDocument)
        click(activity, R.id.save)
        assertEquals(mapOf("open.input.enableDocument" to "false"), GlobalConfigStore.load())
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertFalse(UIKitConfig.openChannelConfig.input.enableDocument)
    }

    @Test
    fun resetAppliesConcreteDefaultsUntilTheAppRestarts() {
        saveEdits(mapOf("group.input.enableDocument" to "false"))
        val activity = launch()
        reset(activity)
        loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
        click(activity, R.id.save)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun resetWithoutSavedEditsCanApplyDefaultsOverDashboardValues() {
        loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
        val activity = launch()
        reset(activity)
        assertTrue(activity.findViewById<View>(R.id.save).isEnabled)
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        click(activity, R.id.save)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun editingAndRevertingDoesNotCreateAnOverride() {
        val activity = launch()
        search(activity, "group.input.enableDocument")
        control(activity).performClick()
        assertTrue(activity.findViewById<View>(R.id.save).isEnabled)
        control(activity).performClick()
        assertFalse(activity.findViewById<View>(R.id.save).isEnabled)
        assertTrue(GlobalConfigStore.load().isEmpty())
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
    }

    @Test
    fun backAfterSameValueResetStillAsksToSave() {
        PreferenceUtils.uikitConfiguration = """{"group.input.enableDocument":"true"}"""
        GlobalConfigStore.applySaved()
        val activity = launch()
        reset(activity)
        activity.onBackPressedDispatcher.onBackPressed()
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        assertEquals(activity.getString(R.string.config_save_leave), dialog.getButton(AlertDialog.BUTTON_POSITIVE).text.toString())
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    private fun saveEdits(edits: Map<String, String>) {
        val before = GlobalConfigOptions.snapshot()
        GlobalConfigStore.save(before, before + edits)
    }

    private fun launch(state: Bundle? = null): GlobalConfigurationActivity {
        controller = Robolectric.buildActivity(GlobalConfigurationActivity::class.java)
            .create(state).start().restoreInstanceState(state ?: Bundle()).resume().visible()
        return controller!!.get()
    }

    private fun reset(activity: GlobalConfigurationActivity) {
        click(activity, R.id.reset)
        (ShadowDialog.getLatestDialog() as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun click(activity: GlobalConfigurationActivity, id: Int) {
        activity.findViewById<View>(id).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun search(activity: GlobalConfigurationActivity, key: String) {
        activity.findViewById<EditText>(R.id.search).setText(key)
    }

    private fun control(activity: GlobalConfigurationActivity): SwitchCompat =
        descendants(activity.findViewById(R.id.content)).filterIsInstance<SwitchCompat>().single()

    private fun descendants(view: View): List<View> = listOf(view) + if (view is ViewGroup) {
        (0 until view.childCount).flatMap { descendants(view.getChildAt(it)) }
    } else emptyList()
}
