package com.jgd.carapp.data

import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

// ─────────────────────────────────────────────────────────────────────────────
// Domain model — correlated vehicle signals in one snapshot
// ─────────────────────────────────────────────────────────────────────────────
data class VehicleState(
    val speedKmh: Float = 0f,
    val rpm: Float = 800f,
    val gear: String = "P",
    val odometer: Float = 0f
)

class VehicleSignalRepository(private val cpm: CarPropertyManager?) {

    private val isReal = cpm != null

    // ── Public flows ─────────────────────────────────────────────────────────
    val vehicleState: Flow<VehicleState> = if (isReal) vhalVehicleState() else simVehicleState()
    val batteryLevel: Flow<Float>        = if (isReal) vhalBattery()       else simBattery()
    val outsideTemp:  Flow<Float>        = if (isReal) vhalOutsideTemp()   else simOutsideTemp()
    val cabinTemp:    Flow<Float>        = if (isReal) vhalCabinTemp()     else simCabinTemp()

    // ── VHAL — real hardware / emulator with VHAL support ────────────────────

    private fun vhalVehicleState(): Flow<VehicleState> = callbackFlow {
        val state = MutableStateFlow(VehicleState())
        val forwardJob = launch { state.collect { trySend(it) } }

        val speedCb = makeCallback { v ->
            (v.value as? Float)?.let { ms ->
                state.update { it.copy(speedKmh = ms * 3.6f) }
            }
        }
        val rpmCb = makeCallback { v ->
            (v.value as? Float)?.let { r ->
                state.update { it.copy(rpm = r.coerceIn(0f, 8000f)) }
            }
        }
        val gearCb = makeCallback { v ->
            (v.value as? Int)?.let { g ->
                state.update { it.copy(gear = g.toGearLabel()) }
            }
        }
        val odoCb = makeCallback { v ->
            (v.value as? Float)?.let { km ->
                state.update { it.copy(odometer = km) }
            }
        }

        tryRegister(VehiclePropertyIds.PERF_VEHICLE_SPEED, speedCb, rate = 10f)
        tryRegister(VehiclePropertyIds.ENGINE_RPM,         rpmCb,   rate = 10f)
        tryRegister(VehiclePropertyIds.GEAR_SELECTION,     gearCb,  rate = 0f)
        tryRegister(VehiclePropertyIds.PERF_ODOMETER,      odoCb,   rate = 1f)

        awaitClose {
            forwardJob.cancel()
            listOf(speedCb, rpmCb, gearCb, odoCb).forEach {
                runCatching { cpm?.unregisterCallback(it) }
            }
        }
    }

    private fun vhalBattery(): Flow<Float> = callbackFlow {
        val cb = makeCallback { v -> (v.value as? Float)?.let { trySend(it) } }
        tryRegister(VehiclePropertyIds.EV_BATTERY_LEVEL, cb, rate = 1f)
        awaitClose { runCatching { cpm?.unregisterCallback(cb) } }
    }

    private fun vhalOutsideTemp(): Flow<Float> = callbackFlow {
        val cb = makeCallback { v -> (v.value as? Float)?.let { trySend(it) } }
        tryRegister(VehiclePropertyIds.ENV_OUTSIDE_TEMPERATURE, cb, rate = 0f)
        awaitClose { runCatching { cpm?.unregisterCallback(cb) } }
    }

    private fun vhalCabinTemp(): Flow<Float> = callbackFlow {
        val cb = makeCallback { v -> (v.value as? Float)?.let { trySend(it) } }
        // Area 1 = VehicleAreaSeat.ROW_1_LEFT (driver seat zone)
        tryRegister(VehiclePropertyIds.HVAC_TEMPERATURE_CURRENT, cb, rate = 0f)
        awaitClose { runCatching { cpm?.unregisterCallback(cb) } }
    }

    // ── Simulator — emulator without VHAL / local dev ─────────────────────────

    private fun simVehicleState(): Flow<VehicleState> = flow {
        var speed = 0f
        var target = 75f
        var odometer = 0f
        val targets = listOf(0f, 30f, 45f, 60f, 80f, 100f, 120f, 55f, 70f)
        while (true) {
            if (abs(speed - target) < 3f) target = targets.random()
            speed += (target - speed) * 0.025f
            val rpm = (750f + speed * 42f + (-300..300).random()).coerceIn(750f, 7800f)
            odometer += speed / 3600f * 0.1f     // distance covered per 100ms tick
            emit(VehicleState(speedKmh = speed, rpm = rpm, gear = speed.toGearLabel(), odometer = odometer))
            kotlinx.coroutines.delay(100)
        }
    }

    private fun simBattery(): Flow<Float> = flow {
        var level = 87f
        while (true) {
            emit(level)
            level = (level - 0.002f).coerceAtLeast(5f)
            kotlinx.coroutines.delay(5_000)
        }
    }

    private fun simOutsideTemp(): Flow<Float> = flow {
        while (true) {
            emit(17f + (-2..2).random())
            kotlinx.coroutines.delay(30_000)
        }
    }

    private fun simCabinTemp(): Flow<Float> = flow {
        var temp = 22f
        while (true) {
            emit(temp)
            temp = (temp + (-0.1f..0.1f).random()).coerceIn(18f, 26f)
            kotlinx.coroutines.delay(10_000)
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun makeCallback(
        onEvent: (CarPropertyValue<*>) -> Unit
    ): CarPropertyManager.CarPropertyEventCallback =
        object : CarPropertyManager.CarPropertyEventCallback {
            override fun onChangeEvent(value: CarPropertyValue<*>) = onEvent(value)
            override fun onErrorEvent(propId: Int, zone: Int) {
                Log.w(TAG, "VHAL error on propId=0x${propId.toString(16)} zone=$zone")
            }
        }

    private fun tryRegister(
        propId: Int,
        cb: CarPropertyManager.CarPropertyEventCallback,
        rate: Float
    ) {
        try {
            cpm?.registerCallback(cb, propId, rate)
        } catch (e: Exception) {
            Log.w(TAG, "Property 0x${propId.toString(16)} not available: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "VehicleSignalRepo"
    }
}

// ─── Gear integer (VehicleGear enum) → display label ─────────────────────────
private fun Int.toGearLabel() = when (this) {
    4   -> "P"      // GEAR_PARK
    2   -> "R"      // GEAR_REVERSE
    1   -> "N"      // GEAR_NEUTRAL
    8   -> "D"      // GEAR_DRIVE (automatic)
    16  -> "1"
    32  -> "2"
    64  -> "3"
    128 -> "4"
    256 -> "5"
    512 -> "6"
    else -> "D"
}

// Speed km/h → gear label for simulated path
private fun Float.toGearLabel() = when {
    this < 3f   -> "P"
    this < 25f  -> "1"
    this < 45f  -> "2"
    this < 70f  -> "3"
    this < 95f  -> "4"
    this < 120f -> "5"
    else        -> "6"
}

private fun ClosedRange<Float>.random(): Float =
    start + (Math.random() * (endInclusive - start)).toFloat()
