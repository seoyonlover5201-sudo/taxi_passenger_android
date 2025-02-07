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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.app.ActivityCompat
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.sample_android_user.fused.FusedLocationProvider

class SplashActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)
        Log.d("hsn", "SplashActivity OnCreate")
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.d("hsn", "SplashActivity makeRequest")
            makeRequest()
        }else if(ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Log.d("hsn", "SplashActivity makeSensitivePermissionRequest")
            makeSensitivePermissionRequest()
        } else {
            Log.d("hsn", "SplashActivity initializeUserSdk")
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
                this,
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
//                finish()
            }, 1000)


            var button = findViewById<AppCompatButton>(R.id.test_button)
            button.setOnClickListener {
                startActivity(Intent(this, MainActivity::class.java))
                overridePendingTransition(0, 0)
            }
        }
    }

    private fun makeRequest() {
        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

        ActivityCompat.requestPermissions(this,
            permissions,
            1000)
    }

    private fun makeSensitivePermissionRequest() {
        showRequestPermissionDialog("백그라운드 위치 권한을 항상 허용으로 설정해주세요.",
            pButton = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:" + this@SplashActivity.packageName))
                startActivity(intent)
            },
            nButton = {
                finish()
            }
        )
    }

    private fun showRequestPermissionDialog(message: String, pButton: () -> Unit, nButton: () -> Unit) {
        AlertDialog.Builder(this).apply {
            setTitle("권한 설정 필요")
            setMessage(message)
            setPositiveButton("확인") { dialog, _ ->
                pButton()
                dialog.dismiss()
            }
            setNegativeButton("취소") { dialog, _ ->
                // 취소 버튼을 누르면 앱 종료
                dialog.dismiss()
                nButton()
            }
            create()
            show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        val isAllPermissionGranted = if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        } else {
            false
        }

        if(isAllPermissionGranted) {
            initializeUserSdk()
        } else {
            showRequestPermissionDialog("모든 권한을 허용으로 설정해주세요.",
                pButton = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .setData(Uri.parse("package:" + this@SplashActivity.packageName))
                    startActivity(intent)
                },
                nButton = {
                    finish()
                }
            )
        }
    }
}