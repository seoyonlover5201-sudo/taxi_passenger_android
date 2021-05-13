package kr.co.telecons.sample_android_user

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.beans.Route
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo


class MainActivity : AppCompatActivity() {

    private var userTaxiSDK = MzwTaxiFare.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        userTaxiSDK.Initialize(this)

        userTaxiSDK.SetTaxiCostInfo(
            arrayListOf(
                TaxiCostInfo(nTaxiType = 0,
                    nBasicRate = 3800,
                    nBasicDist = 2000,
                    nRatePerDist = 100,
                    nRatePerTime = 100,
                    nMaxSpeed = 15,
                    nCalcDistance = 132,
                    nTimeRate = 31,
                    fComplexSurcharge= 0.4f,
                    fNightSurcharge = 0.2f,
                    fRangeSurcharge = 0.3f,
                    nCalcType = 0)
            )
        )

        userTaxiSDK.SetRouteDetailData(Route(arrayListOf(),
                                                arrayListOf(),
                                                arrayListOf(),
                                                Route.SummaryData(0,
                                                    0,
                                                    0,
                                                    "",
                                                    "")
            )
        )

        userTaxiSDK.GetTaxiExpectedFare()

        Log.d("KJH", "${userTaxiSDK.GetTaxiExpectedFare()}")
        
    }
}