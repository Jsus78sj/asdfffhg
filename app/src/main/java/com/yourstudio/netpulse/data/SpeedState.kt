package com.yourstudio.netpulse.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SpeedState {

    private val _downBps     = MutableStateFlow(0L)
    private val _upBps       = MutableStateFlow(0L)
    private val _todayMobile = MutableStateFlow(0L)
    private val _todayWifi   = MutableStateFlow(0L)
    private val _isRunning   = MutableStateFlow(false)

    val downBps:     StateFlow<Long>    = _downBps.asStateFlow()
    val upBps:       StateFlow<Long>    = _upBps.asStateFlow()
    val todayMobile: StateFlow<Long>    = _todayMobile.asStateFlow()
    val todayWifi:   StateFlow<Long>    = _todayWifi.asStateFlow()
    val isRunning:   StateFlow<Boolean> = _isRunning.asStateFlow()

    fun update(downBps: Long, upBps: Long, mobile: Long, wifi: Long) {
        _downBps.value     = downBps
        _upBps.value       = upBps
        _todayMobile.value = mobile
        _todayWifi.value   = wifi
        _isRunning.value   = true
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        if (!running) { _downBps.value = 0L; _upBps.value = 0L }
    }
}
