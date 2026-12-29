package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.AuthScreen
import com.example.firebase.authStateFlow
import com.example.ui.FlushBrainApp
import com.example.ui.theme.FlushBrainTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlushBrainTheme {
                FlushBrainRoot()
            }
        }
    }
}

@Composable
private fun FlushBrainRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen()
    } else {
        key(user.uid) {
            val suggestedName = user.displayName
                ?.trim()
                ?.takeIf { it.length >= 2 }
                ?.take(24)
                ?: "ThroneHero"
            FlushBrainApp(
                currentUserId = user.uid,
                accountEmail = user.email,
                suggestedDisplayName = suggestedName,
            )
        }
    }
}
