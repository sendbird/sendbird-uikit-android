package com.sendbird.uikit.samples

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.multidex.MultiDexApplication
import com.sendbird.android.exception.SendbirdException
import com.sendbird.android.handler.InitResultHandler
import com.sendbird.android.params.OpenChannelCreateParams
import com.sendbird.android.push.SendbirdPushHelper
import com.sendbird.uikit.SendbirdUIKit
import com.sendbird.uikit.adapter.SendbirdUIKitAdapter
import com.sendbird.uikit.interfaces.CustomParamsHandler
import com.sendbird.uikit.interfaces.UserInfo
import com.sendbird.uikit.samples.common.SampleUserListQueryHandler
import com.sendbird.uikit.samples.common.configuration.GlobalConfigOptions
import com.sendbird.uikit.samples.common.configuration.GlobalConfigStore
import com.sendbird.uikit.samples.common.consts.InitState
import com.sendbird.uikit.samples.common.consts.SampleType
import com.sendbird.uikit.samples.common.consts.StringSet
import com.sendbird.uikit.samples.common.fcm.MyFirebaseMessagingService
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils

private const val APP_ID = "FEA2129A-EA73-4EB9-9E0B-EC738E7EB768"
internal const val enableAiChatBotSample = true
internal const val enableNotificationSample = true

class BaseApplication : MultiDexApplication() {
    companion object {
        internal val initState = MutableLiveData(InitState.NONE)

        /**
         * The access token entered on the login screen. It is kept in memory only, so the user enters
         * it again after the app restarts. In production, your app must get the token of the signed-in
         * user from your own server, which issues it with the Platform API.
         */
        internal var accessToken: String? = null

        internal val adapter by lazy {
            object : SendbirdUIKitAdapter {
                override fun getAppId(): String = PreferenceUtils.appId.ifEmpty { APP_ID }

                // Without the qualifier, accessToken would mean this getter itself.
                override fun getAccessToken(): String? = BaseApplication.accessToken

                override fun getUserInfo(): UserInfo = object : UserInfo {
                    override fun getUserId(): String = PreferenceUtils.userId
                    override fun getNickname(): String = PreferenceUtils.nickname
                    override fun getProfileUrl(): String = PreferenceUtils.profileUrl
                }

                override fun getInitResultHandler(): InitResultHandler = object : InitResultHandler {
                    override fun onMigrationStarted() {
                        initState.value = InitState.MIGRATING
                    }

                    override fun onInitFailed(e: SendbirdException) {
                        initState.value = InitState.FAILED
                    }

                    override fun onInitSucceed() {
                        initState.value = InitState.SUCCEED
                    }
                }
            }
        }

        /**
         * Returns the state of the result from initialization of Sendbird UIKit.
         *
         * @return the [InitState] instance
         */
        fun initStateChanges(): LiveData<InitState> {
            return initState
        }

        private fun initUIKit(context: Context) {
            SendbirdUIKit.init(adapter, context)

            // show the test users of the sample instead of all users of the application
            SendbirdUIKit.setCustomUserListQueryHandler(SampleUserListQueryHandler)

            // set theme mode
            SendbirdUIKit.setDefaultThemeMode(PreferenceUtils.themeMode)
            // register push notification
            SendbirdPushHelper.registerHandler(MyFirebaseMessagingService())
            // set logger
            SendbirdUIKit.setLogLevel(SendbirdUIKit.LogLevel.ALL)
        }

        /** Apply shared defaults and saved edits once at application startup. */
        fun setupConfigurations() {
            GlobalConfigOptions.applySampleDefaults()
            GlobalConfigStore.applySaved()
            setupSampleHandlers()
        }

        /** Sample switching changes handlers, but leaves the app-wide UIKit settings intact. */
        fun setupSampleHandlers() {
            SendbirdUIKit.setCustomParamsHandler(null)
            when (PreferenceUtils.selectedSampleType) {
                null, SampleType.Basic -> {
                    // set custom params
                    SendbirdUIKit.setCustomParamsHandler(object : CustomParamsHandler {
                        override fun onBeforeCreateOpenChannel(params: OpenChannelCreateParams) {
                            // You can set OpenChannelCreateParams globally before creating a open channel.
                            params.customType = StringSet.SB_COMMUNITY_TYPE
                        }
                    })
                }
                SampleType.Notification -> {}
                SampleType.Customization -> {}
                SampleType.AiChatBot -> {}
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        PreferenceUtils.init(applicationContext)

        // initialize SendbirdUIKit
        initUIKit(this)

        // setup uikit configurations
        setupConfigurations()
    }
}
