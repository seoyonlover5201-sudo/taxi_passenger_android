package kr.co.telecons.sample_android_user

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.BitmapDrawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.content.res.AppCompatResources
import com.playmap.sdk.PlayMapPoint
import com.playmap.sdk.PlayMapView
import com.playmap.sdk.shape.PlayMapMarker
import com.playmap.sdk.shape.PlayMapPolyLine
import com.skt.Tmap.TMapPoint
import com.skt.Tmap.TMapPolyLine
import com.skt.Tmap.TMapView
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.mapsdk.PlayMapMarker2
import kr.co.telecons.mapsdk.model.LatLon
import kr.co.telecons.mzwtaxifarelib.*
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener


class MainActivity : AppCompatActivity(), OnSearchRouteListener, MapSDK.OnEnableScrollWithZoomLevelCallback, MapSDK.OnDisableScrollWithZoomLevelCallback{
//    private var tmapView : TMapView? = null
    private var playMapView: PlayMapView? = null
    var markerItem: PlayMapMarker? = null
    var markerItem2: PlayMapMarker2? = null


    var linkStartMarkerItem: PlayMapMarker? = null
    var linkEndMarkerItem: PlayMapMarker? = null

    var linkPolyLine: PlayMapPolyLine? = null
    var userPolyLine: PlayMapPolyLine? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. SDK 초기화 및 기본 정보 설정
        var initUserSDK = MzwTaxiFare.getInstance().Initialize(this)
        Log.d("Sample_App_User", "초기화 결과 : $initUserSDK")

        if (initUserSDK == 1) {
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
        }

        // TODO: 경로 옵션 별 경로 탐색
        val button_search_routes = findViewById<Button>(R.id.button_search_routes)
        button_search_routes.setOnClickListener {
            searchRouteByOptions()
        }
//        button_waypoint_routes.setOnClickListener {
//            searchWaypointByOption()
//        }

        val change_setting = findViewById<Button>(R.id.change_setting)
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
                        taxiExchargeRate = arrayListOf(
                            TaxiCostInfo.ExchargeRate(
                                nTime = 13,
                                fComplexRate = 0.1f,
                                fTimeRate = 0.1f
                            )
                        ),
                        fRangeSurcharge = 0.3f,
                        nCalcType = 0
                    )
                )
            )
            Log.d("Sample_App_User", "예상요금 정보 설정 변 결과 : $isSetTaxiCost")
        }


        var add_marker = findViewById<Button>(R.id.add_marker)
        add_marker.setOnClickListener {
            markerItem = PlayMapMarker()
            val point = playMapView!!.mapCenterPoint
            markerItem?.apply {

                this.mapPoint = point
                this.canShowCallout = false
//            val strId = String.format(getString(R.string.marker_id), mCircleID++)
                MapSDK.getInstance().addMarkerItem("testMarker", this)
            }
        }

        var add_marker2 = findViewById<Button>(R.id.add_marker2)
        add_marker2.setOnClickListener {
            markerItem2 = PlayMapMarker2("커스텀 마커", "id_2")
            val point = playMapView!!.mapCenterPoint
            markerItem2?.apply {
                this.mapPoint = point

                //Maker Title
                this.setTitleSize(20)
                this.setTitleColor("#ffffff")
                this.calloutTitle = "Marker Title"

                //Maker Sub Title
                this.setSubTitleColor("#ffffff")
                this.calloutSubTitle = "Marker Sub Title"

                MapSDK.getInstance().addMarkerItem2("testMarker2", this)
            }

        }

//        tmapView = TMapView(this)
//        tmapView?.setSKTMapApiKey(resources.getString(R.string.tmap_api_key))

        playMapView = MapSDK.getInstance().playMapView(this)
        playMapView?.apply {
            MapSDK.getInstance().onCreate(this, savedInstanceState) {
                Log.d("jsjung", "onCreate Result: $it")
                runOnUiThread {
                    registListener()
                    this.initMap()
                }
            }
        }
        val layouy_map = findViewById<LinearLayout>(R.id.layouy_map)
        layouy_map.addView(playMapView)

    }

    fun registListener() {
        MapSDK.getInstance().setOnEnableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setOnDisableScrollWithZoomLevelListener(this)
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

//            var polyLine = TMapPolyLine()
//            polyLine.lineColor = Color.LTGRAY
//            polyLine.outLineColor = Color.LTGRAY
//            polyLine.lineWidth = 2F
//
//            var item = response[searchOption]
//            Log.d("Sample_App_User"," --------------------------------------------------------")
//            Log.d("Sample_App_User", "search data searchOption: $searchOption")
//            Log.d("Sample_App_User", "search totalTime: ${item?.totalTime} totalDistance: ${item?.totalDistance}")
//            item?.expectedFares?.forEach {
//                Log.d("Sample_App_User", "search data Taxitype: ${it.nTaxiType} fare: ${it.nExpectedFare}")
//            }
//
//            item?.route?.VertexArray?.forEach { data ->
//                polyLine.addLinePoint(TMapPoint(data.dY, data.dX))
//            }
            var polyLine = PlayMapPolyLine()
            polyLine.lineColor = Color.LTGRAY
            polyLine.outLineColor = Color.LTGRAY
            polyLine.lineWidth = 2f

            var item = response[searchOption]
            Log.d("Sample_App_User"," --------------------------------------------------------")
            Log.d("Sample_App_User", "search data searchOption: $searchOption")
            Log.d("Sample_App_User", "search totalTime: ${item?.totalTime} totalDistance: ${item?.totalDistance}")

            item?.expectedFares?.forEach {
                Log.d("Sample_App_User", "search data Taxitype: ${it.nTaxiType} fare: ${it.nExpectedFare}")
            }

            item?.route?.VertexArray?.forEach { data ->
                polyLine.addLinePoint(PlayMapPoint(data.dY, data.dX))
            }

            playMapView?.run {
                this.addPolyLine("route_${searchOption}", polyLine)
            }?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }

            // 경로 선 Draw.
