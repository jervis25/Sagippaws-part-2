package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Fetches a coarse, privacy-safe device location using Google Play Services
 * FusedLocationProviderClient, with fallback to cached LocationManager readings.
 * Only requires ACCESS_COARSE_LOCATION (never requests precise/background GPS).
 */
@SuppressLint("MissingPermission")
suspend fun fetchCoarseLocation(context: Context): Pair<Double, Double>? {
  val granted = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.ACCESS_COARSE_LOCATION,
  ) == PackageManager.PERMISSION_GRANTED
  if (!granted) return null

  val fusedClient = runCatching {
    LocationServices.getFusedLocationProviderClient(context)
  }.getOrNull()

  if (fusedClient != null) {
    val fresh = withTimeoutOrNull(8_000L) {
      suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
        val tokenSource = CancellationTokenSource()
        cont.invokeOnCancellation { tokenSource.cancel() }
        fusedClient
          .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
          .addOnSuccessListener { loc ->
            if (cont.isActive) {
              cont.resume(loc?.let { it.latitude to it.longitude })
            }
          }
          .addOnFailureListener {
            if (cont.isActive) cont.resume(null)
          }
      }
    }
    if (fresh != null) return fresh

    val last = withTimeoutOrNull(3_000L) {
      suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
        fusedClient.lastLocation
          .addOnSuccessListener { loc ->
            if (cont.isActive) {
              cont.resume(loc?.let { it.latitude to it.longitude })
            }
          }
          .addOnFailureListener {
            if (cont.isActive) cont.resume(null)
          }
      }
    }
    if (last != null) return last
  }

  val lm = context.getSystemService(LocationManager::class.java) ?: return null
  val fallback = runCatching {
    lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
      ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
  }.getOrNull() ?: return null
  return fallback.latitude to fallback.longitude
}
