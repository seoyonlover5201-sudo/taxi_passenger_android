package kr.co.telecons.sample_android_user.listener

import android.location.Location

interface OnLocationUpdateListener {
    fun onSuccessGetLastLocation(location : Location)
    fun onFailGetLastLocation(exception: Exception)
    fun onLocationUpdated(location : Location)
}