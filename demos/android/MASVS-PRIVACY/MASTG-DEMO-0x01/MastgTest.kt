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

// SUMMARY: This sample uses the camera and location permissions only once, during setup, but gives back only the location permissions afterwards. It also asks the user to turn off permission auto-reset without needing to run in the background.

class MastgTest(private val context: Context) {

    private val cameraPermission = Manifest.permission.CAMERA
    private val locationPermissions = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun mastgTest(): String {
        val r = DemoResults("0x01")
        val activity = context as? Activity

        val missing = (locationPermissions + cameraPermission).filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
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

        // One-time setup: the camera scans a pairing QR code and the location sets the home region.
        val pairingCode = "PAIR-1234"
        val homeRegion = "EU"

        // PASS: [MASTG-TEST-0257] The app gives back all location permissions once the home region is set.
        if (Build.VERSION.SDK_INT >= 33) {
            context.revokeSelfPermissionsOnKill(locationPermissions)
            r.add(Status.PASS, "Home region '$homeRegion' set. Revocation of ${locationPermissions.joinToString()} requested; it takes effect when the app's processes are killed.")
        } else {
            r.add(Status.ERROR, "Self-revocation requires Android 13 (API level 33) or higher.")
        }

        // FAIL: [MASTG-TEST-0257] The app keeps the camera permission after the pairing QR code has been scanned.
        r.add(Status.FAIL, "Pairing code '$pairingCode' scanned. $cameraPermission is still granted and the app never gives it back.")

        // FAIL: [MASTG-TEST-0257] The app asks the user to turn off permission auto-reset although it has no background feature.
        val status = PackageManagerCompat.getUnusedAppRestrictionsStatus(context).get()
        if (status == UnusedAppRestrictionsConstants.API_30_BACKPORT ||
            status == UnusedAppRestrictionsConstants.API_30 ||
            status == UnusedAppRestrictionsConstants.API_31
        ) {
            val intent = IntentCompat.createManageUnusedAppRestrictionsIntent(context, context.packageName)
            if (activity != null) {
                ContextCompat.getMainExecutor(context).execute {
                    @Suppress("DEPRECATION")
                    activity.startActivityForResult(intent, 2)
                }
            }
            r.add(Status.FAIL, "Unused app restrictions status: $status. The app opened the settings screen to ask the user to turn them off.")
        } else {
            r.add(Status.FAIL, "Unused app restrictions status: $status. The user already turned them off after the app asked.")
        }

        return r.toJson()
    }
}
