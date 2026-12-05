package com.pulse.app

import android.app.Application
import com.pulse.app.data.local.SessionStore
import com.pulse.app.data.remote.ApiFactory
import com.pulse.app.data.repository.PulseRepository

class PulseApplication : Application() {
    lateinit var repository: PulseRepository
        private set

    // Shared session storage used by app startup and logout.
    lateinit var sessionStore: SessionStore
        private set

    override fun onCreate() {
        super.onCreate()
        sessionStore = SessionStore(this)
        repository = PulseRepository(ApiFactory(sessionStore).create(), sessionStore)
    }
}
