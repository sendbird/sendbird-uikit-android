package com.sendbird.uikit.samples.common

import com.sendbird.uikit.interfaces.CustomUserListQueryHandler
import com.sendbird.uikit.interfaces.OnListResultHandler
import com.sendbird.uikit.interfaces.UserInfo
import com.sendbird.uikit.samples.BuildConfig
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils

/**
 * The test users that UIKit shows when you create a channel or invite users, from SENDBIRD_SAMPLE_USER_IDS in gradle.properties.
 *
 * Without this handler, UIKit asks Sendbird for all users of the application. Retrieving the user list
 * from the SDK is off by default, and it should stay off, because while it is on, anyone who has the
 * application ID can list your users. In production, get the users that a user can chat with, such
 * as friends or support agents, from your own server.
 */
internal object SampleUserListQueryHandler : CustomUserListQueryHandler {
    private val userIds: List<String> = BuildConfig.SENDBIRD_SAMPLE_USER_IDS
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    override fun loadInitial(handler: OnListResultHandler<UserInfo>) {
        val myUserId = PreferenceUtils.userId
        handler.onResult(userIds.filter { it != myUserId }.map(::SampleUser), null)
    }

    override fun loadMore(handler: OnListResultHandler<UserInfo>) {
        handler.onResult(emptyList(), null)
    }

    override fun hasMore(): Boolean = false

    private class SampleUser(private val userId: String) : UserInfo {
        override fun getUserId(): String = userId
        override fun getNickname(): String = userId
        override fun getProfileUrl(): String = ""
    }
}
