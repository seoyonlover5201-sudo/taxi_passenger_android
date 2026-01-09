package kr.co.telecons.taxi_passenger_android.fused

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import kr.co.telecons.taxi_passenger_android.listener.OnLocationUpdateListener

class FusedLocationProvider {
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var mIsStartLocationUpdate: Boolean = false
    private var locationUpdateListener: OnLocationUpdateListener?= null

    init {
        instance = { this }
    }

    private fun initLocationClient(context: Context) {
        Log.d("Sample_App_User", "initLocationClient()")
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

        val locationRequest = LocationRequest.create().apply {
            interval = 1000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        val client = LocationServices.getSettingsClient(context)
        val task = client.checkLocationSettings(builder.build())
        task.addOnSuccessListener {
            Log.d("Sample_App_User", "initLocationClient() location client setting success")
        }

        task.addOnFailureListener { exception ->
            Log.d("Sample_App_User", "initLocationClient() location client setting failure. ${exception.printStackTrace()}")
//            if (exception is ResolvableApiException){
//                // Location settings are not satisfied, but this can be fixed
//                // by showing the user a dialog.
//                try {
//                    // Show the dialog by calling startResolutionForResult(),
//                    // and check the result in onActivityResult().
//                    exception.startResolutionForResult(Foreground.getActivity(),
//                        REQUEST_CHECK_SETTINGS)
//                } catch (sendEx: IntentSender.SendIntentException) {
//                    // Ignore the error.
//                }
//            }
        }
    }

    private fun initLocationCallback(context: Context) {
        Log.d("Sample_App_User", "initLocationCallback()")
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    locationUpdateListener?.onLocationUpdated(location)
                    break
                }
            }

            override fun onLocationAvailability(p0: LocationAvailability) {
                super.onLocationAvailability(p0)
                Log.d("Sample_App_User", "initLocationCallback() isLocationAvailable= ${p0.isLocationAvailable}")
//                    context.runOnUiThread {
                if (!p0.isLocationAvailable) {
//                            Toast.makeText(this, "GPS 위치 수신 불가", Toast.LENGTH_SHORT).show()
                }else{
//                            Toast.makeText(this, "GPS 위치 수신!!!", Toast.LENGTH_SHORT).show()
                    startLocationUpdates(context) //fixme 검증 후 오류 발생 시 초기화 후 re-init하는 방향으로 수정 필요.
                }
//                    }

            }
        }
    }

    fun setOnLocationUpdateListener(listener: OnLocationUpdateListener?) {
        locationUpdateListener = listener
    }

    fun removeLocationUpdateListener() {
        locationUpdateListener = null
    }

    /**
     * LocationUpdates 수신 시작을 위한 함수
     */
    fun startLocationUpdates(context: Context) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        Log.d("Sample_App_User", "startLocationUpdates")
        val locationRequest = LocationRequest.create().apply {
            interval = 1000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        fusedLocationProviderClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
        mIsStartLocationUpdate = true
    }

    /**
     * 마지막 위치 수신을 위한 함수
     */
    fun requestLastLocation(context: Context) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        Log.d("Sample_App_User", "requestLastLocation()")
        fusedLocationProviderClient.lastLocation
            .addOnSuccessListener { location ->
                locationUpdateListener?.onSuccessGetLastLocation(location)
            }
            .addOnFailureListener {
                locationUpdateListener?.onFailGetLastLocation(it)
                it.printStackTrace()
            }
    }

    /**
     * 위치 수신 중단을 위한 함수
     */
    fun stopLocationUpdates() {
        Log.d("Sample_App_User", "stopLocationUpdates()")
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        mIsStartLocationUpdate = false
    }

    /**
     * requestLocationUpdates 중복 호출 방지를 위한 함수
     *
     * @return Boolean
     */
    fun isStartLocationUpdates() : Boolean{
        return mIsStartLocationUpdate
    }

    fun getClient() : FusedLocationProviderClient {
        return fusedLocationProviderClient
    }

    companion object {
        @Volatile
        private var instance : (() -> FusedLocationProvider?)? = null

        @JvmStatic
        fun getInstance(context: Context) : FusedLocationProvider {
            if(instance?.invoke() == null){
                instance = { FusedLocationProvider().apply {
                    initLocationClient(context)
                    initLocationCallback(context)
                } }
            }
            return instance?.invoke()!!
        }
    }
}