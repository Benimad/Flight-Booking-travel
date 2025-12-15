package com.chatway.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

class PermissionManager {
    companion object {
        val CAMERA_PERMISSION = Manifest.permission.CAMERA
        val STORAGE_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val NOTIFICATION_PERMISSION = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else null
    }
}

@Composable
fun rememberPermissionState(
    permission: String,
    onPermissionResult: (Boolean) -> Unit = {}
): PermissionState {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        onPermissionResult(isGranted)
    }
    
    return remember {
        PermissionState(
            permission = permission,
            hasPermission = hasPermission,
            launcher = launcher
        )
    }
}

@Composable
fun rememberMultiplePermissionsState(
    permissions: Array<String>,
    onPermissionsResult: (Map<String, Boolean>) -> Unit = {}
): MultiplePermissionsState {
    val context = LocalContext.current
    var permissionsGranted by remember {
        mutableStateOf(
            permissions.associateWith { permission ->
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results
        onPermissionsResult(results)
    }
    
    return remember {
        MultiplePermissionsState(
            permissions = permissions,
            permissionsGranted = permissionsGranted,
            launcher = launcher
        )
    }
}

data class PermissionState(
    val permission: String,
    val hasPermission: Boolean,
    private val launcher: ManagedActivityResultLauncher<String, Boolean>
) {
    fun launchPermissionRequest() {
        launcher.launch(permission)
    }
}

data class MultiplePermissionsState(
    val permissions: Array<String>,
    val permissionsGranted: Map<String, Boolean>,
    private val launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>
) {
    val allPermissionsGranted: Boolean
        get() = permissionsGranted.values.all { it }
    
    fun launchMultiplePermissionRequest() {
        launcher.launch(permissions)
    }
}