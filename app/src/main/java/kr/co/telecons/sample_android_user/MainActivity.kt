package kr.co.telecons.sample_android_user

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.google.gson.Gson
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.beans.Route
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener


class MainActivity : AppCompatActivity(),
    OnSearchRouteListener{

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. SDK 초기화 및 기본 정보 설정
        var initializeResult = MzwTaxiFare.getInstance().Initialize(this)

        // 2. 예상요금 정보 설정
        MzwTaxiFare.getInstance().SetTaxiCostInfo(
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

        //3. 경로탐색 요청
        MzwTaxiFare.getInstance().SearchRoute(
                        0,
                        126.87964299148956f,
                        37.476829979143496f,
                        126.8978879297177f,
                        37.4663542319795f,
                        "목적지",
                        1,
                        3,
                        1,
                        this
        )

        //4. 경로 상세 정보 전달
        var routeDetailData = MzwTaxiFare.getInstance().GetRouteDetailData()
        
        //TODO SearchRoute 탐색 결과가 완료가 된 이후 GetTaxiExpectedFare() 호출 해주세요
        findViewById<Button>(R.id.get).setOnClickListener {
            var fare = MzwTaxiFare.getInstance().GetTaxiExpectedFare()
            Toast.makeText(this, "예상 요금 : $fare", Toast.LENGTH_LONG).show()
        }

    }

    override fun searchRouteCallback(nStatus: Int) {
        Toast.makeText(this, "탐색 결과 : $nStatus", Toast.LENGTH_SHORT).show()
    }
}