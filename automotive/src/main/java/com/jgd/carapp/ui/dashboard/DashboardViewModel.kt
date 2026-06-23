package com.jgd.carapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jgd.carapp.data.VehicleSignalRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardViewModel(
    private val repository: VehicleSignalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var trackIndex = 0

    init {
        updateDateTime()
        collectVehicleState()
        collectBattery()
        collectTemperatures()
        simulateMedia()
        simulateNats()
    }

    // ── Repository collectors ─────────────────────────────────────────────────

    private fun collectVehicleState() {
        viewModelScope.launch {
            repository.vehicleState.collect { vs ->
                _uiState.update {
                    it.copy(
                        speed        = vs.speedKmh,
                        rpm          = vs.rpm,
                        gear         = vs.gear,
                        tripDistance = vs.odometer,
                        uxMode       = if (vs.speedKmh > 5f) "DRIVING" else "PARKED"
                    )
                }
            }
        }
    }

    private fun collectBattery() {
        viewModelScope.launch {
            repository.batteryLevel.collect { level ->
                _uiState.update {
                    it.copy(
                        batteryLevel = level,
                        batteryRange = (level / 100f * 480f).toInt()
                    )
                }
            }
        }
    }

    private fun collectTemperatures() {
        viewModelScope.launch {
            repository.outsideTemp.collect { temp ->
                _uiState.update { it.copy(outsideTemp = temp) }
            }
        }
        viewModelScope.launch {
            repository.cabinTemp.collect { temp ->
                _uiState.update { it.copy(insideTemp = temp) }
            }
        }
    }

    // ── Simulators — non-vehicle data (media, NATS, clock) ───────────────────

    private fun simulateMedia() {
        viewModelScope.launch {
            while (true) {
                if (_uiState.value.isPlaying) {
                    val next = _uiState.value.trackProgress + 0.0008f
                    if (next >= 1f) {
                        trackIndex = (trackIndex + 1) % sampleTracks.size
                        _uiState.update { it.copy(trackProgress = 0f, currentTrack = sampleTracks[trackIndex]) }
                    } else {
                        _uiState.update { it.copy(trackProgress = next) }
                    }
                }
                delay(250)
            }
        }
    }

    private fun simulateNats() {
        val topics = listOf("speed", "rpm", "fuel", "climate.temp", "alerts.system", "gear")
        viewModelScope.launch {
            while (true) {
                _uiState.update {
                    it.copy(
                        natsMessageRate = (35..68).random(),
                        lastSignalTopic = "vehicle.VIN123.signals.${topics.random()}"
                    )
                }
                delay(1_000)
            }
        }
    }

    private fun updateDateTime() {
        viewModelScope.launch {
            val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            val dateFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
            while (true) {
                val now = Date()
                _uiState.update { it.copy(time = timeFmt.format(now), date = dateFmt.format(now)) }
                delay(30_000)
            }
        }
    }

    // ── UI events ─────────────────────────────────────────────────────────────

    fun onPlayPause()    { _uiState.update { it.copy(isPlaying = !it.isPlaying) } }

    fun onNextTrack() {
        trackIndex = (trackIndex + 1) % sampleTracks.size
        _uiState.update { it.copy(trackProgress = 0f, currentTrack = sampleTracks[trackIndex]) }
    }

    fun onPreviousTrack() {
        trackIndex = if (trackIndex == 0) sampleTracks.lastIndex else trackIndex - 1
        _uiState.update { it.copy(trackProgress = 0f, currentTrack = sampleTracks[trackIndex]) }
    }
}
