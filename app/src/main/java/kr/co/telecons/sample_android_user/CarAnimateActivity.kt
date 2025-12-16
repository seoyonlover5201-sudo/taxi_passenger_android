package kr.co.telecons.sample_android_user

import android.animation.TypeEvaluator
import android.animation.ValueAnimator
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.animation.addListener
import com.mapbox.geojson.Point
import com.mapbox.maps.CoordinateBounds
import com.mapbox.maps.extension.style.layers.properties.generated.IconPitchAlignment
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.toCameraOptions
import com.mapbox.turf.TurfMeasurement
import kr.co.telecons.mapsdk.MapSDK
import kr.co.telecons.mapsdk.components.MzwMapMarker
import kr.co.telecons.mapsdk.components.MzwMapPoint
import kr.co.telecons.mapsdk.components.MzwMapPolyLine
import kr.co.telecons.mapsdk.components.MzwMapView
import kr.co.telecons.mapsdk.model.CarMotionModel
import kr.co.telecons.sample_android_user.ScenarioActivity.Companion.TELECONS_LATITUDE
import kr.co.telecons.sample_android_user.ScenarioActivity.Companion.TELECONS_LONGITUDE
import kr.co.telecons.sample_android_user.databinding.ActivityAnimateCarBinding
import kr.co.telecons.sample_android_user.fused.FusedLocationProvider
import kr.co.telecons.sample_android_user.listener.OnLocationUpdateListener
import java.util.Random
import kotlin.concurrent.timer

class CarAnimateActivity: AppCompatActivity() {
    private lateinit var binding: ActivityAnimateCarBinding
    private var mzwMapView: MzwMapView? = null

    private var isAnimationStart = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimateCarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MapSDK.getInstance().onCreate(this) { isSuccess, mapView ->
            if (!isSuccess)
                return@onCreate
            mzwMapView = mapView
            mzwMapView?.initMap(TELECONS_LATITUDE, TELECONS_LONGITUDE, 16.0)
            binding.layoutMap.addView(mzwMapView)

            startLocationUpdate()
        }

