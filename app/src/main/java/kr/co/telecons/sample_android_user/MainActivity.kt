package kr.co.telecons.sample_android_user

import android.animation.TypeEvaluator
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.size
import com.mapbox.core.utils.MapboxUtils
import com.mapbox.geojson.Feature
import com.mapbox.geojson.FeatureCollection
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.maps.CameraBoundsOptions
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.CoordinateBounds
import com.mapbox.maps.MapLoadingErrorCallback
import com.mapbox.maps.Style
import com.mapbox.maps.TransitionOptions
import com.mapbox.maps.coroutine.mapLoadedEvents
import com.mapbox.maps.coroutine.mapLoadingErrorEvents
import com.mapbox.maps.coroutine.renderFrameStartedEvents
import com.mapbox.maps.extension.style.layers.addLayer
import com.mapbox.maps.extension.style.layers.generated.FillLayer
import com.mapbox.maps.extension.style.layers.generated.RasterLayer
import com.mapbox.maps.extension.style.layers.generated.SymbolLayer
import com.mapbox.maps.extension.style.layers.getLayer
import com.mapbox.maps.extension.style.layers.getLayerAs
import com.mapbox.maps.extension.style.layers.properties.generated.Visibility
import com.mapbox.maps.extension.style.sources.addSource
import com.mapbox.maps.extension.style.sources.generated.GeoJsonSource
import com.mapbox.maps.extension.style.sources.generated.geoJsonSource
import com.mapbox.maps.extension.style.sources.getSource
import com.mapbox.maps.extension.style.sources.getSourceAs
import com.mapbox.maps.extension.style.style
import com.mapbox.maps.extension.style.types.StyleTransition
import com.mapbox.maps.plugin.annotation.AnnotationConfig
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.attribution.attribution
import com.mapbox.maps.plugin.delegates.listeners.OnMapLoadErrorListener
import com.mapbox.maps.plugin.overlay.mapboxOverlay
import com.mapbox.maps.plugin.viewport.viewport
import com.mapbox.maps.renderer.RendererError
import com.mapbox.maps.renderer.RendererSetupErrorListener
import com.routo.mapsdk.RoutoMap
import com.routo.mapsdk.RoutoStyle
import com.routo.mapsdk.extension.RoutoAuthentication
import com.routo.mapsdk.extension.RoutoMapUtil
import com.routo.mapsdk.extension.RoutoUtils
import com.routo.mapsdk.network.RoutoRestApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mapsdk.MapComponents.MzwMapMarker
import kr.co.telecons.mapsdk.MapComponents.MzwMapPoint
import kr.co.telecons.mapsdk.MapComponents.MzwMapPolyLine
import kr.co.telecons.mapsdk.MapComponents.MzwMapView
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.mapsdk.PlayMapMarker2
import kr.co.telecons.mapsdk.model.LatLon
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFareModel
import kr.co.telecons.mzwtaxifarelib.beans.TaxiCostInfo
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener
import kr.co.telecons.sample_android_user.ScenarioActivity.Companion.TELECONS_LATITUDE
import kr.co.telecons.sample_android_user.ScenarioActivity.Companion.TELECONS_LONGITUDE
import org.json.JSONObject

class MainActivity : AppCompatActivity(),
    OnSearchRouteListener,
    MapSDK.OnEnableScrollWithZoomLevelCallback,
    MapSDK.OnDisableScrollWithZoomLevelCallback,
    RendererSetupErrorListener,
    //    MapSDK.OnPlayMapInitListener,
    MapSDK.OnZoomLevelChangeListener {
    private var mzwMapView: MzwMapView? = null
//    private var routoMapView: RoutoMap? = null

    //    private var markerItem: PlayMapMarker? = null
    private var markerItem2: PlayMapMarker2? = null
    private var iconVisibility: Boolean = false

    //    private var userPolyLine: PlayMapPolyLine? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        MapSDK.getInstance().setMapGlobalListener(object : MapGlobalListener {
            override fun needAuthentication() {
                Log.d("test", "needAuthentication")
            }
        })
        // 1. SDK 초기화 및 기본 정보 설정
        val initUserSDK = MzwTaxiFare.getInstance().Initialize(this)
        Log.d("Sample_App_User", "초기화 결과 : $initUserSDK")

        if (initUserSDK == 1) {
            Log.d("jsjung", "1")
            // 2. 예상요금 정보 설정
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
                this,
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

        initMapView()
    }
