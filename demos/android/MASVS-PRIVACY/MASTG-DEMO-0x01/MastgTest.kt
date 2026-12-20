package org.owasp.mastestapp

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.content.PackageManagerCompat
import androidx.core.content.UnusedAppRestrictionsConstants
import java.util.concurrent.TimeUnit

// SUMMARY: This sample uses the camera and location permissions only during a one-time setup, but revokes only the location permissions afterwards. It also asks the user to turn off permission auto-reset although it has no feature that runs in the background.

class MastgTest(private val context: Context) {

    private val cameraPermission = Manifest.permission.CAMERA
    private val locationPermissions = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun mastgTest(): String {
        val r = DemoResults("0x01")
        val activity = context as? Activity

        // Location counts as granted if the user picked either precise or approximate location.
        val missing = mutableListOf<String>()
        if (!isGranted(cameraPermission)) missing += cameraPermission
        if (locationPermissions.none { isGranted(it) }) missing += locationPermissions
        if (missing.isNotEmpty()) {
            if (activity == null) {
                r.add(Status.ERROR, "The context isn't an Activity, so the permissions can't be requested.")
                return r.toJson()
            }
            ContextCompat.getMainExecutor(context).execute {
                ActivityCompat.requestPermissions(activity, missing.toTypedArray(), 1)
            }
            r.add(Status.ERROR, "Grant ${missing.joinToString()} and tap Start again.")
            return r.toJson()
        }

        // The camera and location are only used once, while setting up the app.
        val pairingCode = scanPairingCode()
        val homeRegion = detectHomeRegion()

        // PASS: [MASTG-TEST-0257] The app revokes all location permissions once the home region is set.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.revokeSelfPermissionsOnKill(locationPermissions)
            r.add(Status.PASS, "Home region '$homeRegion' set. Revocation of ${locationPermissions.joinToString()} requested; it takes effect when the app's processes are killed.")
        } else {
            r.add(Status.ERROR, "Self-revocation requires Android 13 (API level 33) or higher.")
        }

        // FAIL: [MASTG-TEST-0257] The app keeps the camera permission after the pairing code has been scanned.
        r.add(Status.FAIL, "Pairing code '$pairingCode' scanned. $cameraPermission granted: ${isGranted(cameraPermission)}. The app never revokes it.")

        // FAIL: [MASTG-TEST-0257] The app asks the user to turn off permission auto-reset although it has no feature that runs in the background.
        val status = try {
            PackageManagerCompat.getUnusedAppRestrictionsStatus(context).get(5, TimeUnit.SECONDS)
        } catch (e: Exception) {
            r.add(Status.ERROR, "Couldn't get the unused app restrictions status: $e")
            return r.toJson()
        }
        when (status) {
            UnusedAppRestrictionsConstants.API_30_BACKPORT,
            UnusedAppRestrictionsConstants.API_30,
            UnusedAppRestrictionsConstants.API_31 -> {
                if (activity == null) {
                    r.add(Status.ERROR, "Unused app restrictions status: $status. The context isn't an Activity, so the settings screen can't be opened.")
                } else {
                    val intent = IntentCompat.createManageUnusedAppRestrictionsIntent(context, context.packageName)
                    ContextCompat.getMainExecutor(context).execute {
                        // The Android documentation requires startActivityForResult for this intent.
                        @Suppress("DEPRECATION")
                        activity.startActivityForResult(intent, 2)
                    }
                    r.add(Status.FAIL, "Unused app restrictions status: $status. The app opened the settings screen to ask the user to turn them off.")
                }
            }
            UnusedAppRestrictionsConstants.DISABLED ->
                r.add(Status.ERROR, "Unused app restrictions status: $status. They're already turned off for this app; turn them on in the app's settings and tap Start again.")
            else ->
                r.add(Status.ERROR, "Unused app restrictions status: $status. They aren't available on this device.")
        }

        return r.toJson()
    }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    // Simulated: a real app would open a camera preview and decode a QR code here.
    private fun scanPairingCode(): String = "PAIR-1234"

    // Simulated: a real app would get the last known location here.
    private fun detectHomeRegion(): String = "EU"
}
