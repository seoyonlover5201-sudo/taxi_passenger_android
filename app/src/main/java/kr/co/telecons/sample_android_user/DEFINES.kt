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

    val MAP_EVENTS = arrayListOf<Map<String, Any>>(
        mapOf("text" to "마커 추가"),
        mapOf("text" to "마커 삭제"),
        mapOf("text" to "커스텀 마커 추가"),
        mapOf("text" to "커스텀 마커 삭제"),
        mapOf("text" to "커스텀 폴리라인 추가"),
        mapOf("text" to "커스텀 폴리라인 제거"),
        mapOf("text" to "모든 마커 삭제"),
        mapOf("text" to "모든 폴리라인 삭제"),
        mapOf("text" to "PlayMapMarker 가져오기"),
        mapOf("text" to "PlayMapMarker2 가져오기"),
        mapOf("text" to "써클 추가"),
        mapOf("text" to "모든 써클 제거"),
        mapOf("text" to "폴리곤 추가"),
        mapOf("text" to "폴리곤 제거"),
        mapOf("text" to "모든 폴리곤 제거"),
        mapOf("text" to "콜아웃 마커 추가"),
        mapOf("text" to "콜아웃 마커 제거"),
        mapOf("text" to "커스텀 레이어(뷰) 추가"),
        mapOf("text" to "커스텀 레이어(뷰) 제거")
    )
}