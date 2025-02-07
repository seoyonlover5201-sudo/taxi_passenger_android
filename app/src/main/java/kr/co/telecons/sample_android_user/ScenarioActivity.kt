package kr.co.telecons.sample_android_user

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.VectorDrawable
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.mapbox.geojson.Feature
import com.mapbox.geojson.Point
import com.mapbox.maps.R.string
import com.mapbox.maps.extension.style.layers.addLayer
import com.mapbox.maps.extension.style.layers.addLayerAbove
import com.mapbox.maps.extension.style.layers.generated.LineLayer
import com.mapbox.maps.extension.style.layers.generated.SymbolLayer
import com.mapbox.maps.extension.style.layers.getLayer
import com.mapbox.maps.extension.style.layers.properties.generated.IconRotationAlignment
import com.mapbox.maps.extension.style.projection.generated.getProjection
import com.mapbox.maps.extension.style.sources.addSource
import com.mapbox.maps.extension.style.sources.generated.GeoJsonSource
import com.routo.mapsdk.extension.RoutoMapUtil
import com.routo.mapsdk.extension.RoutoUtils
import com.routo.mapsdk.network.RoutoRestApi
import kr.co.telecons.exception.SearchError
import kr.co.telecons.mapsdk.MapComponents.MzwMapCircle
import kr.co.telecons.mapsdk.MapComponents.MzwMapMarker
import kr.co.telecons.mapsdk.MapComponents.MzwMapPoint
import kr.co.telecons.mapsdk.MapComponents.MzwMapPolyLine
import kr.co.telecons.mapsdk.MapComponents.MzwMapPolygon
import kr.co.telecons.mapsdk.MapComponents.MzwMapView
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.mapsdk.isClickable
import kr.co.telecons.mapsdk.model.LatLon
import kr.co.telecons.mapsdk.model.TMAPAddressInfo
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFare
import kr.co.telecons.mzwtaxifarelib.MzwTaxiFareModel
import kr.co.telecons.mzwtaxifarelib.beans.ExpectedFareType
import kr.co.telecons.mzwtaxifarelib.listener.OnSearchRouteListener
import kr.co.telecons.sample_android_user.databinding.ActivityScenarioBinding
import kr.co.telecons.sample_android_user.fused.FusedLocationProvider
import kr.co.telecons.sample_android_user.listener.OnLocationUpdateListener
import org.json.JSONObject
import java.text.DecimalFormat
import kotlin.properties.Delegates
import kotlin.random.Random


//class ScenarioActivity : AppCompatActivity(),
//    OnSearchRouteListener,
//    MapSDK.OnEnableScrollWithZoomLevelCallback,
//    MapSDK.OnDisableScrollWithZoomLevelCallback,
//    MapSDK.OnPlayMapInitListener,
//    MapSDK.OnZoomLevelChangeListener,
//    MapSDK.OnMarkerClickListener,
//    OnLocationUpdateListener {
class ScenarioActivity : AppCompatActivity(),
    OnSearchRouteListener,
    MapSDK.OnEnableScrollWithZoomLevelCallback,
    MapSDK.OnDisableScrollWithZoomLevelCallback,
