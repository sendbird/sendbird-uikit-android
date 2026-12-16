package com.sendbird.uikit.samples.common.configuration

import android.content.Context
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.BaseApplication
import com.sendbird.uikit.samples.common.consts.SampleType
import com.sendbird.uikit.samples.common.extensions.cleanUpPreviousSampleSettings
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.RuntimeEnvironment

class GlobalConfigStoreTest : ConfigurationTestBase() {
    @Test
    fun sampleSwitchesAndLogoutPreserveGlobalEdits() {
        saveEdits(mapOf("group.input.enableDocument" to "false", "group.enableFeedback" to "false", "group.typingIndicatorTypes" to ""))
        val expected = GlobalConfigOptions.snapshot()
        val preferences = GlobalConfigStore.load()
        cleanUpPreviousSampleSettings()
        SampleType.values().forEach { sample ->
            PreferenceUtils.selectedSampleType = sample
            assertEquals(sample.name, expected, GlobalConfigOptions.snapshot())
            assertEquals(preferences, GlobalConfigStore.load())
        }
    }

    @Test
    fun startupReappliesGlobalPreferencesRegardlessOfSelectedSample() {
        saveEdits(mapOf("group.input.enableDocument" to "false", "group.enableFeedback" to "false"))
        PreferenceUtils.selectedSampleType = SampleType.AiChatBot
        simulateFreshProcess()
        BaseApplication.setupConfigurations()
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertFalse(UIKitConfig.groupChannelConfig.enableFeedback)
        assertEquals("BUBBLE,TEXT", GlobalConfigOptions.snapshot()["group.typingIndicatorTypes"])
    }

    @Test
    fun resetDeletesPreferencesAndDashboardTakesEffectAfterProcessRestart() {
        saveEdits(mapOf("group.input.enableDocument" to "false", "group.enableMention" to "false"))
        GlobalConfigStore.save(GlobalConfigOptions.snapshot(), GlobalConfigOptions.defaults(), resetToDefaults = true)
        assertEquals(GlobalConfigOptions.defaults(), GlobalConfigOptions.snapshot())
        assertTrue(GlobalConfigStore.load().isEmpty())
        val preferences = RuntimeEnvironment.getApplication().getSharedPreferences("sendbird-sample", Context.MODE_PRIVATE)
        assertFalse(preferences.contains("PREFERENCE_KEY_UIKIT_CONFIGURATION"))

        loadDashboard("""{"group_channel":{"channel":{"enable_mention":false,"input":{"enable_document":false}}}}""")
        assertTrue("Reset pins the concrete default for the current process", UIKitConfig.groupChannelConfig.input.enableDocument)
        PreferenceUtils.selectedSampleType = SampleType.Notification
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)

