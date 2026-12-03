package com.emma.proyects.komonbe

import android.app.Application
import com.emma.proyects.komonbe.core.firebase.KomonBeNotificationChannel
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KomonBeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KomonBeNotificationChannel.create(this)
    }
}
