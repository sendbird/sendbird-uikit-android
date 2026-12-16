package com.sendbird.uikit.samples.common.configuration

import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import org.json.JSONException
import org.json.JSONObject

/** User edits are shared by every sample and persist until a manual Reset is saved. */
internal object GlobalConfigStore {
    fun load(): Map<String, String> = decode(PreferenceUtils.uikitConfiguration)

    fun applySaved() {
        val values = load()
        GlobalConfigOptions.all.forEach { option -> values[option.key]?.let(option.write) }
    }

    fun save(before: Map<String, String>, after: Map<String, String>, resetToDefaults: Boolean = false) {
        val values = if (resetToDefaults) mutableMapOf() else load().toMutableMap()
        val baseline = if (resetToDefaults) GlobalConfigOptions.defaults() else before
        GlobalConfigOptions.all.forEach { option ->
            // Reset sets concrete defaults for this process, but never persists those defaults.
            if (resetToDefaults) option.write(option.resetValue)
            val value = after[option.key] ?: return@forEach
            if (value != baseline[option.key] && option.accepts(value)) {
                option.write(value)
                values[option.key] = value
            }
        }
        PreferenceUtils.uikitConfiguration = JSONObject(values as Map<*, *>).toString()
    }

    internal fun decode(raw: String): Map<String, String> {
        val json = try {
            JSONObject(raw)
        } catch (_: JSONException) {
            return emptyMap()
        }
        return GlobalConfigOptions.all.mapNotNull { option ->
            val value = json.opt(option.key) as? String
            if (value != null && option.accepts(value)) option.key to value else null
        }.toMap()
    }
}
