package com.sendbird.uikit.samples.common

import android.content.Intent
import android.os.Bundle
import androidx.core.widget.doAfterTextChanged
import com.sendbird.android.SendbirdChat.sdkVersion
import com.sendbird.android.exception.SendbirdError
import com.sendbird.android.exception.SendbirdException
import com.sendbird.android.push.SendbirdPushHelper
import com.sendbird.android.user.User
import com.sendbird.uikit.SendbirdUIKit
import com.sendbird.uikit.log.Logger
import com.sendbird.uikit.samples.BaseApplication
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.extensions.apiHost
import com.sendbird.uikit.samples.common.extensions.authenticate
import com.sendbird.uikit.samples.common.extensions.getLogoDrawable
import com.sendbird.uikit.samples.common.extensions.startingIntent
import com.sendbird.uikit.samples.common.extensions.wsHost
import com.sendbird.uikit.samples.common.fcm.MyFirebaseMessagingService
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import com.sendbird.uikit.samples.common.widgets.WaitingDialog
import com.sendbird.uikit.samples.databinding.ActivityLoginBinding
import com.sendbird.uikit.utils.ContextUtils

/**
 * Displays a login screen.
 */
open class LoginActivity : BaseActivity() {
    protected val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }

    // Keep the submitted values together if a delayed connection succeeds after the form changes.
    private var submittedUserId = ""
    private var submittedNickname = ""
    private var submittedToken = ""

    protected val inputUserId: String
        get() = binding.userId.text.toString().replace("\\s".toRegex(), "")
    protected val inputNickname: String
        get() = binding.nickname.text.toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.apply {
            val context = this@LoginActivity
            userId.setSelectAllOnFocus(true)
            nickname.setSelectAllOnFocus(true)
            versionInfo.text = String.format(
                resources.getString(R.string.text_version_info),
                com.sendbird.uikit.BuildConfig.VERSION_NAME,
                sdkVersion
            )

            val sampleType = PreferenceUtils.selectedSampleType
            logoImageView.background = sampleType.getLogoDrawable(context)
            title.text = "${sampleType?.name} Sample"
            fun updateSignInButton() {
                signInButton.isEnabled = inputUserId.isNotEmpty() && inputNickname.isNotBlank()
            }
            userId.doAfterTextChanged { updateSignInButton() }
            nickname.doAfterTextChanged { updateSignInButton() }
            updateSignInButton()
            signInButton.setOnClickListener {
                submittedUserId = inputUserId
                submittedNickname = inputNickname
                submittedToken = accessToken.text.toString().trim()
                saveSubmittedCredentials()
                // set region
                val region = PreferenceUtils.region
                SendbirdUIKit.setCustomHosts(
                    region.apiHost(),
                    region.wsHost()
                )
                onSignUp()
            }
            selectSampleLayout.setOnClickListener {
                startActivity(Intent(context, SelectServiceActivity::class.java))
                finish()
            }
        }
        setContentView(binding.root)
    }

    private fun saveSubmittedCredentials() {
        PreferenceUtils.userId = submittedUserId
        PreferenceUtils.nickname = submittedNickname
        PreferenceUtils.accessToken = submittedToken
    }

    protected fun clearSignInCredentials() {
        PreferenceUtils.userId = ""
        PreferenceUtils.nickname = ""
        PreferenceUtils.accessToken = ""
    }

    open fun onSignUp() {
        Logger.i(">> LoginActivity::onSignUp()")
        WaitingDialog.show(this)
        authenticate { _: User?, e: SendbirdException? ->
            WaitingDialog.dismiss()
            if (e != null) {
                Logger.e(e)
                clearSignInCredentials()

                ContextUtils.toastError(this@LoginActivity, "${e.message}")
                return@authenticate
            }

            onSignIn()
        }
    }

    protected fun onSignIn() {
        Logger.i(">> LoginActivity::onSignIn()")
        saveSubmittedCredentials()

        SendbirdPushHelper.registerHandler(MyFirebaseMessagingService())
        val intent = PreferenceUtils.selectedSampleType.startingIntent(this)
        startActivity(intent)
        finish()
    }

    override fun onConnectedAfterDelay() {
        super.onConnectedAfterDelay()
        onSignIn()
    }
}
