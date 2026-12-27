package com.example.counter

import android.app.Application
import com.example.counter.platform.AppContext

/** Uygulama süreci başlar başlamaz bağlamı hazırlar (bildirim, alarm ve arka plan işleri MainActivity olmadan da çalışır). */
class CounterApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContext.init(this)
    }
}
