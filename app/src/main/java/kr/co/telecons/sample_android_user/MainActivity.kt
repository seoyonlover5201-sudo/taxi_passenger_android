package kr.co.telecons.sample_android_user

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.google.gson.Gson
import kotlinx.android.synthetic.main.activity_main.*
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.beans.Route
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener


class MainActivity : AppCompatActivity(),
    OnSearchRouteListener{

    var mSearchResult : Int = 0;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. SDK 초기화 및 기본 정보 설정
        var initUserSDK = MzwTaxiFare.getInstance().Initialize(this)
        Log.d("Sample_App_User", "초기화 결과 : $initUserSDK")

        if(initUserSDK == 1) {

            // 2. 예상요금 정보 설정
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
                arrayListOf(
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 3800,
                        nBasicDist = 2000,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 132,
                        nTimeRate = 31,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    ),
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 3800,
                        nBasicDist = 2000,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 132,
                        nTimeRate = 31,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    ),
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 4800,
                        nBasicDist = 2000,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 132,
                        nTimeRate = 31,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    )
                )
            )

            Log.d("Sample_App_User", "예상요금 정보 설정 결과 : $isSetTaxiCost")

            if(isSetTaxiCost == 1) {
                //3. 경로탐색 요청
                MzwTaxiFare.getInstance().SearchRoute(
                    0,
                    126.91986912619642f,
                    37.52776925042132f,
                    127.1901162417291f,
                    35.14013045199975f,
                    "목적지",
                    1,
                    3,
                    1,
                    this
                )
            }
        }

        //TODO SearchRoute 탐색 결과가 완료가 된 이후 GetTaxiExpectedFare() 호출 해주세요
        taxi_expected_fare_button.setOnClickListener {
            if( mSearchResult == 2) {
                var fare = MzwTaxiFare.getInstance().GetTaxiExpectedFare(bUpdate = true)
                Log.d("Sample_App_User", "$fare")
                Toast.makeText(this, "예상 요금 : $fare", Toast.LENGTH_LONG).show()
            }
        }

        taxi_expected_fare_button2.setOnClickListener {
            if( mSearchResult == 2) {
                var fare = MzwTaxiFare.getInstance().GetTaxiExpectedFare(bUpdate = false)
                Log.d("Sample_App_User", "$fare")
                Toast.makeText(this, "예상 요금 : $fare", Toast.LENGTH_LONG).show()
            }
        }

        //TODO SearchRoute 탐색 결과가 완료가 된 이후 GetRouteDetailData() 호출 해주세요
        get_route_detail_button.setOnClickListener {
            if( mSearchResult == 2) {
                //4. 경로 상세 정보 전달
                var routeDetailData = MzwTaxiFare.getInstance().GetRouteDetailData()

                Log.d("Sample_App_User", "${routeDetailData?.VertexArray}")
                Log.d("Sample_App_User", "${routeDetailData?.DistanceInfoArray}")
                Log.d("Sample_App_User", "${routeDetailData?.TollFareInfoArray}")
                Log.d("Sample_App_User", "${routeDetailData?.Summary}")
            }
        }

        change_setting.setOnClickListener {
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
                arrayListOf(
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 10000,
                        nBasicDist = 2000,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 132,
                        nTimeRate = 31,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    )
                )
            )

            Log.d("Sample_App_User", "예상요금 정보 설정 변 결과 : $isSetTaxiCost")
        }
    }

    override fun searchRouteCallback(nStatus: Int) {
        //TODO SDK 기사와 리턴값이 동일합니다
        mSearchResult = nStatus
        Log.d("Sample_App_User","탐색 결과 : $mSearchResult")
    }
}