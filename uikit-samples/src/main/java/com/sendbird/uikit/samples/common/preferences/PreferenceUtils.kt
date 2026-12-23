package com.sendbird.uikit.samples.common.preferences

import android.content.Context
import com.sendbird.uikit.SendbirdUIKit.ThemeMode
import com.sendbird.uikit.samples.BaseApplication
import com.sendbird.uikit.samples.common.consts.Region
import com.sendbird.uikit.samples.common.consts.SampleType

/**
 * This provides methods to manage preferences data.
 */
internal object PreferenceUtils {
    private const val PREFERENCE_KEY_APP_ID = "PREFERENCE_KEY_APP_ID"
    private const val PREFERENCE_KEY_USER_ID = "PREFERENCE_KEY_USER_ID"
    private const val PREFERENCE_KEY_ACCESS_TOKEN = "PREFERENCE_KEY_ACCESS_TOKEN"
    private const val PREFERENCE_KEY_BOT_ID = "PREFERENCE_KEY_BOT_ID"
    private const val PREFERENCE_KEY_NICKNAME = "PREFERENCE_KEY_NICKNAME"
    private const val PREFERENCE_KEY_PROFILE_URL = "PREFERENCE_KEY_PROFILE_URL"
    private const val PREFERENCE_KEY_THEME_MODE = "PREFERENCE_KEY_THEME_MODE"
    private const val PREFERENCE_KEY_DO_NOT_DISTURB = "PREFERENCE_KEY_DO_NOT_DISTURB"
    private const val PREFERENCE_KEY_LATEST_USED_SAMPLE = "PREFERENCE_KEY_LATEST_USED_SAMPLE"
    private const val PREFERENCE_KEY_NOTIFICATION_USE_FEED_CHANNEL_ONLY = "PREFERENCE_KEY_NOTIFICATION_USE_FEED_CHANNEL_ONLY"
    private const val PREFERENCE_KEY_REGION = "PREFERENCE_KEY_REGION"
    private const val PREFERENCE_KEY_UIKIT_CONFIGURATION = "PREFERENCE_KEY_UIKIT_CONFIGURATION"

    private lateinit var pref: Preference
    fun init(context: Context) {
        pref = Preference(context, "sendbird-sample")
    }

    var uikitConfiguration: String
        get() = pref.getString(PREFERENCE_KEY_UIKIT_CONFIGURATION) ?: "{}"
        set(value) {
            if (value == "{}") pref.remove(PREFERENCE_KEY_UIKIT_CONFIGURATION)
            else pref.putString(PREFERENCE_KEY_UIKIT_CONFIGURATION, value)
        }

    var appId: String
        get() = pref.getString(PREFERENCE_KEY_APP_ID) ?: ""
        set(value) = pref.putString(PREFERENCE_KEY_APP_ID, value)

    var userId: String
        get() = pref.getString(PREFERENCE_KEY_USER_ID) ?: ""
        set(value) = pref.putString(PREFERENCE_KEY_USER_ID, value)

    /**
     * The access token entered on the login screen. The sample saves it to sign in again after the app restarts,
     * because it has no server. In production, your app must get the token of the signed-in user from your own
     * server, which issues it with the Platform API, and get a new one when it expires.
     */
    var accessToken: String
        get() = pref.getString(PREFERENCE_KEY_ACCESS_TOKEN) ?: ""
        set(value) = pref.putString(PREFERENCE_KEY_ACCESS_TOKEN, value)

    var nickname: String
        get() = pref.getString(PREFERENCE_KEY_NICKNAME) ?: ""
        set(nickname) = pref.putString(PREFERENCE_KEY_NICKNAME, nickname)

    var profileUrl: String
        get() = pref.getString(PREFERENCE_KEY_PROFILE_URL) ?: ""
        set(profileUrl) = pref.putString(PREFERENCE_KEY_PROFILE_URL, profileUrl)

    var themeMode: ThemeMode
        get() = pref.getString(PREFERENCE_KEY_THEME_MODE)?.let {
            ThemeMode.valueOf(it)
        } ?: ThemeMode.Light
        set(themeMode) = pref.putString(PREFERENCE_KEY_THEME_MODE, themeMode.name)

    var doNotDisturb: Boolean
        get() = pref.getBoolean(PREFERENCE_KEY_DO_NOT_DISTURB, false)
        set(doNotDisturb) = pref.putBoolean(PREFERENCE_KEY_DO_NOT_DISTURB, doNotDisturb)

    var botId: String
        get() = pref.getString(PREFERENCE_KEY_BOT_ID) ?: ""
        set(botId) = pref.putString(PREFERENCE_KEY_BOT_ID, botId)

    var isUsingFeedChannelOnly: Boolean
        get() = pref.getBoolean(PREFERENCE_KEY_NOTIFICATION_USE_FEED_CHANNEL_ONLY, false)
        set(useFeedOnly) = pref.putBoolean(PREFERENCE_KEY_NOTIFICATION_USE_FEED_CHANNEL_ONLY, useFeedOnly)

    var selectedSampleType: SampleType?
        get() {
            pref.getString(PREFERENCE_KEY_LATEST_USED_SAMPLE)?.let {
                return SampleType.valueOf(it)
            } ?: return null
        }
        set(value) {
            if (value == null) {
                pref.remove(PREFERENCE_KEY_LATEST_USED_SAMPLE)
            } else {
                pref.putString(PREFERENCE_KEY_LATEST_USED_SAMPLE, value.name)
            }
            BaseApplication.setupSampleHandlers()
        }

    var region: Region
        get() = pref.getString(PREFERENCE_KEY_REGION)?.let {
            return Region.valueOf(it)
        } ?: Region.PRODUCTION
        set(value) {
            pref.putString(PREFERENCE_KEY_REGION, value.name)
        }

    fun clearAll() = pref.clear()
    fun clearUserConfiguration() {
        pref.remove(PREFERENCE_KEY_USER_ID)
        pref.remove(PREFERENCE_KEY_ACCESS_TOKEN)
        pref.remove(PREFERENCE_KEY_NICKNAME)
        pref.remove(PREFERENCE_KEY_PROFILE_URL)
        pref.remove(PREFERENCE_KEY_DO_NOT_DISTURB)
        pref.remove(PREFERENCE_KEY_NOTIFICATION_USE_FEED_CHANNEL_ONLY)
    }
}
