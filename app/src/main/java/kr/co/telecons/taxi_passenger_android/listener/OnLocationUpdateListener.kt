package kr.co.telecons.taxi_passenger_android.listener

import android.location.Location

interface OnLocationUpdateListener {
    fun onSuccessGetLastLocation(location : Location)
    fun onFailGetLastLocation(exception: Exception)
    fun onLocationUpdated(location : Location)
}