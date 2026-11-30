package com.example.pixawall

import android.app.Application
import com.example.pixawall.di.AppContainer

class PixaWallApp : Application() {
    val container = AppContainer()
}