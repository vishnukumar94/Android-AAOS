package com.jgd.carapp.ui.dashboard

data class DashboardUiState(
    val speed: Float = 0f,
    val rpm: Float = 800f,
    val gear: String = "P",
    val tripDistance: Float = 0f,
    val batteryLevel: Float = 87f,
    val batteryRange: Int = 420,
    val isCharging: Boolean = false,
    val insideTemp: Float = 22f,
    val outsideTemp: Float = 17f,
    val fanSpeed: Int = 2,
    val isNatsConnected: Boolean = true,
    val natsMessageRate: Int = 42,
    val lastSignalTopic: String = "vehicle.VIN123.signals.speed",
    val currentTrack: TrackInfo = TrackInfo(),
    val isPlaying: Boolean = true,
    val trackProgress: Float = 0.18f,
    val uxMode: String = "PARKED",
    val time: String = "00:00",
    val date: String = ""
)

data class TrackInfo(
    val title: String = "Midnight Drive",
    val artist: String = "The Weeknd",
    val album: String = "After Hours"
)

val sampleTracks = listOf(
    TrackInfo("Midnight Drive", "The Weeknd", "After Hours"),
    TrackInfo("Blinding Lights", "The Weeknd", "After Hours"),
    TrackInfo("Starboy", "The Weeknd", "Starboy"),
    TrackInfo("Save Your Tears", "The Weeknd", "After Hours"),
    TrackInfo("Die For You", "The Weeknd", "Starboy"),
    TrackInfo("The Hills", "The Weeknd", "Beauty Behind the Madness"),
    TrackInfo("Ghost Town", "Adam Lambert", "Original High"),
    TrackInfo("Redline", "Perturbator", "Dangerous Days")
)
