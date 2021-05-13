package kr.co.telecons.sample_android_user

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare


class MainActivity : AppCompatActivity() {

    private var userTaxiSDK = MzwTaxiFare.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        userTaxiSDK.Initialize(this)

        userTaxiSDK.GetTaxiExpectedFare()
        
    }
}