package kr.co.telecons.taxi_passenger_android

import java.io.Serializable

data class PoiModel(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
): Serializable