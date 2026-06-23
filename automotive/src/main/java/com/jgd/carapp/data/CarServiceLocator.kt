package com.jgd.carapp.data

import android.car.Car
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log

class CarServiceLocator(private val context: Context) {

    private var car: Car? = null

    fun connect(): CarPropertyManager? = try {
        car = Car.createCar(context)
        car?.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager
    } catch (e: Exception) {
        Log.w(TAG, "VHAL unavailable — simulation mode active: ${e.message}")
        null
    }

    fun disconnect() {
        try { car?.disconnect() } catch (_: Exception) {}
        car = null
    }

    companion object {
        private const val TAG = "CarServiceLocator"
    }
}
