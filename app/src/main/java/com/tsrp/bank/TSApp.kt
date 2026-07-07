package com.tsrp.bank

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * TS-RP Bank application class.
 *
 * HiltAndroidApp generates the application-level dependency container.
 */
@HiltAndroidApp
class TSApp : Application()