//    setStyleCustomRasterSourceTileData
//    private fun initMapView() {
//        runOnUiThread {
////            mzwMapView = MapSDK.getInstance().mzwMapView(this)
//            Log.d("hsn", "mapView: ${mzwMapView}, context: ${mzwMapView?.context}")
//            val zoomLevel = 16
////            mzwMapView?.apply {
//                Log.d("jsjung", "start..")
////                MapSDK.getInstance().setOnMapInitalizeListener(this@MainActivity)
//                MapSDK.getInstance().onCreate(this.mzwMapView, this@MainActivity) { isSuccess ->
//
//                    if(isSuccess) {
//                        runOnUiThread {
//                            mzwMapView = MapSDK.getInstance().mzwMapView(this@MainActivity)
//                            Log.d("jsjung", "success")
////                            mzwMapView?.mapboxOverlay?.cleanup()
////                            mzwMapView?.mapboxOverlay?.initialize()
////                            initMap(TELECONS_LATITUDE, TELECONS_LONGITUDE, zoomLevel)
////                            this.onDestroy()
////                            this.onStart()
//                            Log.d("hsn", "cleanUp, mapView: ${mzwMapView}")
//                            this@MainActivity.findViewById<FrameLayout>(R.id.mapView).addView(mzwMapView)
//                        }
//                    }
//                }
////            }
//        }
//    }
//
    val BOUND_CORNER_NW: LatLon = LatLon(42.6097, 124.3488)
    val BOUND_CORNER_SE: LatLon = LatLon(33.1071, 131.8943)
//    val RESTRICTED_BOUNDS_AREA = LatLon(BOUND_CORNER_NW, BOUND_CORNER_SE)

    private fun showBoundsArea(var1: Style) {
        val var10003: ArrayList<Point> = arrayListOf()

        var10003.add(
            Point.fromLngLat(
                124.3488,
                42.6097
            )
        )
        var10003.add(
            Point.fromLngLat(
                131.8943,
                42.6097
            )
        )
        var10003.add(
            Point.fromLngLat(
                131.8943,
                33.1071
            )
        )
        var10003.add(
            Point.fromLngLat(
                124.3488,
                33.1071
            )
        )
        var10003.add(
            Point.fromLngLat(
                124.3488,
                42.6097
            )
        )
        val list = ArrayList<MutableList<Point>>()
        list.add(var10003)
//
        val polygon = Polygon.fromLngLats(list)
        Log.d("hsn", "polygon: ${polygon.coordinates()}")
        val polygonFeature = Feature.fromGeometry(polygon)
        Log.d("hsn", "polygonFeature: ${polygonFeature.geometry()}")
        val builder = GeoJsonSource.Builder("bound_source_id")
        builder.featureCollection(FeatureCollection.fromFeature(polygonFeature))
        val source = builder.build()
        val jsonSource = geoJsonSource("bound_source_id")
        Log.d("hsn", "jsonFeature: ${polygonFeature.toJson()}")
        jsonSource.data(polygonFeature.toJson())
        PolygonAnnotationManager
        var1.addSource(jsonSource)
        Log.d("hsn", "source: ${jsonSource.data}")

        val fillLayer = FillLayer("bound_layer_id", "bound_source_id")
        fillLayer.fillColor(0)
        fillLayer.fillOpacity(0.1)
        Log.d("hsn", "add fillLayer ${fillLayer}, ${Color.TRANSPARENT}")
        var1.addLayer(fillLayer)

        this.mzwMapView?.mapboxMap?.getStyle {
            val boundLayer = it.getLayer("bound_layer_id") as? FillLayer
            if (boundLayer != null) {
                Log.d("hsn", "boundLayer sourceId: ${boundLayer.sourceId}")

                val boundSource = it.getSource(boundLayer.sourceId)
                Log.d("hsn", "boundSource: ${boundSource}")
//                boundLayer.sourceLayer?.let { layer ->
//                    Log.d("hsn", "layer: ${layer}")
//                    val boundSource = it.getSource(layer)
//                     Log.d("hsn", "boundSource: ${boundSource}")
//                }
            }
        }
    }

