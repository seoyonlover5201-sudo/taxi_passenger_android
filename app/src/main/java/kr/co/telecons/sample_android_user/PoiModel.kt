package kr.co.telecons.sample_android_user

import java.io.Serializable

data class PoiModel(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
): Serializable