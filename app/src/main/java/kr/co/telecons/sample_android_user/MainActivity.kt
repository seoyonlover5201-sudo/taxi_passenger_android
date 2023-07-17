package kr.co.telecons.sample_android_user

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.skt.Tmap.TMapPoint
import com.skt.Tmap.TMapPolyLine
import com.skt.Tmap.TMapView
import kotlinx.android.synthetic.main.activity_main.*
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mzwtaxifarelib.*
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.beans.TaxiExcharge
//import kr.co.telecons.mzwtaxifarelib.beans.Waypoint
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
                        nBasicRate = 4800,
                        nBasicDist = 1600,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 131,
                        nTimeRate = 30,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    ),
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 5800,
                        nBasicDist = 1600,
                        nRatePerDist = 120,
                        nRatePerTime = 120,
                        nMaxSpeed = 15,
                        nCalcDistance = 131,
                        nTimeRate = 30,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    ),
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 6700,
                        nBasicDist = 1600,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 131,
                        nTimeRate = 30,
                        fComplexSurcharge = 0.4f,
                        fNightSurcharge = 0.2f,
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    )
                )
            )

            MzwTaxiFare.getInstance().SetTaxiExchargeRate(
                arrayOf(TaxiExcharge.TaxiExchargeRate(
                        nTime = 0,
                        fComplexRate = 0.2f,
                        fTimeRate = 0.2f
                    ),
                    TaxiExcharge.TaxiExchargeRate(
                        nTime = 1,
                        fComplexRate = 0.2f,
                        fTimeRate = 0.2f
                    ),
                    TaxiExcharge.TaxiExchargeRate(
                        nTime = 2,
                        fComplexRate = 0.3f,
                        fTimeRate = 0.3f
                    ),
                    TaxiExcharge.TaxiExchargeRate(
                        nTime = 3,
                        fComplexRate = 0.3f,
                        fTimeRate = 0.3f
                    ),
                    TaxiExcharge.TaxiExchargeRate(
                        nTime = 22,
                        fComplexRate = 0.1f,
                        fTimeRate = 0.1f
                    ),
                    TaxiExcharge.TaxiExchargeRate(
                        nTime = 23,
                        fComplexRate = 0.1f,
                        fTimeRate = 0.1f
                    )
                )
            )

            Log.d("Sample_App_User", "예상요금 정보 설정 결과 : $isSetTaxiCost")
        }

        // TODO: 경로 옵션 별 경로 탐색
        button_search_routes.setOnClickListener {
            searchRouteByOptions()
        }
        button_waypoint_routes.setOnClickListener {
            searchWaypointByOption()
        }

        change_setting.setOnClickListener {
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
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

    // 오류 발생 시 Error정보가 전달 됩니다.
    // 오류 발생 시 search(response:) 메서드는 호출되지 않습니다.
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

    // 경로탐색 성공 시 경로 정보가 전달 됩니다.
    // 경로탐색 성공 시 search(error:) 메서드는 호출되지 않습니다.
    override fun search(response: Map<MzwTaxiFareModel.SearchOption, MzwTaxiFareModel.SearchResponse>) {
        /*
        * 소통 정보 Draw 순서.
        * 1. response에 들어있는 Route의 VertexArray를 사용하여 선을 모두 그려 주세요.
        * 2. 소통정보를 그리고자 하는 response 데이터는 별도로 저장 해 주세요.
        * 3. 선을 모두 그린 후에 소통정보를 위에 덧대어 그려 주세요.
        * - Tmap 소통 정보가 중간중간 비어있는 구간이 간헐적으로 발생하기 때문에 경로 선을 바탕으로 그려주지 않으면 비어있는 구간이 발생할 수 있습니다.
        */
        var trafficInfoValue: MzwTaxiFareModel.SearchResponse? = null

        response.keys.forEach { searchOption ->

            var polyLine = TMapPolyLine()
            polyLine.lineColor = Color.LTGRAY
            polyLine.outLineColor = Color.LTGRAY
            polyLine.lineWidth = 2F

            var item = response[searchOption]

            Log.d("Sample_App_User", "경로 옵션 : $searchOption-----------------------------------")
            Log.d("Sample_App_User", "도착 예상 시간 ${item?.totalTime}, 도착 예상 거리 ${item?.totalDistance}")
            item?.expectedFares?.forEach {
                Log.d("Sample_App_User", "택시 요금 : ${it.nTaxiType}, ${it.nExpectedFare}")
            }

            item?.route?.VertexArray?.forEach { data ->
                polyLine.addLinePoint(TMapPoint(data.dY, data.dX))
            }

            // 경로 선 Draw.
            tmapView?.run {
                this.addTMapPolyLine("route_${searchOption}", polyLine)
            } ?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }

            // 소통정보를 그리고자 하는 경로 옵션의 Route 정보를 따로 저장해 두기 위함.
            if(searchOption == MzwTaxiFareModel.SearchOption.RecommandWithTraffic) {
                trafficInfoValue = item
            }
        }

        /*
            경로 선을 모두 그린 후에 소통정보를 위에 덧대어 그림.
        */
        if(trafficInfoValue != null)
            drawTrafficInfoLine(trafficInfoValue!!)
    }

    override fun searchRouteCallback(nStatus: Int) {
    }

    /**
     * @author 텔레컨스 정지성. (jsjung@telecons.co.kr)
     * @comment 경로옵션 별 호출 API 가이드.
     */
    private fun searchRouteByOptions(){
        MzwTaxiFare.getInstance().searchRouteByOptions(
            context = this,
            request = MzwTaxiFareModel.SearchRequest(
                options = listOf(MzwTaxiFareModel.SearchOption.RecommandWithTraffic, MzwTaxiFareModel.SearchOption.Shortest, MzwTaxiFareModel.SearchOption.MinTimeWithTraffic),
                startX = 126.968832,
                startY = 37.5547845,
                endX = 127.1478982,
                endY = 36.8097455,
//                waypoint = arrayListOf(),
                carType = MzwTaxiFareModel.CarType.small,
                oilType = MzwTaxiFareModel.OilType.lpg,
                hipass = MzwTaxiFareModel.Hipass.use,
                areaCode = MzwTaxiFareModel.AreaCode.cheonan
            ),
            onSearchRouteListener = this
        )
    }

    private fun searchWaypointByOption(){
        MzwTaxiFare.getInstance().searchRouteByOptions(
            context = this,
            request = MzwTaxiFareModel.SearchRequest(
                options = listOf(
                    MzwTaxiFareModel.SearchOption.RecommandWithTraffic,
                    MzwTaxiFareModel.SearchOption.Shortest,
                    MzwTaxiFareModel.SearchOption.MinTimeWithTraffic
                ),
                startX = 126.968832,
                startY = 37.5547845,
                endX = 127.1478982,
                endY = 36.8097455,
//                waypoint = arrayListOf(
//                    Waypoint(
//                        dWaypointX = 126.889508333,
//                        dWaypointY = 37.4659944444,
//                        szWaypointName = "경유지1"
//                    ),
//                    Waypoint(
//                        dWaypointX = 126.8818359375,
//                        dWaypointY = 37.479183197021484,
//                        szWaypointName = "경유지2"
//                    )
//                ),
                carType = MzwTaxiFareModel.CarType.small,
                oilType = MzwTaxiFareModel.OilType.lpg,
                hipass = MzwTaxiFareModel.Hipass.use,
                areaCode = MzwTaxiFareModel.AreaCode.cheonan
            ),
            onSearchRouteListener = this
        )
    }

    /**
     * @author 텔레컨스 정지성. (jsjung@telecons.co.kr)
     * @comment 소통정보 Draw 가이드.
     */
    private fun drawTrafficInfoLine(value: MzwTaxiFareModel.SearchResponse) {
        value.route.TrafficInfoArray.forEachIndexed { index, trafficInfo ->
            val polyLine = TMapPolyLine()
            polyLine.lineWidth = 2F
            when(trafficInfo.nCongestion) {
                MzwTaxiFareModel.TrafficCongestion.empty -> {       // 정보 없음.
                    polyLine.lineColor = Color.LTGRAY
                    polyLine.outLineColor = Color.LTGRAY
                }
                MzwTaxiFareModel.TrafficCongestion.smooth -> {      // 원활
                    polyLine.lineColor = Color.GREEN
                    polyLine.outLineColor = Color.GREEN
                }
                MzwTaxiFareModel.TrafficCongestion.slowly -> {      // 서행
                    polyLine.lineColor = Color.YELLOW
                    polyLine.outLineColor = Color.YELLOW
                }
                MzwTaxiFareModel.TrafficCongestion.congested -> {   // 혼잡
                    polyLine.lineColor = Color.RED
                    polyLine.outLineColor = Color.RED
                }
            }

            // TrafficInfoData의 nStartVertexIndex, nEndVertexIndex를 사용하여 VertexArray의 좌표를 획득 및 소통정보를 Draw 해주세요.
            for (i in trafficInfo.nStartVertexIndex..trafficInfo.nEndVertexIndex) {
                polyLine.addLinePoint(
                    TMapPoint(
                        value.route.VertexArray[i].dY,
                        value.route.VertexArray[i].dX
                    )
                )
            }

            tmapView?.run {
                this.addTMapPolyLine("traffic_$index", polyLine)
            } ?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }
        }
    }
}