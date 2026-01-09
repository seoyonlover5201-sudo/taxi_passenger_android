package kr.co.telecons.taxi_passenger_android

import android.content.Context
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication

//TODO MultiDex를 설치해야 됩니다.
class Application : MultiDexApplication() {
    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        MultiDex.install(this)
    }
}