//    private fun setPreTile(var1: String) {
//        if (this.getChildAt(0).getTag() != null && this.getChildAt(0).getTag()
//                .equals(this.resources.getString(string.background))
//        ) {
//            this.removeView(this.getChildAt(0))
//        }
//
//        val var2: View
//        var2 = View()
//        val var10000 = var2
//        var2.< init >
//        (this.mContext)
//        var10000.tag = this.resources.getString(string.background)
//        if ("BLACK" == var1) {
//            if (this.mPreTileBlackBitmap.getBitmap() == null) {
//                var2.setBackgroundColor(
//                    ContextCompat.getColor(
//                        this.mContext,
//                        color.background_default_black
//                    )
//                )
//            } else {
//                var2.background = this.mPreTileBlackBitmap
//            }
//        } else if (this.mPreTileBitmap.getBitmap() == null) {
//            var2.setBackgroundColor(
//                ContextCompat.getColor(
//                    this.mContext,
//                    color.background_default_milk
//                )
//            )
//        } else {
//            var2.background = this.mPreTileBitmap
//        }
//
//        this.addView(var2, 0)
//    }

    private fun setMapInitEvents() {
        RoutoRestApi().initMetaDataURL { metaDataUrl ->
            Log.d("hsn", "metaDataUrl: ${metaDataUrl}")
            val metaData = JSONObject(metaDataUrl)
            val theme = metaData.getJSONArray("theme")
            var imageTileUrl = RoutoStyle.ROUTO_LIGHT
            for (i in 0 until theme.length()) {
                val jsonObject = theme.getJSONObject(i)
                Log.d("hsn", "index: ${i}, jsonObject: ${jsonObject}")
                if (jsonObject.getString("theme").equals("Roadmap_Image_Basic")) {
                    Log.d("hsn", "Roadmap_Image_Basic: ${jsonObject}")
                    imageTileUrl = jsonObject.getString("imageTileUrl")
                }
            }
            Log.d("hsn", "imageTileUrl: ${imageTileUrl}")

            val mapInitUrlImage = this.applicationContext.getString(com.mapbox.maps.R.string.map_init_url_image)
                .replaceFirst("%s", "imagelayer")
                .replaceFirst("%s", imageTileUrl)
            val jsonImage = JSONObject(mapInitUrlImage)
            Log.d("hsn", "jsonImage: ${jsonImage}")
            val jsonSource = jsonImage.getJSONObject("sources")
            Log.d("hsn", "jsonSource: ${jsonSource}")
            jsonSource.keys().forEach {
                if (it != "imagelayer") {
                    jsonImage.getJSONObject("sources").remove(it)
                    Log.d("hsn", "jsonImage: ${jsonImage}")
                }
            }

            runOnUiThread {
                // url 확인.
                Log.d("hsn", "jsonImage.toString(): ${jsonImage.toString()}")
//                val mapInitOptions = MapInitOptions(this, styleUri = jsonImage.toString())
//                val mapView = RoutoMap(this, mapInitOptions)
//                mzwMapView.loadStyle()

                mzwMapView?.loadStyle(jsonImage.toString()) {
                    val layer = RasterLayer("imagelayer", "imagelayer")
                    it.addLayer(layer)
                    this@MainActivity.findViewById<FrameLayout>(R.id.mapView)
                        .addView(mzwMapView)

                    Log.d("hsn", "mzwMapView?.mapboxMap?.getBounds(): ${mzwMapView?.mapboxMap?.getBounds()}")
                }
            }

//            Log.d("hsn", "jsonImage: ${jsonImage}")
//            Log.d("hsn", "jsonImage.asJsonObject: ${jsonImage.asJsonObject}")
            // mapInit시 이미지레이어 추가 방식으로 Map을 Init하는 방법
//            val mapInitOptions = MapInitOptions(this, styleUri = "\"{\\\"sources\\\": { \\\"imagelayer\\\": { \\\"type\\\": \\\"raster\\\", \\\"tileSize\\\": 256, \\\"bounds\\\": [ 113.188788, 28.8062, 146.008117, 52.763306 ],\\\"maxzoom\\\": 19, \\\"minzoom\\\": 6, \\\"tiles\\\": [\\\"https://tiles.routo.com/tile/roadmap_image_basic/v1/{z}/{x}/{y}.webp\\\"]}}}\"")
//            val mapView = RoutoMap(this, mapInitOptions)

//            Log.d("hsn", "Gson().toJson(mapInitUrlImage): ${}")

//            Log.d("hsn", "mapview: ${mzwMapView}, mapboxMap: ${mzwMapView?.mapboxMap}")
//            val mapInitUrl =
//                "{\"sources\": { \"imagelayer\": { \"type\": \"raster\", \"tileSize\": 256, \"bounds\": [ 113.188788, 28.8062, 146.008117, 52.763306 ],\"maxzoom\": 19, \"minzoom\": 6, \"tiles\": [\"https://tiles.routo.com/tile/roadmap_image_basic/v1/{z}/{x}/{y}.webp\"]}}}"
//            Log.d("hsn", "before loadStyle mapview: ${mzwMapView}, mapboxMap: ${mzwMapView?.mapboxMap?.cameraState?.center}")
//            mzwMapView?.loadStyle(mapInitUrl) {
//                Log.d("hsn", "loadStyle mapview: ${mzwMapView}, mapboxMap: ${mzwMapView?.mapboxMap?.cameraState?.center}")
//            }
//            mzwMapView?.loadStyle(mapInitUrl) {
//                Log.d("hsn", "loadStyle: ${it}, styleLayers: ${it.styleLayers}, sources: ${it.styleSources}")
//                val layer = RasterLayer("imagelayer", "imagelayer")
//                it.addLayer(layer)
//                /*LatLon()*/
//                val cameraBuilder = CameraOptions.Builder()
//                cameraBuilder.center(Point.fromLngLat(TELECONS_LONGITUDE, TELECONS_LATITUDE))
//                cameraBuilder.zoom(19.0)
//                val option = cameraBuilder.build()
//                this@MainActivity.mzwMapView?.mapboxMap?.setCamera(option)
//            }
        }
    }



    private fun initMapView() {
        val zoomLevel = 16
        runOnUiThread {
//            mzwMapView = MapSDK.getInstance().mzwMapView(this)
            val zoomLevel = 16
            mzwMapView?.apply {
                mzwMapView = MapSDK.getInstance().mzwMapView(this)

                Log.d("jsjung", "start..")
                MapSDK.getInstance().setOnMapInitalizeListener(this@MainActivity)
                MapSDK.getInstance().onCreate(this, null) { isSuccess ->
                    if(isSuccess) {
                        runOnUiThread {
                            Log.d("jsjung", "success")
                            initMap(TELECONS_LATITUDE, TELECONS_LONGITUDE, zoomLevel)
                            this@MainActivity.findViewById<FrameLayout>(R.id.mapView).addView(mzwMapView)
                        }
                    }
                }
            }
        }
    }

    private fun initWidgets() {
        val start_scenario_activity = findViewById<Button>(R.id.start_scenario_activity)
        start_scenario_activity.setOnClickListener {
            Intent(this, ScenarioActivity::class.java).apply {
                // Intent로 데이터 전달 가능.
//                MapSDK.getInstance().onDestroy()
                Log.d("hsn", "go to scenario activity, intent: ${this}")
                startActivity(this)
                finish()
            }
        }

        // TODO: 경로 옵션 별 경로 탐색
        val button_search_routes = findViewById<Button>(R.id.button_search_routes)
        button_search_routes.setOnClickListener {
            Log.d("hsn", "searchRouteByOptions")
//            MapSDK.getInstance().setCenterPoint(129.038784, 35.113863, true)

            searchRouteByOptions()
        }

        val change_setting = findViewById<Button>(R.id.change_setting)
        change_setting.setOnClickListener {
            var isSetTaxiCost = MzwTaxiFare.getInstance().SetTaxiCostInfo(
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
                                nTime = 13,
                                fComplexRate = 0.1f,
                                fTimeRate = 0.1f
                            )
                        ),
                        fRangeSurcharge = 0.32f,
                        nCalcType = 0
                    )
                )
            )
            Log.d("Sample_App_User", "예상요금 정보 설정 변 결과 : $isSetTaxiCost")
        }


        val change_marker_visibility = findViewById<Button>(R.id.change_marker_visibility)
        change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        change_marker_visibility.setOnClickListener {
            iconVisibility = !iconVisibility
            MapSDK.getInstance().setIconVisibility(iconVisibility)
            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        }


        val add_marker = findViewById<Button>(R.id.add_marker)
        add_marker.setOnClickListener {
//            val bitmap = (AppCompatResources.getDrawable(this, R.drawable.ic_point_img) as BitmapDrawable).bitmap
//            MapSDK.getInstance().setIcon(bitmap)
//            val mzwMapPoint = MzwMapPoint(TELECONS_LATITUDE, TELECONS_LONGITUDE)
//            MapSDK.getInstance().setIconLocationPoint(mzwMapPoint)
//            MapSDK.getInstance().setIconVisibility(true)
//            iconVisibility = true
//            Log.d("hsn", "try subscribeMapLoadingError")
//            mzwMapView?.mapboxMap?.subscribeMapLoadingError {
//                Log.d("hsn", "subscribeMapLoadingError: ${it}")
//            }
//
//            mzwMapView?.mapboxMap?.subscribeMapLoaded {
//                Log.d("hsn", "subscribeMapLoadingError: ${it}")
//            }

            Log.d("hsn", "add_marker clicked")
            mzwMapView?.addRendererSetupErrorListener {
                Log.d("hsn", "addRendererSetupErrorListener: ${it}")
            }

            mzwMapView?.mapboxMap?.subscribeRenderFrameFinished {
                Log.d("hsn", "subscribeRenderFrameFinished: ${it}")
            }

            mzwMapView?.addRendererSetupErrorListener(this@MainActivity)
            mzwMapView?.mapboxMap?.subscribeRenderFrameStarted {
                Log.d("hsn", "subscribeRenderFrameStarted, ${it}")
            }
            mzwMapView?.mapboxMap?.subscribeMapLoaded {
                Log.d("hsn", "subscribeMapLoaded ${it}")
            }
            mzwMapView?.mapboxMap?.subscribeMapLoadingError {
                Log.d("hsn","subscribeMapLoadingError ${it}")
            }
            mzwMapView?.mapboxMap?.subscribeMapLoaded {
                Log.d("hsn", "subscribeMapLoaded: ${it}")
            }

            mzwMapView?.mapboxMap?.subscribeMapIdle {
                Log.d("hsn", "subscribeMapIdle: ${it}")
            }

            val point = Point.fromLngLat(TELECONS_LONGITUDE, TELECONS_LATITUDE)
            val padding = this.mzwMapView?.mapboxMap?.cameraState?.padding
            mzwMapView?.updateCameraCenter(point, 300, padding)

            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
        }

        add_marker.setOnLongClickListener {
            MapSDK.getInstance().setIcon(null)
            iconVisibility = false
            change_marker_visibility.text = if(iconVisibility) { "위치 마커 숨기기" } else { "위치 마커 표출" }
            true
        }

        val add_marker2 = findViewById<Button>(R.id.add_marker2)
        add_marker2.setOnClickListener {
//            if(markerItem2 == null) {
//                markerItem2 = RippleMarkerSample(this)
//            }
//
//            val bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
//            markerItem2?.setIcon(bitmap)
//            Log.d("hsn", "mapCenter: ${mzwMapView?.mapCenterPoint?.latitude}, ${mzwMapView?.mapCenterPoint?.longitude}")
//            markerItem2?.setMzwMapPoint(mzwMapView!!.mapCenterPoint)
//
//            if(markerItem2 != null) {
//                MapSDK.getInstance().addMarkerItem2("testMarker2", markerItem2!!)
//            }

            var markerItem2 = PlayMapMarker2("커스텀 마커", "id_2")
//            val point = playMapView!!.mapCenterPoint
            val point = mzwMapView?.mapCenterPoint
            markerItem2?.apply {
//                this.mapPoint = point
//
//                //Maker Title
//                this.setTitleSize(20)
//                this.setTitleColor("#ffffff")
//                this.calloutTitle = "Marker Title"
//
//                //Maker Sub Title
//                this.setSubTitleColor("#ffffff")
//                this.calloutSubTitle = "Marker Sub Title"
//                this.mzwMapPoint = point
                this.callou
                MapSDK.getInstance().addMarkerItem2("testMarker2", this)
            }

        add_marker2.setOnLongClickListener {
            if (markerItem2 != null) {
                MapSDK.getInstance().removeMarkerItem2("testMarker2")
            }
            true
        }
    }

    private fun registListener() {
        MapSDK.getInstance().setOnEnableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setOnDisableScrollWithZoomLevelListener(this)
//        MapSDK.getInstance().setOnMapInitalizeListener(this) // 추가 필요.
        MapSDK.getInstance().setZoomLevelChangeListener(this)
    }

    //eunavi/installs/codesona

    // 오류 발생 시 Error정보가 전달 됩니다.
    // 오류 발생 시 search(response:) 메서드는 호출되지 않습니다.
    override fun search(error: Throwable) {
        when (error) {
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
//            val polyLine = PlayMapPolyLine()
//            polyLine.lineColor = Color.parseColor("#5181ff");
//            polyLine.outLineColor = Color.parseColor("#5181ff");
////            polyLine.lineColor = Color.LTGRAY
////            polyLine.outLineColor = Color.LTGRAY
//            polyLine.lineAlpha = 1f
//            polyLine.lineWidth = 4f
//
//            val item = response[searchOption]
//            Log.d("Sample_App_User", " --------------------------------------------------------")
//            Log.d("Sample_App_User", "search data searchOption: $searchOption")
//            Log.d("Sample_App_User", "search totalTime: ${item?.totalTime} totalDistance: ${item?.totalDistance}")
//
//            item?.expectedFares?.forEach {
//                Log.d("Sample_App_User", "search data Taxitype: ${it.nTaxiType} fare: ${it.nExpectedFare}")
//            }
//
//            item?.route?.VertexArray?.forEach { data ->
//                polyLine.addLinePoint(PlayMapPoint(data.dY, data.dX))
//            }
//
//            playMapView?.run {
//                this.addPolyLine("route_${searchOption}", polyLine)
//            }?: run {
//                Log.d("Sample_App_User", "Tmap View가 없음.")
//            }

            val polyLine = MzwMapPolyLine()
            polyLine.lineColor = Color.parseColor("#5181ff")
            polyLine.outLineColor = Color.parseColor("#5181ff")
            polyLine.lineAlpha = 1f
            polyLine.lineWidth = 4f
            val item = response[searchOption]
            item?.route?.VertexArray?.forEach { data ->
                polyLine.addLinePoint(MzwMapPoint(data.dY, data.dX))
            }

            mzwMapView?.run {
                this.addPolyLine("route_${searchOption}", polyLine)
            }?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }

            runOnUiThread {
                mzwMapView!!.setMapBounds(polyLine.linePoint, 1000, 100)
//                playMapView!!.setMapBounds(polyLine.linePoint, 1000, 100)
            }

            // 경로 선 Draw.
//            tmapView?.run {
//                this.addTMapPolyLine("route_${searchOption}", polyLine)
//            } ?: run {
//                Log.d("Sample_App_User", "Tmap View가 없음.")
//            }


            // 소통정보를 그리고자 하는 경로 옵션의 Route 정보를 따로 저장해 두기 위함.
            if (searchOption == MzwTaxiFareModel.SearchOption.OPTIMUM) {
                trafficInfoValue = item
            }
        }

        // Marker Test
        mzwMapView?.apply {
            Log.d("hsn", "try Add Marker")
            // longitude
            val startPointX = response[response.keys.first()]?.route?.VertexArray?.first()?.dX
            // latitude
            val startPointY = response[response.keys.first()]?.route?.VertexArray?.first()?.dY
            // todo
            Log.d("hsn", "startPointX: ${startPointX}, startPointY: ${startPointY}")
            val marker = MzwMapMarker()
            val startIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap

            marker.icon = startIcon
            marker.mapPoint = MzwMapPoint(startPointY!!, startPointX!!)
            marker.position = "bottom"
            this.addMarkerItem(marker.id, marker)

            val endPointX = response[response.keys.first()]?.route?.VertexArray?.last()?.dX
            val endPointY = response[response.keys.first()]?.route?.VertexArray?.last()?.dY
            val endMarker = MzwMapMarker()
            val endIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
            endMarker.mapPoint = MzwMapPoint(endPointY!!, endPointX!!)
            endMarker.position = "bottom"

            val ee = Bitmap.createScaledBitmap(endIcon, 100, 100, true)
            endMarker.icon = ee

            runOnUiThread {
                this.addMarkerItem(endMarker.id, endMarker)
            }
        }

