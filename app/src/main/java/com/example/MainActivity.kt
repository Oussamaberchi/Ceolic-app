package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.authStateFlow
import com.example.ui.MainAppShell
import com.example.ui.auth.AuthOnboardingScreen
import com.example.ui.theme.CeliacDzTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CeliacDzTheme {
                CeliacAppRoot()
            }
        }
    }
}

@Composable
private fun CeliacAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isGuestMode by rememberSaveable { mutableStateOf(false) }

    val user = currentUser
    LaunchedEffect(user?.uid) {
        if (user != null && isGuestMode) {
            isGuestMode = false
        }
    }

    when {
        user != null -> {
            key(user.uid) {
                MainAppShell(
                    currentUserId = user.uid,
                    isGuestMode = false
                )
            }
        }
        isGuestMode -> {
            key("guest_preview") {
                MainAppShell(
                    currentUserId = "guest_preview",
                    isGuestMode = true,
                    onExitGuestMode = { isGuestMode = false }
                )
            }
        }
        else -> {
            AuthOnboardingScreen(
                onAuthSuccess = { isGuestMode = false },
                onContinueAsGuest = { isGuestMode = true }
            )
        }
    }
}
