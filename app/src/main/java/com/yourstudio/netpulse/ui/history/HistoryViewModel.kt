package com.yourstudio.netpulse.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yourstudio.netpulse.data.DailyUsage
import com.yourstudio.netpulse.data.NetPulseDatabase
import com.yourstudio.netpulse.data.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = UsageRepository(
        NetPulseDatabase.getInstance(app).dailyUsageDao()
    )

    private val _data = MutableStateFlow<List<DailyUsage>>(emptyList())
    val data: StateFlow<List<DailyUsage>> = _data.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _data.value = repository.getLast30Days().sortedBy { it.date }
    }
}