//        val startPointX = response[response.keys.first()]?.route?.VertexArray?.first()?.dX
//        val startPointY = response[response.keys.first()]?.route?.VertexArray?.first()?.dY
////        MapSDK.getInstance().addCustomMarker(id = , markerItem = )
////        val startMarker = PlayMapMarker()
//        startMarker.mapPoint = PlayMapPoint(startPointY!!, startPointX!!)
//        val startIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
//
//        startMarker.icon = startIcon//ss
//        startMarker.position = "bottom"
//
//        MapSDK.getInstance().addMarkerItem("startPoint", startMarker)
//
//        val endPointX = response[response.keys.first()]?.route?.VertexArray?.last()?.dX
//        val endPointY = response[response.keys.first()]?.route?.VertexArray?.last()?.dY
//
//        val endMarker = PlayMapMarker()
//        endMarker.mapPoint = PlayMapPoint(endPointY!!, endPointX!!)
//        val endIcon = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
//        val ee = Bitmap.createScaledBitmap(endIcon, 100, 100, true)
//        endMarker.icon = ee
//        endMarker.position = "bottom"
//
//        MapSDK.getInstance().addMarkerItem("endPoint", endMarker)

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
    private fun searchRouteByOptions() {
        MzwTaxiFare.getInstance().searchRouteByOptions(
            context = this,
            request = MzwTaxiFareModel.SearchRequest(
                options = listOf(MzwTaxiFareModel.SearchOption.OPTIMUM/*, MzwTaxiFareModel.SearchOption.SHORTEST_DISTANCE, MzwTaxiFareModel.SearchOption.MINTIME*/),
//                startX = 126.9718732, //시작 좌표(서울역)
//                startY = 37.556074,
//                endX = 126.5660168,   //도착 좌표(영종도 씨사이드파크)
//                endY = 37.4819257,
                startX = 127.114705, //시작 좌표(가산디지털단지역)
                startY = 36.795736,
                endX = 126.933483,   //도착 좌표(영종도 씨사이드파크)
                endY = 36.773658,
                carType = MzwTaxiFareModel.CarType.small,
                oilType = MzwTaxiFareModel.OilType.lpg,
                hipass = MzwTaxiFareModel.Hipass.use,
                areaCode = MzwTaxiFareModel.AreaCode.cheonan,
                expectedFareType = ExpectedFareType.NONE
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
//        value.route.TrafficInfoArray.forEachIndexed { index, trafficInfo ->
//            val polyLine = PlayMapPolyLine()
//            polyLine.lineWidth = 2F
//            when(trafficInfo.nCongestion) {
//                MzwTaxiFareModel.TrafficCongestion.empty -> {       // 정보 없음.
//                    polyLine.lineColor = Color.LTGRAY
//                    polyLine.outLineColor = Color.LTGRAY
//                }
//                MzwTaxiFareModel.TrafficCongestion.smooth -> {      // 원활
//
//
////                    polyLine.lineColor = Color.GREEN
////                    polyLine.outLineColor = Color.GREEN
//
//                    // polyline color를 지정할 경우
//                    polyLine.lineColor = Color.parseColor("#5181ff");
//                    polyLine.lineAlpha = 1f;
//
//                    // outline color를 지정할 경우
//                    polyLine.outLineColor = Color.parseColor("#5181ff");
//                    polyLine.outLineAlpha = 1f
//
//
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
//                    PlayMapPoint(
//                        value.route.VertexArray[i].dY,
//                        value.route.VertexArray[i].dX
//                    )
//                )
//            }
//            MapSDK.getInstance().addPlayMapPolyLine("traffic_$index", polyLine)
//        }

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

    override fun onEnableScrollWithZoomLevelEvent(zoom: Float, centerPoint: MzwMapPoint) {
//        Log.d("hsn", "onEnableScrollWithZoomLevelEvent")
    }

    override fun onDisableScrollWithZoomLevelEvent(zoom: Float, centerPoint: MzwMapPoint) {
        Log.d("hsn", "onDisableScrollWithZoomLevelEvent")
//        MapSDK.getInstance()
//            .findNearestRoads(LatLon(centerPoint.latitude(), centerPoint.longitude())) {
//                it?.run {
//                    // drawMarker 필요.
//                }
//            }
    }

    override fun onZoomLevelChangeEvent(zoom: Int) {
        Log.d("hsn", "onZoomLevelChangeEvent, zoom: ${zoom}")
    }

    override fun onError(error: RendererError) {
        Log.d("hsn", "onError: ${error}")
    }

    // Marker 추가 반영 필요.
//    fun drawMarker(point: PlayMapPoint, angle: Float) {
//        markerItem?.apply {
//            this.mapPoint = point
//            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap
//
//            var matrix = Matrix()
//            matrix.postRotate(angle)
//            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
//            this.icon = a
//
//            MapSDK.getInstance().removeAllPlayMapPolyLine()
//            userPolyLine = null
//            userPolyLine = PlayMapPolyLine()
//            userPolyLine!!.lineColor = Color.BLACK
//            userPolyLine!!.lineWidth = 2f
//            userPolyLine!!.outLineColor = Color.TRANSPARENT
//            userPolyLine!!.pathEffect = arrayOf(2f, 4f)
//            userPolyLine!!.addLinePoint(PlayMapPoint(playMapView?.mapCenterPoint!!.latitude, playMapView?.mapCenterPoint!!.longitude))
//            userPolyLine!!.addLinePoint(markerItem!!.mapPoint)
//
//            playMapView!!.addPolyLine("userPolyLine", userPolyLine)
//
//
//        } ?: apply {
//            markerItem = PlayMapMarker()
//            var bitmap = (AppCompatResources.getDrawable(this@MainActivity, R.drawable.car) as BitmapDrawable).bitmap
//
//            var matrix = Matrix()
//            matrix.postRotate(angle)
//            var a = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
//            markerItem?.let {marker ->
//                marker.mapPoint = point
//                marker.canShowCallout = false
//                marker.icon = a
//                MapSDK.getInstance().addMarkerItem("testMarker", marker)
//            }
//
//            MapSDK.getInstance().removeAllPlayMapPolyLine()
//            userPolyLine = null
//            userPolyLine = PlayMapPolyLine()
//            userPolyLine!!.lineColor = Color.BLACK
//            userPolyLine!!.lineWidth = 2f
//            userPolyLine!!.outLineColor = Color.TRANSPARENT
//            userPolyLine!!.pathEffect = arrayOf(2f, 4f)
//            userPolyLine!!.addLinePoint(PlayMapPoint(playMapView?.mapCenterPoint!!.latitude, playMapView?.mapCenterPoint!!.longitude))
//            userPolyLine!!.addLinePoint(markerItem!!.mapPoint)
//
//
//
//            MapSDK.getInstance().addMarkerItem("testMarker", markerItem!!)
//
//            playMapView!!.addPolyLine("userPolyLine", userPolyLine)
//
//        }
//    }
//
//    override fun onMapInitEvent(zoom: Int, point: PlayMapPoint?) {
//        Log.d("Sample_App_User", "onMapInitEvent call")
//
//        registListener()
//        initWidgets()
//
////        MapSDK.getInstance().setMapRotate(true)
////        MapSDK.getInstance().setZoomEnabled(false)
////        MapSDK.getInstance().setPanEnabled(false)
////        MapSDK.getInstance().setZoom(18)
////        MapSDK.getInstance().setCenterPoint(128.5926972, 35.8662987, true)
//
//
//    }
}