        binding.startAnimationButton.setOnClickListener {
            binding.startAnimationButton.visibility = View.GONE
            vocCheck()

//            if(!isAnimationStart) {
//                startCarAnimation()
//                isAnimationStart = true
//            } else {
//                MapSDK.getInstance().stopCarMotionMode()
//                isAnimationStart = false
//            }

        }
    }

    private fun vocCheck() {

        val points = arrayListOf(
            MzwMapPoint(latitude = 37.4716,longitude = 126.63150269),
            MzwMapPoint(latitude = 37.47177219,longitude = 126.6316027),
            MzwMapPoint(latitude = 37.4719333,longitude = 126.63166379),
            MzwMapPoint(latitude = 37.47193879,longitude = 126.63191109),
            MzwMapPoint(latitude = 37.47193879,longitude = 126.63212769),
            MzwMapPoint(latitude = 37.471975,longitude = 126.6323833),
            MzwMapPoint(latitude = 37.47207499,longitude = 126.633125),
            MzwMapPoint(latitude = 37.4720944,longitude = 126.6332277),
            MzwMapPoint(latitude = 37.4721222,longitude = 126.6333694),
            MzwMapPoint(latitude = 37.47227219,longitude = 126.63382219),
            MzwMapPoint(latitude = 37.4722944,longitude = 126.6339138),
            MzwMapPoint(latitude = 37.47119719,longitude = 126.6342805),
            MzwMapPoint(latitude = 37.47075269,longitude = 126.63440269),
            MzwMapPoint(latitude = 37.4706777,longitude = 126.6344694),
            MzwMapPoint(latitude = 37.47034159,longitude = 126.6349138),
            MzwMapPoint(latitude = 37.4701444,longitude = 126.6351583),
            MzwMapPoint(latitude = 37.46974159,longitude = 126.6356111),
            MzwMapPoint(latitude = 37.46968329,longitude = 126.63566939),
            MzwMapPoint(latitude = 37.46956109,longitude = 126.63579719),
            MzwMapPoint(latitude = 37.4694,longitude = 126.6359611),
            MzwMapPoint(latitude = 37.4691222,longitude = 126.63624439),
            MzwMapPoint(latitude = 37.4687416,longitude = 126.6360111),
            MzwMapPoint(latitude = 37.4685166,longitude = 126.63585829),
            MzwMapPoint(latitude = 37.46829439,longitude = 126.63573049),
            MzwMapPoint(latitude = 37.46800549,longitude = 126.63555829),
            MzwMapPoint(latitude = 37.46750269,longitude = 126.6352638),
            MzwMapPoint(latitude = 37.46709719,longitude = 126.6350527),
            MzwMapPoint(latitude = 37.466969399999996,longitude = 126.6349888),
            MzwMapPoint(latitude = 37.46689159,longitude = 126.6349555),
            MzwMapPoint(latitude = 37.46681379,longitude = 126.6349138),
            MzwMapPoint(latitude = 37.4666361,longitude = 126.63480269),
            MzwMapPoint(latitude = 37.4665666,longitude = 126.6347611),
            MzwMapPoint(latitude = 37.46649159,longitude = 126.63471939),
            MzwMapPoint(latitude = 37.46622219,longitude = 126.63458049),
            MzwMapPoint(latitude = 37.46615829,longitude = 126.6345416),
            MzwMapPoint(latitude = 37.46598329,longitude = 126.63444719),
            MzwMapPoint(latitude = 37.46546659,longitude = 126.6341611),
            MzwMapPoint(latitude = 37.46542769,longitude = 126.6341388),
            MzwMapPoint(latitude = 37.46535,longitude = 126.6341),
            MzwMapPoint(latitude = 37.46497769,longitude = 126.63389159),
            MzwMapPoint(latitude = 37.46464439,longitude = 126.63370829),
            MzwMapPoint(latitude = 37.4645638,longitude = 126.63366109),
            MzwMapPoint(latitude = 37.4641722,longitude = 126.6334444),
            MzwMapPoint(latitude = 37.4639527,longitude = 126.63332499),
            MzwMapPoint(latitude = 37.46374999,longitude = 126.6330444),
            MzwMapPoint(latitude = 37.46372219,longitude = 126.6330166),
            MzwMapPoint(latitude = 37.46368609,longitude = 126.63299159),
            MzwMapPoint(latitude = 37.46314999,longitude = 126.63269999),
            MzwMapPoint(latitude = 37.46302219,longitude = 126.6326305),
            MzwMapPoint(latitude = 37.4616861,longitude = 126.6319388),
            MzwMapPoint(latitude = 37.46124999,longitude = 126.63170829),
            MzwMapPoint(latitude = 37.46108329,longitude = 126.63162499),
            MzwMapPoint(latitude = 37.46083879,longitude = 126.63149439),
            MzwMapPoint(latitude = 37.4607916,longitude = 126.6314722),
            MzwMapPoint(latitude = 37.46051109,longitude = 126.63132219),
            MzwMapPoint(latitude = 37.46025829,longitude = 126.63118609),
            MzwMapPoint(latitude = 37.4599138,longitude = 126.6309944),
            MzwMapPoint(latitude = 37.45923609,longitude = 126.6306222),
            MzwMapPoint(latitude = 37.45897769,longitude = 126.6304805),
            MzwMapPoint(latitude = 37.4587694,longitude = 126.6303666),
            MzwMapPoint(latitude = 37.45837769,longitude = 126.63011659),
            MzwMapPoint(latitude = 37.45824439,longitude = 126.63044159),
            MzwMapPoint(latitude = 37.45818609,longitude = 126.63088879),
            MzwMapPoint(latitude = 37.4581777,longitude = 126.6309805),
            MzwMapPoint(latitude = 37.45814159,longitude = 126.6311555),
            MzwMapPoint(latitude = 37.4580111,longitude = 126.6316388),
            MzwMapPoint(latitude = 37.4579694,longitude = 126.63189439),
            MzwMapPoint(latitude = 37.4577888,longitude = 126.63276109),
            MzwMapPoint(latitude = 37.45773049,longitude = 126.63305269),
            MzwMapPoint(latitude = 37.45763329,longitude = 126.63351939),
            MzwMapPoint(latitude = 37.45756659,longitude = 126.6339111),
            MzwMapPoint(latitude = 37.45751659,longitude = 126.6342333),
            MzwMapPoint(latitude = 37.45749159,longitude = 126.6343611),
            MzwMapPoint(latitude = 37.45745829,longitude = 126.63451659),
            MzwMapPoint(latitude = 37.4573916,longitude = 126.6348555),
            MzwMapPoint(latitude = 37.45738049,longitude = 126.63490269),
            MzwMapPoint(latitude = 37.45736939,longitude = 126.63494439),
            MzwMapPoint(latitude = 37.45735549,longitude = 126.6350194),
            MzwMapPoint(latitude = 37.45732499,longitude = 126.6351527),
            MzwMapPoint(latitude = 37.45735549,longitude = 126.6350194),
            MzwMapPoint(latitude = 37.45736939,longitude = 126.63494439),
            MzwMapPoint(latitude = 37.45738049,longitude = 126.63490269),
            MzwMapPoint(latitude = 37.4573916,longitude = 126.6348555),
            MzwMapPoint(latitude = 37.45745829,longitude = 126.63451659),
            MzwMapPoint(latitude = 37.45749159,longitude = 126.6343611),
            MzwMapPoint(latitude = 37.45751659,longitude = 126.6342333),
            MzwMapPoint(latitude = 37.45756659,longitude = 126.6339111),
            MzwMapPoint(latitude = 37.45763329,longitude = 126.63351939),
            MzwMapPoint(latitude = 37.45773049,longitude = 126.63305269),
            MzwMapPoint(latitude = 37.4577888,longitude = 126.63276109),
            MzwMapPoint(latitude = 37.4579694,longitude = 126.63189439),
            MzwMapPoint(latitude = 37.4580111,longitude = 126.6316388),
            MzwMapPoint(latitude = 37.45814159,longitude = 126.6311555),
            MzwMapPoint(latitude = 37.4581777,longitude = 126.6309805),
            MzwMapPoint(latitude = 37.45818609,longitude = 126.63088879),
            MzwMapPoint(latitude = 37.45859159,longitude = 126.63064719),
            MzwMapPoint(latitude = 37.45865549,longitude = 126.6306861),
            MzwMapPoint(latitude = 37.45886939,longitude = 126.63080549),
            MzwMapPoint(latitude = 37.4592888,longitude = 126.63103329),
            MzwMapPoint(latitude = 37.45958329,longitude = 126.6311972),
            MzwMapPoint(latitude = 37.46025829,longitude = 126.63156379),
            MzwMapPoint(latitude = 37.4603333,longitude = 126.6316055),
            MzwMapPoint(latitude = 37.4607083,longitude = 126.63179159),
            MzwMapPoint(latitude = 37.461125,longitude = 126.6319916),
            MzwMapPoint(latitude = 37.4614083,longitude = 126.6321388),
            MzwMapPoint(latitude = 37.46167499,longitude = 126.63226939),
            MzwMapPoint(latitude = 37.4617805,longitude = 126.6323083),
            MzwMapPoint(latitude = 37.46192219,longitude = 126.63233879),
            MzwMapPoint(latitude = 37.4620972,longitude = 126.6324361),
            MzwMapPoint(latitude = 37.46332499,longitude = 126.63308609),
            MzwMapPoint(latitude = 37.4650638,longitude = 126.63401659),
            MzwMapPoint(latitude = 37.46543609,longitude = 126.6342305),
            MzwMapPoint(latitude = 37.46603879,longitude = 126.6346027),
            MzwMapPoint(latitude = 37.46665829,longitude = 126.6349888),
            MzwMapPoint(latitude = 37.4670805,longitude = 126.6352305),
            MzwMapPoint(latitude = 37.46740549,longitude = 126.6354),
            MzwMapPoint(latitude = 37.4676611,longitude = 126.63552219),
            MzwMapPoint(latitude = 37.46795829,longitude = 126.63564999),
            MzwMapPoint(latitude = 37.4682444,longitude = 126.6357555),
            MzwMapPoint(latitude = 37.4685416,longitude = 126.63585829),
            MzwMapPoint(latitude = 37.4687916,longitude = 126.6359305),
            MzwMapPoint(latitude = 37.46926659,longitude = 126.63604159),
            MzwMapPoint(latitude = 37.46963879,longitude = 126.63611109),
            MzwMapPoint(latitude = 37.47005269,longitude = 126.6361555),
            MzwMapPoint(latitude = 37.4702861,longitude = 126.63617499),
            MzwMapPoint(latitude = 37.4705555,longitude = 126.63618329),
            MzwMapPoint(latitude = 37.4708472,longitude = 126.63618329),
            MzwMapPoint(latitude = 37.47108329,longitude = 126.63617499),
            MzwMapPoint(latitude = 37.47133879,longitude = 126.63616109),
            MzwMapPoint(latitude = 37.4718444,longitude = 126.6360944),
            MzwMapPoint(latitude = 37.47228049,longitude = 126.6360111),
            MzwMapPoint(latitude = 37.47272499,longitude = 126.6359),
            MzwMapPoint(latitude = 37.47309159,longitude = 126.63579719),
            MzwMapPoint(latitude = 37.4737,longitude = 126.6356111),
            MzwMapPoint(latitude = 37.47404439,longitude = 126.63550549),
            MzwMapPoint(latitude = 37.47664999,longitude = 126.63470829),
            MzwMapPoint(latitude = 37.4801416,longitude = 126.63363049),
            MzwMapPoint(latitude = 37.48335269,longitude = 126.63263879),
            MzwMapPoint(latitude = 37.49405,longitude = 126.62935),
            MzwMapPoint(latitude = 37.49494159,longitude = 126.62910829),
            MzwMapPoint(latitude = 37.4963916,longitude = 126.6287638),
            MzwMapPoint(latitude = 37.4975972,longitude = 126.6285277),
            MzwMapPoint(latitude = 37.4987222,longitude = 126.62834719),
            MzwMapPoint(latitude = 37.5,longitude = 126.62818049),
            MzwMapPoint(latitude = 37.50004719,longitude = 126.6281749),
            MzwMapPoint(latitude = 37.50114719,longitude = 126.6280694),
            MzwMapPoint(latitude = 37.50249999,longitude = 126.62798879),
            MzwMapPoint(latitude = 37.5027805,longitude = 126.6279777),
            MzwMapPoint(latitude = 37.5034166,longitude = 126.62796659),
            MzwMapPoint(latitude = 37.5069388,longitude = 126.62794999),
            MzwMapPoint(latitude = 37.50736659,longitude = 126.6279444),
            MzwMapPoint(latitude = 37.5076972,longitude = 126.6279277),
            MzwMapPoint(latitude = 37.50806659,longitude = 126.6279027),
            MzwMapPoint(latitude = 37.5087527,longitude = 126.6278333),
            MzwMapPoint(latitude = 37.5093527,longitude = 126.62774159),
            MzwMapPoint(latitude = 37.50983329,longitude = 126.62765),
            MzwMapPoint(latitude = 37.51014159,longitude = 126.62758049),
            MzwMapPoint(latitude = 37.51056379,longitude = 126.6274777),
            MzwMapPoint(latitude = 37.5110444,longitude = 126.6273472),
            MzwMapPoint(latitude = 37.51139719,longitude = 126.6272388),
            MzwMapPoint(latitude = 37.51170549,longitude = 126.6271305),
            MzwMapPoint(latitude = 37.51195549,longitude = 126.6270444),
            MzwMapPoint(latitude = 37.51216939,longitude = 126.62696379),
            MzwMapPoint(latitude = 37.5125055,longitude = 126.62683049),
            MzwMapPoint(latitude = 37.5126805,longitude = 126.62676109),
            MzwMapPoint(latitude = 37.51304439,longitude = 126.6265972),
            MzwMapPoint(latitude = 37.51328879,longitude = 126.62647769),
            MzwMapPoint(latitude = 37.51345549,longitude = 126.62640269),
            MzwMapPoint(latitude = 37.51372219,longitude = 126.62626939),
            MzwMapPoint(latitude = 37.513975,longitude = 126.62613609),
            MzwMapPoint(latitude = 37.5143999,longitude = 126.62590269),
            MzwMapPoint(latitude = 37.5146638,longitude = 126.62581939),
            MzwMapPoint(latitude = 37.51479439,longitude = 126.62576939),
            MzwMapPoint(latitude = 37.5150361,longitude = 126.6256472),
            MzwMapPoint(latitude = 37.51514159,longitude = 126.6255972),
            MzwMapPoint(latitude = 37.51526109,longitude = 126.6255527),
            MzwMapPoint(latitude = 37.51541939,longitude = 126.62551379),
            MzwMapPoint(latitude = 37.51551659,longitude = 126.6255055),
            MzwMapPoint(latitude = 37.5156166,longitude = 126.6255222),
            MzwMapPoint(latitude = 37.51566379,longitude = 126.6255416),
            MzwMapPoint(latitude = 37.5157138,longitude = 126.62556659),
            MzwMapPoint(latitude = 37.51577499,longitude = 126.62560829),
            MzwMapPoint(latitude = 37.5158277,longitude = 126.6256611),
            MzwMapPoint(latitude = 37.51586379,longitude = 126.6257111),
            MzwMapPoint(latitude = 37.5158944,longitude = 126.6257666),
            MzwMapPoint(latitude = 37.51592769,longitude = 126.6258444),
            MzwMapPoint(latitude = 37.51595549,longitude = 126.6259416),
            MzwMapPoint(latitude = 37.5159638,longitude = 126.62602499),
            MzwMapPoint(latitude = 37.5159638,longitude = 126.62615549),
            MzwMapPoint(latitude = 37.51592769,longitude = 126.62630269),
            MzwMapPoint(latitude = 37.5158916,longitude = 126.6263916),
            MzwMapPoint(latitude = 37.5158472,longitude = 126.62646379),
            MzwMapPoint(latitude = 37.51575549,longitude = 126.62655549),
            MzwMapPoint(latitude = 37.5156611,longitude = 126.62661939),
            MzwMapPoint(latitude = 37.51559439,longitude = 126.62664719),
            MzwMapPoint(latitude = 37.5155194,longitude = 126.62666659),
            MzwMapPoint(latitude = 37.5154111,longitude = 126.6266777),
            MzwMapPoint(latitude = 37.5153277,longitude = 126.62666939),
            MzwMapPoint(latitude = 37.51526109,longitude = 126.62665549),
            MzwMapPoint(latitude = 37.5152027,longitude = 126.62663609),
            MzwMapPoint(latitude = 37.5151333,longitude = 126.62660549),
            MzwMapPoint(latitude = 37.5150694,longitude = 126.6265666),
            MzwMapPoint(latitude = 37.5150055,longitude = 126.62651379),
            MzwMapPoint(latitude = 37.5149472,longitude = 126.62645829),
            MzwMapPoint(latitude = 37.51490549,longitude = 126.62641109),
            MzwMapPoint(latitude = 37.51486109,longitude = 126.62634439),
            MzwMapPoint(latitude = 37.51481379,longitude = 126.6262638),
            MzwMapPoint(latitude = 37.51474999,longitude = 126.62612489),
            MzwMapPoint(latitude = 37.5147138,longitude = 126.6260055),
            MzwMapPoint(latitude = 37.51469159,longitude = 126.62591109),
            MzwMapPoint(latitude = 37.5146555,longitude = 126.6256694),
            MzwMapPoint(latitude = 37.5146194,longitude = 126.6251666),
            MzwMapPoint(latitude = 37.5146055,longitude = 126.625),
            MzwMapPoint(latitude = 37.51446109,longitude = 126.62291659),
            MzwMapPoint(latitude = 37.514425,longitude = 126.6223499),
            MzwMapPoint(latitude = 37.5144194,longitude = 126.6219861),
            MzwMapPoint(latitude = 37.514425,longitude = 126.6218388),
            MzwMapPoint(latitude = 37.5144305,longitude = 126.62164439),
            MzwMapPoint(latitude = 37.514425,longitude = 126.62137219),
            MzwMapPoint(latitude = 37.5144194,longitude = 126.62100829),
            MzwMapPoint(latitude = 37.51437769,longitude = 126.62040829),
            MzwMapPoint(latitude = 37.5143416,longitude = 126.61987499),
            MzwMapPoint(latitude = 37.51431379,longitude = 126.61949439),
            MzwMapPoint(latitude = 37.51425549,longitude = 126.61889159),
            MzwMapPoint(latitude = 37.51420829,longitude = 126.6184611),
            MzwMapPoint(latitude = 37.5141999,longitude = 126.61831379),
            MzwMapPoint(latitude = 37.51419719,longitude = 126.61819439),
            MzwMapPoint(latitude = 37.51420269,longitude = 126.6180527),
            MzwMapPoint(latitude = 37.51420829,longitude = 126.61797489),
            MzwMapPoint(latitude = 37.5142194,longitude = 126.61787769),
            MzwMapPoint(latitude = 37.5142333,longitude = 126.61779719),
            MzwMapPoint(latitude = 37.5142444,longitude = 126.61772489),
            MzwMapPoint(latitude = 37.5142638,longitude = 126.61763609),
            MzwMapPoint(latitude = 37.5142777,longitude = 126.61756379),
            MzwMapPoint(latitude = 37.51429999,longitude = 126.6174833),
            MzwMapPoint(latitude = 37.5143277,longitude = 126.6173916),
            MzwMapPoint(latitude = 37.51435,longitude = 126.61731939),
            MzwMapPoint(latitude = 37.51436939,longitude = 126.61724999),
            MzwMapPoint(latitude = 37.51444719,longitude = 126.6170361),
            MzwMapPoint(latitude = 37.5145111,longitude = 126.6168583),
            MzwMapPoint(latitude = 37.51453879,longitude = 126.6167999),
            MzwMapPoint(latitude = 37.51460829,longitude = 126.61667219),
            MzwMapPoint(latitude = 37.5146833,longitude = 126.61656109),
            MzwMapPoint(latitude = 37.5147388,longitude = 126.61648329),
            MzwMapPoint(latitude = 37.5148111,longitude = 126.6163916),
            MzwMapPoint(latitude = 37.5148638,longitude = 126.61632769),
            MzwMapPoint(latitude = 37.5149222,longitude = 126.6162666),
            MzwMapPoint(latitude = 37.515,longitude = 126.61618609),
            MzwMapPoint(latitude = 37.51507219,longitude = 126.6161222),
            MzwMapPoint(latitude = 37.5151194,longitude = 126.61608049),
            MzwMapPoint(latitude = 37.51518879,longitude = 126.6160277),
            MzwMapPoint(latitude = 37.51526379,longitude = 126.61596939),
            MzwMapPoint(latitude = 37.515369390000004,longitude = 126.61589999),
            MzwMapPoint(latitude = 37.5154888,longitude = 126.61583609),
            MzwMapPoint(latitude = 37.5156277,longitude = 126.61577219),
            MzwMapPoint(latitude = 37.51576109,longitude = 126.61571659),
            MzwMapPoint(latitude = 37.5158944,longitude = 126.61567499),
            MzwMapPoint(latitude = 37.51596109,longitude = 126.6156555),
            MzwMapPoint(latitude = 37.51604999,longitude = 126.6156416),
            MzwMapPoint(latitude = 37.51611659,longitude = 126.61563329),
            MzwMapPoint(latitude = 37.5162138,longitude = 126.61563049),
            MzwMapPoint(latitude = 37.51632769,longitude = 126.6156361),
            MzwMapPoint(latitude = 37.5164333,longitude = 126.61565269),
            MzwMapPoint(latitude = 37.51652219,longitude = 126.6156722),
            MzwMapPoint(latitude = 37.51660549,longitude = 126.61569719),
            MzwMapPoint(latitude = 37.5167305,longitude = 126.61574439),
            MzwMapPoint(latitude = 37.51683049,longitude = 126.6157888),
            MzwMapPoint(latitude = 37.51695269,longitude = 126.6158611),
            MzwMapPoint(latitude = 37.51704999,longitude = 126.6159305),
            MzwMapPoint(latitude = 37.51716379,longitude = 126.6160277),
            MzwMapPoint(latitude = 37.51724999,longitude = 126.61611109),
            MzwMapPoint(latitude = 37.5173555,longitude = 126.61623609),
            MzwMapPoint(latitude = 37.51740269,longitude = 126.61630549),
            MzwMapPoint(latitude = 37.5174444,longitude = 126.6163722),
            MzwMapPoint(latitude = 37.5174888,longitude = 126.61646109),
            MzwMapPoint(latitude = 37.5175277,longitude = 126.61656379),
            MzwMapPoint(latitude = 37.5175527,longitude = 126.6166527),
            MzwMapPoint(latitude = 37.51756939,longitude = 126.61673609),
            MzwMapPoint(latitude = 37.51757769,longitude = 126.6168166),
            MzwMapPoint(latitude = 37.51757769,longitude = 126.6169),
            MzwMapPoint(latitude = 37.51756939,longitude = 126.61698049),
            MzwMapPoint(latitude = 37.51755829,longitude = 126.61705),
            MzwMapPoint(latitude = 37.51753329,longitude = 126.6171333),
            MzwMapPoint(latitude = 37.51749159,longitude = 126.61721939),
            MzwMapPoint(latitude = 37.5174388,longitude = 126.61729719),
            MzwMapPoint(latitude = 37.5173861,longitude = 126.61734989),
            MzwMapPoint(latitude = 37.51733879,longitude = 126.6173888),
            MzwMapPoint(latitude = 37.51726659,longitude = 126.61743049),
            MzwMapPoint(latitude = 37.51718879,longitude = 126.6174527),
            MzwMapPoint(latitude = 37.5171166,longitude = 126.61746109),
            MzwMapPoint(latitude = 37.5170444,longitude = 126.6174527),
            MzwMapPoint(latitude = 37.51697769,longitude = 126.61743049),
            MzwMapPoint(latitude = 37.5169166,longitude = 126.61739719),
            MzwMapPoint(latitude = 37.5168583,longitude = 126.61735269),
            MzwMapPoint(latitude = 37.5167888,longitude = 126.6172777),
            MzwMapPoint(latitude = 37.5167444,longitude = 126.6172138),
            MzwMapPoint(latitude = 37.5167055,longitude = 126.61712219),
            MzwMapPoint(latitude = 37.51668329,longitude = 126.61704439),
            MzwMapPoint(latitude = 37.51667499,longitude = 126.6169749),
            MzwMapPoint(latitude = 37.5166722,longitude = 126.6168861),
            MzwMapPoint(latitude = 37.5167555,longitude = 126.61603329),
            MzwMapPoint(latitude = 37.5168,longitude = 126.6155583),
            MzwMapPoint(latitude = 37.51684159,longitude = 126.6150805),
            MzwMapPoint(latitude = 37.51691939,longitude = 126.6140972),
            MzwMapPoint(latitude = 37.5169305,longitude = 126.61402769),
            MzwMapPoint(latitude = 37.51694439,longitude = 126.6139749),
            MzwMapPoint(latitude = 37.51703049,longitude = 126.6138111),
            MzwMapPoint(latitude = 37.51704999,longitude = 126.61341659),
            MzwMapPoint(latitude = 37.51706659,longitude = 126.6129638),
            MzwMapPoint(latitude = 37.51646379,longitude = 126.61306659),
            MzwMapPoint(latitude = 37.5164416,longitude = 126.61338609),
            MzwMapPoint(latitude = 37.51637769,longitude = 126.6143416),
            MzwMapPoint(latitude = 37.51634719,longitude = 126.6144472),
            MzwMapPoint(latitude = 37.5163194,longitude = 126.61456939),
            MzwMapPoint(latitude = 37.51629719,longitude = 126.6146638),
            MzwMapPoint(latitude = 37.51624439,longitude = 126.6148055),
            MzwMapPoint(latitude = 37.51615269,longitude = 126.61497219),
            MzwMapPoint(latitude = 37.5160166,longitude = 126.615125),
            MzwMapPoint(latitude = 37.515925,longitude = 126.61521659),
            MzwMapPoint(latitude = 37.51565,longitude = 126.6154166),
            MzwMapPoint(latitude = 37.5153138,longitude = 126.6156416),
            MzwMapPoint(latitude = 37.51521939,longitude = 126.61572219),
            MzwMapPoint(latitude = 37.51515549,longitude = 126.61577769),
            MzwMapPoint(latitude = 37.51507769,longitude = 126.61585549),
            MzwMapPoint(latitude = 37.51499439,longitude = 126.61593879),
            MzwMapPoint(latitude = 37.5149138,longitude = 126.6160277),
            MzwMapPoint(latitude = 37.5148694,longitude = 126.61608049),
            MzwMapPoint(latitude = 37.51480269,longitude = 126.61616109),
            MzwMapPoint(latitude = 37.51471939,longitude = 126.61626939),
            MzwMapPoint(latitude = 37.51467219,longitude = 126.61633609),
            MzwMapPoint(latitude = 37.51460829,longitude = 126.6164277),
            MzwMapPoint(latitude = 37.51453879,longitude = 126.6165388),
            MzwMapPoint(latitude = 37.5144777,longitude = 126.61670549),
            MzwMapPoint(latitude = 37.51435829,longitude = 126.61695),
            MzwMapPoint(latitude = 37.5142583,longitude = 126.6171944),
            MzwMapPoint(latitude = 37.5141805,longitude = 126.61743049),
            MzwMapPoint(latitude = 37.51412499,longitude = 126.6176666),
            MzwMapPoint(latitude = 37.51409999,longitude = 126.61784719),
            MzwMapPoint(latitude = 37.51406939,longitude = 126.61819439),
            MzwMapPoint(latitude = 37.51404999,longitude = 126.6183694),
            MzwMapPoint(latitude = 37.514,longitude = 126.6192166),
            MzwMapPoint(latitude = 37.5139944,longitude = 126.61955829),
            MzwMapPoint(latitude = 37.51399719,longitude = 126.61988329),
            MzwMapPoint(latitude = 37.5140333,longitude = 126.6204472),
            MzwMapPoint(latitude = 37.51407499,longitude = 126.6210111),
            MzwMapPoint(latitude = 37.5141111,longitude = 126.6212722),
            MzwMapPoint(latitude = 37.5141944,longitude = 126.62196939),
            MzwMapPoint(latitude = 37.5142638,longitude = 126.62291109),
            MzwMapPoint(latitude = 37.51430549,longitude = 126.623575),
            MzwMapPoint(latitude = 37.51431379,longitude = 126.62377499),
            MzwMapPoint(latitude = 37.5143166,longitude = 126.62394999),
            MzwMapPoint(latitude = 37.51431379,longitude = 126.62403609),
            MzwMapPoint(latitude = 37.5143027,longitude = 126.6242555),
            MzwMapPoint(latitude = 37.51429439,longitude = 126.6243611),
            MzwMapPoint(latitude = 37.51427499,longitude = 126.6244805),
            MzwMapPoint(latitude = 37.5142527,longitude = 126.6246138),
            MzwMapPoint(latitude = 37.514225,longitude = 126.62472769),
            MzwMapPoint(latitude = 37.5141944,longitude = 126.6248388),
            MzwMapPoint(latitude = 37.51415829,longitude = 126.62494999),
            MzwMapPoint(latitude = 37.5141416,longitude = 126.625),
            MzwMapPoint(latitude = 37.5141166,longitude = 126.62506659),
            MzwMapPoint(latitude = 37.51406659,longitude = 126.62517769),
            MzwMapPoint(latitude = 37.5140249,longitude = 126.62527219),
            MzwMapPoint(latitude = 37.5139666,longitude = 126.6253805),
            MzwMapPoint(latitude = 37.51390549,longitude = 126.62548049),
            MzwMapPoint(latitude = 37.51381659,longitude = 126.62561379),
            MzwMapPoint(latitude = 37.5137111,longitude = 126.6257472),
            MzwMapPoint(latitude = 37.51360549,longitude = 126.6258555),
            MzwMapPoint(latitude = 37.51355829,longitude = 126.62590269),
            MzwMapPoint(latitude = 37.5134861,longitude = 126.62596379),
            MzwMapPoint(latitude = 37.5134388,longitude = 126.6260055),
            MzwMapPoint(latitude = 37.5133944,longitude = 126.62603609),
            MzwMapPoint(latitude = 37.51334719,longitude = 126.62607769),
            MzwMapPoint(latitude = 37.5132916,longitude = 126.62611379),
            MzwMapPoint(latitude = 37.51321109,longitude = 126.6261611),
            MzwMapPoint(latitude = 37.5130083,longitude = 126.62626109),
            MzwMapPoint(latitude = 37.5128805,longitude = 126.62631939),
            MzwMapPoint(latitude = 37.5128138,longitude = 126.62634439),
            MzwMapPoint(latitude = 37.51278049,longitude = 126.6263722),
            MzwMapPoint(latitude = 37.5126472,longitude = 126.6265027),
            MzwMapPoint(latitude = 37.5122111,longitude = 126.6266611),
            MzwMapPoint(latitude = 37.51194439,longitude = 126.62674989),
            MzwMapPoint(latitude = 37.5116111,longitude = 126.6268555),
            MzwMapPoint(latitude = 37.51124719,longitude = 126.62696379),
            MzwMapPoint(latitude = 37.51073879,longitude = 126.6270916),
            MzwMapPoint(latitude = 37.51039999,longitude = 126.62716939),
            MzwMapPoint(latitude = 37.51016659,longitude = 126.6272194),
            MzwMapPoint(latitude = 37.50990269,longitude = 126.6272694),
            MzwMapPoint(latitude = 37.50978609,longitude = 126.6272833),
            MzwMapPoint(latitude = 37.50962499,longitude = 126.6273111),
            MzwMapPoint(latitude = 37.50932219,longitude = 126.62735549),
            MzwMapPoint(latitude = 37.509,longitude = 126.6273944),
            MzwMapPoint(latitude = 37.5086305,longitude = 126.6274333),
            MzwMapPoint(latitude = 37.50840829,longitude = 126.6274527),
            MzwMapPoint(latitude = 37.5080083,longitude = 126.62746939),
            MzwMapPoint(latitude = 37.50779719,longitude = 126.6274777),
            MzwMapPoint(latitude = 37.50710829,longitude = 126.62748609),
            MzwMapPoint(latitude = 37.50339439,longitude = 126.62749999),
            MzwMapPoint(latitude = 37.5027777,longitude = 126.6275166),
            MzwMapPoint(latitude = 37.5024888,longitude = 126.627525),
            MzwMapPoint(latitude = 37.5011305,longitude = 126.62760269),
            MzwMapPoint(latitude = 37.500025,longitude = 126.62770829),
            MzwMapPoint(latitude = 37.5,longitude = 126.62771109),
            MzwMapPoint(latitude = 37.49867499,longitude = 126.62788329),
            MzwMapPoint(latitude = 37.49753609,longitude = 126.6280694),
            MzwMapPoint(latitude = 37.49633879,longitude = 126.6283111),
            MzwMapPoint(latitude = 37.4948666,longitude = 126.62865549),
            MzwMapPoint(latitude = 37.49396109,longitude = 126.6289055),
            MzwMapPoint(latitude = 37.4832861,longitude = 126.6321805),
            MzwMapPoint(latitude = 37.48007499,longitude = 126.63316939),
            MzwMapPoint(latitude = 37.47657219,longitude = 126.6342444),
            MzwMapPoint(latitude = 37.47397219,longitude = 126.63504159),
            MzwMapPoint(latitude = 37.47356659,longitude = 126.6351638),
            MzwMapPoint(latitude = 37.47300829,longitude = 126.63532499),
            MzwMapPoint(latitude = 37.4726555,longitude = 126.63541659),
            MzwMapPoint(latitude = 37.47223879,longitude = 126.6355166),
            MzwMapPoint(latitude = 37.4718194,longitude = 126.63559159),
            MzwMapPoint(latitude = 37.4713277,longitude = 126.63565269),
            MzwMapPoint(latitude = 37.4710611,longitude = 126.6356722),
            MzwMapPoint(latitude = 37.4708388,longitude = 126.6356861),
            MzwMapPoint(latitude = 37.4705583,longitude = 126.6356916),
            MzwMapPoint(latitude = 37.4703,longitude = 126.6356861),
            MzwMapPoint(latitude = 37.4700805,longitude = 126.635675),
            MzwMapPoint(latitude = 37.4696888,longitude = 126.6356444),
            MzwMapPoint(latitude = 37.46932499,longitude = 126.63559159),
            MzwMapPoint(latitude = 37.4688638,longitude = 126.63550549),
            MzwMapPoint(latitude = 37.46862769,longitude = 126.6354472),
            MzwMapPoint(latitude = 37.4683555,longitude = 126.6353777),
            MzwMapPoint(latitude = 37.46806109,longitude = 126.63528329),
            MzwMapPoint(latitude = 37.4677555,longitude = 126.6351805),
            MzwMapPoint(latitude = 37.46748879,longitude = 126.6350694),
            MzwMapPoint(latitude = 37.4671694,longitude = 126.6349361),
            MzwMapPoint(latitude = 37.4667472,longitude = 126.63473879),
            MzwMapPoint(latitude = 37.46610549,longitude = 126.63441659),
            MzwMapPoint(latitude = 37.4656444,longitude = 126.63417219)
        )
        val polyline = MzwMapPolyLine()

        points.forEach {
            polyline.addLinePoint(it)
        }

        MapSDK.getInstance().addPolyLine("voc", polyline)
        MapSDK.getInstance().setMapBounds(points, 1000, 100)


        val startMarker = MzwMapMarker()
        startMarker.mapPoint = points.first()
        startMarker.icon = (AppCompatResources.getDrawable(this@CarAnimateActivity, R.drawable.start_point) as BitmapDrawable).bitmap
        MapSDK.getInstance().addMarkerItem("start", startMarker)
        val endMarker = MzwMapMarker()
        endMarker.mapPoint = points.last()
        endMarker.icon = (AppCompatResources.getDrawable(this@CarAnimateActivity, R.drawable.end_point) as BitmapDrawable).bitmap
        MapSDK.getInstance().addMarkerItem("end", endMarker)

    }

    private fun startLocationUpdate() {
        FusedLocationProvider.getInstance(this).setOnLocationUpdateListener(object : OnLocationUpdateListener {
            override fun onSuccessGetLastLocation(location: Location) {
                val bitmap = (AppCompatResources.getDrawable(this@CarAnimateActivity, R.drawable.ic_point_img) as BitmapDrawable).bitmap
                MapSDK.getInstance().setIcon(bitmap)
                val MzwMapPoint = MzwMapPoint(location.latitude, location.longitude)
                MapSDK.getInstance().setIconLocationPoint(MzwMapPoint)
                MapSDK.getInstance().setIconVisibility(true)
            }

            override fun onFailGetLastLocation(exception: Exception) {
            }

            override fun onLocationUpdated(location: Location) {
                MapSDK.getInstance().setLocationPoint(location.longitude, location.latitude)
            }

        })
        FusedLocationProvider.getInstance(this).requestLastLocation(this)
        FusedLocationProvider.getInstance(this).startLocationUpdates(this)
    }

    private fun startCarAnimation() {
        // Ready for animation test data
        val carIcon = (AppCompatResources.getDrawable(this, R.drawable.car) as BitmapDrawable).bitmap
        val testList1 = listOf<CarMotionModel>(
            CarMotionModel(carId = "A0001", carIcon = carIcon, point = MzwMapPoint(latitude = 37.479962, longitude = 126.881766)),
            CarMotionModel(carId = "A0002", carIcon = carIcon, point = MzwMapPoint(latitude = 37.476698, longitude = 126.883230)),
            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))
        )
        val testList2 = listOf<CarMotionModel>(
            CarMotionModel(carId = "A0001", carIcon = carIcon, point = MzwMapPoint(latitude = 37.479357, longitude = 126.882044)),
            CarMotionModel(carId = "A0002", carIcon = carIcon, point = MzwMapPoint(latitude = 37.478026, longitude = 126.882602)),
            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))
        )
        val testList3 = listOf<CarMotionModel>(
            CarMotionModel(carId = "A0001", carIcon = carIcon, point = MzwMapPoint(latitude = 37.478575, longitude = 126.882377)),
            CarMotionModel(carId = "A0002", carIcon = carIcon, point = MzwMapPoint(latitude = 37.478575, longitude = 126.882377)),
            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))

        )