//            tmapView?.run {
//                this.addTMapPolyLine("route_${searchOption}", polyLine)
//            } ?: run {
//                Log.d("Sample_App_User", "Tmap View가 없음.")
//            }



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
//                startX = 126.9718732, //시작 좌표(서울역)
//                startY = 37.556074,
//                endX = 126.5660168,   //도착 좌표(영종도 씨사이드파크)
//                endY = 37.4819257,
                startX = 127.1466733, //시작 좌표(서울역)
                startY = 36.810144,
                endX = 126.5660168,   //도착 좌표(영종도 씨사이드파크)
                endY = 37.4819257,
                waypoint = arrayListOf(),
                carType = MzwTaxiFareModel.CarType.small,
                oilType = MzwTaxiFareModel.OilType.lpg,
                hipass = MzwTaxiFareModel.Hipass.use,
                areaCode = MzwTaxiFareModel.AreaCode.cheonan
            ),
            onSearchRouteListener = this
        )
    }

//    private fun searchWaypointByOption(){
//        MzwTaxiFare.getInstance().searchRouteByOptions(
//            context = this,
//            request = MzwTaxiFareModel.SearchRequest(
//                options = listOf(
//                    MzwTaxiFareModel.SearchOption.RecommandWithTraffic,
//                    MzwTaxiFareModel.SearchOption.Shortest,
//                    MzwTaxiFareModel.SearchOption.MinTimeWithTraffic
//                ),
//                startX = 126.968832,
//                startY = 37.5547845,
//                endX = 127.1478982,
//                endY = 36.8097455,
////                waypoint = arrayListOf(),
//                carType = MzwTaxiFareModel.CarType.small,
//                oilType = MzwTaxiFareModel.OilType.lpg,
//                hipass = MzwTaxiFareModel.Hipass.use,
//                areaCode = MzwTaxiFareModel.AreaCode.cheonan
//            ),
//            onSearchRouteListener = this
//        )
//    }

    /**
     * @author 텔레컨스 정지성. (jsjung@telecons.co.kr)
     * @comment 소통정보 Draw 가이드.
     */
    private fun drawTrafficInfoLine(value: MzwTaxiFareModel.SearchResponse) {
        value.route.TrafficInfoArray.forEachIndexed { index, trafficInfo ->
            val polyLine = PlayMapPolyLine()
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

                else -> {

                }
            }

            // TrafficInfoData의 nStartVertexIndex, nEndVertexIndex를 사용하여 VertexArray의 좌표를 획득 및 소통정보를 Draw 해주세요.
            for (i in trafficInfo.nStartVertexIndex..trafficInfo.nEndVertexIndex) {
                polyLine.addLinePoint(
                    PlayMapPoint(
                        value.route.VertexArray[i].dY,
                        value.route.VertexArray[i].dX
                    )
                )
            }

            playMapView?.run {
                this.addPolyLine("traffic_$index", polyLine)
            } ?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }
        }

