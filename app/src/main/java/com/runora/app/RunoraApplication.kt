package com.runora.app

import android.app.Application
import com.runora.app.di.AppContainer

class RunoraApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
