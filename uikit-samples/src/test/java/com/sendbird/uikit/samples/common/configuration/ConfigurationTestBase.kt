package com.sendbird.uikit.samples.common.configuration

import android.app.Application
import android.content.Context
import com.sendbird.uikit.SendbirdUIKit
import com.sendbird.uikit.model.configurations.UIKitConfig
import com.sendbird.uikit.samples.BaseApplication
import com.sendbird.uikit.samples.common.consts.SampleType
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
abstract class ConfigurationTestBase {
    @Before
    fun setUpConfiguration() {
        PreferenceUtils.init(RuntimeEnvironment.getApplication())
        PreferenceUtils.clearAll()
        simulateFreshProcess()
        loadDashboard("{}")
        PreferenceUtils.selectedSampleType = SampleType.Basic
        BaseApplication.setupConfigurations()
        SendbirdUIKit.setDefaultThemeMode(SendbirdUIKit.ThemeMode.Light)
    }

    @After
    fun tearDownConfiguration() {
        simulateFreshProcess()
        loadDashboard("{}")
        PreferenceUtils.clearAll()
    }

    /** Test-only simulation of process death: discard all in-memory overrides, retain preferences. */
    protected fun simulateFreshProcess() {
        val group = UIKitConfig.groupChannelConfig
        val open = UIKitConfig.openChannelConfig
        val configurations = listOf(
            group, group.input, group.input.camera, group.input.gallery,
            open, open.input, open.input.camera, open.input.gallery,
            UIKitConfig.groupChannelListConfig, UIKitConfig.groupChannelSettingConfig
        )
        configurations.forEach { config ->
            config.javaClass.declaredFields.filter { it.name.endsWith("Mutable") }.forEach { field ->
                field.isAccessible = true
                field.set(config, null)
            }
        }
        UIKitConfig.common.enableUsingDefaultUserProfile = null
        group.enableAutoscrollMessageOverflowToTop = false
    }

    /** Exercise the real SDK cache/merge path with synthetic data, without a live server. */
    protected fun loadDashboard(configuration: String) {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("com.sendbird.uikit.configurations", Context.MODE_PRIVATE).edit()
            .putString("PREFERENCE_KEY_CONFIGURATION_synthetic-config-test", "{\"configuration\":$configuration}")
            .commit()
        // The SDK repository is internal to another module; only this test fixture crosses that boundary.
        Class.forName("com.sendbird.uikit.internal.singleton.UIKitConfigRepository")
            .getConstructor(Context::class.java, String::class.java)
            .newInstance(context, "synthetic-config-test")
    }

    protected fun readPublic(key: String): String {
        val parts = key.split('.')
        var target: Any = when (parts.first()) {
            "common" -> UIKitConfig.common
            "list" -> UIKitConfig.groupChannelListConfig
            "group" -> UIKitConfig.groupChannelConfig
            "settings" -> UIKitConfig.groupChannelSettingConfig
            "open" -> UIKitConfig.openChannelConfig
            else -> error(key)
        }
        parts.drop(1).forEach { part ->
            target = requireNotNull(target.javaClass.getMethod("get" + part.replaceFirstChar { it.uppercase() }).invoke(target))
        }
        return if (target is Set<*>) (target as Set<*>).map { it.toString() }.sorted().joinToString(",") else target.toString()
    }
}