//    MapSDK.OnPlayMapInitListener,
    MapSDK.OnInfoWindowClickListener,
    MapSDK.OnZoomLevelChangeListener,
    MapSDK.OnMarkerClickListener,
    MapSDK.OnCustomLayerClickListener,
    OnLocationUpdateListener {
    companion object {
        const val TELECONS_LATITUDE = 37.479085
        const val TELECONS_LONGITUDE = 126.882995

        private const val MARKER_ID = "marker"
        private const val MARKER_ID_START_POINT = "startPoint"
        private const val MARKER_ID_END_POINT = "endPoint"
        private const val MARKER_ID_CUSTOM = "customMarker"
        private const val MARKER_ID_CAR = "car"
        private const val POLYLINE_ID_NEAREST_ROAD = "nearestRoad"

        const val EXTRA_START_POI_NAME = "startPoiName"
        const val EXTRA_START_POI_LATITUDE = "startPoiLat"
        const val EXTRA_START_POI_LONGITUDE = "startPoiLon"
        const val EXTRA_VIEW_TYPE = "viewType"
    }
    var metaDataURL: JSONObject? = null
    var mapInitUrl: String? = null
    private lateinit var binding: ActivityScenarioBinding

    //    private var playMapView: PlayMapView? = null
    private var mzwMapView: MzwMapView? = null
    private var startLocationStrPrefix = ""
    private var exitTime = 0L

    private var viewType: ViewType by Delegates.observable(ViewType.StartPosition) { _, _, newValue ->
        when (newValue) {
            ViewType.StartPosition -> {
                runOnUiThread {
                    binding.layoutBackBtn.visibility = View.GONE
                    binding.layoutDestViewTypeBottom.visibility = View.GONE
                    binding.layoutDestMarker.visibility = View.GONE
                    binding.layoutSearchRouteViewTypeBottom.visibility = View.GONE

                    binding.layoutStartViewTypeBottom.visibility = View.VISIBLE
                    binding.layoutMapEvent.visibility = View.VISIBLE

                    MapSDK.getInstance().setIconVisibility(true)
                }
            }

            ViewType.DestPosition -> {
                binding.layoutStartMarker.visibility = View.GONE
                binding.layoutStartViewTypeBottom.visibility = View.GONE
                binding.layoutSearchRouteViewTypeBottom.visibility = View.GONE

                binding.layoutBackBtn.visibility = View.VISIBLE
                binding.layoutDestViewTypeBottom.visibility = View.VISIBLE
                binding.layoutDestMarker.visibility = View.VISIBLE
                binding.layoutMapEvent.visibility = View.GONE

                MapSDK.getInstance().setIconVisibility(true)
                Log.d("hsn", "layoutBackBtn visible")
            }

            ViewType.SearchRoute -> {
                binding.layoutStartMarker.visibility = View.GONE
                binding.layoutStartViewTypeBottom.visibility = View.GONE

                binding.layoutBackBtn.visibility = View.GONE
                binding.layoutDestViewTypeBottom.visibility = View.GONE
                binding.layoutDestMarker.visibility = View.GONE
                binding.layoutMapEvent.visibility = View.GONE

                MapSDK.getInstance().setIconVisibility(false)
            }

            else -> {}
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScenarioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("Sample_App_User", "onCreate()")

        this.onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                viewType.isStart {
                    if (System.currentTimeMillis() - exitTime >= 2000) {
                        exitTime = System.currentTimeMillis()

                        runOnUiThread {
                            Toast.makeText(this@ScenarioActivity, "'뒤로' 버튼을 한번 더 누르면 종료됩니다.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Intent(this@ScenarioActivity, MainActivity::class.java).apply {
//                            MapSDK.getInstance().onDestroy()

                            startActivity(this)
                            finish()
                        }
                    }
                }
                viewType.isDest {
                    Log.d("hsn", "btnBack.performClick()")
                    binding.btnBack.performClick()
                }
                viewType.isSearchRoute {
                    intent.putExtra(EXTRA_VIEW_TYPE, ViewType.StartPosition.name)
                    onNewIntent(intent)
                }
            }
        })

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = Color.WHITE
        }

        initMapView()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (intent != null) {
            val viewTypeExtra = intent.getStringExtra(EXTRA_VIEW_TYPE)
            if (viewTypeExtra != null) {
                viewType = ViewType.valueOf(viewTypeExtra)
            }
            Log.d("Sample_App_User", "onNewIntent()")
            viewType.isStart {
                FusedLocationProvider.getInstance(this@ScenarioActivity).requestLastLocation(this@ScenarioActivity)
                MapSDK.getInstance().removeMarkerItem(MARKER_ID_START_POINT)
                MapSDK.getInstance().removeMarkerItem(MARKER_ID_END_POINT)

                mzwMapView?.onStart()
            }
            viewType.isDest {
                val poiModel = Gson().fromJson(intent.getStringExtra(SearchActivity.EXTRA_KEY_POI_MODEL), PoiModel::class.java)
                MapSDK.getInstance().setCenterPoint(poiModel.longitude, poiModel.latitude, false)

                binding.tvDestPoiName.text = poiModel.name
                binding.tvDestPoiAddress.text = poiModel.address

                Log.d("hsn", "isDest removeAllPlayMapPolyLine")
                MapSDK.getInstance().removeAllMarkerItem()
                MapSDK.getInstance().removeAllMzwMapPolyLine()

                mzwMapView?.onStart()
            }
            viewType.isSearchRoute {
                Log.d("Sample_App_User", "onNewIntent() isSearchRoute")
                val start = MzwMapPoint(intent.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0), intent.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0))
                val dest = mzwMapView?.mapCenterPoint!!
                searchRouteByOptions(startLon = start.longitude, startLat = start.latitude, destLon = dest.longitude, destLat = dest.latitude)
            }
        }
        Log.d("Sample_App_User", "onNewIntent() locationPoint= ${intent?.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0)}, ${intent?.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0)}")
        initWidgets()
    }

    override fun onStart() {
        super.onStart()
        Log.d("Sample_App_User", "onStart()")
        MapSDK.getInstance().onStart()
        FusedLocationProvider.getInstance(this@ScenarioActivity).startLocationUpdates(this@ScenarioActivity)
    }

    override fun onPause() {
        super.onPause()
        Log.d("Sample_App_User", "onPause()")
        MapSDK.getInstance().onPause()
        FusedLocationProvider.getInstance(this@ScenarioActivity).stopLocationUpdates()
    }

    override fun onStop() {
        super.onStop()
        MapSDK.getInstance().onStop()
        Log.d("Sample_App_User", "onStop()")
    }

    override fun onDestroy() {
        super.onDestroy()
        FusedLocationProvider.getInstance(this).removeLocationUpdateListener()
        Log.d("Sample_App_User", "onDestroy()")
        MapSDK.getInstance().onDestroy()
//        MapSDK.getInstance().onDestroy()
//        MzwTaxiFare.getInstance().onDestroy()
        mzwMapView = null
    }

    private fun initMapView() {
        mzwMapView = MapSDK.getInstance().mzwMapView(this)
        Log.d("hsn", "mzwMapView: ${mzwMapView}")
        val zoomLevel = 16
        mzwMapView?.apply {
//            MapSDK.getInstance().setOnMapInitalizeListener(this@ScenarioActivity)
            MapSDK.getInstance().onCreate(this, this.context) { isSuccess ->
                Log.d("hsn", "isSuccess: $isSuccess")
                if (isSuccess) {
                    runOnUiThread {
//                        initMap(TELECONS_LATITUDE, TELECONS_LONGITUDE, zoomLevel)
                        binding.layoutMap.addView(mzwMapView)
                    }

                    registerListeners()
                    FusedLocationProvider.getInstance(this@ScenarioActivity).setOnLocationUpdateListener(this@ScenarioActivity)
                    FusedLocationProvider.getInstance(this@ScenarioActivity).requestLastLocation(this@ScenarioActivity)
                    Log.d("Sample_App_User", "initMapView()")
                    initWidgets()
                }
            }
        }
    }

    private fun registerListeners() {
        MapSDK.getInstance().setOnEnableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setOnDisableScrollWithZoomLevelListener(this)
        MapSDK.getInstance().setZoomLevelChangeListener(this)
        MapSDK.getInstance().setOnMarkerClickListener(this)
    }

    fun getNowLocation(): Location {
        val location = Location("").apply {
            playMapView?.locationPoint?.let {
                latitude = it.latitude
                longitude = it.longitude
            }
        }
        return location
    }

