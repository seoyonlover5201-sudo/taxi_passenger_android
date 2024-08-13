package kr.co.telecons.sample_android_user

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityOptionsCompat

object DEFINES {
    fun loadAnimation(activity: Activity, enterAnim: Int, exitAnim: Int, getResult: ActivityResultLauncher<Intent>?) {
        val options = ActivityOptionsCompat.makeCustomAnimation(activity, enterAnim, exitAnim)
        getResult?.launch(activity.intent, options)
    }
}