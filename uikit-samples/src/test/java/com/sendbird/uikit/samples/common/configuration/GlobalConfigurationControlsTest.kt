package com.sendbird.uikit.samples.common.configuration

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.tabs.TabLayout
import com.sendbird.uikit.consts.TypingIndicatorType
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.shadows.ShadowDialog

class GlobalConfigurationControlsTest : ConfigurationTestBase() {
    private var controller: ActivityController<GlobalConfigurationActivity>? = null
    private val activity get() = requireNotNull(controller).get()

    @After
    fun closeEditor() {
        controller?.pause()?.stop()?.destroy()
        controller = null
    }

    @Test
    fun everyBooleanControlKeepsSdkUnchangedUntilSave() {
        launch()
        GlobalConfigOptions.all.filter { it.kind == ConfigKind.BOOLEAN }.forEach { option ->
            val before = readPublic(option.key)
            search(option.key)
            assertEquals(option.key, before.toBoolean(), toggle().isChecked)
            toggle().performClick()
            assertEquals("draft ${option.key}", before, readPublic(option.key))
            click(R.id.save)
            assertEquals(option.key, (!before.toBoolean()).toString(), readPublic(option.key))
            assertEquals((!before.toBoolean()).toString(), GlobalConfigStore.load()[option.key])
        }
    }

    @Test
    fun enumDialogsApplyEveryChoiceOnlyWhenSaved() {
        launch()
        search("group.enableSuggestedReplies")
        toggle().performClick()
        click(R.id.save)
        GlobalConfigOptions.all.filter { it.kind == ConfigKind.SINGLE_SELECT }.forEach { option ->
            if (option.dependency == ConfigDependency.THREAD) {
                select("group.replyType", "THREAD")
                click(R.id.save)
            }
            option.choices.forEach { choice ->
                val before = readPublic(option.key)
                select(option.key, choice.value)
                assertEquals("draft ${option.key}", before, readPublic(option.key))
                if (choice.value != before) click(R.id.save)
                assertEquals(option.key, choice.value, readPublic(option.key))
            }
        }
    }

    @Test
    fun typingCheckboxesSupportEmptyAndCombinedValuesWithoutLosingDraft() {
        launch()
        search("group.typingIndicatorTypes")
        checkbox(R.string.config_text).performClick()
        checkbox(R.string.config_bubble).performClick()
        assertEquals(setOf(TypingIndicatorType.BUBBLE, TypingIndicatorType.TEXT), UIKitConfig.groupChannelConfig.typingIndicatorTypes)
        click(R.id.save)
        assertTrue(UIKitConfig.groupChannelConfig.typingIndicatorTypes.isEmpty())
        assertEquals("", GlobalConfigStore.load()["group.typingIndicatorTypes"])
        checkbox(R.string.config_bubble).performClick()
        click(R.id.save)
        assertEquals(setOf(TypingIndicatorType.BUBBLE), UIKitConfig.groupChannelConfig.typingIndicatorTypes)
        checkbox(R.string.config_text).performClick()
        click(R.id.save)
        assertEquals("BUBBLE,TEXT", GlobalConfigStore.load()["group.typingIndicatorTypes"])
    }

    @Test
    fun dependentControlsFollowDraftParentsAndKeepChildSelections() {
        launch()
        search("group.enableTypingIndicator")
        toggle().performClick()
        search("group.typingIndicatorTypes")
        assertTrue(checkboxes().all { !it.isEnabled && it.isChecked })
        search("group.enableTypingIndicator")
        toggle().performClick()
        search("group.typingIndicatorTypes")
        assertTrue(checkboxes().all { it.isEnabled && it.isChecked })

        select("group.replyType", "NONE")
        search("group.threadReplySelectType")
        assertFalse(optionRow("group.threadReplySelectType").isEnabled)
        select("group.replyType", "THREAD")
        search("group.threadReplySelectType")
        assertTrue(optionRow("group.threadReplySelectType").isEnabled)

        search("group.suggestedRepliesDirection")
        assertFalse(optionRow("group.suggestedRepliesDirection").isEnabled)
        search("group.enableSuggestedReplies")
        toggle().performClick()
        select("group.suggestedRepliesDirection", "HORIZONTAL")
        search("group.enableSuggestedReplies")
        toggle().performClick()
        search("group.suggestedRepliesDirection")
        assertFalse(optionRow("group.suggestedRepliesDirection").isEnabled)
        search("group.enableSuggestedReplies")
        toggle().performClick()
        search("group.suggestedRepliesDirection")
        assertTrue(optionRow("group.suggestedRepliesDirection").isEnabled)
        click(R.id.save)
        assertEquals("HORIZONTAL", readPublic("group.suggestedRepliesDirection"))
    }

    @Test
    fun recreationPreservesUnsavedSearchAndTabWithoutApplyingDraft() {
        launch()
        search("group.input.enableDocument")
        toggle().performClick()
        controller!!.recreate()
        assertEquals("group.input.enableDocument", activity.findViewById<EditText>(R.id.search).text.toString())
        assertFalse(toggle().isChecked)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertTrue(GlobalConfigStore.load().isEmpty())
        search("")
        val title = content().filterIsInstance<TextView>().single { it.text.toString() == activity.getString(R.string.config_category_group) }
        (title.parent.parent as View).performClick()
        activity.findViewById<TabLayout>(R.id.tabs).getTabAt(2)!!.select()
        controller!!.recreate()
        assertEquals(2, activity.findViewById<TabLayout>(R.id.tabs).selectedTabPosition)
        assertEquals(View.GONE, activity.findViewById<View>(R.id.search).visibility)
        click(R.id.discard)
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertFalse(activity.findViewById<View>(R.id.save).isEnabled)
    }

    private fun launch() {
        controller = Robolectric.buildActivity(GlobalConfigurationActivity::class.java).setup()
    }

    private fun select(key: String, value: String) {
        search(key)
        val option = GlobalConfigOptions.all.single { it.key == key }
        val choice = option.choices.single { it.value == value }
        optionRow(key).performClick()
        val decor = requireNotNull(ShadowDialog.getLatestDialog().window).decorView
        decor.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY))
        decor.layout(0, 0, 1080, 1920)
        shadowOf(Looper.getMainLooper()).idle()
        var target: View = descendants(decor).filterIsInstance<TextView>().first { it.text.toString() == activity.getString(choice.title) }
        while (!target.isClickable) target = target.parent as View
        target.performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun optionRow(key: String): View {
        val option = GlobalConfigOptions.all.single { it.key == key }
        val title = content().filterIsInstance<TextView>().single {
            it.text.toString().removeSuffix("  •") == activity.getString(option.title)
        }
        return title.parent.parent as View
    }

    private fun search(key: String) {
        activity.findViewById<EditText>(R.id.search).setText(key)
    }

    private fun click(id: Int) {
        activity.findViewById<View>(id).performClick()
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun toggle(): SwitchCompat = content().filterIsInstance<SwitchCompat>().single()
    private fun checkboxes(): List<AppCompatCheckBox> = content().filterIsInstance<AppCompatCheckBox>()
    private fun checkbox(title: Int): AppCompatCheckBox = checkboxes().single { it.text.toString() == activity.getString(title) }
    private fun content(): List<View> = descendants(activity.findViewById(R.id.content))
    private fun descendants(view: View): List<View> = listOf(view) + if (view is ViewGroup) {
        (0 until view.childCount).flatMap { descendants(view.getChildAt(it)) }
    } else emptyList()
}
