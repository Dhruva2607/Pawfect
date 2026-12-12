package com.pawfect.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pawfect.app.ui.navigation.PawFectMainScaffold
import com.pawfect.app.ui.theme.PawFectTheme
import dagger.hilt.android.AndroidEntryPoint
import com.pawfect.app.data.local.SessionManager
import com.pawfect.app.data.local.ShelterSessionManager
import javax.inject.Inject

/**
 * Single activity entry point hosting the Jetpack Compose navigation graph.
 * [FROM MARKDOWN: Section 2 & Step 4.2]
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var shelterSessionManager: ShelterSessionManager

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled passively; in-app notifications always work */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            PawFectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PawFectMainScaffold(
                        isAuthenticated = sessionManager.currentSession() != null,
                        isShelterAuthenticated = shelterSessionManager.currentSession() != null,
                        onLogout = {
                            sessionManager.logout()
                            shelterSessionManager.logout()
                        },
                        onShelterLogout = {
                            shelterSessionManager.logout()
                            sessionManager.logout()
                        }
                    )
                }
            }
        }
    }
}
