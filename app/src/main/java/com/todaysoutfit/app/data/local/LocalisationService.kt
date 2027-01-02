package com.todaysoutfit.app.data.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.todaysoutfit.app.data.repository.LocalisationRepository
import kotlinx.coroutines.tasks.await

class LocalisationService(
    private val context: Context,
    private val repository: LocalisationRepository,
) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    @Suppress("MissingPermission")
    suspend fun actualiser(): Boolean {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) != PackageManager.PERMISSION_GRANTED
        ) return false

        val position = client.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token,
        ).await() ?: return false

        repository.enregistrer(
            Localisation(
                latitude = position.latitude,
                longitude = position.longitude,
                dateReception = System.currentTimeMillis(),
            ),
        )
        return true
    }
}
