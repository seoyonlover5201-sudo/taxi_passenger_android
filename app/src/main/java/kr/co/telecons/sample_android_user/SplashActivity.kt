package kr.co.telecons.sample_android_user

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.sample_android_user.fused.FusedLocationProvider

class SplashActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            makeRequest()
        }else if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            makeSensitivePermissionRequest()
        } else {
            initializeUserSdk()
        }
    }

    private fun initializeUserSdk() {
        // 1. SDK 초기화 및 기본 정보 설정
        val initUserSDK = MzwTaxiFare.getInstance().Initialize(this)
        Log.d("Sample_App_User", "초기화 결과 : $initUserSDK")

        if (initUserSDK == 1) {
            // 2. 예상요금 정보 설정
            val isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
                arrayListOf(
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 4800,
                        nBasicDist = 1600,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 131,
                        nTimeRate = 30,
                        taxiExchargeRate = arrayListOf(
                            TaxiCostInfo.ExchargeRate(
                                nTime = 11,
                                fComplexRate = 0.1f,
                                fTimeRate = 0.1f
                            )
                        ),
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    ),
                    TaxiCostInfo(
                        nTaxiType = 1,
                        nBasicRate = 5800,
                        nBasicDist = 1600,
                        nRatePerDist = 120,
                        nRatePerTime = 120,
                        nMaxSpeed = 15,
                        nCalcDistance = 131,
                        nTimeRate = 30,
                        taxiExchargeRate = arrayListOf(
                            TaxiCostInfo.ExchargeRate(
                                nTime = 11,
                                fComplexRate = 0.3f,
                                fTimeRate = 0.3f
                            )
                        ),
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    )
                )
            )

            Log.d("Sample_App_User", "예상요금 정보 설정 결과 : $isSetTaxiCost")

            MzwTaxiFare.getInstance().setLogLevel(2)

            FusedLocationProvider.getInstance(this)

            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, MainActivity::class.java))
                overridePendingTransition(0, 0)
                finish()
            }, 1000)
        }
    }

    private fun makeRequest() {
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

        ActivityCompat.requestPermissions(this,
            permissions,
            1000)
    }

    private fun makeSensitivePermissionRequest() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.parse("package:" + this.packageName))
        startActivity(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}