//        value.route.TrafficInfoArray.forEachIndexed { index, trafficInfo ->
//            val polyLine = TMapPolyLine()
//            polyLine.lineWidth = 2F
//            when(trafficInfo.nCongestion) {
//                MzwTaxiFareModel.TrafficCongestion.empty -> {       // 정보 없음.
//                    polyLine.lineColor = Color.LTGRAY
//                    polyLine.outLineColor = Color.LTGRAY
//                }
//                MzwTaxiFareModel.TrafficCongestion.smooth -> {      // 원활
//                    polyLine.lineColor = Color.GREEN
//                    polyLine.outLineColor = Color.GREEN
//                }
//                MzwTaxiFareModel.TrafficCongestion.slowly -> {      // 서행
//                    polyLine.lineColor = Color.YELLOW
//                    polyLine.outLineColor = Color.YELLOW
//                }
//                MzwTaxiFareModel.TrafficCongestion.congested -> {   // 혼잡
//                    polyLine.lineColor = Color.RED
//                    polyLine.outLineColor = Color.RED
//                }
//
//                else -> {
//
//                }
//            }
//
//            // TrafficInfoData의 nStartVertexIndex, nEndVertexIndex를 사용하여 VertexArray의 좌표를 획득 및 소통정보를 Draw 해주세요.
//            for (i in trafficInfo.nStartVertexIndex..trafficInfo.nEndVertexIndex) {
//                polyLine.addLinePoint(
//                    TMapPoint(
//                        value.route.VertexArray[i].dY,
//                        value.route.VertexArray[i].dX
//                    )
//                )
//            }
//
//            tmapView?.run {
//                this.addTMapPolyLine("traffic_$index", polyLine)
//            } ?: run {
//                Log.d("Sample_App_User", "Tmap View가 없음.")
//            }
//        }
    }

    override fun onEnableScrollWithZoomLevelEvent(zoom: Float, centerPoint: PlayMapPoint) {


    }

    override fun onDisableScrollWithZoomLevelEvent(zoom: Float, centerPoint: PlayMapPoint) {


        MapSDK.getInstance().findNearestRoads(arrayListOf(LatLon(centerPoint.latitude, centerPoint.longitude)), "vehicle", "shape") {
            it?.result?.apply {
                var carPoint: PlayMapPoint? = null
                this.forEach {
                    // 택시 도착 위치
                    it.geometry.coordinates?.apply {
                        if(this.size >= 2) {
                            var directionInfo = MzwTaxiFare.getInstance().GetUserDirection(
                                dPrevX = this.first()[0],
                                dPrevY = this.first()[1],
                                dNextX = this.last()[0],
                                dNextY = this.last()[1],
                                dUserX = centerPoint.longitude,
                                dUserY = centerPoint.latitude
                            )

                            playMapView?.removeMarkerItem("linkStartMarkerItem")
                            playMapView?.removeMarkerItem("linkEndMarkerItem")

                            linkStartMarkerItem = null
                            linkEndMarkerItem = null

                            linkStartMarkerItem = PlayMapMarker()
                            linkEndMarkerItem = PlayMapMarker()

                            var startBitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.start_point) as BitmapDrawable).bitmap
                            var endBitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.end_point) as BitmapDrawable).bitmap

                            linkStartMarkerItem!!.icon = startBitmap
                            linkEndMarkerItem!!.icon = endBitmap

                            linkStartMarkerItem!!.mapPoint = PlayMapPoint(this.first()[1], this.first()[0])
                            linkEndMarkerItem!!.mapPoint = PlayMapPoint(this.last()[1], this.last()[0])

                            MapSDK.getInstance().addMarkerItem("linkStartMarkerItem", linkStartMarkerItem!!)
                            MapSDK.getInstance().addMarkerItem("linkEndMarkerItem", linkEndMarkerItem!!)

                            directionInfo?.apply {
                                carPoint = PlayMapPoint(it.location.lat, it.location.lng)
                                drawMarker(carPoint!!, this.dTaxiAngle.toFloat())
                            }
                        } else {
                        }
                    }
                    // 링크 선
                    MapSDK.getInstance().removeAllPlayMapPolyLine()
                    linkPolyLine = null
                    linkPolyLine = PlayMapPolyLine()
                    linkPolyLine!!.lineColor = Color.RED
                    linkPolyLine!!.lineWidth = 2f
                    it.geometry.coordinates?.forEach {
                        linkPolyLine!!.addLinePoint(PlayMapPoint(it[1], it[0]))
                    }
                    playMapView!!.addPolyLine("linkPolyLine", linkPolyLine)

                    // 사용자, 차량 사이의 선
                    userPolyLine = null
                    userPolyLine = PlayMapPolyLine()
                    userPolyLine!!.lineColor = Color.BLACK
                    userPolyLine!!.lineWidth = 2f
                    userPolyLine!!.outLineColor = Color.TRANSPARENT
                    userPolyLine!!.pathEffect = arrayOf(2f, 4f)
                    userPolyLine!!.addLinePoint(PlayMapPoint(centerPoint.latitude, centerPoint.longitude))
                    userPolyLine!!.addLinePoint(carPoint!!)

                    playMapView!!.addPolyLine("userPolyLine", userPolyLine)

                }
            }
        }

    }

    fun drawMarker(point: PlayMapPoint, angle: Float) {
        markerItem?.apply {
            this.mapPoint = point
            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap

            var matrix = Matrix()
            matrix.postRotate(angle)
            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            this.icon = a

        } ?: apply {
            markerItem = PlayMapMarker()
            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap

            var matrix = Matrix()
            matrix.postRotate(angle)
            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            markerItem?.apply {
                this.mapPoint = point
                this.canShowCallout = false
                this.icon = a
                MapSDK.getInstance().addMarkerItem("testMarker", this)

            }
        }
    }
}