=======
    // SDK 이동 필요.
    public fun initialize(completion: () -> (Unit)) {

        RoutoRestApi().initMetaDataURL {
            Log.d("hsn", "metaDataURL: ${it}")
            try {
                metaDataURL = JSONObject(it)
                completion()
            } catch(e: Exception) {
                e.printStackTrace()
            }
        }
    }
    // SDK 이동 필요.
    public fun setMapType() {

        val mapInitString = mzwMapView?.context?.getString(string.map_init_url_image) ?: ""
        val mapString = mapInitString
            .replaceFirst("%s", "rasterSource")
            .replaceFirst("%s", "tileURL1")
            .replaceFirst("%s", "vectorSource")
            .replaceFirst("%s", "tileURL2")
        val jsonData = JsonParser.parseString(mapString).asJsonObject
        val sources = jsonData["sources"].asJsonObject

        var basicUrl: String = ""

        try {
            val tempArray: Array<Any?> = arrayOfNulls(2)
            // get imageTileUrl
            try {
                val theme = this.metaDataURL?.getJSONArray("theme")
                val themeObject = theme?.toJSONObject(theme)
                themeObject?.keys()?.forEach {
                    val tempObject = themeObject[it] as JSONObject
                    if (tempObject.getString("theme") == "Roadmap_Image_Basic") {
                        Log.d("hsn", "basic url: ${tempObject.getString("imageTileUrl")}")
                        basicUrl = tempObject.getString("imageTileUrl")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            tempArray[0] = "imagelayer"
            tempArray[1] = basicUrl
            Log.d("hsn", "tempArray: ${tempArray.first()}, ${tempArray.last()}")
            Log.d("hsn", "url: ${mapString}, urlArray: ${tempArray}")
            // convert format xml data
            try {
                Log.d("hsn", "jsonData: ${jsonData}, sources: ${sources}")
                var newMapString = ""
                jsonData.entrySet().forEach {
                    Log.d("hsn", "jsonData entrySet, ${it}, key: ${it.key}, value: ${it.value}")
                    Log.d("hsn", "it.value.asJsonObject.get(\"vectorSource\"): ${it.value.asJsonObject.get("vectorSource")}")
                    if (it.value.asJsonObject.get("vectorSource") != null) {
                        it.value.asJsonObject.remove("vectorSource")
                    }
                    Log.d("hsn", "it: ${it}")
                    val newString = it.value.toString()
                        .replaceFirst("rasterSource", "%s")
                        .replaceFirst("tileURL1", "%s")
                    Log.d("hsn", "newString: ${newString}")
                    newMapString = newString
                }

                Log.d("hsn", "newMapString: ${newMapString}")
                val tempString: String = String.format(newMapString, *tempArray)
                Log.d("hsn", "tempString: ${tempString}")
                this.mapInitUrl = tempString
                Log.d("hsn", "mapInitUrl: ${mapInitUrl}")
            } catch(e: Exception) {
                e.printStackTrace()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



>>>>>>> Stashed changes
    @SuppressLint("NewApi")
    private fun initWidgets() {
        viewType.isStart {
            binding.btnMoveToCurrentLocation.setOnClickListener {
                Log.d("Sample_App_User", "locationPoint= ${mzwMapView?.locationPoint}")


                mzwMapView?.locationPoint?.let {
                    startLocationStrPrefix = "현위치:"
                    mzwMapView?.setMapCenterPoint(MzwMapPoint(it.latitude, it.longitude), 18, 200)
                }
            }

            binding.layoutDest.setOnClickListener {
                if (binding.tvStart.text.isNotEmpty()) {
                    Intent(this, SearchActivity::class.java).apply {
                        putExtra(EXTRA_START_POI_NAME, binding.tvStart.text)
                        putExtra(EXTRA_START_POI_LATITUDE, mzwMapView?.mapCenterLatitude)
                        putExtra(EXTRA_START_POI_LONGITUDE, mzwMapView?.mapCenterLongitude)
                        startActivity(this)
                        overridePendingTransition(R.anim.enter, R.anim.exit)
                    }
                }
            }
        }

        viewType.isDest {
            binding.btnBack.setOnClickListener {
                Log.d("hsn", "back")
                startActivity(Intent(this, SearchActivity::class.java))
                overridePendingTransition(R.anim.right_to_left, R.anim.left_to_right)
            }
            binding.btnMoveToCurrentLocation2.setOnClickListener {
                mzwMapView?.locationPoint?.let {
                    mzwMapView?.setMapCenterPoint(it, 16, 200)
                }
            }
            binding.btnSelectDest.setOnClickListener {
                SearchActivity.instance?.invoke()?.finish()
                Intent(this, ScenarioActivity::class.java).apply {
                    putExtra(EXTRA_VIEW_TYPE, ViewType.SearchRoute.name)
                    putExtra(EXTRA_START_POI_LATITUDE, intent.getDoubleExtra(EXTRA_START_POI_LATITUDE, 0.0))
                    putExtra(EXTRA_START_POI_LONGITUDE, intent.getDoubleExtra(EXTRA_START_POI_LONGITUDE, 0.0))
                    startActivity(this)
                }
            }
        }

        binding.btnMapEvent.setOnClickListener {
            val dialogList = DEFINES.MAP_EVENTS

            val builder = AlertDialog.Builder(this@ScenarioActivity)
            val view = layoutInflater.inflate(R.layout.dialog_map_event, null)
            builder.setView(view)
            val dialog = builder.create()

            val simpleAdapter = SimpleAdapter(this@ScenarioActivity, dialogList, R.layout.item_map_event, arrayOf("text"), intArrayOf(R.id.map_event_name))

            val listView = view.findViewById<ListView>(R.id.map_event_list_view)

            listView.adapter = simpleAdapter
            listView.setOnItemClickListener { _, _, position, _ ->
                when (dialogList[position]["text"]) {
                    "마커 추가" -> {
                        val marker = MzwMapMarker()
                        val (randLat, randLng) = getRandomLatLngInBounds(
                            southWestLat = 37.480161,
                            southWestLng = 126.883439,
                            northEastLat = 37.480263,
                            northEastLng = 126.883503
                        )
                        marker.mapPoint = MzwMapPoint(randLat, randLng)

                        val size =
                            mzwMapView?.markeritems?.size ?: 0//MapSDK.customMarkerItems?.size ?: 0

//                        marker.zIndex = size + 1

                        Log.d("hsn", "addMarker, zIndex: ${marker.zIndex}")
                        val id = when (size % 3) {
                            0 -> {
                                "red_$size"
                            }

                            1 -> {
                                "green_$size"
                            }

                            2 -> {
                                "blue_$size"
                            }

                            else -> {
                                "red_$size"
                            }
                        }
                        Log.d("hsn", "marker id: ${id}")
                        val startIcon = if(id.contains("red")) {
                            marker.zIndex = 2
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_red).bitmap
                        } else if(id.contains("blue")) {
                            marker.zIndex = 3
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_blue).bitmap
                        } else {
                            marker.zIndex = 1
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_green).bitmap
                        }

                        marker.icon = startIcon
                        marker.position = "bottom"

                        // canShowCallout Toggle 확인
//                        marker.autoCalloutVisible = true
//                        marker.canShowCallout = true
//                        MapSDK.getInstance().setOnInfoWindowClickListener(this)
//                        marker.autoCalloutVisible = true
//                        marker.calloutArrowVisible = false
//                        marker.calloutLeftButtonImage = getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_green).bitmap
//                        marker.calloutRightButtonImage = getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_blue).bitmap
                        MapSDK.getInstance().addMarkerItem("marker_${id}", marker)
                    }

                    "마커 삭제" -> {
                    }

                    "커스텀 마커 추가" -> {
                        val markerItem2 = RippleMarkerSample(this)
                        val bitmap = (AppCompatResources.getDrawable(this, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
                        markerItem2.setIcon(bitmap)
                        markerItem2.setMzwMapPoint(mzwMapView?.mapCenterPoint!!)
//                        markerItem2.setPlayMapPoint(playMapView!!.mapCenterPoint)

                        MapSDK.getInstance().addMarkerItem2("marker_item_2", markerItem2)
                    }

                    "커스텀 마커 삭제" -> {
                        MapSDK.getInstance().removeMarkerItem2("marker_item_2")
                    }

                    "커스텀 폴리라인 추가" -> {

                    }

                    "커스텀 폴리라인 제거" -> {
                        MapSDK.getInstance().removeMzwMapPolyLine("route_OPTIMUM")
                        MapSDK.getInstance().removeMzwMapPolyLine("route_SHORTEST_DISTANCE")
                        MapSDK.getInstance().removeMzwMapPolyLine("route_MINTIME")
                    }

                    "모든 마커 삭제" -> {
                        MapSDK.getInstance().removeAllMarkerItem()
                    }

                    "모든 폴리라인 삭제" -> {
                        MapSDK.getInstance().removeAllMzwMapPolyLine()
                    }

                    "MzwMapMarker 가져오기" -> {
                        val marker = MapSDK.getInstance().getMarkerItem("marker_blue_2")
                        runOnUiThread {
                            if (marker != null) {
                                Log.d("Sample_App_User", "마커 ID: ${marker.id}")
//                                marker.markerZindex = 10
                                marker.zIndex = 10
                            } else {
                                Log.d("Sample_App_User", "마커 ID: null")
                                binding.tvEventMsg.text = "`marker_red_3`에 해당하는 마커가 없습니다."
                            }
                        }
                    }

                    "MzwMapMarker2 가져오기" -> {
                        val marker2 = MapSDK.getInstance().getMarkerItem2("marker_item_2")
                        runOnUiThread {
                            if (marker2 != null) {
                                Log.d("Sample_App_User", "마커2 ID: ${marker2.getMarkerId()}")
                                binding.tvEventMsg.text = "마커2 ID: ${marker2.getMarkerId()}"
                            } else {
                                Log.d("Sample_App_User", "마커2 ID: null")
                                binding.tvEventMsg.text = "`marker_item_2`에 해당하는 마커가 없습니다."
                            }
                        }
                    }

                    "폴리곤 추가" -> {
                        val polygon = MzwMapPolygon()
                        val (randLat, randLng) = getRandomLatLngInBounds(
                            southWestLat = 37.480161,
                            southWestLng = 126.883439,
                            northEastLat = 37.480263,
                            northEastLng = 126.883503
                        )

                        val points = arrayOf(
                            MzwMapPoint(randLat - 0.001, randLng - 0.001),
                            MzwMapPoint(randLat + 0.001, randLng - 0.0005),
                            MzwMapPoint(randLat, randLng),
                            MzwMapPoint(randLat + 0.001, randLng + 0.0005),
                            MzwMapPoint(randLat - 0.001, randLng - 0.001),
                        )

                        points.forEach {
                            polygon.addPolygonPoint(it)
                        }
                        polygon.id = "polygon_test"
                        polygon.areaColor = Color.RED
                        polygon.lineColor = Color.BLUE
                        polygon.polygonWidth = 3.0f
                        polygon.lineAlpha = 0.5f
                        polygon.areaAlpha = 0.5f

                        MapSDK.getInstance().addPolygon(polygon.id, polygon)
                        Log.d("hsn", "polygon: ${polygon.width}")
                    }

                    "폴리곤 제거" -> {
                        MapSDK.getInstance().removePolygon("polygon_test")
                    }

                    "모든 폴리곤 제거" -> {
                        MapSDK.getInstance().removeAllPolygon()
                    }

                    "써클 추가" -> {
                        addCirclesTest()
                    }

                    "모든 써클 제거" -> {
                        MapSDK.getInstance().removeAllCircle()
                    }

                    "콜 아웃 마커 추가" -> {
                        MapSDK.getInstance().removeAllCircle()
                    }

                    "콜아웃 마커 추가" -> {
                        val marker = MzwMapMarker()
                        val (randLat, randLng) = getRandomLatLngInBounds(
                            southWestLat = 37.480161,
                            southWestLng = 126.883439,
                            northEastLat = 37.480263,
                            northEastLng = 126.883503
                        )
                        marker.mapPoint = MzwMapPoint(randLat, randLng)

                        val size =
                            mzwMapView?.markeritems?.size ?: 0//MapSDK.customMarkerItems?.size ?: 0
                        marker.zIndex = size + 1

                        val id = when (size % 3) {
                            0 -> {
                                "red_$size"
                            }

                            1 -> {
                                "green_$size"
                            }

                            2 -> {
                                "blue_$size"
                            }

                            else -> {
                                "red_$size"
                            }
                        }
                        Log.d("hsn", "marker id: ${id}")
                        val startIcon = if(id.contains("red")) {
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_red).bitmap
                        } else if(id.contains("blue")) {
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_blue).bitmap
                        } else {
                            getBitmapDrawableFromVectorDrawable(this@ScenarioActivity, R.drawable.baseline_location_on_43_green).bitmap
                        }

                        marker.icon = startIcon
                        marker.position = "bottom"

                        marker.autoCalloutVisible = true
                        marker.canShowCallout = true
                        MapSDK.getInstance().setOnInfoWindowClickListener(this)

                        MapSDK.getInstance().addMarkerItem("marker_${id}", marker)
                    }

                    "콜아웃 마커 제거" -> {
                        MapSDK.getInstance().removeAllMarkerItem()
                    }

                    "커스텀 레이어(뷰) 추가" -> {
                        val (randLat, randLng) = getRandomLatLngInBounds(
                            southWestLat = 37.480161,
                            southWestLng = 126.883439,
                            northEastLat = 37.480263,
                            northEastLng = 126.883503
                        )
                        val mapPoint = MzwMapPoint(randLat, randLng)
                        this.drawCustomLayerTest(mapPoint)
                    }

                    "커스텀 레이어(뷰) 제거" -> {
                        MapSDK.getInstance().removeAllCustomLayer()
                    }
                }
                dialog.dismiss()
            }
            dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.show()
        }
    }

    fun drawCustomLayerTest(mzwMapPoint: MzwMapPoint) {
        mzwMapView?.apply {
            MapSDK.getInstance().setonCustomLayerClickListener(this@ScenarioActivity)
            //remove bton layer
            this.removeCustomLayer("test_layer_1")
            this.removeCustomLayer("test_layer_2")
            val inflater = this@ScenarioActivity.getSystemService(LAYOUT_INFLATER_SERVICE)

            //left layout
            val btnLayoutL = View.inflate(this@ScenarioActivity, kr.co.telecons.mzwtaxifarelib.R.layout.callout_popup, null)
            val bitmapL: Bitmap = this.generateBitmap(btnLayoutL)
            val offsetL = arrayOf(-50f, -8f)

            //right layout
            val btnLayoutR = View.inflate(this@ScenarioActivity, kr.co.telecons.mzwtaxifarelib.R.layout.callout_popup, null)
            val bitmapR: Bitmap = this.generateBitmap(btnLayoutR)
            val offsetR = arrayOf(50f, -8f)

            //add bton layer
            this.addCustomLayer("test_layer_1", bitmapL, mzwMapPoint, offsetL)
            this.addCustomLayer("test_layer_2", bitmapR, mzwMapPoint, offsetR)
        }
    }

    private fun getRandomLatLngInBounds(southWestLat: Double, southWestLng: Double, northEastLat: Double, northEastLng: Double): Pair<Double, Double> {
        // 위도 범위 내에서 랜덤 위도 생성
        val randomLat = Random.nextDouble(southWestLat, northEastLat)

        // 경도 범위 내에서 랜덤 경도 생성
        val randomLng = Random.nextDouble(southWestLng, northEastLng)

        return Pair(randomLat, randomLng)
    }

    private fun vectorDrawableToBitmapDrawable(context: Context, vectorDrawable: VectorDrawable): BitmapDrawable {
        // Bitmap 생성
        val bitmap = Bitmap.createBitmap(
            vectorDrawable.intrinsicWidth,
            vectorDrawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )

        // Canvas 생성 후 Bitmap에 그리기
        val canvas = Canvas(bitmap)
        vectorDrawable.setBounds(0, 0, canvas.width, canvas.height)
        vectorDrawable.draw(canvas)

        // BitmapDrawable로 변환
        return BitmapDrawable(context.resources, bitmap)
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    fun getBitmapDrawableFromVectorDrawable(context: Context, drawableId: Int): BitmapDrawable {
        val drawable = ContextCompat.getDrawable(context, drawableId)

        return if (drawable is VectorDrawable) {
            vectorDrawableToBitmapDrawable(context, drawable)
        } else {
            throw IllegalArgumentException("Drawable with ID $drawableId is not a VectorDrawable")
        }
    }

    /**
     * centerPoint와 가까운 링크에 해당하는 좌표를 찾아
     * 택시 아이콘 마커와 폴리라인 생성
     */
    private fun findNearestRoads(centerPoint: MzwMapPoint) {
        viewType.isStart {
            MapSDK.getInstance().findNearestRoads(LatLon(centerPoint.latitude, centerPoint.longitude)) { nearestRoadPoint ->

                nearestRoadPoint?.run {
                    if (this.isRoadPassable) {
                        val carPoint = MzwMapPoint(this.lat, this.lon)

                        drawNearestRoadInstance(carPoint, this.angle.toFloat())
                    } else {
                        Log.d("jsjung", "통행 불가 지역 입니다.")
                    }

                }
            }
        }
    }

    /**
     * 택시 아이콘 마커와 폴리라인을 초기화
     */
    private fun clearNearestRoadInstance() {
        Log.d("Sample_App_User", "clearNearestRoadInstance()")
        MapSDK.getInstance().removeAllMzwMapPolyLine()
        MapSDK.getInstance().removeAllMarkerItem()
//        playMapView?.apply {
//            if(markeritems.containsKey(MARKER_ID_CAR)) {
//                removeMarkerItem(MARKER_ID_CAR)
//            }
//
//            removeAllPolyLine()
//        }
    }

    /**
     * point에 angle만큼의 rotate가 적용된 택시 아이콘 마커를 추가하고,
     * mapView의 centerPoint에서 point까지 폴리라인을 생성
     */
    private fun drawNearestRoadInstance(point: MzwMapPoint, angle: Float) {
        viewType.isStart {
            MzwMapMarker().apply {
                binding.layoutStartMarker.visibility = View.VISIBLE

                Log.d("Sample_App_User", "drawNearestRoadInstance() marker point= ${point.latitude}, ${point.longitude}, angle= $angle")
                val bitmap = (AppCompatResources.getDrawable(this@ScenarioActivity, R.drawable.car) as BitmapDrawable).bitmap
                val matrix = Matrix()
                val bearing = mzwMapView?.mapboxMap?.cameraState?.bearing?.toFloat() ?: 0f

                matrix.postRotate(angle - bearing)
                val carBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

                this.id = MARKER_ID_CAR
                this.icon = carBitmap
                this.canShowCallout = false
                this.position = "bottom"
                this.mapPoint = point

                val displayMetrics: DisplayMetrics = binding.root.context.resources.displayMetrics
                this.iconOffset = arrayOf(0f, (bitmap.height / displayMetrics.density) / 2.toFloat())

                Log.d("Sample_App_User", "drawNearestRoadInstance() icon Yoffset ${(bitmap.height / displayMetrics.density) / 2} , ${(carBitmap.height / displayMetrics.density)}")

                val nearestRoadPolyLine = MzwMapPolyLine()
                nearestRoadPolyLine.id = POLYLINE_ID_NEAREST_ROAD
                nearestRoadPolyLine.lineColor = Color.BLACK
                nearestRoadPolyLine.lineWidth = 2f
                nearestRoadPolyLine.outLineColor = Color.TRANSPARENT
                nearestRoadPolyLine.pathEffect = arrayOf(2f, 3f)
                nearestRoadPolyLine.addLinePoint(MzwMapPoint(mzwMapView?.mapCenterPoint!!.latitude, mzwMapView?.mapCenterPoint!!.longitude))
                nearestRoadPolyLine.addLinePoint(point)

                nearestRoadPolyLine.linePoint.forEach {
                    Log.d("Sample_App_User", "drawNearestRoadInstance() line point= ${it.latitude}, ${it.longitude}")
                }

                MapSDK.getInstance().addMarkerWithPolyLine(this, nearestRoadPolyLine)
            }
        }
    }

    // FIXME jjyang 상용 수준에 적합하면 SDK로 함수 이동 필요.
    fun addCirclesTest() {
        val mzwMapCircle = MzwMapCircle()
        mzwMapCircle.radius = 50f
        mzwMapCircle.centerPoint = MzwMapPoint(TELECONS_LATITUDE, TELECONS_LONGITUDE)
        mzwMapCircle.areaColor = Color.RED
        mzwMapCircle.areaAlpha = 0.1f
        mzwMapCircle.width = 5f
        mzwMapCircle.id = "TOP"
        val gradient = intArrayOf(Color.RED, Color.BLUE, Color.BLACK)

        val mzwMapCircle2 = MzwMapCircle()
        mzwMapCircle2.radius = 50f
        mzwMapCircle2.centerPoint = MzwMapPoint(37.479330, 126.882677)
        mzwMapCircle2.areaColor = Color.RED
        mzwMapCircle2.areaAlpha = 0.1f
        mzwMapCircle2.width = 5f
        mzwMapCircle2.id = "BOTTOM"
        val gradient2 = intArrayOf(Color.BLACK, Color.BLUE, Color.RED)

        MapSDK.getInstance().addCircie(mzwMapCircle.id, gradient, 6, mzwMapCircle)
        MapSDK.getInstance().addCircie(mzwMapCircle2.id, gradient2, 3, mzwMapCircle2)
    }

    /**
     * playMapCircle에 설정한 속성 값들에
     * strokeColors를 반영한 Bitmap을 리턴
     */
    private fun createGradientStrokeBitmap(
        mzwMapCircle: MzwMapCircle,
        strokeColors: IntArray,
    ): Bitmap {
        val bitmapSize = (mzwMapCircle.radius * 2 + mzwMapCircle.width * 2).toInt()
        val positions = FloatArray(strokeColors.size) { i -> i / (strokeColors.size - 1).toFloat() }

        // 테두리(stroke) 그라데이션 비트맵 생성
        val strokeBitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888)
        val strokeCanvas = Canvas(strokeBitmap)

        // 테두리(stroke)를 그리기 위한 Paint 설정
        val strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            this.strokeWidth = mzwMapCircle.width
            // 그라데이션을 설정합니다.
            val gradient = LinearGradient(
                0f, 0f, bitmapSize.toFloat(), bitmapSize.toFloat(),
                strokeColors,
                positions,
                Shader.TileMode.CLAMP
            )
            shader = gradient
        }

        // 테두리(stroke) 그리기
        val centerX = bitmapSize / 2f
        val centerY = bitmapSize / 2f
        strokeCanvas.drawCircle(centerX, centerY, mzwMapCircle.radius + mzwMapCircle.width / 2, strokePaint)

        // 원의 본체 비트맵 생성 (투명 영역을 유지하기 위해)
        val areaBitmap = Bitmap.createBitmap((mzwMapCircle.radius * 2).toInt(), (mzwMapCircle.radius * 2).toInt(), Bitmap.Config.ARGB_8888)
        val areaCanvas = Canvas(areaBitmap)

        // 원의 본체를 그리기 위한 Paint 설정
        val areaPaint = Paint().apply {
            color = mzwMapCircle.areaColor
            alpha = (mzwMapCircle.areaAlpha * 255).toInt() // alpha 값 조정
            style = Paint.Style.FILL
        }

        // 원의 본체 그리기
        areaCanvas.drawCircle(mzwMapCircle.radius, mzwMapCircle.radius, mzwMapCircle.radius, areaPaint)

        // 두 비트맵을 합치기 위한 최종 비트맵 생성
        val gradientBitmap = Bitmap.createBitmap(bitmapSize, bitmapSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(gradientBitmap)

        // 테두리(stroke) 비트맵을 최종 비트맵에 그리기
        canvas.drawBitmap(strokeBitmap, 0f, 0f, null)

        // 원의 본체 비트맵을 최종 비트맵에 그리기
        canvas.drawBitmap(
            areaBitmap,
            mzwMapCircle.width,
            mzwMapCircle.width,
            null
        )

        return gradientBitmap
    }


    /**
     * MapboxMap 커스텀 circle 그리기
     *
     * @param strokeColors 그라데이션
     * @param zIndex 높을 수록 상위
     *
     */
    private fun addCircle(id: String, strokeColors: IntArray, zIndex: Int, circleItem: MzwMapCircle) {
        val bitmap = createGradientStrokeBitmap(circleItem, strokeColors)
        mzwMapView?.mapboxMap?.getStyle { style ->
            val circleItems = mzwMapView?.circles

            if (!circleItems.isNullOrEmpty() && circleItems.containsKey(id)) {
//                    Log.e("Sample_App_User", "addCircle() " + String.format(getString(R.string.exist_marker_id), id))
            } else {
                circleItem.id = id
                val symbolLayerId = "symbol-layer-id"
                val circleLayerId = "circle$id"
                val circleIconId = "circle_icon$id"

                circleItems?.remove(id)?.apply {
                    draw_Check = false
//                    playMapView?.apply {
//                        mCalloutViewMap.remove(id)
//                    }
                }

                style.run {
                    removeStyleLayer(circleLayerId)
                    removeStyleSource(circleLayerId)
                    removeStyleImage(circleIconId)

                    val feature = Feature.fromGeometry(Point.fromLngLat(circleItem.longitude, circleItem.latitude)).apply {
                        addStringProperty("key", id)
                        addStringProperty("circle_id", id)
                        addStringProperty("zIndex", "$zIndex")
                    }

                    addImage(circleIconId, bitmap)
//                    val source = GeoJsonSource(circleLayerId, feature)
                    val builder = GeoJsonSource.Builder(circleLayerId)
                    val source = builder.feature(feature).build()
                    addSource(source)

                    // 레이어가 이미 있는지 확인
                    val existingLayer = style.getLayer(symbolLayerId)
                    if (existingLayer == null) {
//                        style.addLayer()
                        val layer = SymbolLayer(symbolLayerId, circleLayerId)
                        layer.iconImage(circleIconId)
                        layer.iconIgnorePlacement(true)
                        layer.iconAllowOverlap(true)
                        layer.iconRotationAlignment(IconRotationAlignment.VIEWPORT)
                        layer.iconSize(
                            1.0
//                            Expression.interpolate(
//                                Expression.exponential(1.0),
//                                Expression.zoom(),
//                                Expression.
//                            )
                        )

                        style.addLayer(layer)
//                        addStyleLayer(parameters = , position = null)
//                        addStyleLayer(
//                            SymbolLayer(symbolLayerId, circleLayerId).withProperties(
//                                PropertyFactory.iconImage(circleIconId),
//                                PropertyFactory.iconIgnorePlacement(true),
//                                PropertyFactory.iconAllowOverlap(true),
//                                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_VIEWPORT), // 회전 방지 설정
//                                PropertyFactory.iconSize(
//                                    Expression.interpolate(
//                                        Expression.exponential(1.0),
//                                        Expression.zoom(),
//                                        Expression.stop(11, 1.0f), // 줌 레벨 11에서 비트맵 원래 크기
//                                        /*Expression.stop(6, 0.5f),  // 줌 레벨 6에서 비트맵 크기의 50%
//                                        Expression.stop(7, 0.6f),  // 줌 레벨 7에서 비트맵 크기의 60%
//                                        Expression.stop(8, 0.7f),  // 줌 레벨 8에서 비트맵 크기의 70%
//                                        Expression.stop(9, 0.8f),  // 줌 레벨 9에서 비트맵 크기의 80%
//                                        Expression.stop(10, 0.9f), // 줌 레벨 10에서 비트맵 크기의 90%
//                                        Expression.stop(11, 1.0f), // 줌 레벨 11에서 비트맵 원래 크기
//                                        Expression.stop(12, 1.1f), // 줌 레벨 12에서 비트맵 크기의 110%
//                                        Expression.stop(13, 1.2f), // 줌 레벨 13에서 비트맵 크기의 120%
//                                        Expression.stop(14, 1.3f), // 줌 레벨 14에서 비트맵 크기의 130%
//                                        Expression.stop(15, 1.4f), // 줌 레벨 15에서 비트맵 크기의 140%
//                                        Expression.stop(16, 1.5f), // 줌 레벨 16에서 비트맵 크기의 150%
//                                        Expression.stop(17, 1.6f), // 줌 레벨 17에서 비트맵 크기의 160%
//                                        Expression.stop(18, 1.7f)  // 줌 레벨 18에서 비트맵 크기의 170%*/
//                                    )
//                                )
//                            )
//                        )
                    } else {
                        val layer = SymbolLayer(circleLayerId, circleLayerId)
                        layer.iconImage(circleIconId)
                        layer.iconIgnorePlacement(true)
                        layer.iconAllowOverlap(true)
                        layer.iconRotationAlignment(IconRotationAlignment.VIEWPORT)
                        layer.iconSize(
                            1.0
//                            Expression.interpolate(
//                                Expression.exponential(1.0),
//                                Expression.zoom()
//                            )
                        )
                        style.addLayerAbove(layer, symbolLayerId)
//                        addLayerAbove(
//                            SymbolLayer(circleLayerId, circleLayerId).withProperties(
//                                PropertyFactory.iconImage(circleIconId),
//                                PropertyFactory.iconIgnorePlacement(true),
//                                PropertyFactory.iconAllowOverlap(true),
//                                PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_VIEWPORT), // 회전 방지 설정
//                                PropertyFactory.iconSize(
//                                    Expression.interpolate(
//                                        Expression.exponential(1.0),
//                                        Expression.zoom(),
//                                        Expression.stop(11, 1.0f), // 줌 레벨 11에서 비트맵 원래 크기
//                                        /*Expression.stop(6, 0.5f),  // 줌 레벨 6에서 비트맵 크기의 50%
//                                        Expression.stop(7, 0.6f),  // 줌 레벨 7에서 비트맵 크기의 60%
//                                        Expression.stop(8, 0.7f),  // 줌 레벨 8에서 비트맵 크기의 70%
//                                        Expression.stop(9, 0.8f),  // 줌 레벨 9에서 비트맵 크기의 80%
//                                        Expression.stop(10, 0.9f), // 줌 레벨 10에서 비트맵 크기의 90%
//                                        Expression.stop(11, 1.0f), // 줌 레벨 11에서 비트맵 원래 크기
//                                        Expression.stop(12, 1.1f), // 줌 레벨 12에서 비트맵 크기의 110%
//                                        Expression.stop(13, 1.2f), // 줌 레벨 13에서 비트맵 크기의 120%
//                                        Expression.stop(14, 1.3f), // 줌 레벨 14에서 비트맵 크기의 130%
//                                        Expression.stop(15, 1.4f), // 줌 레벨 15에서 비트맵 크기의 140%
//                                        Expression.stop(16, 1.5f), // 줌 레벨 16에서 비트맵 크기의 150%
//                                        Expression.stop(17, 1.6f), // 줌 레벨 17에서 비트맵 크기의 160%
//                                        Expression.stop(18, 1.7f)  // 줌 레벨 18에서 비트맵 크기의 170%*/
//                                    )
//                                )
//                            ),
//                            symbolLayerId
//                        )
                    }

                    circleItem.draw_Check = true
                    circleItems?.put(id, circleItem)
                }
            }
        }
    }

    private fun searchRouteByOptions(
        startLon: Double,
        startLat: Double,
        destLon: Double,
        destLat: Double,
    ) {
        MzwTaxiFare.getInstance().searchRouteByOptions(
            context = this,
            request = MzwTaxiFareModel.SearchRequest(
                options = listOf(
                    MzwTaxiFareModel.SearchOption.OPTIMUM,
                    MzwTaxiFareModel.SearchOption.SHORTEST_DISTANCE,
                    MzwTaxiFareModel.SearchOption.MINTIME
                ),
//                startX = 126.9718732, //시작 좌표(서울역)
//                startY = 37.556074,
//                endX = 126.5660168,   //도착 좌표(영종도 씨사이드파크)
//                endY = 37.4819257,
                startX = startLon,
                startY = startLat,
                endX = destLon,
                endY = destLat,
                carType = MzwTaxiFareModel.CarType.small,
                oilType = MzwTaxiFareModel.OilType.lpg,
                hipass = MzwTaxiFareModel.Hipass.use,
                areaCode = MzwTaxiFareModel.AreaCode.cheonan,
                expectedFareType = ExpectedFareType.DO
            ),
            onSearchRouteListener = this
        )
    }

    @SuppressLint("SetTextI18n")
    override fun onSuccessGetLastLocation(location: Location) {
        Log.d("Sample_App_User", "onSuccessGetLastLocation() location= ${location.latitude}, ${location.longitude}")

        MapSDK.getInstance().reverseGeocoding(
            lat = location.latitude.toString(),
            lon = location.longitude.toString(),
            addressType = "A03"
        ) { response ->
            response?.let {
                val label = it.reverseLabel
                if (!it.reverseLabel.isNullOrEmpty()) {
                    label?.get(0)?.poiInfo?.let {
                        runOnUiThread {
                            startLocationStrPrefix = "현위치:"
                            binding.tvStart.text = startLocationStrPrefix + "${it.name}"
                            MapSDK.getInstance().setCenterPoint(location.longitude,location.latitude,  false)
                            val bitmap = (AppCompatResources.getDrawable(this, R.drawable.ic_point_img) as BitmapDrawable).bitmap
                            Log.d("hsn", "onSuccessGetLastLocation setIcon locationPoint: ${mzwMapView?.locationPoint}")
                            MapSDK.getInstance().setIcon(bitmap)
                            val mzwMapPoint = MzwMapPoint(location.latitude, location.longitude)
                            MapSDK.getInstance().setIconLocationPoint(mzwMapPoint)
                            MapSDK.getInstance().setIconVisibility(true)
                        }
                    }
                }
            }
        }
    }

    override fun onFailGetLastLocation(exception: Exception) {

    }

    override fun onLocationUpdated(location: Location) {
//        if(mzwMapView?.initFlag == true) {
            Log.d("Sample_App_User", "onLocationUpdated() lat, lng= ${location.latitude}, ${location.longitude}, ${location.bearing}")
            MapSDK.getInstance().setLocationPoint(location.longitude, location.latitude)
        Log.d("hsn", "mapView locationPoint: ${mzwMapView?.locationPoint}")
        // FIXME jjyang 현재위치 아이콘 앵글 테스트
//            MapSDK.getInstance().setIconAngleTest(location.bearing)
//        }
    }

    /**
     * 스크롤 멈춤 이벤트
     */
    override fun onDisableScrollWithZoomLevelEvent(zoom: Float, centerPoint: MzwMapPoint) {
        Log.d("Sample_App_User", "onDisableScrollWithZoomLevelEvent()")
        getAddressFromReverseGeocoding(centerPoint.latitude.toString(), centerPoint.longitude.toString(), "A03")
        viewType.isStart {
            findNearestRoads(centerPoint)
        }
    }

    override fun onEnableScrollWithZoomLevelEvent(zoom: Float, centerPoint: MzwMapPoint) {
        viewType.isStart {
            startLocationStrPrefix = ""
        }
    }
//
//    override fun onMapInitEvent(zoom: Int, point: PlayMapPoint?) {
//        Log.d("Sample_App_User", "onMapInitEvent [zoom= $zoom, point= ${point?.latitude}, ${point?.longitude}]")
//
//        MapSDK.getInstance().setMapRotate(true)
//        //FIXME jjyang Border에 그라데이션 적용된 Circle을 그리는 테스트
////        addCirclesTest()
//    }
//
    override fun onZoomLevelChangeEvent(zoom: Int) {
        Log.d("Sample_App_User", "onZoomLevelChangeEvent [zoom= $zoom]")
    }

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

    override fun search(response: Map<MzwTaxiFareModel.SearchOption, MzwTaxiFareModel.SearchResponse>) {
        Log.d("Sample_App_User", "search()")
        /*
        * 소통 정보 Draw 순서.
        * 1. response에 들어있는 Route의 VertexArray를 사용하여 선을 모두 그려 주세요.
        * 2. 소통정보를 그리고자 하는 response 데이터는 별도로 저장 해 주세요.
        * 3. 선을 모두 그린 후에 소통정보를 위에 덧대어 그려 주세요.
        * - Tmap 소통 정보가 중간중간 비어있는 구간이 간헐적으로 발생하기 때문에 경로 선을 바탕으로 그려주지 않으면 비어있는 구간이 발생할 수 있습니다.
        */
        var trafficInfoValue: MzwTaxiFareModel.SearchResponse? = null
        val convertComma = DecimalFormat("###,###")

        response.keys.forEach { searchOption ->
            val polyLine = MzwMapPolyLine()
            polyLine.lineColor = Color.parseColor("#6648FF")
            polyLine.outLineColor = Color.parseColor("#6648FF")
            polyLine.lineAlpha = 1f
            polyLine.lineWidth = 4f

            val item = response[searchOption]
            Log.d("Sample_App_User"," --------------------------------------------------------")
            Log.d("Sample_App_User", "search data searchOption: $searchOption")
            Log.d("Sample_App_User", "search totalTime: ${item?.totalTime} totalDistance: ${item?.totalDistance}")

            item?.expectedFares?.apply {
                if(size == 1) {
                    runOnUiThread {
                        binding.layoutTaxi0.visibility = View.VISIBLE
                        binding.dividerTaxi01.visibility = View.GONE
                        binding.layoutTaxi1.visibility = View.GONE
                    }
                } else if(size == 2) {
                    runOnUiThread {
                        binding.layoutTaxi0.visibility = View.VISIBLE
                        binding.dividerTaxi01.visibility = View.VISIBLE
                        binding.layoutTaxi1.visibility = View.VISIBLE
                    }
                }
            }
            item?.expectedFares?.forEach {
                Log.d("Sample_App_User", "search data TaxiType: ${it.nTaxiType} fare: ${it.nExpectedFare}")
                runOnUiThread {
                    when(it.nTaxiType) {
                        0 -> binding.tvExpectedTaxi0Fare.text = "예상 " + "${convertComma.format(it.nExpectedFare)}" + "원"
                        1 -> binding.tvExpectedTaxi1Fare.text = "예상 " + "${convertComma.format(it.nExpectedFare)}" + "원"
                        else -> {}
                    }
                }

            }

            item?.route?.VertexArray?.forEach { data ->
                polyLine.addLinePoint(MzwMapPoint(data.dY, data.dX))
            }

            mzwMapView?.run {
                Log.d("hsn", "polyline id: route_${searchOption}")
                this.addPolyLine("route_${searchOption}", polyLine)
                Log.d("hsn", "polyLine: ${polyLine.lineColor}, ${polyLine.outLineColor}, ${polyLine.width}, ${polyLine.outLineWidth}")
                polyLine.outLineWidth = 8f
            }?: run {
                Log.d("Sample_App_User", "Tmap View가 없음.")
            }

            runOnUiThread {
                binding.layoutSearchRouteViewTypeBottom.visibility = View.VISIBLE
                mzwMapView!!.setMapBounds(polyLine.linePoint, 1000, 300)
            }

            // 소통정보를 그리고자 하는 경로 옵션의 Route 정보를 따로 저장해 두기 위함.
            if(searchOption == MzwTaxiFareModel.SearchOption.OPTIMUM) {
                trafficInfoValue = item
            }
        }

        // 시작, 도착 위치에 마커 그리기.
        val startPointX = response[response.keys.first()]?.route?.VertexArray?.first()?.dX
        val startPointY = response[response.keys.first()]?.route?.VertexArray?.first()?.dY
        Log.d("Sample_App_User", "search data startPoint ${startPointY}, $startPointX")
        val startMarker = MzwMapMarker()
        startMarker.mapPoint = MzwMapPoint(startPointY!!, startPointX!!)
        val startIcon = (AppCompatResources.getDrawable(this@ScenarioActivity, R.drawable.start_point) as BitmapDrawable).bitmap
        startMarker.icon = startIcon
        startMarker.position = "bottom"

        MapSDK.getInstance().addMarkerItem(MARKER_ID_START_POINT, startMarker)

        val endPointX = response[response.keys.first()]?.route?.VertexArray?.last()?.dX
        val endPointY = response[response.keys.first()]?.route?.VertexArray?.last()?.dY
        Log.d("Sample_App_User", "search data endPoint ${endPointY}, $endPointX")
        val endMarker = MzwMapMarker()
        endMarker.mapPoint = MzwMapPoint(endPointY!!, endPointX!!)
        val endIcon = (AppCompatResources.getDrawable(this@ScenarioActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
        val ee = Bitmap.createScaledBitmap(endIcon, 100, 100, true)
        endMarker.icon = ee
        endMarker.position = "center"

        MapSDK.getInstance().addMarkerItem(MARKER_ID_END_POINT, endMarker)
    }

    @Deprecated("search 사용으로 대체", ReplaceWith("Use search"))
    override fun searchRouteCallback(nStatus: Int) {

    }

    fun ViewType.isStart(func: () -> Unit) {
        if (this == ViewType.StartPosition) {
            func()
        }
    }

    fun ViewType.isDest(func: () -> Unit) {
        if (this == ViewType.DestPosition) {
            func()
        }
    }

    fun ViewType.isSearchRoute(func: () -> Unit) {
        if (this == ViewType.SearchRoute) {
            func()
        }
    }

    override fun onMarkerClickEvent(markerItem: MzwMapMarker) {
        val id = markerItem.id
        Log.d("Sample_App_User", "onMarkerClickEvent id= $id")
        runOnUiThread {
            binding.tvEventMsg.text = "선택한 마커 ID: $id"

            // 코나아이 시나리오 예시: 코나아이에서 마커 클릭 이벤트를 받았을 때 마커를 교체한다 합니다...
            MapSDK.getInstance().removeMarkerItem(id)
            val endMarker = MzwMapMarker()
            endMarker.mapPoint = markerItem.mapPoint
            val endIcon = (AppCompatResources.getDrawable(this@ScenarioActivity, R.drawable.ico_end_ny) as BitmapDrawable).bitmap
            val ee = Bitmap.createScaledBitmap(endIcon, 100, 100, true)
            endMarker.icon = ee
            endMarker.position = "center"
            endMarker.zIndex = 10

            MapSDK.getInstance().addMarkerItem(id+"_replace", endMarker)
        }
    }

    private fun getAddressFromReverseGeocoding(lat: String, lon: String, type: String) {
        // A01 : 지번
        MapSDK.getInstance().reverseGeocoding(
            lat = lat,
            lon = lon,
            addressType = type
        ) { response ->
            response?.apply {
                createAddressFormat(addressInfo, callback = { isAddress, address ->
                    if (isAddress) {
                        Log.d("telecons", "$type : $address")
                    } else {
                        // 지번 주소 설정 후 다시 조회
                        if(type == "A03")
                            getAddressFromReverseGeocoding(lat, lon, "A01")
                        if(type == "A01")
                            getAddressFromReverseGeocoding(lat, lon, "A00")
                        if(type == "A00")
                            getAddressFromReverseGeocoding(lat, lon, "A10")
                    }
                })
            }
        }
    }

    private fun createAddressFormat(tMAPAddressInfo: TMAPAddressInfo?, callback: (Boolean, String?) -> Unit) {
        var addressFull = ""
        tMAPAddressInfo?.let {
            // 도로명 주소가 있음.
            if(it.isRoadAddressKey) {
                // 도로명 주소 표기 법 : (시도+시군구+(읍/면)+도로명 + 건물번호)
                addressFull += it.cityDo
                if (it.guGun?.isNotEmpty() == true) {
                    addressFull += " ${it.guGun}"
                }
                if (it.eupMyun?.isNotEmpty() == true) {
                    addressFull += " ${it.eupMyun}"
                }
                if (it.roadName?.isNotEmpty() == true) {
                    addressFull += " ${it.roadName}"
                }

                if (it.buildingIndex?.isNotEmpty() == true) {
                    addressFull += " ${it.buildingIndex}"
                }
                callback(true, addressFull)
            } else {
                // 지번 주소가 있음.
                if (it.isAddressKey) {
                    // 지번 주소 표기 법 : (시도+시군구+읍면동+(리) + 지번)
                    addressFull += it.cityDo
                    if (it.guGun?.isNotEmpty() == true) {
                        addressFull += " ${it.guGun}"
                    }

                    filterHangjungdongFromAdminDong(it.adminDong)?.run {
                        addressFull += " $this"
                    }

                    if (it.eupMyun?.isNotEmpty() == true) {
                        addressFull += " ${it.eupMyun}"
                    }

                    if (it.ri?.isNotEmpty() == true) {
                        addressFull += " ${it.ri}"
                    }

                    if (it.bunji?.isNotEmpty() == true) {
                        addressFull += " ${it.bunji}"
                    }
                    callback(true, addressFull)
                } else {
                    callback(false, null)
                }
            }
        } ?: run {
            callback(false, null)
        }
    }
    /**
     * 읍면동 데이터 중 법정동(행정동) 처리되어 있는 주소의 행정동 주소를 제거한다.
     */
    private fun filterHangjungdongFromAdminDong(adminDong: String?): String? {
        return adminDong?.run {
            if (this.split("(").size > 1) {
                this.split("(")[0]
            } else {
                this
            }
        } ?: run {
            null
        }
    }

    override fun onResume() {
        super.onResume()
        MapSDK.getInstance().onResume()
=======
    override fun onInfoWindowClickEvent(mzwMapMarker: MzwMapMarker) {
        Log.d("hsn", "onInfoWindowClickEvent, marker: ${mzwMapMarker}")
    }

    override fun onCustomLayerClickEvent(id: String) {
        Log.d("hsn", "onCustomLayerClickEvent, id: ${id}")
>>>>>>> Stashed changes
    }
}