        simulateFreshProcess()
        BaseApplication.setupConfigurations()
        assertFalse("Restart removes the temporary override", UIKitConfig.groupChannelConfig.input.enableDocument)
        assertTrue("Explicit sample presets still override Dashboard", UIKitConfig.groupChannelConfig.enableMention)
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun editsMadeAfterResetAreTheOnlyPersistedValues() {
        saveEdits(mapOf("group.input.enableDocument" to "false"))
        val resetDraft = GlobalConfigOptions.defaults() + ("open.input.enableDocument" to "false")
        GlobalConfigStore.save(GlobalConfigOptions.snapshot(), resetDraft, resetToDefaults = true)
        assertEquals(mapOf("open.input.enableDocument" to "false"), GlobalConfigStore.load())
        assertTrue(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertFalse(UIKitConfig.openChannelConfig.input.enableDocument)
        simulateFreshProcess()
        loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
        BaseApplication.setupConfigurations()
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertFalse(UIKitConfig.openChannelConfig.input.enableDocument)
        assertEquals(mapOf("open.input.enableDocument" to "false"), GlobalConfigStore.load())
    }

    @Test
    fun savingOneChangeDoesNotPersistDashboardOrUneditedValues() {
        loadDashboard("""{"open_channel":{"channel":{"enable_ogtag":false}}}""")
        saveEdits(mapOf("group.input.enableDocument" to "false"))
        assertEquals(mapOf("group.input.enableDocument" to "false"), GlobalConfigStore.load())
        saveEdits(mapOf("group.enableMention" to "false"))
        assertEquals(mapOf("group.input.enableDocument" to "false", "group.enableMention" to "false"), GlobalConfigStore.load())
        loadDashboard("""{"open_channel":{"channel":{"enable_ogtag":true}}}""")
        assertTrue(UIKitConfig.openChannelConfig.enableOgTag)
    }

    @Test
    fun savedPreferencesApplyToNonBasicSamplesAtStartup() {
        RuntimeEnvironment.getApplication().getSharedPreferences("sendbird-sample", Context.MODE_PRIVATE).edit()
            .putString("PREFERENCE_KEY_UIKIT_CONFIGURATION", """{"group.input.enableDocument":"false"}""").commit()
        PreferenceUtils.selectedSampleType = SampleType.Customization
        BaseApplication.setupConfigurations()
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertEquals(mapOf("group.input.enableDocument" to "false"), GlobalConfigStore.load())
    }

    @Test
    fun malformedPreferencesIgnoreUnknownKeysAndInvalidTypesOrValues() {
        assertTrue(GlobalConfigStore.decode("broken json").isEmpty())
        assertEquals(
            mapOf("group.input.enableDocument" to "false"),
            GlobalConfigStore.decode("""{"group.input.enableDocument":"false","group.replyType":"FOO","group.enableMention":true,"group.enableFeedback":null,"unknown":"true","group.typingIndicatorTypes":"TEXT,TEXT"}""")
        )
        saveEdits(mapOf("group.replyType" to "FOO", "unknown" to "true"))
        assertTrue(GlobalConfigStore.load().isEmpty())
    }

    @Test
    fun all32OptionsWriteToIndependentPublicGettersAndSurviveRestart() {
        assertEquals(32, GlobalConfigOptions.all.size)
        GlobalConfigOptions.all.forEach { option ->
            val values = when (option.kind) {
                ConfigKind.BOOLEAN -> listOf("false", "true")
                ConfigKind.SINGLE_SELECT -> option.choices.map { it.value }
                ConfigKind.MULTI_SELECT -> listOf("", "TEXT", "BUBBLE", "BUBBLE,TEXT")
            }
            values.forEach { value ->
                val before = GlobalConfigOptions.snapshot()
                saveEdits(mapOf(option.key to value))
                assertEquals(option.key, value, readPublic(option.key))
                GlobalConfigOptions.all.filter { it.key != option.key }.forEach {
                    assertEquals("unrelated ${it.key}", before[it.key], readPublic(it.key))
                }
                if (value != before[option.key]) assertEquals(value, GlobalConfigStore.load()[option.key])
                simulateFreshProcess()
                BaseApplication.setupConfigurations()
                assertEquals("reapplied ${option.key}", value, readPublic(option.key))
            }
        }
    }

    @Test
    fun invalidPersistedValuesAreIgnoredOnStartupAndEmptyTypingSetIsValid() {
        val invalidValues = listOf("TRUE", "", " false ", "null", "1")
        invalidValues.forEach { invalid ->
            simulateFreshProcess()
            loadDashboard("""{"group_channel":{"channel":{"input":{"enable_document":false}}}}""")
            PreferenceUtils.uikitConfiguration = JSONObject(
                mapOf("group.input.enableDocument" to invalid, "group.replyType" to "UNKNOWN", "group.typingIndicatorTypes" to "TEXT,UNKNOWN")
            ).toString()
            BaseApplication.setupConfigurations()
            assertFalse("invalid Boolean: $invalid", UIKitConfig.groupChannelConfig.input.enableDocument)
            assertEquals("THREAD", readPublic("group.replyType"))
            assertEquals("BUBBLE,TEXT", readPublic("group.typingIndicatorTypes"))
        }
        listOf("", "{", "[]", "null", "42").forEach { raw ->
            PreferenceUtils.uikitConfiguration = raw
            assertTrue("invalid object: $raw", GlobalConfigStore.load().isEmpty())
            BaseApplication.setupConfigurations()
            assertEquals("BUBBLE,TEXT", readPublic("group.typingIndicatorTypes"))
        }
        PreferenceUtils.uikitConfiguration = """{"group.typingIndicatorTypes":""}"""
        BaseApplication.setupConfigurations()
        assertTrue(UIKitConfig.groupChannelConfig.typingIndicatorTypes.isEmpty())
        assertEquals(mapOf("group.typingIndicatorTypes" to ""), GlobalConfigStore.load())
    }

    @Test
    fun partialSaveSkipsMissingAndInvalidEntriesWithoutDroppingEarlierEdits() {
        saveEdits(mapOf("group.input.enableDocument" to "false", "group.replyType" to "NONE"))
        val before = GlobalConfigOptions.snapshot()
        GlobalConfigStore.save(
            before,
            mapOf("group.input.enableDocument" to "FALSE", "open.input.enableDocument" to "false", "unknown" to "true")
        )
        assertFalse(UIKitConfig.groupChannelConfig.input.enableDocument)
        assertEquals("NONE", readPublic("group.replyType"))
        assertFalse(UIKitConfig.openChannelConfig.input.enableDocument)
        assertEquals(
            mapOf("group.input.enableDocument" to "false", "group.replyType" to "NONE", "open.input.enableDocument" to "false"),
            GlobalConfigStore.load()
        )
    }

    private fun saveEdits(edits: Map<String, String>) {
        val before = GlobalConfigOptions.snapshot()
        GlobalConfigStore.save(before, before + edits)
    }
}
