package kr.co.telecons.sample_android_user

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import kotlinx.android.synthetic.main.activity_main.*
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mzwtaxifarelib.*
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
        }

        button_search_routes.setOnClickListener {

            MzwTaxiFare.getInstance().searchRouteByOptions(
                context = this,
                request = MzwTaxiFareModel.SearchRequest(
                    options = listOf(MzwTaxiFareModel.SearchOption.RecommandWithTraffic, MzwTaxiFareModel.SearchOption.Shortest, MzwTaxiFareModel.SearchOption.FreeWithTraffic),
                    startX = 126.639127,
                    startY = 37.460647,
                    endX = 127.023821,
                    endY = 37.502082,
                    carType = MzwTaxiFareModel.CarType.small,
                    oilType = MzwTaxiFareModel.OilType.lpg,
                    hipass = MzwTaxiFareModel.Hipass.use,
                    areaCode = MzwTaxiFareModel.AreaCode.cheonan
                ),
                onSearchRouteListener = this
            )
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

    override fun search(error: Throwable) {
        when(error) {
            SearchError.internalServerError -> {
                Log.d("Sample_App_User", "경로 탐색 오류")
            }
            SearchError.deviceNetworkError -> {
                Log.d("Sample_App_User", "스마트폰 인터넷이 연결되어 있지 않음")
            }
            SearchError.sendRouteDataError -> {
                Log.d("Sample_App_User", "파라미터 오류")
            }
            SearchError.receiveRouteDataError -> {
                Log.d("Sample_App_User", "수신 경로 데이터 오류")
            }
            SearchError.closeDestinationError -> {
                Log.d("Sample_App_User", "목적지 까지의 거리가 너무 가깝습니다.")
            }
            SearchError.timeoutError -> {
                Log.d("Sample_App_User", "서버 연결 타임아웃 오류")
            }
        }
    }

    override fun search(response: Map<MzwTaxiFareModel.SearchOption, MzwTaxiFareModel.SearchResponse>) {



        response.keys.forEach {

            Log.d("Sample_App_User", "오홍 ------------------------------------------")
            Log.d("Sample_App_User", "오홍 $it")
            Log.d("Sample_App_User", "오홍 ${response[it]?.totalDistance}")
            Log.d("Sample_App_User", "오홍 ${response[it]?.totalTime}")


        }


    }

    override fun searchRouteCallback(nStatus: Int) {
        //TODO SDK 기사와 리턴값이 동일합니다
        mSearchResult = nStatus
        Log.d("Sample_App_User","탐색 결과 : $mSearchResult")
    }
}