//        val testList4 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0001", carIcon = carIcon, point = MzwMapPoint(latitude = 37.478026, longitude = 126.882602)),
//            CarMotionModel(carId = "A0002", carIcon = carIcon, point = MzwMapPoint(latitude = 37.479357, longitude = 126.882044))
//        )
//        val testList5 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0001", carIcon = carIcon, point = MzwMapPoint(latitude = 37.476698, longitude = 126.883230)),
//            CarMotionModel(carId = "A0002", carIcon = carIcon, point = MzwMapPoint(latitude = 37.479962, longitude = 126.881766))
//        )
//
//        val testList6 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0004", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0005", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))
//        )
//
//        val testList7 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0004", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0005", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))
//        )
//
//        val testList8 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0004", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//            CarMotionModel(carId = "A0005", carIcon = carIcon, point = getPointInBounds(mzwMapView!!))
//        )
//
//        val testList9 = listOf<CarMotionModel>(
//            CarMotionModel(carId = "A0003", carIcon = carIcon, point = getPointInBounds(mzwMapView!!)),
//        )




        MapSDK.getInstance().startCarMotionMode(3000)

        var count = 0
        timer(period = 3000) {
            count += 1
            when(count) {
                1 -> { MapSDK.getInstance().setCarMotionList(testList1) }
                2 -> { MapSDK.getInstance().setCarMotionList(testList2) }
                3 -> { MapSDK.getInstance().setCarMotionList(testList3) }
//                4 -> { MapSDK.getInstance().setCarMotionList(testList4) }
//                5 -> { MapSDK.getInstance().setCarMotionList(testList5) }
//                6 -> { MapSDK.getInstance().setCarMotionList(testList6) }
//                7 -> { MapSDK.getInstance().setCarMotionList(testList7) }
//                8 -> { MapSDK.getInstance().setCarMotionList(testList8) }
//                9 -> { MapSDK.getInstance().setCarMotionList(testList9) }
                else -> {
                    //MapSDK.getInstance().stopCarMotionMode()
                    this.cancel()
                }
            }
        }
    }

    /**
     * (Test) 현재 지도 범위 안에서 랜덤 좌표를 생성함.
     */
    private fun getPointInBounds(mzwMapView: MzwMapView): MzwMapPoint {
        val bounds: CoordinateBounds =

            mzwMapView.mapboxMap.coordinateBoundsForCamera(mzwMapView.mapboxMap.cameraState.toCameraOptions())
        val generator = Random()
        val lat =
            bounds.southwest.latitude() + (bounds.northeast.latitude() - bounds.southwest.latitude()) * generator.nextDouble()
        val lon =
            bounds.southwest.longitude() + (bounds.northeast.longitude() - bounds.southwest.longitude()) * generator.nextDouble()

        return MzwMapPoint(latitude = lat, longitude = lon)
    }
}