package com.sendbird.uikit.samples.common.configuration

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.SelectServiceActivity
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

class GlobalConfigurationBadgeTest : ConfigurationTestBase() {
    private var menuController: ActivityController<SelectServiceActivity>? = null
    private var editorController: ActivityController<GlobalConfigurationActivity>? = null
    private var menuStopped = false
    private val menu get() = requireNotNull(menuController).get()
    private val editor get() = requireNotNull(editorController).get()
    private val badge get() = menu.findViewById<View>(R.id.configurationButton).findViewById<TextView>(R.id.unreadCount)

    @After
    fun closeActivities() {
        editorController?.pause()?.stop()?.destroy()
        editorController = null
        menuController?.let {
            if (menuStopped) it.destroy() else it.pause().stop().destroy()
        }
        menuController = null
    }

    @Test
    fun initialBadgeCountsPresetDifferencesEvenWithoutSavedEdits() {
        launchMenu()
        assertTrue(GlobalConfigStore.load().isEmpty())
        // Nine preset properties, but threadReplySelectType already equals the SDK default.
        assertBadge(8)
    }

    @Test
    fun badgeCrossesZeroBoundaryOnlyAfterSavingAndReturning() {
        GlobalConfigStore.save(GlobalConfigOptions.snapshot(), GlobalConfigOptions.all.associate { it.key to it.sdkDefaultValue })
        launchMenu()
        assertTrue(GlobalConfigStore.load().isNotEmpty())
        assertBadge(0)

        openEditor()
        toggleDocument()
        assertBadge(0)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        click(R.id.save)
        returnToMenu()
        assertBadge(1)

        openEditor()
        toggleDocument()
        click(R.id.save)
        returnToMenu()
        assertBadge(0)
        assertEquals("true", GlobalConfigStore.load()["group.input.enableDocument"])
    }

    @Test
    fun keepEditingAndDiscardOnBackNeverChangeMenuCountOrSdk() {
        launchMenu()
        openEditor()
        toggleDocument()
        editor.onBackPressedDispatcher.onBackPressed()
        dialogButton(AlertDialog.BUTTON_NEUTRAL)
        assertFalse(editor.isFinishing)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertBadge(8)
        editor.onBackPressedDispatcher.onBackPressed()
        dialogButton(AlertDialog.BUTTON_NEGATIVE)
        assertTrue(editor.isFinishing)
        returnToMenu()
        assertBadge(8)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun saveOnBackUpdatesMenuAndResetReturnsToPresetCountInsteadOfZero() {
        launchMenu()
        openEditor()
        toggleDocument()
        editor.onBackPressedDispatcher.onBackPressed()
        dialogButton(AlertDialog.BUTTON_POSITIVE)
        assertTrue(editor.isFinishing)
        returnToMenu()
        assertBadge(9)
        assertEquals(mapOf("group.input.enableDocument" to "false"), GlobalConfigStore.load())

        openEditor()
        click(R.id.reset)
        dialogButton(AlertDialog.BUTTON_POSITIVE)
        assertBadge(9)
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        click(R.id.save)
        returnToMenu()
        assertBadge(8)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun dashboardChangeWhileMenuIsStoppedRefreshesBadgeOnResume() {
        launchMenu()
        openEditor()
        loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
        assertBadge(8)
        returnToMenu()
        assertBadge(9)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun recreatedMenuKeepsAppliedCountAndDefaultValuedOverridesDoNotIncreaseIt() {
        val before = GlobalConfigOptions.snapshot()
        GlobalConfigStore.save(before, before + ("group.input.enableDocument" to "false"))
        // A persisted entry equal to the SDK default must not add another count.
        PreferenceUtils.uikitConfiguration =
            """{"group.input.enableDocument":"false","open.input.enableDocument":"true"}"""
        GlobalConfigStore.applySaved()
        launchMenu()
        assertBadge(9)
        menuController!!.recreate()
        assertBadge(9)
        assertEquals(2, GlobalConfigStore.load().size)
    }

    @Test
    @Config(qualifiers = "ko")
    fun badgeDescribesDefaultDifferencesInKorean() {
        launchMenu()
        assertBadge(8)
        assertEquals("SDK 기본값과 다른 옵션 8개", badge.contentDescription.toString())
    }

    private fun launchMenu() {
        menuController = Robolectric.buildActivity(SelectServiceActivity::class.java).setup()
    }

    private fun openEditor() {
        menu.findViewById<View>(R.id.configurationButton).performClick()
        val intent = shadowOf(menu).nextStartedActivity
        assertEquals(GlobalConfigurationActivity::class.java.name, intent.component?.className)
        menuController!!.pause().stop()
        menuStopped = true
        editorController = Robolectric.buildActivity(GlobalConfigurationActivity::class.java, intent).setup()
    }

    private fun returnToMenu() {
        editorController!!.pause().stop().destroy()
        editorController = null
        menuController!!.restart().start().resume().visible()
        menuStopped = false
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun toggleDocument() {
        editor.findViewById<EditText>(R.id.search).setText("group.input.enableDocument")
        descendants(editor.findViewById(R.id.content)).filterIsInstance<SwitchCompat>().single().performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun click(id: Int) {
        editor.findViewById<View>(id).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun dialogButton(button: Int) {
        (ShadowDialog.getLatestDialog() as AlertDialog).getButton(button).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun assertBadge(count: Int) {
        assertEquals(count.toString(), badge.text.toString())
        assertEquals(if (count == 0) View.GONE else View.VISIBLE, badge.visibility)
        assertEquals(menu.resources.getQuantityString(R.plurals.config_default_differences, count, count), badge.contentDescription)
    }

    private fun descendants(view: View): List<View> = listOf(view) + if (view is ViewGroup) {
        (0 until view.childCount).flatMap { descendants(view.getChildAt(it)) }
    } else emptyList()
}
