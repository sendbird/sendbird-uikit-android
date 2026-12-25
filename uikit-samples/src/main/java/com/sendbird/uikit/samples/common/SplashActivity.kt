package com.sendbird.uikit.samples.common

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import com.sendbird.android.exception.SendbirdError
import com.sendbird.uikit.log.Logger
import com.sendbird.uikit.samples.BaseApplication.Companion.initStateChanges
import com.sendbird.uikit.samples.R
import com.sendbird.uikit.samples.common.consts.InitState
import com.sendbird.uikit.samples.common.extensions.authenticate
import com.sendbird.uikit.samples.common.extensions.isUsingDarkTheme
import com.sendbird.uikit.samples.common.extensions.startingIntent
import com.sendbird.uikit.samples.common.preferences.PreferenceUtils
import com.sendbird.uikit.samples.common.widgets.WaitingDialog
import com.sendbird.uikit.samples.databinding.ActivitySplashBinding

/**
 * Displays a splash screen.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ActivitySplashBinding.inflate(layoutInflater).apply {
            setContentView(root)
            val isDarkTheme = PreferenceUtils.themeMode.isUsingDarkTheme()
            val backgroundRedId = if (isDarkTheme) R.color.background_600 else R.color.background_50
            root.setBackgroundResource(backgroundRedId)
        }
        initStateChanges().observe(this) { initState: InitState ->
            Logger.i("++ init state : %s", initState)
            WaitingDialog.dismiss()
            when (initState) {
                InitState.NONE -> {}
                InitState.MIGRATING -> WaitingDialog.show(this@SplashActivity)
                InitState.FAILED, InitState.SUCCEED -> {
                    WaitingDialog.dismiss()
                    if (PreferenceUtils.userId.isEmpty()) moveToNext() else restoreSession()
                }
            }
        }
    }

    private fun restoreSession() {
        authenticate { _, error ->
            if (isFinishing || isDestroyed) return@authenticate
            when {
                error == null -> moveToNext()
                error.code in REFUSED_USER_ERRORS -> {
                    PreferenceUtils.userId = ""
                    PreferenceUtils.accessToken = ""
                    moveToNext()
                }
                else -> {
                    // Keep the saved credentials so a temporary connection failure can be retried.
                    AlertDialog.Builder(this)
                        .setMessage(R.string.restore_session_failed)
                        .setPositiveButton(R.string.retry_sign_in) { _, _ -> restoreSession() }
                        .setNegativeButton(android.R.string.cancel) { _, _ -> finish() }
                        .setOnCancelListener { finish() }
                        .show()
                }
            }
        }
    }

    private fun getNextIntent(): Intent {
        return PreferenceUtils.selectedSampleType.startingIntent(this@SplashActivity)
    }

    private fun moveToNext() {
        if (isFinishing || isDestroyed) return
        startActivity(getNextIntent())
        finish()
    }

    override fun onConnectedAfterDelay() {
        super.onConnectedAfterDelay()

        moveToNext()
    }

    private companion object {
        val REFUSED_USER_ERRORS = setOf(
            SendbirdError.ERR_USER_DEACTIVATED,
            SendbirdError.ERR_USER_NOT_EXIST,
            SendbirdError.ERR_TOKEN_EXPIRED,
            SendbirdError.ERR_INVALID_TOKEN,
            SendbirdError.ERR_SESSION_TOKEN_REVOKED,
        )
    }
}
