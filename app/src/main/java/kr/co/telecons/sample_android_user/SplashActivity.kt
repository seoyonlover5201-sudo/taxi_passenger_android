package kr.co.telecons.sample_android_user

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import com.playmap.sdk.PlayMapPoint
import com.playmap.sdk.PlayMapView
import kr.co.telecons.mapsdk.MapSDK

class SplashActivity: AppCompatActivity(), MapSDK.OnPlayMapInitListener {
    private var playMapView: PlayMapView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)




        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            makeRequest()
        }else{
            initRouto()
            //makeRequest()
        }





//        var layout = findViewById<LinearLayout>(R.id.mapView)
//        layout.addView(playMapView)

        var testButton = findViewById<AppCompatButton>(R.id.testButton)
        testButton.setOnClickListener {

            startActivity(
                Intent(this, MainActivity::class.java)
            )
        }
    }

    fun initRouto(){
        playMapView = MapSDK.getInstance().playMapView(this)
        playMapView?.apply {
            MapSDK.getInstance().onCreate(this, null) { _ ->
            }
        }
    }

    fun makeRequest() {
        var permission_array = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

        ActivityCompat.requestPermissions(this,
            permission_array,
            1000)
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        initRouto()
    }
    fun registListener() {
        MapSDK.getInstance().setOnMapInitalizeListener(this)
    }

    override fun onMapInitEvent(zoom: Int, point: PlayMapPoint?) {

    }
}