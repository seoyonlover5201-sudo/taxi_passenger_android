package kr.co.telecons.sample_android_user

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityOptionsCompat
import kr.co.telecons.mapsdk.components.MzwMapPoint
import kr.co.telecons.mapsdk.model.CarMotionModel

object DEFINES {
    fun loadAnimation(activity: Activity, enterAnim: Int, exitAnim: Int, getResult: ActivityResultLauncher<Intent>?) {
        val options = ActivityOptionsCompat.makeCustomAnimation(activity, enterAnim, exitAnim)
        getResult?.launch(activity.intent, options)
    }

    val MAP_EVENTS = arrayListOf<Map<String, Any>>(
        mapOf("text" to "마커 이동 애니메이션 샘플"),
        mapOf("text" to "마커 추가"),
        mapOf("text" to "마커 삭제"),
        mapOf("text" to "커스텀 마커 추가"),
        mapOf("text" to "커스텀 마커 삭제"),
        mapOf("text" to "커스텀 폴리라인 추가"),
        mapOf("text" to "커스텀 폴리라인 제거"),
        mapOf("text" to "모든 마커 삭제"),
        mapOf("text" to "모든 폴리라인 삭제"),
        mapOf("text" to "PlayMapMarker 가져오기"),
        mapOf("text" to "PlayMapMarker2 가져오기")
    )


}