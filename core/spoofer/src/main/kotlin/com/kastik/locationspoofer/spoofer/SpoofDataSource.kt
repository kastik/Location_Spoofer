package com.kastik.locationspoofer.spoofer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.location.Location
import android.os.IBinder
import com.kastik.locationspoofer.domain.model.SpoofServiceState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton


interface SpoofDataSource {
    fun getSpoofedLocation(): Flow<Location?>
    fun startSpoofing(location: List<Location>)
    fun startSpoofing(location: Location)
    fun stopSpoofing()
}

@Singleton
internal class SpoofDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SpoofDataSource {

    @Volatile
    private var isBound = false

    private var pendingCommand: (() -> Unit)? = null

    private val _binder = MutableStateFlow<SpoofService.UpdateLocationBinder?>(null)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            _binder.value = service as SpoofService.UpdateLocationBinder
            isBound = true
            pendingCommand?.invoke()
            pendingCommand = null
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            _binder.value = null
            isBound = false
        }
    }

    init {
        Intent(context, SpoofService::class.java).also {
            context.bindService(it, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun getSpoofedLocation(): Flow<Location?> = _binder.flatMapLatest { binder ->
        binder?.getSpoofedLocation() ?: flowOf(null)
    }

    override fun startSpoofing(location: List<Location>) {
        if (isBound) {
            _binder.value?.startSpoofing(location)
        } else {
            pendingCommand = { _binder.value?.startSpoofing(location) }
        }
    }

    override fun startSpoofing(location: Location) {
        if (isBound) {
            _binder.value?.startSpoofing(location)
        } else {
            pendingCommand = { _binder.value?.startSpoofing(location) }
        }
    }

    override fun stopSpoofing() {
        if (isBound) {
            _binder.value?.stopSpoofing()
        } else {
            pendingCommand = null
        }
    }

    fun cleanup() {
        if (isBound) {
            pendingCommand = null
            context.unbindService(connection)
            isBound = false
        }
    }
}
