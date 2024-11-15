package kr.co.telecons.sample_android_user

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import com.playmap.sdk.PlayMapPoint
import com.playmap.sdk.PlayMapView
import com.playmap.sdk.shape.PlayMapMarker
import com.playmap.sdk.shape.PlayMapPolyLine
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.mapsdk.PlayMapMarker2
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFareModel
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener


class MainActivity : AppCompatActivity(),
    OnSearchRouteListener,
    MapSDK.OnEnableScrollWithZoomLevelCallback,
    MapSDK.OnDisableScrollWithZoomLevelCallback,
    MapSDK.OnPlayMapInitListener,
    MapSDK.OnZoomLevelChangeListener{
    //    private var tmapView : TMapView? = null
    private var playMapView: PlayMapView? = null
    var markerItem: PlayMapMarker? = null
    var markerItem2: PlayMapMarker2? = null
    var iconVisibility: Boolean = false


    var linkStartMarkerItem: PlayMapMarker? = null
    var linkEndMarkerItem: PlayMapMarker? = null

    var linkPolyLine: PlayMapPolyLine? = null
    var userPolyLine: PlayMapPolyLine? = null

    var testImage: ImageView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. SDK 초기화 및 기본 정보 설정
        var initUserSDK = MzwTaxiFare.getInstance().Initialize(this)
        Log.d("Sample_App_User", "초기화 결과 : $initUserSDK")

        if (initUserSDK == 1) {
            Log.d("jsjung", "1")
            // 2. 예상요금 정보 설정

            /*

             */
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
                arrayListOf(
                    TaxiCostInfo(
                        nTaxiType = 0,
                        nBasicRate = 4000,
                        nBasicDist = 1400,
                        nRatePerDist = 100,
                        nRatePerTime = 100,
                        nMaxSpeed = 15,
                        nCalcDistance = 110,
                        nTimeRate = 30,
                        taxiExchargeRate = arrayListOf(
                            TaxiCostInfo.ExchargeRate(
                                nTime = 0,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 1,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 2,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 3,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 4,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 5,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 6,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 7,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 8,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 9,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 10,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 11,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 12,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 13,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 14,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 15,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 16,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 17,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 18,
                                fComplexRate = 0.2f,
                                fTimeRate = 0.2f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 19,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 20,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 21,
                                fComplexRate = 0f,
                                fTimeRate = 0f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 22,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                            TaxiCostInfo.ExchargeRate(
                                nTime = 23,
                                fComplexRate = 0.62f,
                                fTimeRate = 0.3f
                            ),
                        ),
                        fRangeSurcharge = 0.32f,
                        nCalcType = 0
                    )
                )
            )
            Log.d("Sample_App_User", "예상요금 정보 설정 결과 : $isSetTaxiCost")

            Log.d("jsjung", "2 : $isSetTaxiCost")


            MzwTaxiFare.getInstance().setLogLevel(2)
        }

        val start_scenario_activity = findViewById<Button>(R.id.start_scenario_activity)
        start_scenario_activity.setOnClickListener {
            Intent(this, ScenarioActivity::class.java).apply {
                MapSDK.getInstance().onDestroy()
                
                startActivity(this)
                finish()
            }
        }

        // TODO: 경로 옵션 별 경로 탐색
        val button_search_routes = findViewById<Button>(R.id.button_search_routes)
        button_search_routes.setOnClickListener {

//            MapSDK.getInstance().setCenterPoint(129.038784, 35.113863, true)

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


        var change_marker_visibility = findViewById<Button>(R.id.change_marker_visibility)
        change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        change_marker_visibility.setOnClickListener {
            iconVisibility = !iconVisibility
            MapSDK.getInstance().setIconVisibility(iconVisibility)
            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        }


        var add_marker = findViewById<Button>(R.id.add_marker)
        add_marker.setOnClickListener {
            val bitmap = (AppCompatResources.getDrawable(this, R.drawable.ic_point_img) as BitmapDrawable).bitmap
            MapSDK.getInstance().setIcon(bitmap)
            val playMapPoint = PlayMapPoint(35.8662987, 128.5926972)
            MapSDK.getInstance().setIconLocationPoint(playMapPoint)
            MapSDK.getInstance().setIconVisibility(true)
            iconVisibility = true
            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        }

        add_marker.setOnLongClickListener {
            MapSDK.getInstance().setIcon(null)
            iconVisibility = false
            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
            true
        }

        var add_marker2 = findViewById<Button>(R.id.add_marker2)
        add_marker2.setOnClickListener {
            if(markerItem2 == null) {
                markerItem2 = RippleMarkerSample(this)
            }

            val bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
            markerItem2?.setIcon(bitmap)
            markerItem2?.setPlayMapPoint(playMapView!!.mapCenterPoint)

            if(markerItem2 != null) {
                MapSDK.getInstance().addMarkerItem2("testMarker2", markerItem2!!)
            }
        }

        add_marker2.setOnLongClickListener {
            if(markerItem2 != null) {
                MapSDK.getInstance().removeMarkerItem2("testMarker2")
            }
            true
        }

//        tmapView = TMapView(this)
//        tmapView?.setSKTMapApiKey(resources.getString(R.string.tmap_api_key))

        playMapView = MapSDK.getInstance().playMapView(this@MainActivity)
        registListener()
        playMapView?.let {
            MapSDK.getInstance().setOnMapInitalizeListener(this@MainActivity)
            MapSDK.getInstance().onCreate(it, null) { isInit ->
                if(isInit) {
                    runOnUiThread {
                        it.initMap(35.8662987, 128.5926972, 18)

                        Log.d("Sample_App_User", "initMapView() playMapView= $it")
                        if(it.parent != null) {
                            (it.parent as ViewGroup).removeView(it)
                        }
                        this@MainActivity.findViewById<FrameLayout>(R.id.mapView).addView(it)
                    }
                    Log.d("Sample_App_User", "initMapView()")
                }
            }
        }
    }

    fun registListener() {
        MapSDK.getInstance().setOnEnableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setOnDisableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setOnMapInitalizeListener(this)
        MapSDK.getInstance().setZoomLevelChangeListener(this)
    }

    //eunavi/installs/codesona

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
            polyLine.lineColor = Color.parseColor("#5181ff");
            polyLine.outLineColor = Color.parseColor("#5181ff");
//            polyLine.lineColor = Color.LTGRAY
//            polyLine.outLineColor = Color.LTGRAY
            polyLine.lineAlpha = 1f
            polyLine.lineWidth = 4f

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

            runOnUiThread {
                playMapView!!.setMapBounds(polyLine.linePoint, 1000, 100)
            }

            // 경로 선 Draw.
//            tmapView?.run {
//                this.addTMapPolyLine("route_${searchOption}", polyLine)
//            } ?: run {
//                Log.d("Sample_App_User", "Tmap View가 없음.")
//            }



            // 소통정보를 그리고자 하는 경로 옵션의 Route 정보를 따로 저장해 두기 위함.
            if(searchOption == MzwTaxiFareModel.SearchOption.OPTIMUM) {
                trafficInfoValue = item
            }
        }




        // 시작, 도착 위치에 마커 그리기.
        var startPointX = response[response.keys.first()]?.route?.VertexArray?.first()?.dX
        var startPointY = response[response.keys.first()]?.route?.VertexArray?.first()?.dY

        var startMarker = PlayMapMarker()
        startMarker.mapPoint = PlayMapPoint(startPointY!!, startPointX!!)
        var startIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
        var ss = Bitmap.createScaledBitmap(startIcon, 100, 100, true)

        startMarker.icon = startIcon//ss
        startMarker.position = "bottom"

        MapSDK.getInstance().addMarkerItem("startPoint", startMarker)

        var endPointX = response[response.keys.first()]?.route?.VertexArray?.last()?.dX
        var endPointY = response[response.keys.first()]?.route?.VertexArray?.last()?.dY

        var endMarker = PlayMapMarker()
        endMarker.mapPoint = PlayMapPoint(endPointY!!, endPointX!!)
        var endIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
        var ee = Bitmap.createScaledBitmap(endIcon, 100, 100, true)
        endMarker.icon = ee
        endMarker.position = "bottom"

        MapSDK.getInstance().addMarkerItem("endPoint", endMarker)

        /*
            경로 선을 모두 그린 후에 소통정보를 위에 덧대어 그림.
        */
