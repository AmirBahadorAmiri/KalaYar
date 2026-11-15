package com.amirbahadoramiri.kalayar

import android.app.Application
import com.amirbahadoramiri.kalayar.data.db.PrivateDatabase
import com.amirbahadoramiri.kalayar.data.db.PublicDatabase
import com.amirbahadoramiri.kalayar.tools.darkmode.DarkMode
import java.util.concurrent.Executors

class AppManager: Application() {

    override fun onCreate() {
        super.onCreate()
        DarkMode.requestMode(this)

        // Building and opening the Room databases on the main thread janks the
        // first screen that touches data. Prewarm both singletons on a worker
        // thread while the splash screen is still up, so the first real query
        // only pays for the fetch itself.
        Executors.newSingleThreadExecutor().execute {
            PublicDatabase.getPublicDatabase(this).runInTransaction { }
            PrivateDatabase.getPrivateDatabase(this).runInTransaction { }
        }
    }
}
