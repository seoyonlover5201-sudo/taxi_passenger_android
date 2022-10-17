package kr.co.telecons.sample_android_user

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.skt.Tmap.TMapPoint
import com.skt.Tmap.TMapPolyLine
import com.skt.Tmap.TMapView
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Semaphore
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mzwtaxifarelib.*
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener


class MainActivity : AppCompatActivity(),
    OnSearchRouteListener{
    private var tmapView : TMapView? = null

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
                    endX = 127.2454416,
                    endY = 37.6590954,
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



        tmapView = TMapView(this)
        tmapView?.setSKTMapApiKey(resources.getString(R.string.tmap_api_key))
        layouy_map.addView(tmapView)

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
        response.keys.forEach { searchOption ->
            var polyLine = TMapPolyLine()
            // 소통정보
            if(searchOption == MzwTaxiFareModel.SearchOption.RecommandWithTraffic) {
                polyLine.lineColor = Color.BLUE
                polyLine.outLineColor = Color.BLUE
            }else{
                polyLine.lineColor = Color.LTGRAY
                polyLine.outLineColor = Color.DKGRAY
            }

            polyLine.lineWidth = 2F

            var item = response[searchOption]
            item?.route?.VertexArray?.forEach { data ->
                polyLine.addLinePoint(TMapPoint(data.dY, data.dX))
            }

            tmapView?.run {
                this.addTMapPolyLine("route_${searchOption}", polyLine)
            } ?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }



        }
    }

    override fun searchRouteCallback(nStatus: Int) {
    }
}