//        if(trafficInfoValue != null)
//            drawTrafficInfoLine(trafficInfoValue!!)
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
                options = listOf(MzwTaxiFareModel.SearchOption.OPTIMUM/*, MzwTaxiFareModel.SearchOption.SHORTEST_DISTANCE, MzwTaxiFareModel.SearchOption.MINTIME*/),
//                startX = 126.9718732, //시작 좌표(서울역)
//                startY = 37.556074,
//                endX = 126.5660168,   //도착 좌표(영종도 씨사이드파크)
//                endY = 37.4819257,
                startX = 128.590809, //시작 좌표(가산디지털단지역)
                startY = 35.866076,
                endX = 127.110567,   //도착 좌표(영종도 씨사이드파크)
                endY = 36.819010,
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


//                    polyLine.lineColor = Color.GREEN
//                    polyLine.outLineColor = Color.GREEN

                    // polyline color를 지정할 경우
                    polyLine.lineColor = Color.parseColor("#5181ff");
                    polyLine.lineAlpha = 1f;

                    // outline color를 지정할 경우
                    polyLine.outLineColor = Color.parseColor("#5181ff");
                    polyLine.outLineAlpha = 1f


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
            MapSDK.getInstance().addPlayMapPolyLine("traffic_$index", polyLine)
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
//        MapSDK.getInstance().findNearestRoads(LatLon(centerPoint.latitude, centerPoint.longitude)) {
//            it?.run {
//                var carPoint = PlayMapPoint(this.lat, this.lon)
//                drawMarker(carPoint!!, this.angle.toFloat())
//            }
//        }
    }

    override fun onZoomLevelChangeEvent(zoom: Int) {
    }

    fun drawMarker(point: PlayMapPoint, angle: Float) {
//        playMapView?.apply {
//            var pixelPoint = playMapView!!.getPointToPixel(point)
//            testImage?.apply {
//                runOnUiThread {
//                    this.x = pixelPoint.x - (this.width / 2)
//                    this.y = pixelPoint.y - (this.height / 2)
//                }
//            }
//        }

        markerItem?.apply {
            this.mapPoint = point
            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap

            var matrix = Matrix()
            matrix.postRotate(angle)
            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            this.icon = a

            MapSDK.getInstance().removeAllPlayMapPolyLine()
            userPolyLine = null
            userPolyLine = PlayMapPolyLine()
            userPolyLine!!.lineColor = Color.BLACK
            userPolyLine!!.lineWidth = 2f
            userPolyLine!!.outLineColor = Color.TRANSPARENT
            userPolyLine!!.pathEffect = arrayOf(2f, 4f)
            userPolyLine!!.addLinePoint(PlayMapPoint(playMapView?.mapCenterPoint!!.latitude, playMapView?.mapCenterPoint!!.longitude))
            userPolyLine!!.addLinePoint(markerItem!!.mapPoint)

            playMapView!!.addPolyLine("userPolyLine", userPolyLine)


        } ?: apply {
            markerItem = PlayMapMarker()
            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap

            var matrix = Matrix()
            matrix.postRotate(angle)
            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            markerItem?.let {marker ->
                marker.mapPoint = point
                marker.canShowCallout = false
                marker.icon = a
                MapSDK.getInstance().addMarkerItem("testMarker", marker)
            }

            MapSDK.getInstance().removeAllPlayMapPolyLine()
            userPolyLine = null
            userPolyLine = PlayMapPolyLine()
            userPolyLine!!.lineColor = Color.BLACK
            userPolyLine!!.lineWidth = 2f
            userPolyLine!!.outLineColor = Color.TRANSPARENT
            userPolyLine!!.pathEffect = arrayOf(2f, 4f)
            userPolyLine!!.addLinePoint(PlayMapPoint(playMapView?.mapCenterPoint!!.latitude, playMapView?.mapCenterPoint!!.longitude))
            userPolyLine!!.addLinePoint(markerItem!!.mapPoint)



            MapSDK.getInstance().addMarkerItem("testMarker", markerItem!!)

            playMapView!!.addPolyLine("userPolyLine", userPolyLine)

        }
    }

    override fun onMapInitEvent(zoom: Int, point: PlayMapPoint?) {
        Log.d("Sample_App_User", "onMapInitEvent call")

//        MapSDK.getInstance().setMapRotate(true)
//        MapSDK.getInstance().setZoomEnabled(false)
//        MapSDK.getInstance().setPanEnabled(false)
//        MapSDK.getInstance().setZoom(18)
//        MapSDK.getInstance().setCenterPoint(128.5926972, 35.8662987, true)


    }
}
